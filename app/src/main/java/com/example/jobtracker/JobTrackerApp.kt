package com.jobtracker

import android.app.Application
import androidx.room.Room
import com.jobtracker.data.local.AppDatabase
import com.jobtracker.data.repository.JobApplicationRepository
import com.jobtracker.reminders.NotificationHelper
import com.jobtracker.reminders.ReminderCheckWorker

class JobTrackerApp : Application() {

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4
            )
            .build()
    }

    val repository: JobApplicationRepository by lazy {
        JobApplicationRepository(database.jobApplicationDao())
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        ReminderCheckWorker.scheduleDaily(this)
    }
}