package com.jobtracker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jobtracker.data.local.entity.ApplicationSource
import com.jobtracker.data.repository.JobApplicationRepository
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

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.observeVelocityStats(),
        repository.observeAllApplications(),
        isLogSheetOpen
    ) { stats, apps, sheetOpen ->
        DashboardUiState(
            stats = stats,
            applications = apps,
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
}