package com.jobtracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jobtracker.data.local.entity.JobApplicationEntity
import com.jobtracker.domain.AttentionItem
import com.jobtracker.domain.AttentionReason

@Composable
fun NeedsAttentionSection(
    items: List<AttentionItem>,
    onMarkFollowUpSent: (JobApplicationEntity) -> Unit,
    onSnooze: (JobApplicationEntity, Long) -> Unit,
    onCloseApplication: (JobApplicationEntity) -> Unit,
    onCardClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Needs Attention",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Text(
                    text = items.size.toString(),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        items.forEach { item ->
            AttentionCard(
                item = item,
                onMarkFollowUpSent = { onMarkFollowUpSent(item.application) },
                onSnooze = { days -> onSnooze(item.application, days) },
                onCloseApplication = { onCloseApplication(item.application) },
                onClick = { onCardClick(item.application.id) }
            )
        }
    }
}

@Composable
private fun AttentionCard(
    item: AttentionItem,
    onMarkFollowUpSent: () -> Unit,
    onSnooze: (Long) -> Unit,
    onCloseApplication: () -> Unit,
    onClick: () -> Unit
) {
    val isStale = item.reason == AttentionReason.STALE_14_DAYS
    val accentColor = if (isStale) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.tertiary
    }
    val containerColor = if (isStale) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
    } else {
        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.28f)
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isStale) {
                        Icons.Rounded.HourglassEmpty
                    } else {
                        Icons.Rounded.NotificationsActive
                    },
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isStale) {
                        "14+ days with no response · Close?"
                    } else {
                        "Follow-up reminder due (${item.daysSinceApplied}d since applied)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }

            Column {
                Text(
                    text = item.application.roleTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.application.companyName} · ${item.application.source.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isStale) {
                    Button(
                        onClick = onCloseApplication,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Close Application", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { onSnooze(7L) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Keep Open", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Button(
                        onClick = onMarkFollowUpSent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Mark Sent", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { onSnooze(3L) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Snooze 3d", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}