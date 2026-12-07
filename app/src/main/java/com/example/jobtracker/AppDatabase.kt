package com.jobtracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jobtracker.data.local.converters.AppTypeConverters
import com.jobtracker.data.local.dao.JobApplicationDao
import com.jobtracker.data.local.entity.JobApplicationEntity

@Database(
    entities = [JobApplicationEntity::class],
    version = 4,
    exportSchema = true
)
@TypeConverters(AppTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun jobApplicationDao(): JobApplicationDao

    companion object {
        const val DATABASE_NAME = "job_tracker.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE job_applications ADD COLUMN interview_location TEXT DEFAULT NULL"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE job_applications ADD COLUMN viewed_at INTEGER DEFAULT NULL"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE job_applications ADD COLUMN work_model TEXT NOT NULL DEFAULT 'REMOTE'"
                )
                db.execSQL(
                    "ALTER TABLE job_applications ADD COLUMN compensation TEXT DEFAULT NULL"
                )
            }
        }
    }
}