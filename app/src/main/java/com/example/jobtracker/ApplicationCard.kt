package com.jobtracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jobtracker.data.local.entity.ApplicationStage
import com.jobtracker.data.local.entity.InterviewMode
import com.jobtracker.data.local.entity.JobApplicationEntity
import com.jobtracker.ui.theme.LavenderSurfaceLight
import com.jobtracker.ui.theme.LavenderTextLight
import com.jobtracker.ui.theme.MintSurfaceLight
import com.jobtracker.ui.theme.MintTextLight
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ApplicationCard(
    application: JobApplicationEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val zoneId = remember { ZoneId.systemDefault() }

    val daysAgo = remember(application.appliedAt) {
        val appliedDate = Instant.ofEpochMilli(application.appliedAt)
            .atZone(zoneId)
            .toLocalDate()
        ChronoUnit.DAYS.between(appliedDate, LocalDate.now(zoneId)).coerceAtLeast(0)
    }

    val ageLabel = when (daysAgo) {
        0L -> "Today"
        1L -> "1d ago"
        else -> "${daysAgo}d ago"
    }

    val viewedLabel = remember(application.viewedAt) {
        application.viewedAt?.let { millis ->
            val shortDate = Instant.ofEpochMilli(millis)
                .atZone(zoneId)
                .toLocalDate()
                .format(DateTimeFormatter.ofPattern("MMM d"))
            "Viewed · $shortDate"
        }
    }

    val interviewSummary = remember(
        application.interviewMode,
        application.interviewAt,
        application.interviewLocation
    ) {
        if (application.interviewMode == InterviewMode.NONE) return@remember null
        val dateTimePart = application.interviewAt?.let { millis ->
            Instant.ofEpochMilli(millis)
                .atZone(zoneId)
                .format(DateTimeFormatter.ofPattern("EEE, MMM d · h:mm a"))
        } ?: "${application.interviewMode.displayName} Interview Scheduled"
        val loc = application.interviewLocation?.trim().orEmpty()
        if (loc.isNotEmpty()) "$dateTimePart ($loc)" else dateTimePart
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = application.companyName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = application.roleTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = ageLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PillTag(
                    text = application.source.displayName,
                    bg = Color(0xFFEFF6FF),
                    fg = MaterialTheme.colorScheme.primary
                )

                PillTag(
                    text = application.workModel.displayName,
                    bg = MaterialTheme.colorScheme.surfaceVariant,
                    fg = MaterialTheme.colorScheme.onSurface
                )

                application.compensation?.takeIf { it.isNotBlank() }?.let { comp ->
                    PillTag(
                        text = comp,
                        bg = Color(0xFFF0FDF4),
                        fg = MintTextLight
                    )
                }

                val stageLabel = if (
                    application.stage == ApplicationStage.APPLIED &&
                    !application.receivedCallback &&
                    application.interviewMode == InterviewMode.NONE
                ) {
                    if (viewedLabel != null) "Application Viewed" else "Awaiting Response"
                } else {
                    application.stage.displayName
                }
                PillTag(
                    text = stageLabel,
                    bg = MaterialTheme.colorScheme.surfaceVariant,
                    fg = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (viewedLabel != null) {
                    PillTag(
                        text = viewedLabel,
                        bg = Color(0xFFE0F2FE),
                        fg = Color(0xFF0369A1),
                        icon = Icons.Rounded.Visibility
                    )
                }

                if (application.receivedCallback) {
                    PillTag(
                        text = "Callback Received",
                        bg = MintSurfaceLight,
                        fg = MintTextLight,
                        icon = Icons.Rounded.Check
                    )
                }

                when (application.interviewMode) {
                    InterviewMode.ONLINE -> PillTag(
                        text = "Online Interview",
                        bg = LavenderSurfaceLight,
                        fg = LavenderTextLight,
                        icon = Icons.Rounded.Videocam
                    )
                    InterviewMode.IN_PERSON -> PillTag(
                        text = "In-Person Interview",
                        bg = LavenderSurfaceLight,
                        fg = LavenderTextLight,
                        icon = Icons.Rounded.LocationOn
                    )
                    InterviewMode.NONE -> Unit
                }
            }

            if (interviewSummary != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = LavenderSurfaceLight.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "●",
                            style = MaterialTheme.typography.labelSmall,
                            color = LavenderTextLight
                        )
                        Text(
                            text = interviewSummary,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = LavenderTextLight
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PillTag(
    text: String,
    bg: Color,
    fg: Color,
    icon: ImageVector? = null
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = fg
            )
        }
    }
}