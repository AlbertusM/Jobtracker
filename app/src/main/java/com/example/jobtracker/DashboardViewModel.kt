package com.jobtracker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jobtracker.data.local.entity.ApplicationSource
import com.jobtracker.data.local.entity.ApplicationStage
import com.jobtracker.data.local.entity.InterviewMode
import com.jobtracker.data.local.entity.JobApplicationEntity
import com.jobtracker.data.repository.JobApplicationRepository
import com.jobtracker.domain.ReminderEvaluator
import com.jobtracker.domain.model.ApplicationStats
import com.jobtracker.ui.components.QuickFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: JobApplicationRepository
) : ViewModel() {

    private val isLogSheetOpen = MutableStateFlow(false)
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
        isLogSheetOpen
    ) { values ->
        val stats = values[0] as ApplicationStats
        @Suppress("UNCHECKED_CAST")
        val allApps = values[1] as List<JobApplicationEntity>
        val query = (values[2] as String).trim().lowercase()
        val quickFilter = values[3] as QuickFilter
        val sourceFilter = values[4] as ApplicationSource?
        val detailId = values[5] as Long?
        val sheetOpen = values[6] as Boolean

        val attentionItems = ReminderEvaluator.evaluate(allApps)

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
            }

            val matchesSource = sourceFilter == null || app.source == sourceFilter

            matchesQuery && matchesQuick && matchesSource
        }

        val activeDetailApp = detailId?.let { id -> allApps.find { it.id == id } }

        DashboardUiState(
            stats = stats,
            attentionItems = attentionItems,
            applications = filtered,
            totalStoredCount = allApps.size,
            searchQuery = values[2] as String,
            selectedQuickFilter = quickFilter,
            selectedSource = sourceFilter,
            selectedApplication = activeDetailApp,
            isLogSheetOpen = sheetOpen
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    fun setLogSheetOpen(open: Boolean) {
        isLogSheetOpen.value = open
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
        receivedCallback: Boolean,
        interviewMode: InterviewMode,
        followUpDueAt: Long?,
        notes: String?
    ) {
        viewModelScope.launch {
            repository.updateApplication(
                existing = application,
                stage = stage,
                receivedCallback = receivedCallback,
                interviewMode = interviewMode,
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
}