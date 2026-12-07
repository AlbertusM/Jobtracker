package com.jobtracker.ui.dashboard

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jobtracker.data.backup.ApplicationBackupManager
import com.jobtracker.data.local.entity.ApplicationSource
import com.jobtracker.data.local.entity.ApplicationStage
import com.jobtracker.data.local.entity.InterviewMode
import com.jobtracker.data.local.entity.JobApplicationEntity
import com.jobtracker.data.local.entity.WorkModel
import com.jobtracker.data.repository.JobApplicationRepository
import com.jobtracker.domain.AttentionReason
import com.jobtracker.domain.InsightsCalculator
import com.jobtracker.domain.ReminderEvaluator
import com.jobtracker.domain.model.ApplicationStats
import com.jobtracker.ui.components.QuickFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class FilterAndSheetState(
    val searchQuery: String = "",
    val selectedQuickFilter: QuickFilter = QuickFilter.ALL,
    val selectedSource: ApplicationSource? = null,
    val selectedWorkModel: WorkModel? = null,
    val selectedApplicationId: Long? = null,
    val isLogSheetOpen: Boolean = false,
    val isInsightsSheetOpen: Boolean = false,
    val backupStatusMessage: String? = null
)

class DashboardViewModel(
    private val repository: JobApplicationRepository
) : ViewModel() {

    private val goalPresets = listOf(2, 3, 5, 8)
    private val goalIndex = MutableStateFlow(1) // Default: Goal 3
    private val isLogSheetOpen = MutableStateFlow(false)
    private val isInsightsSheetOpen = MutableStateFlow(false)
    private val backupStatusMessage = MutableStateFlow<String?>(null)
    private val searchQuery = MutableStateFlow("")
    private val selectedQuickFilter = MutableStateFlow(QuickFilter.ALL)
    private val selectedSource = MutableStateFlow<ApplicationSource?>(null)
    private val selectedWorkModel = MutableStateFlow<WorkModel?>(null)
    private val selectedApplicationId = MutableStateFlow<Long?>(null)

    val dailyGoal: StateFlow<Int> = goalIndex
        .map { idx -> goalPresets[idx % goalPresets.size] }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 3
        )

    private val filterAndSheetFlow = combine(
        combine(searchQuery, selectedQuickFilter, selectedSource, selectedWorkModel) { q, quick, src, wm ->
            arrayOf<Any?>(q, quick, src, wm)
        },
        combine(selectedApplicationId, isLogSheetOpen, isInsightsSheetOpen, backupStatusMessage) { id, logOpen, insOpen, msg ->
            arrayOf<Any?>(id, logOpen, insOpen, msg)
        }
    ) { firstPart, secondPart ->
        FilterAndSheetState(
            searchQuery = firstPart[0] as String,
            selectedQuickFilter = firstPart[1] as QuickFilter,
            selectedSource = firstPart[2] as ApplicationSource?,
            selectedWorkModel = firstPart[3] as WorkModel?,
            selectedApplicationId = secondPart[0] as Long?,
            isLogSheetOpen = secondPart[1] as Boolean,
            isInsightsSheetOpen = secondPart[2] as Boolean,
            backupStatusMessage = secondPart[3] as String?
        )
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.observeVelocityStats(),
        repository.observeAllApplications(),
        filterAndSheetFlow
    ) { stats: ApplicationStats, allApps: List<JobApplicationEntity>, ui: FilterAndSheetState ->
        val normalizedQuery = ui.searchQuery.trim().lowercase()
        val attentionItems = ReminderEvaluator.evaluate(allApps)
        val attentionById = attentionItems.associateBy { it.application.id }
        val insights = InsightsCalculator.calculate(allApps)

        val filtered = allApps.filter { app ->
            val matchesQuery = normalizedQuery.isEmpty() ||
                    app.roleTitle.lowercase().contains(normalizedQuery) ||
                    app.companyName.lowercase().contains(normalizedQuery) ||
                    app.compensation.orEmpty().lowercase().contains(normalizedQuery) ||
                    app.notes.orEmpty().lowercase().contains(normalizedQuery)

            val matchesQuick = when (ui.selectedQuickFilter) {
                QuickFilter.ALL -> true
                QuickFilter.CALLBACKS -> app.receivedCallback || app.stage == ApplicationStage.CALLBACK
                QuickFilter.INTERVIEWS -> app.interviewMode != InterviewMode.NONE ||
                        app.stage == ApplicationStage.INTERVIEW
                QuickFilter.FOLLOW_UP_DUE ->
                    attentionById[app.id]?.reason == AttentionReason.FOLLOW_UP_DUE
                QuickFilter.STALE_14D ->
                    attentionById[app.id]?.reason == AttentionReason.STALE_14_DAYS
            }

            val matchesSource = ui.selectedSource == null || app.source == ui.selectedSource
            val matchesWorkModel = ui.selectedWorkModel == null || app.workModel == ui.selectedWorkModel

            matchesQuery && matchesQuick && matchesSource && matchesWorkModel
        }

        val activeDetailApp = ui.selectedApplicationId?.let { id -> allApps.find { it.id == id } }

        DashboardUiState(
            stats = stats,
            insights = insights,
            attentionItems = attentionItems,
            applications = filtered,
            totalStoredCount = allApps.size,
            searchQuery = ui.searchQuery,
            selectedQuickFilter = ui.selectedQuickFilter,
            selectedSource = ui.selectedSource,
            selectedWorkModel = ui.selectedWorkModel,
            selectedApplication = activeDetailApp,
            isLogSheetOpen = ui.isLogSheetOpen,
            isInsightsSheetOpen = ui.isInsightsSheetOpen,
            backupStatusMessage = ui.backupStatusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun cycleDailyGoal() {
        goalIndex.value = (goalIndex.value + 1) % goalPresets.size
    }

    fun setLogSheetOpen(open: Boolean) {
        isLogSheetOpen.value = open
    }

    fun setInsightsSheetOpen(open: Boolean) {
        if (!open) backupStatusMessage.value = null
        isInsightsSheetOpen.value = open
    }

    fun openApplicationDetail(id: Long) {
        selectedApplicationId.value = id
    }

    fun closeApplicationDetail() {
        selectedApplicationId.value = null
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onQuickFilterSelect(filter: QuickFilter) {
        selectedQuickFilter.value = filter
    }

    fun onSourceSelect(source: ApplicationSource?) {
        selectedSource.value = source
    }

    fun onWorkModelSelect(model: WorkModel?) {
        selectedWorkModel.value = model
    }

    fun logApplication(
        roleTitle: String,
        companyName: String,
        source: ApplicationSource,
        workModel: WorkModel,
        compensation: String?,
        appliedAt: Long,
        jobUrl: String?,
        notes: String?
    ) {
        if (roleTitle.isBlank() || companyName.isBlank()) return
        viewModelScope.launch {
            repository.logApplication(
                roleTitle = roleTitle,
                companyName = companyName,
                source = source,
                workModel = workModel,
                compensation = compensation,
                appliedAt = appliedAt,
                jobUrl = jobUrl,
                notes = notes
            )
            isLogSheetOpen.value = false
        }
    }

    fun updateApplicationDetails(
        application: JobApplicationEntity,
        stage: ApplicationStage,
        workModel: WorkModel,
        compensation: String?,
        viewedAt: Long?,
        receivedCallback: Boolean,
        interviewMode: InterviewMode,
        interviewAt: Long?,
        interviewLocation: String?,
        followUpDueAt: Long?,
        notes: String?
    ) {
        viewModelScope.launch {
            repository.updateApplication(
                existing = application,
                stage = stage,
                workModel = workModel,
                compensation = compensation,
                viewedAt = viewedAt,
                receivedCallback = receivedCallback,
                interviewMode = interviewMode,
                interviewAt = interviewAt,
                interviewLocation = interviewLocation,
                followUpDueAt = followUpDueAt,
                notes = notes
            )
            selectedApplicationId.value = null
        }
    }

    fun markFollowUpSent(application: JobApplicationEntity) {
        viewModelScope.launch {
            repository.markFollowUpSent(application)
            if (selectedApplicationId.value == application.id) {
                selectedApplicationId.value = null
            }
        }
    }

    fun snoozeFollowUp(application: JobApplicationEntity, days: Long) {
        viewModelScope.launch {
            repository.snoozeFollowUp(application, days)
        }
    }

    fun closeApplication(application: JobApplicationEntity) {
        viewModelScope.launch {
            repository.closeApplication(application)
        }
    }

    fun deleteApplication(application: JobApplicationEntity) {
        viewModelScope.launch {
            repository.deleteApplication(application)
            selectedApplicationId.value = null
        }
    }

    fun exportJsonToUri(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val apps = repository.observeAllApplications().first()
                val payload = ApplicationBackupManager.toJson(apps)
                withContext(Dispatchers.IO) {
                    contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                        it.write(payload)
                    }
                }
                apps.size
            }.onSuccess { count ->
                backupStatusMessage.value = "Exported $count applications to JSON."
            }.onFailure { err ->
                backupStatusMessage.value = "JSON export failed: ${err.localizedMessage}"
            }
        }
    }

    fun exportCsvToUri(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val apps = repository.observeAllApplications().first()
                val payload = ApplicationBackupManager.toCsv(apps)
                withContext(Dispatchers.IO) {
                    contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                        it.write(payload)
                    }
                }
                apps.size
            }.onSuccess { count ->
                backupStatusMessage.value = "Exported $count applications to CSV."
            }.onFailure { err ->
                backupStatusMessage.value = "CSV export failed: ${err.localizedMessage}"
            }
        }
    }

    fun importFromUri(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val text = withContext(Dispatchers.IO) {
                    contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    }.orEmpty()
                }
                val parsed = if (text.trimStart().startsWith("{") || text.trimStart().startsWith("[")) {
                    ApplicationBackupManager.fromJson(text)
                } else {
                    ApplicationBackupManager.fromCsv(text)
                }
                repository.importApplications(parsed)
            }.onSuccess { imported ->
                backupStatusMessage.value = if (imported > 0) {
                    "Imported $imported new applications."
                } else {
                    "No new records imported (all entries already exist or file was empty)."
                }
            }.onFailure { err ->
                backupStatusMessage.value = "Import failed: ${err.localizedMessage}"
            }
        }
    }
}