package com.jobtracker.ui.dashboard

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.jobtracker.ui.components.VelocityHeroRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = "JobTracker",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${state.stats.totalCount} total applications tracked",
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
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle theme"
                        )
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
                        fontWeight = FontWeight.Bold
                    )
                }
            )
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
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                VelocityHeroRow(stats = state.stats)
            }

            if (state.attentionItems.isNotEmpty()) {
                item {
                    NeedsAttentionSection(
                        items = state.attentionItems,
                        onMarkFollowUpSent = viewModel::markFollowUpSent,
                        onSnooze = viewModel::snoozeFollowUp,
                        onCloseApplication = viewModel::closeApplication,
                        onCardClick = viewModel::openApplicationDetail
                    )
                }
            }

            item {
                FilterBar(
                    searchQuery = state.searchQuery,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    selectedQuickFilter = state.selectedQuickFilter,
                    onQuickFilterSelect = viewModel::onQuickFilterSelect,
                    selectedSource = state.selectedSource,
                    onSourceSelect = viewModel::onSourceSelect
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Applications",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (state.applications.size == state.totalStoredCount) {
                            "${state.applications.size} logged"
                        } else {
                            "${state.applications.size} of ${state.totalStoredCount} shown"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (state.applications.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Box(
                            modifier = Modifier.padding(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (state.totalStoredCount == 0) {
                                    "Tap + Log Application to record your first role."
                                } else {
                                    "No applications match your current search or filter."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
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

    if (state.isLogSheetOpen) {
        LogApplicationSheet(
            onDismiss = { viewModel.setLogSheetOpen(false) },
            onSave = { role, company, source, appliedAt, url, notes ->
                viewModel.logApplication(role, company, source, appliedAt, url, notes)
            }
        )
    }

    state.selectedApplication?.let { activeApp ->
        ApplicationDetailSheet(
            application = activeApp,
            onDismiss = viewModel::closeApplicationDetail,
            onSaveChanges = { stage, callback, mode, followUpDueAt, notes ->
                viewModel.updateApplicationDetails(
                    application = activeApp,
                    stage = stage,
                    receivedCallback = callback,
                    interviewMode = mode,
                    followUpDueAt = followUpDueAt,
                    notes = notes
                )
            },
            onMarkFollowUpSent = viewModel::markFollowUpSent,
            onDelete = viewModel::deleteApplication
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