package com.jobtracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.jobtracker.data.local.converters.AppTypeConverters
import com.jobtracker.data.local.dao.JobApplicationDao
import com.jobtracker.data.local.entity.JobApplicationEntity

@Database(
    entities = [JobApplicationEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(AppTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun jobApplicationDao(): JobApplicationDao

    companion object {
        const val DATABASE_NAME = "job_tracker.db"
    }
}