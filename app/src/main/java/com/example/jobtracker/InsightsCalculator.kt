package com.jobtracker.domain

import com.jobtracker.data.local.entity.ApplicationSource
import com.jobtracker.data.local.entity.ApplicationStage
import com.jobtracker.data.local.entity.InterviewMode
import com.jobtracker.data.local.entity.JobApplicationEntity
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class SourceBreakdownItem(
    val source: ApplicationSource,
    val count: Int,
    val shareFraction: Float
)

data class MonthlyHistoryItem(
    val yearMonth: YearMonth,
    val label: String,
    val count: Int
)

data class ApplicationInsights(
    val totalCount: Int = 0,
    val viewedCount: Int = 0,
    val callbackCount: Int = 0,
    val interviewCount: Int = 0,
    val onlineInterviewCount: Int = 0,
    val inPersonInterviewCount: Int = 0,
    val closedCount: Int = 0,
    val viewRatePercent: Int = 0,
    val callbackRatePercent: Int = 0,
    val interviewRatePercent: Int = 0,
    val sourceBreakdown: List<SourceBreakdownItem> = emptyList(),
    val monthlyHistory: List<MonthlyHistoryItem> = emptyList()
)

object InsightsCalculator {

    private val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")

    fun calculate(
        applications: List<JobApplicationEntity>,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): ApplicationInsights {
        val total = applications.size
        if (total == 0) return ApplicationInsights()

        val viewed = applications.count {
            it.viewedAt != null || it.receivedCallback || it.interviewMode != InterviewMode.NONE
        }
        val callbacks = applications.count {
            it.receivedCallback || it.stage == ApplicationStage.CALLBACK
        }
        val interviews = applications.count {
            it.interviewMode != InterviewMode.NONE || it.stage == ApplicationStage.INTERVIEW
        }
        val onlineInterviews = applications.count { it.interviewMode == InterviewMode.ONLINE }
        val inPersonInterviews = applications.count { it.interviewMode == InterviewMode.IN_PERSON }
        val closed = applications.count { it.stage == ApplicationStage.CLOSED }

        val countsBySource = applications.groupingBy { it.source }.eachCount()
        val maxSourceCount = (countsBySource.values.maxOrNull() ?: 1).coerceAtLeast(1)

        val breakdown = ApplicationSource.entries
            .map { source ->
                val count = countsBySource[source] ?: 0
                SourceBreakdownItem(
                    source = source,
                    count = count,
                    shareFraction = count.toFloat() / maxSourceCount.toFloat()
                )
            }
            .sortedByDescending { it.count }

        val history = applications
            .groupBy { app ->
                YearMonth.from(
                    Instant.ofEpochMilli(app.appliedAt).atZone(zoneId).toLocalDate()
                )
            }
            .entries
            .sortedByDescending { it.key }
            .map { (ym, list) ->
                MonthlyHistoryItem(
                    yearMonth = ym,
                    label = ym.format(monthFormatter),
                    count = list.size
                )
            }

        return ApplicationInsights(
            totalCount = total,
            viewedCount = viewed,
            callbackCount = callbacks,
            interviewCount = interviews,
            onlineInterviewCount = onlineInterviews,
            inPersonInterviewCount = inPersonInterviews,
            closedCount = closed,
            viewRatePercent = ((viewed * 100.0) / total).toInt(),
            callbackRatePercent = ((callbacks * 100.0) / total).toInt(),
            interviewRatePercent = ((interviews * 100.0) / total).toInt(),
            sourceBreakdown = breakdown,
            monthlyHistory = history
        )
    }
}