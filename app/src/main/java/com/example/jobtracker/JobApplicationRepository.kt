package com.jobtracker.data.repository

import com.jobtracker.data.local.dao.JobApplicationDao
import com.jobtracker.data.local.entity.ApplicationSource
import com.jobtracker.data.local.entity.ApplicationStage
import com.jobtracker.data.local.entity.InterviewMode
import com.jobtracker.data.local.entity.JobApplicationEntity
import com.jobtracker.data.local.entity.WorkModel
import com.jobtracker.domain.ReminderEvaluator
import com.jobtracker.domain.model.ApplicationStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit

class JobApplicationRepository(
    private val dao: JobApplicationDao
) {
    fun observeAllApplications(): Flow<List<JobApplicationEntity>> =
        dao.observeAllApplications()

    fun observeApplicationById(id: Long): Flow<JobApplicationEntity?> =
        dao.observeById(id)

    fun observeVelocityStats(
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Flow<ApplicationStats> {
        val today = LocalDate.now(zoneId)

        val startOfDay = today.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endOfDay = today.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()

        val startOfWeek = today
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()
        val endOfWeek = today
            .with(TemporalAdjusters.next(DayOfWeek.MONDAY))
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()

        val startOfMonth = today
            .withDayOfMonth(1)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()
        val endOfMonth = today
            .plusMonths(1)
            .withDayOfMonth(1)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()

        return combine(
            dao.observeCountInRange(startOfDay, endOfDay),
            dao.observeCountInRange(startOfWeek, endOfWeek),
            dao.observeCountInRange(startOfMonth, endOfMonth),
            dao.observeTotalCount()
        ) { todayCount, weekCount, monthCount, totalCount ->
            ApplicationStats(
                todayCount = todayCount,
                weekCount = weekCount,
                monthCount = monthCount,
                totalCount = totalCount
            )
        }
    }

    suspend fun logApplication(
        roleTitle: String,
        companyName: String,
        source: ApplicationSource,
        workModel: WorkModel = WorkModel.REMOTE,
        compensation: String? = null,
        appliedAt: Long = System.currentTimeMillis(),
        jobUrl: String? = null,
        notes: String? = null
    ): Long {
        val entity = JobApplicationEntity(
            roleTitle = roleTitle.trim(),
            companyName = companyName.trim(),
            source = source,
            workModel = workModel,
            compensation = compensation?.trim()?.takeIf { it.isNotEmpty() },
            appliedAt = appliedAt,
            lastUpdatedAt = appliedAt,
            followUpDueAt = appliedAt + ReminderEvaluator.DEFAULT_FOLLOW_UP_DELAY_MS,
            jobUrl = jobUrl?.trim()?.takeIf { it.isNotEmpty() },
            notes = notes?.trim()?.takeIf { it.isNotEmpty() }
        )
        return dao.insert(entity)
    }

    suspend fun updateApplication(
        existing: JobApplicationEntity,
        stage: ApplicationStage = existing.stage,
        workModel: WorkModel = existing.workModel,
        compensation: String? = existing.compensation,
        viewedAt: Long? = existing.viewedAt,
        receivedCallback: Boolean = existing.receivedCallback,
        interviewMode: InterviewMode = existing.interviewMode,
        interviewAt: Long? = existing.interviewAt,
        interviewLocation: String? = existing.interviewLocation,
        followUpDueAt: Long? = existing.followUpDueAt,
        notes: String? = existing.notes
    ) {
        val resolvedStage = when {
            interviewMode != InterviewMode.NONE && stage == ApplicationStage.APPLIED ->
                ApplicationStage.INTERVIEW
            receivedCallback && stage == ApplicationStage.APPLIED ->
                ApplicationStage.CALLBACK
            else -> stage
        }
        val clearFollowUp = resolvedStage == ApplicationStage.CLOSED ||
                resolvedStage == ApplicationStage.OFFER ||
                interviewMode != InterviewMode.NONE

        val computedFollowUpDue = when {
            clearFollowUp -> null
            existing.viewedAt == null && viewedAt != null && existing.followUpSentAt == null -> {
                val threeDaysAfterView = viewedAt + ReminderEvaluator.POST_VIEW_FOLLOW_UP_DELAY_MS
                minOf(followUpDueAt ?: threeDaysAfterView, threeDaysAfterView)
            }
            else -> followUpDueAt
        }

        dao.update(
            existing.copy(
                stage = resolvedStage,
                workModel = workModel,
                compensation = compensation?.trim()?.takeIf { it.isNotEmpty() },
                viewedAt = viewedAt,
                receivedCallback = receivedCallback,
                interviewMode = interviewMode,
                interviewAt = if (interviewMode == InterviewMode.NONE) null else interviewAt,
                interviewLocation = if (interviewMode == InterviewMode.NONE) {
                    null
                } else {
                    interviewLocation?.trim()?.takeIf { it.isNotEmpty() }
                },
                followUpDueAt = computedFollowUpDue,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                lastUpdatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markFollowUpSent(application: JobApplicationEntity) {
        val now = System.currentTimeMillis()
        val nextStage = if (application.stage == ApplicationStage.APPLIED) {
            ApplicationStage.FOLLOW_UP_SENT
        } else {
            application.stage
        }
        dao.update(
            application.copy(
                stage = nextStage,
                followUpSentAt = now,
                followUpDueAt = null,
                lastUpdatedAt = now
            )
        )
    }

    suspend fun snoozeFollowUp(application: JobApplicationEntity, days: Long = 3L) {
        val now = System.currentTimeMillis()
        dao.update(
            application.copy(
                followUpDueAt = now + TimeUnit.DAYS.toMillis(days),
                lastUpdatedAt = now
            )
        )
    }

    suspend fun closeApplication(application: JobApplicationEntity) {
        val now = System.currentTimeMillis()
        dao.update(
            application.copy(
                stage = ApplicationStage.CLOSED,
                followUpDueAt = null,
                lastUpdatedAt = now
            )
        )
    }

    suspend fun importApplications(incoming: List<JobApplicationEntity>): Int {
        if (incoming.isEmpty()) return 0
        val existingKeys = dao.observeAllApplications().first()
            .map { "${it.roleTitle.lowercase()}|${it.companyName.lowercase()}|${it.appliedAt}" }
            .toHashSet()

        var importedCount = 0
        incoming.forEach { item ->
            val key = "${item.roleTitle.lowercase()}|${item.companyName.lowercase()}|${item.appliedAt}"
            if (existingKeys.add(key)) {
                dao.insert(item.copy(id = 0L))
                importedCount++
            }
        }
        return importedCount
    }

    suspend fun deleteApplication(application: JobApplicationEntity) {
        dao.delete(application)
    }
}