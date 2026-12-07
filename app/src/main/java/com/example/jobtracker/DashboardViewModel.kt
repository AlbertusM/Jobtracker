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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardViewModel(
    private val repository: JobApplicationRepository
) : ViewModel() {

    private val isLogSheetOpen = MutableStateFlow(false)
    private val isInsightsSheetOpen = MutableStateFlow(false)
    private val backupStatusMessage = MutableStateFlow<String?>(null)
    private val searchQuery = MutableStateFlow("")
    private val selectedQuickFilter = MutableStateFlow(QuickFilter.ALL)
    private val selectedSource = MutableStateFlow<ApplicationSource?>(null)
    private val selectedApplicationId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.observeVelocityStats(),
        repository.observeAllApplications(),
        searchQuery,
        selectedQuickFilter,
        selectedSource,
        selectedApplicationId,
        isLogSheetOpen,
        isInsightsSheetOpen,
        backupStatusMessage
    ) { values ->
        val stats = values[0] as ApplicationStats
        @Suppress("UNCHECKED_CAST")
        val allApps = values[1] as List<JobApplicationEntity>
        val query = (values[2] as String).trim().lowercase()
        val quickFilter = values[3] as QuickFilter
        val sourceFilter = values[4] as ApplicationSource?
        val detailId = values[5] as Long?
        val logOpen = values[6] as Boolean
        val insightsOpen = values[7] as Boolean
        val statusMsg = values[8] as String?

        val attentionItems = ReminderEvaluator.evaluate(allApps)
        val attentionById = attentionItems.associateBy { it.application.id }
        val insights = InsightsCalculator.calculate(allApps)

        val filtered = allApps.filter { app ->
            val matchesQuery = query.isEmpty() ||
                    app.roleTitle.lowercase().contains(query) ||
                    app.companyName.lowercase().contains(query) ||
                    app.notes.orEmpty().lowercase().contains(query)

            val matchesQuick = when (quickFilter) {
                QuickFilter.ALL -> true
                QuickFilter.CALLBACKS -> app.receivedCallback || app.stage == ApplicationStage.CALLBACK
                QuickFilter.INTERVIEWS -> app.interviewMode != InterviewMode.NONE ||
                        app.stage == ApplicationStage.INTERVIEW
                QuickFilter.FOLLOW_UP_DUE ->
                    attentionById[app.id]?.reason == AttentionReason.FOLLOW_UP_DUE
                QuickFilter.STALE_14D ->
                    attentionById[app.id]?.reason == AttentionReason.STALE_14_DAYS
            }

            val matchesSource = sourceFilter == null || app.source == sourceFilter

            matchesQuery && matchesQuick && matchesSource
        }

        val activeDetailApp = detailId?.let { id -> allApps.find { it.id == id } }

        DashboardUiState(
            stats = stats,
            insights = insights,
            attentionItems = attentionItems,
            applications = filtered,
            totalStoredCount = allApps.size,
            searchQuery = values[2] as String,
            selectedQuickFilter = quickFilter,
            selectedSource = sourceFilter,
            selectedApplication = activeDetailApp,
            isLogSheetOpen = logOpen,
            isInsightsSheetOpen = insightsOpen,
            backupStatusMessage = statusMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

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

    fun logApplication(
        roleTitle: String,
        companyName: String,
        source: ApplicationSource,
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