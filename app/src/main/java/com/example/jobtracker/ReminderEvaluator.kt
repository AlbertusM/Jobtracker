package com.jobtracker.domain

import com.jobtracker.data.local.entity.ApplicationStage
import com.jobtracker.data.local.entity.InterviewMode
import com.jobtracker.data.local.entity.JobApplicationEntity
import java.util.concurrent.TimeUnit

enum class AttentionReason {
    FOLLOW_UP_DUE,
    STALE_14_DAYS
}

data class AttentionItem(
    val application: JobApplicationEntity,
    val reason: AttentionReason,
    val daysSinceApplied: Int
)

object ReminderEvaluator {
    val DEFAULT_FOLLOW_UP_DELAY_MS: Long = TimeUnit.DAYS.toMillis(4)
    val STALE_THRESHOLD_MS: Long = TimeUnit.DAYS.toMillis(14)

    fun evaluate(
        applications: List<JobApplicationEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<AttentionItem> {
        return applications.mapNotNull { app ->
            if (app.stage == ApplicationStage.CLOSED || app.stage == ApplicationStage.OFFER) {
                return@mapNotNull null
            }

            val daysSinceApplied = TimeUnit.MILLISECONDS
                .toDays((nowMillis - app.appliedAt).coerceAtLeast(0L))
                .toInt()

            val hasActiveProgress = app.receivedCallback ||
                    app.interviewMode != InterviewMode.NONE ||
                    app.stage == ApplicationStage.CALLBACK ||
                    app.stage == ApplicationStage.INTERVIEW

            // 1. Check 14-day no-response threshold first
            if (!hasActiveProgress && (nowMillis - app.lastUpdatedAt) >= STALE_THRESHOLD_MS) {
                return@mapNotNull AttentionItem(
                    application = app,
                    reason = AttentionReason.STALE_14_DAYS,
                    daysSinceApplied = daysSinceApplied
                )
            }

            // 2. Check due follow-up reminder
            val dueAt = app.followUpDueAt
            if (dueAt != null && nowMillis >= dueAt) {
                return@mapNotNull AttentionItem(
                    application = app,
                    reason = AttentionReason.FOLLOW_UP_DUE,
                    daysSinceApplied = daysSinceApplied
                )
            }

            null
        }.sortedByDescending { it.reason == AttentionReason.STALE_14_DAYS }
    }
}