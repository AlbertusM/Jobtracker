package com.jobtracker.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jobtracker.data.local.entity.ApplicationSource
import com.jobtracker.data.local.entity.WorkModel

enum class QuickFilter(val label: String) {
    ALL("All"),
    CALLBACKS("Callbacks"),
    INTERVIEWS("Interviews"),
    FOLLOW_UP_DUE("Follow-Up Due"),
    STALE_14D("14d+")
}

@Composable
fun FilterBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedQuickFilter: QuickFilter,
    onQuickFilterSelect: (QuickFilter) -> Unit,
    selectedSource: ApplicationSource?,
    onSourceSelect: (ApplicationSource?) -> Unit,
    selectedWorkModel: WorkModel?,
    onWorkModelSelect: (WorkModel?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search role, company, or notes...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickFilter.entries.forEach { filter ->
                val selected = selectedQuickFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onQuickFilterSelect(filter) },
                    label = { Text(filter.label) },
                    shape = RoundedCornerShape(999.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedSource == null,
                onClick = { onSourceSelect(null) },
                label = { Text("All Sources") },
                shape = RoundedCornerShape(999.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                    selectedLabelColor = MaterialTheme.colorScheme.surface
                )
            )
            ApplicationSource.entries.forEach { source ->
                val selected = selectedSource == source
                FilterChip(
                    selected = selected,
                    onClick = { onSourceSelect(if (selected) null else source) },
                    label = { Text(source.displayName) },
                    shape = RoundedCornerShape(999.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                        selectedLabelColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedWorkModel == null,
                onClick = { onWorkModelSelect(null) },
                label = { Text("Any Setup") },
                shape = RoundedCornerShape(999.dp)
            )
            WorkModel.entries.forEach { model ->
                val selected = selectedWorkModel == model
                FilterChip(
                    selected = selected,
                    onClick = { onWorkModelSelect(if (selected) null else model) },
                    label = { Text(model.displayName) },
                    shape = RoundedCornerShape(999.dp)
                )
            }
        }
    }
}