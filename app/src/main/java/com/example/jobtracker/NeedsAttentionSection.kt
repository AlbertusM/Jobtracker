package com.jobtracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jobtracker.data.local.entity.JobApplicationEntity
import com.jobtracker.domain.AttentionItem
import com.jobtracker.domain.AttentionReason
import com.jobtracker.domain.FollowUpTemplateBuilder
import com.jobtracker.ui.theme.FollowUpAccentLight
import com.jobtracker.ui.theme.FollowUpBorderLight
import com.jobtracker.ui.theme.FollowUpSurfaceLight
import com.jobtracker.ui.theme.StaleAccentLight
import com.jobtracker.ui.theme.StaleBorderLight
import com.jobtracker.ui.theme.StaleSurfaceLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NeedsAttentionSection(
    items: List<AttentionItem>,
    onMarkFollowUpSent: (JobApplicationEntity) -> Unit,
    onSnooze: (JobApplicationEntity, Long) -> Unit,
    onCloseApplication: (JobApplicationEntity) -> Unit,
    onCardClick: (Long) -> Unit,
    onMessageCopied: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "NEEDS ATTENTION",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFFFEF3C7)
                ) {
                    Text(
                        text = items.size.toString(),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = FollowUpAccentLight
                    )
                }
            }

            Text(
                text = "Reminders & 14d Checks",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items.forEach { item ->
            val isStale = item.reason == AttentionReason.STALE_14_DAYS
            val cardBg = if (isStale) StaleSurfaceLight else FollowUpSurfaceLight
            val borderColor = if (isStale) StaleBorderLight else FollowUpBorderLight
            val accent = if (isStale) StaleAccentLight else FollowUpAccentLight

            Surface(
                onClick = { onCardClick(item.application.id) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = cardBg,
                border = BorderStroke(1.dp, borderColor)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isStale) {
                                        Icons.Rounded.Schedule
                                    } else {
                                        Icons.Rounded.MailOutline
                                    },
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = if (isStale) "14-DAY SILENCE CHECK" else "FOLLOW-UP DUE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                        }

                        Text(
                            text = if (isStale) "${item.daysSinceApplied} days ago" else "${item.daysSinceApplied}d ago",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isStale) {
                                "No response from ${item.application.companyName} — Close application?"
                            } else {
                                "Send follow-up to ${item.application.companyName}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${item.application.roleTitle} • via ${item.application.source.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isStale) {
                            Button(
                                onClick = { onCloseApplication(item.application) },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StaleAccentLight,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Close Application", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = { onSnooze(item.application, 7L) },
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text("Keep Open", style = MaterialTheme.typography.labelLarge)
                            }
                        } else {
                            Button(
                                onClick = { onMarkFollowUpSent(item.application) },
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FollowUpAccentLight,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Mark Sent", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = {
                                    val msg = FollowUpTemplateBuilder.buildMessage(item.application)
                                    clipboard.setText(AnnotatedString(msg))
                                    onMessageCopied("Copied follow-up for ${item.application.companyName}")
                                },
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 4.dp)
                                        .size(15.dp)
                                )
                                Text("Copy Msg", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = { onSnooze(item.application, 3L) },
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text("Snooze 3d", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}