package com.jobtracker.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.jobtracker.JobTrackerApp
import com.jobtracker.domain.ReminderEvaluator
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class ReminderCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as JobTrackerApp
        val allApps = app.repository.observeAllApplications().first()
        val dueItems = ReminderEvaluator.evaluate(allApps)

        if (dueItems.isNotEmpty()) {
            NotificationHelper.showSummaryNotification(applicationContext, dueItems)
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "jobtracker_daily_reminder_check"

        fun scheduleDaily(context: Context) {
            val request = PeriodicWorkRequestBuilder<ReminderCheckWorker>(
                repeatInterval = 12,
                repeatIntervalTimeUnit = TimeUnit.HOURS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}