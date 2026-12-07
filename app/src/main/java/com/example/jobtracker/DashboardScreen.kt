package com.jobtracker.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jobtracker.ui.components.ApplicationCard
import com.jobtracker.ui.components.ApplicationDetailSheet
import com.jobtracker.ui.components.FilterBar
import com.jobtracker.ui.components.InsightsAndBackupSheet
import com.jobtracker.ui.components.LogApplicationSheet
import com.jobtracker.ui.components.NeedsAttentionSection
import com.jobtracker.ui.components.QuickFilter
import com.jobtracker.ui.components.ResponseSummaryRow
import com.jobtracker.ui.components.VelocityHeroRow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dailyGoal by viewModel.dailyGoal.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val showToastBanner: (String) -> Unit = { message ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                            )
                            Text(
                                text = "JobTracker",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (selectedTab == 0) {
                                "Command Center • Active Pipeline"
                            } else {
                                "All Tracked Applications"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.setInsightsSheetOpen(true) }) {
                        Icon(
                            imageVector = Icons.Rounded.BarChart,
                            contentDescription = "Insights and backup"
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(38.dp)
                    ) {
                        IconButton(onClick = onToggleTheme) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle theme",
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.setLogSheetOpen(true) },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                },
                text = {
                    Text(
                        text = "Log Application",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = null
                        )
                    },
                    label = { Text("Overview") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null
                        )
                    },
                    label = { Text("Applications") }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 92.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedTab == 0) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "APPLICATION VELOCITY",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Live Pace",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                item {
                    VelocityHeroRow(
                        stats = state.stats,
                        dailyGoal = dailyGoal,
                        onCycleDailyGoal = viewModel::cycleDailyGoal
                    )
                }

                item {
                    ResponseSummaryRow(
                        callbacksCount = state.insights.callbackCount,
                        interviewsCount = state.insights.interviewCount,
                        onCallbacksClick = {
                            viewModel.onQuickFilterSelect(QuickFilter.CALLBACKS)
                            selectedTab = 1
                        },
                        onInterviewsClick = {
                            viewModel.onQuickFilterSelect(QuickFilter.INTERVIEWS)
                            selectedTab = 1
                        }
                    )
                }

                if (state.attentionItems.isNotEmpty()) {
                    item {
                        NeedsAttentionSection(
                            items = state.attentionItems,
                            onMarkFollowUpSent = viewModel::markFollowUpSent,
                            onSnooze = viewModel::snoozeFollowUp,
                            onCloseApplication = viewModel::closeApplication,
                            onCardClick = viewModel::openApplicationDetail,
                            onMessageCopied = showToastBanner
                        )
                    }
                } else {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "NEEDS ATTENTION",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "All caught up — no follow-ups due or 14-day silence checks.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    FilterBar(
                        searchQuery = state.searchQuery,
                        onSearchQueryChange = viewModel::onSearchQueryChange,
                        selectedQuickFilter = state.selectedQuickFilter,
                        onQuickFilterSelect = viewModel::onQuickFilterSelect,
                        selectedSource = state.selectedSource,
                        onSourceSelect = viewModel::onSourceSelect,
                        selectedWorkModel = state.selectedWorkModel,
                        onWorkModelSelect = viewModel::onWorkModelSelect
                    )
                }

                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Showing ${state.applications.size} applications",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }

                if (state.applications.isEmpty()) {
                    item {
                        EmptyApplicationsCard(
                            if (state.totalStoredCount == 0) {
                                "Tap + Log Application to record your first role."
                            } else {
                                "No applications match your current search or filter."
                            }
                        )
                    }
                } else {
                    items(
                        items = state.applications,
                        key = { it.id }
                    ) { application ->
                        ApplicationCard(
                            application = application,
                            onClick = { viewModel.openApplicationDetail(application.id) }
                        )
                    }
                }
            }
        }
    }

    if (state.isLogSheetOpen) {
        LogApplicationSheet(
            onDismiss = { viewModel.setLogSheetOpen(false) },
            onSave = { role, company, source, workModel, compensation, appliedAt, url, notes ->
                viewModel.logApplication(
                    roleTitle = role,
                    companyName = company,
                    source = source,
                    workModel = workModel,
                    compensation = compensation,
                    appliedAt = appliedAt,
                    jobUrl = url,
                    notes = notes
                )
            }
        )
    }

    state.selectedApplication?.let { activeApp ->
        ApplicationDetailSheet(
            application = activeApp,
            onDismiss = viewModel::closeApplicationDetail,
            onSaveChanges = { stage, workModel, compensation, viewedAt, callback, mode, interviewAt, interviewLocation, followUpDueAt, notes ->
                viewModel.updateApplicationDetails(
                    application = activeApp,
                    stage = stage,
                    workModel = workModel,
                    compensation = compensation,
                    viewedAt = viewedAt,
                    receivedCallback = callback,
                    interviewMode = mode,
                    interviewAt = interviewAt,
                    interviewLocation = interviewLocation,
                    followUpDueAt = followUpDueAt,
                    notes = notes
                )
            },
            onMarkFollowUpSent = viewModel::markFollowUpSent,
            onDelete = viewModel::deleteApplication,
            onMessageCopied = showToastBanner
        )
    }

    if (state.isInsightsSheetOpen) {
        InsightsAndBackupSheet(
            insights = state.insights,
            backupStatusMessage = state.backupStatusMessage,
            onDismiss = { viewModel.setInsightsSheetOpen(false) },
            onExportJsonToUri = { uri ->
                viewModel.exportJsonToUri(context.contentResolver, uri)
            },
            onExportCsvToUri = { uri ->
                viewModel.exportCsvToUri(context.contentResolver, uri)
            },
            onImportFromUri = { uri ->
                viewModel.importFromUri(context.contentResolver, uri)
            }
        )
    }
}

@Composable
private fun EmptyApplicationsCard(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier.padding(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}