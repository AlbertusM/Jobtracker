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
    val daysSinceApplied: Long
)

object ReminderEvaluator {
    val DEFAULT_FOLLOW_UP_DELAY_MS: Long = TimeUnit.DAYS.toMillis(4)
    val POST_VIEW_FOLLOW_UP_DELAY_MS: Long = TimeUnit.DAYS.toMillis(3)
    val STALE_THRESHOLD_MS: Long = TimeUnit.DAYS.toMillis(14)

    fun evaluate(
        applications: List<JobApplicationEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<AttentionItem> {
        return applications.mapNotNull { app ->
            if (app.stage == ApplicationStage.CLOSED ||
                app.stage == ApplicationStage.OFFER ||
                app.receivedCallback ||
                app.interviewMode != InterviewMode.NONE
            ) {
                return@mapNotNull null
            }

            val elapsedSinceApplied = (nowMillis - app.appliedAt).coerceAtLeast(0L)
            val daysSinceApplied = TimeUnit.MILLISECONDS.toDays(elapsedSinceApplied)

            if (elapsedSinceApplied >= STALE_THRESHOLD_MS) {
                return@mapNotNull AttentionItem(
                    application = app,
                    reason = AttentionReason.STALE_14_DAYS,
                    daysSinceApplied = daysSinceApplied
                )
            }

            val dueAt = app.followUpDueAt
            if (dueAt != null && nowMillis >= dueAt && app.followUpSentAt == null) {
                return@mapNotNull AttentionItem(
                    application = app,
                    reason = AttentionReason.FOLLOW_UP_DUE,
                    daysSinceApplied = daysSinceApplied
                )
            }

            null
        }.sortedWith(
            compareBy<AttentionItem> { it.reason != AttentionReason.FOLLOW_UP_DUE }
                .thenByDescending { it.daysSinceApplied }
        )
    }
}