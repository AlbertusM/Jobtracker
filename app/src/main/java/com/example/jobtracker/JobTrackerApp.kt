package com.jobtracker

import android.app.Application
import androidx.room.Room
import com.jobtracker.data.local.AppDatabase
import com.jobtracker.data.repository.JobApplicationRepository

class JobTrackerApp : Application() {

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).build()
    }

    val repository: JobApplicationRepository by lazy {
        JobApplicationRepository(database.jobApplicationDao())
    }
}