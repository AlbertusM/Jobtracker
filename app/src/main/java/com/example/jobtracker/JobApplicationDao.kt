package com.jobtracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jobtracker.data.local.entity.JobApplicationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JobApplicationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(application: JobApplicationEntity): Long

    @Update
    suspend fun update(application: JobApplicationEntity)

    @Delete
    suspend fun delete(application: JobApplicationEntity)

    @Query("SELECT * FROM job_applications ORDER BY applied_at DESC")
    fun observeAllApplications(): Flow<List<JobApplicationEntity>>

    @Query("SELECT * FROM job_applications WHERE id = :id")
    fun observeById(id: Long): Flow<JobApplicationEntity?>

    @Query("SELECT COUNT(*) FROM job_applications WHERE applied_at >= :startMillis AND applied_at < :endMillis")
    fun observeCountInRange(startMillis: Long, endMillis: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM job_applications")
    fun observeTotalCount(): Flow<Int>
}