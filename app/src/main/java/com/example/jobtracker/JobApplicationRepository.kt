package com.jobtracker.data.repository

import com.jobtracker.data.local.dao.JobApplicationDao
import com.jobtracker.data.local.entity.ApplicationSource
import com.jobtracker.data.local.entity.ApplicationStage
import com.jobtracker.data.local.entity.InterviewMode
import com.jobtracker.data.local.entity.JobApplicationEntity
import com.jobtracker.domain.model.ApplicationStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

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
        appliedAt: Long = System.currentTimeMillis(),
        jobUrl: String? = null,
        notes: String? = null
    ): Long {
        val entity = JobApplicationEntity(
            roleTitle = roleTitle.trim(),
            companyName = companyName.trim(),
            source = source,
            appliedAt = appliedAt,
            lastUpdatedAt = appliedAt,
            jobUrl = jobUrl?.trim()?.takeIf { it.isNotEmpty() },
            notes = notes?.trim()?.takeIf { it.isNotEmpty() }
        )
        return dao.insert(entity)
    }

    suspend fun updateApplication(
        existing: JobApplicationEntity,
        stage: ApplicationStage = existing.stage,
        receivedCallback: Boolean = existing.receivedCallback,
        interviewMode: InterviewMode = existing.interviewMode,
        interviewAt: Long? = existing.interviewAt,
        notes: String? = existing.notes
    ) {
        val resolvedStage = when {
            interviewMode != InterviewMode.NONE && stage == ApplicationStage.APPLIED ->
                ApplicationStage.INTERVIEW
            receivedCallback && stage == ApplicationStage.APPLIED ->
                ApplicationStage.CALLBACK
            else -> stage
        }
        dao.update(
            existing.copy(
                stage = resolvedStage,
                receivedCallback = receivedCallback,
                interviewMode = interviewMode,
                interviewAt = if (interviewMode == InterviewMode.NONE) null else interviewAt,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                lastUpdatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteApplication(application: JobApplicationEntity) {
        dao.delete(application)
    }
}