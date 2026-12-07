package com.jobtracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jobtracker.domain.model.ApplicationStats
import com.jobtracker.ui.theme.LavenderBorderLight
import com.jobtracker.ui.theme.LavenderSurfaceLight
import com.jobtracker.ui.theme.LavenderTextLight
import com.jobtracker.ui.theme.MintBorderLight
import com.jobtracker.ui.theme.MintSurfaceLight
import com.jobtracker.ui.theme.MintTextLight

@Composable
fun VelocityHeroRow(
    stats: ApplicationStats,
    dailyGoal: Int,
    onCycleDailyGoal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goalReached = stats.todayCount >= dailyGoal
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        VelocityCard(
            title = "Today",
            count = stats.todayCount,
            badgeText = if (goalReached) "Goal $dailyGoal ✓" else "Goal $dailyGoal",
            badgeBg = if (goalReached) MintSurfaceLight else Color(0xFFEFF6FF),
            badgeFg = if (goalReached) MintTextLight else MaterialTheme.colorScheme.primary,
            onBadgeClick = onCycleDailyGoal,
            modifier = Modifier.weight(1f)
        )
        VelocityCard(
            title = "This Week",
            count = stats.weekCount,
            badgeText = "Mon–Sun",
            badgeBg = Color(0xFFECFDF5),
            badgeFg = MintTextLight,
            onBadgeClick = null,
            modifier = Modifier.weight(1f)
        )
        VelocityCard(
            title = "This Month",
            count = stats.monthCount,
            badgeText = "30d",
            badgeBg = MaterialTheme.colorScheme.surfaceVariant,
            badgeFg = MaterialTheme.colorScheme.onSurfaceVariant,
            onBadgeClick = null,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun VelocityCard(
    title: String,
    count: Int,
    badgeText: String,
    badgeBg: Color,
    badgeFg: Color,
    onBadgeClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeBg,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .then(
                            if (onBadgeClick != null) Modifier.clickable(onClick = onBadgeClick)
                            else Modifier
                        )
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeFg
                    )
                }
            }
        }
    }
}

@Composable
fun ResponseSummaryRow(
    callbacksCount: Int,
    interviewsCount: Int,
    onCallbacksClick: () -> Unit,
    onInterviewsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onCallbacksClick,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            color = MintSurfaceLight,
            border = BorderStroke(1.dp, MintBorderLight)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = MintTextLight
                    )
                    Text(
                        text = callbacksCount.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MintTextLight
                    )
                }
                Text(
                    text = "Callbacks Received",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MintTextLight
                )
                Text(
                    text = "Tap to view responses",
                    style = MaterialTheme.typography.bodySmall,
                    color = MintTextLight.copy(alpha = 0.8f)
                )
            }
        }

        Surface(
            onClick = onInterviewsClick,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            color = LavenderSurfaceLight,
            border = BorderStroke(1.dp, LavenderBorderLight)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = LavenderTextLight
                    )
                    Text(
                        text = interviewsCount.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = LavenderTextLight
                    )
                }
                Text(
                    text = "Interviews Scheduled",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = LavenderTextLight
                )
                Text(
                    text = "Online & In-Person",
                    style = MaterialTheme.typography.bodySmall,
                    color = LavenderTextLight.copy(alpha = 0.8f)
                )
            }
        }
    }
}