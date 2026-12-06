package com.jobtracker.data.local.converters

import androidx.room.TypeConverter
import com.jobtracker.data.local.entity.ApplicationSource
import com.jobtracker.data.local.entity.ApplicationStage
import com.jobtracker.data.local.entity.InterviewMode

class AppTypeConverters {

    @TypeConverter
    fun fromSource(value: ApplicationSource): String = value.name

    @TypeConverter
    fun toSource(value: String): ApplicationSource =
        runCatching { ApplicationSource.valueOf(value) }.getOrDefault(ApplicationSource.OTHER)

    @TypeConverter
    fun fromStage(value: ApplicationStage): String = value.name

    @TypeConverter
    fun toStage(value: String): ApplicationStage =
        runCatching { ApplicationStage.valueOf(value) }.getOrDefault(ApplicationStage.APPLIED)

    @TypeConverter
    fun fromInterviewMode(value: InterviewMode): String = value.name

    @TypeConverter
    fun toInterviewMode(value: String): InterviewMode =
        runCatching { InterviewMode.valueOf(value) }.getOrDefault(InterviewMode.NONE)
}