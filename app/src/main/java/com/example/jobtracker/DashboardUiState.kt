package com.jobtracker.ui.dashboard

import com.jobtracker.data.local.entity.ApplicationSource
import com.jobtracker.data.local.entity.JobApplicationEntity
import com.jobtracker.data.local.entity.WorkModel
import com.jobtracker.domain.ApplicationInsights
import com.jobtracker.domain.AttentionItem
import com.jobtracker.domain.model.ApplicationStats
import com.jobtracker.ui.components.QuickFilter

data class DashboardUiState(
    val stats: ApplicationStats = ApplicationStats(),
    val insights: ApplicationInsights = ApplicationInsights(),
    val attentionItems: List<AttentionItem> = emptyList(),
    val applications: List<JobApplicationEntity> = emptyList(),
    val totalStoredCount: Int = 0,
    val searchQuery: String = "",
    val selectedQuickFilter: QuickFilter = QuickFilter.ALL,
    val selectedSource: ApplicationSource? = null,
    val selectedWorkModel: WorkModel? = null,
    val selectedApplication: JobApplicationEntity? = null,
    val isLogSheetOpen: Boolean = false,
    val isInsightsSheetOpen: Boolean = false,
    val backupStatusMessage: String? = null
)