package com.jobtracker.ui.dashboard

import com.jobtracker.data.local.entity.JobApplicationEntity
import com.jobtracker.domain.model.ApplicationStats

data class DashboardUiState(
    val stats: ApplicationStats = ApplicationStats(),
    val applications: List<JobApplicationEntity> = emptyList(),
    val isLogSheetOpen: Boolean = false
)