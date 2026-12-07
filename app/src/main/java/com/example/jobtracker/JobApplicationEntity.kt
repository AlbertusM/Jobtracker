package com.jobtracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class WorkModel(val displayName: String) {
    REMOTE("Remote"),
    HYBRID("Hybrid"),
    ON_SITE("On-Site")
}

@Entity(
    tableName = "job_applications",
    indices = [
        Index(value = ["applied_at"]),
        Index(value = ["stage"])
    ]
)
data class JobApplicationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "role_title")
    val roleTitle: String,

    @ColumnInfo(name = "company_name")
    val companyName: String,

    @ColumnInfo(name = "source")
    val source: ApplicationSource = ApplicationSource.LINKEDIN,

    @ColumnInfo(name = "work_model")
    val workModel: WorkModel = WorkModel.REMOTE,

    @ColumnInfo(name = "compensation")
    val compensation: String? = null,

    @ColumnInfo(name = "job_url")
    val jobUrl: String? = null,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "applied_at")
    val appliedAt: Long,

    @ColumnInfo(name = "last_updated_at")
    val lastUpdatedAt: Long = appliedAt,

    @ColumnInfo(name = "stage")
    val stage: ApplicationStage = ApplicationStage.APPLIED,

    @ColumnInfo(name = "viewed_at")
    val viewedAt: Long? = null,

    @ColumnInfo(name = "received_callback")
    val receivedCallback: Boolean = false,

    @ColumnInfo(name = "interview_mode")
    val interviewMode: InterviewMode = InterviewMode.NONE,

    @ColumnInfo(name = "interview_at")
    val interviewAt: Long? = null,

    @ColumnInfo(name = "interview_location")
    val interviewLocation: String? = null,

    @ColumnInfo(name = "follow_up_due_at")
    val followUpDueAt: Long? = null,

    @ColumnInfo(name = "follow_up_sent_at")
    val followUpSentAt: Long? = null
)