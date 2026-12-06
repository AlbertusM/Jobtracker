package com.jobtracker.domain

import com.jobtracker.data.local.entity.ApplicationSource
import com.jobtracker.data.local.entity.ApplicationStage
import com.jobtracker.data.local.entity.InterviewMode
import com.jobtracker.data.local.entity.JobApplicationEntity

data class SourceBreakdownItem(
    val source: ApplicationSource,
    val count: Int,
    val shareFraction: Float
)

data class ApplicationInsights(
    val totalCount: Int = 0,
    val callbackCount: Int = 0,
    val interviewCount: Int = 0,
    val onlineInterviewCount: Int = 0,
    val inPersonInterviewCount: Int = 0,
    val closedCount: Int = 0,
    val callbackRatePercent: Int = 0,
    val interviewRatePercent: Int = 0,
    val sourceBreakdown: List<SourceBreakdownItem> = emptyList()
)

object InsightsCalculator {

    fun calculate(applications: List<JobApplicationEntity>): ApplicationInsights {
        val total = applications.size
        if (total == 0) return ApplicationInsights()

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

        return ApplicationInsights(
            totalCount = total,
            callbackCount = callbacks,
            interviewCount = interviews,
            onlineInterviewCount = onlineInterviews,
            inPersonInterviewCount = inPersonInterviews,
            closedCount = closed,
            callbackRatePercent = ((callbacks * 100.0) / total).toInt(),
            interviewRatePercent = ((interviews * 100.0) / total).toInt(),
            sourceBreakdown = breakdown
        )
    }
}