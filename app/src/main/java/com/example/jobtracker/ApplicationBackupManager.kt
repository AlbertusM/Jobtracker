package com.jobtracker.data.backup

import com.jobtracker.data.local.entity.ApplicationSource
import com.jobtracker.data.local.entity.ApplicationStage
import com.jobtracker.data.local.entity.InterviewMode
import com.jobtracker.data.local.entity.JobApplicationEntity
import com.jobtracker.data.local.entity.WorkModel
import org.json.JSONArray
import org.json.JSONObject

object ApplicationBackupManager {

    private const val CSV_HEADER =
        "role_title,company_name,source,work_model,compensation,stage,viewed_at,received_callback,interview_mode,interview_at,interview_location,applied_at,last_updated_at,job_url,notes"

    fun toJson(applications: List<JobApplicationEntity>): String {
        val array = JSONArray()
        applications.forEach { app ->
            val obj = JSONObject().apply {
                put("roleTitle", app.roleTitle)
                put("companyName", app.companyName)
                put("source", app.source.name)
                put("workModel", app.workModel.name)
                put("compensation", app.compensation ?: JSONObject.NULL)
                put("jobUrl", app.jobUrl ?: JSONObject.NULL)
                put("notes", app.notes ?: JSONObject.NULL)
                put("appliedAt", app.appliedAt)
                put("lastUpdatedAt", app.lastUpdatedAt)
                put("stage", app.stage.name)
                put("viewedAt", app.viewedAt ?: JSONObject.NULL)
                put("receivedCallback", app.receivedCallback)
                put("interviewMode", app.interviewMode.name)
                put("interviewAt", app.interviewAt ?: JSONObject.NULL)
                put("interviewLocation", app.interviewLocation ?: JSONObject.NULL)
                put("followUpDueAt", app.followUpDueAt ?: JSONObject.NULL)
                put("followUpSentAt", app.followUpSentAt ?: JSONObject.NULL)
            }
            array.put(obj)
        }
        val root = JSONObject().apply {
            put("app", "JobTracker")
            put("version", 4)
            put("exportedAt", System.currentTimeMillis())
            put("applications", array)
        }
        return root.toString(2)
    }

    fun fromJson(rawJson: String): List<JobApplicationEntity> {
        val trimmed = rawJson.trim()
        val array = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            JSONObject(trimmed).getJSONArray("applications")
        }

        val result = mutableListOf<JobApplicationEntity>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val role = obj.optString("roleTitle").trim()
            val company = obj.optString("companyName").trim()
            if (role.isEmpty() || company.isEmpty()) continue

            val now = System.currentTimeMillis()
            val appliedAt = obj.optLong("appliedAt", now)
            result.add(
                JobApplicationEntity(
                    id = 0L,
                    roleTitle = role,
                    companyName = company,
                    source = parseEnum(obj.optString("source"), ApplicationSource.OTHER),
                    workModel = parseEnum(obj.optString("workModel"), WorkModel.REMOTE),
                    compensation = obj.optString("compensation").takeIf { it.isNotBlank() && it != "null" },
                    jobUrl = obj.optString("jobUrl").takeIf { it.isNotBlank() && it != "null" },
                    notes = obj.optString("notes").takeIf { it.isNotBlank() && it != "null" },
                    appliedAt = appliedAt,
                    lastUpdatedAt = obj.optLong("lastUpdatedAt", appliedAt),
                    stage = parseEnum(obj.optString("stage"), ApplicationStage.APPLIED),
                    viewedAt = if (obj.isNull("viewedAt")) null else obj.optLong("viewedAt"),
                    receivedCallback = obj.optBoolean("receivedCallback", false),
                    interviewMode = parseEnum(obj.optString("interviewMode"), InterviewMode.NONE),
                    interviewAt = if (obj.isNull("interviewAt")) null else obj.optLong("interviewAt"),
                    interviewLocation = obj.optString("interviewLocation").takeIf { it.isNotBlank() && it != "null" },
                    followUpDueAt = if (obj.isNull("followUpDueAt")) null else obj.optLong("followUpDueAt"),
                    followUpSentAt = if (obj.isNull("followUpSentAt")) null else obj.optLong("followUpSentAt")
                )
            )
        }
        return result
    }

    fun toCsv(applications: List<JobApplicationEntity>): String {
        val sb = StringBuilder()
        sb.appendLine(CSV_HEADER)
        applications.forEach { app ->
            val row = listOf(
                escapeCsv(app.roleTitle),
                escapeCsv(app.companyName),
                escapeCsv(app.source.name),
                escapeCsv(app.workModel.name),
                escapeCsv(app.compensation.orEmpty()),
                escapeCsv(app.stage.name),
                app.viewedAt?.toString().orEmpty(),
                app.receivedCallback.toString(),
                escapeCsv(app.interviewMode.name),
                app.interviewAt?.toString().orEmpty(),
                escapeCsv(app.interviewLocation.orEmpty()),
                app.appliedAt.toString(),
                app.lastUpdatedAt.toString(),
                escapeCsv(app.jobUrl.orEmpty()),
                escapeCsv(app.notes.orEmpty())
            ).joinToString(",")
            sb.appendLine(row)
        }
        return sb.toString()
    }

    fun fromCsv(rawCsv: String): List<JobApplicationEntity> {
        val rows = parseCsvRows(rawCsv)
        if (rows.size <= 1) return emptyList()

        val headerCols = rows[0].size
        val result = mutableListOf<JobApplicationEntity>()

        for (index in 1 until rows.size) {
            val cols = rows[index]
            if (cols.size < 2) continue

            val role = cols[0].trim()
            val company = cols[1].trim()
            if (role.isEmpty() || company.isEmpty()) continue

            val now = System.currentTimeMillis()
            if (headerCols >= 15) {
                val appliedAt = cols.getOrNull(11)?.toLongOrNull() ?: now
                val updatedAt = cols.getOrNull(12)?.toLongOrNull() ?: appliedAt
                result.add(
                    JobApplicationEntity(
                        id = 0L,
                        roleTitle = role,
                        companyName = company,
                        source = parseEnum(cols.getOrNull(2).orEmpty(), ApplicationSource.OTHER),
                        workModel = parseEnum(cols.getOrNull(3).orEmpty(), WorkModel.REMOTE),
                        compensation = cols.getOrNull(4)?.trim()?.takeIf { it.isNotEmpty() },
                        stage = parseEnum(cols.getOrNull(5).orEmpty(), ApplicationStage.APPLIED),
                        viewedAt = cols.getOrNull(6)?.toLongOrNull(),
                        receivedCallback = cols.getOrNull(7)?.equals("true", ignoreCase = true) == true,
                        interviewMode = parseEnum(cols.getOrNull(8).orEmpty(), InterviewMode.NONE),
                        interviewAt = cols.getOrNull(9)?.toLongOrNull(),
                        interviewLocation = cols.getOrNull(10)?.trim()?.takeIf { it.isNotEmpty() },
                        appliedAt = appliedAt,
                        lastUpdatedAt = updatedAt,
                        jobUrl = cols.getOrNull(13)?.trim()?.takeIf { it.isNotEmpty() },
                        notes = cols.getOrNull(14)?.trim()?.takeIf { it.isNotEmpty() }
                    )
                )
            } else if (headerCols >= 13) {
                val appliedAt = cols.getOrNull(9)?.toLongOrNull() ?: now
                val updatedAt = cols.getOrNull(10)?.toLongOrNull() ?: appliedAt
                result.add(
                    JobApplicationEntity(
                        id = 0L,
                        roleTitle = role,
                        companyName = company,
                        source = parseEnum(cols.getOrNull(2).orEmpty(), ApplicationSource.OTHER),
                        stage = parseEnum(cols.getOrNull(3).orEmpty(), ApplicationStage.APPLIED),
                        viewedAt = cols.getOrNull(4)?.toLongOrNull(),
                        receivedCallback = cols.getOrNull(5)?.equals("true", ignoreCase = true) == true,
                        interviewMode = parseEnum(cols.getOrNull(6).orEmpty(), InterviewMode.NONE),
                        interviewAt = cols.getOrNull(7)?.toLongOrNull(),
                        interviewLocation = cols.getOrNull(8)?.trim()?.takeIf { it.isNotEmpty() },
                        appliedAt = appliedAt,
                        lastUpdatedAt = updatedAt,
                        jobUrl = cols.getOrNull(11)?.trim()?.takeIf { it.isNotEmpty() },
                        notes = cols.getOrNull(12)?.trim()?.takeIf { it.isNotEmpty() }
                    )
                )
            } else {
                val appliedAt = cols.getOrNull(6)?.toLongOrNull() ?: now
                val updatedAt = cols.getOrNull(7)?.toLongOrNull() ?: appliedAt
                result.add(
                    JobApplicationEntity(
                        id = 0L,
                        roleTitle = role,
                        companyName = company,
                        source = parseEnum(cols.getOrNull(2).orEmpty(), ApplicationSource.OTHER),
                        stage = parseEnum(cols.getOrNull(3).orEmpty(), ApplicationStage.APPLIED),
                        receivedCallback = cols.getOrNull(4)?.equals("true", ignoreCase = true) == true,
                        interviewMode = parseEnum(cols.getOrNull(5).orEmpty(), InterviewMode.NONE),
                        appliedAt = appliedAt,
                        lastUpdatedAt = updatedAt,
                        jobUrl = cols.getOrNull(8)?.trim()?.takeIf { it.isNotEmpty() },
                        notes = cols.getOrNull(9)?.trim()?.takeIf { it.isNotEmpty() }
                    )
                )
            }
        }
        return result
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    private fun parseCsvRows(input: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val currentField = StringBuilder()
        var inQuotes = false
        var i = 0

        while (i < input.length) {
            val c = input[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < input.length && input[i + 1] == '"') {
                        currentField.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    currentField.append(c)
                }
            } else {
                when (c) {
                    '"' -> inQuotes = true
                    ',' -> {
                        currentRow.add(currentField.toString())
                        currentField.clear()
                    }
                    '\r' -> Unit
                    '\n' -> {
                        currentRow.add(currentField.toString())
                        currentField.clear()
                        if (currentRow.any { it.isNotEmpty() }) {
                            rows.add(currentRow.toList())
                        }
                        currentRow.clear()
                    }
                    else -> currentField.append(c)
                }
            }
            i++
        }

        if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentField.toString())
            if (currentRow.any { it.isNotEmpty() }) {
                rows.add(currentRow.toList())
            }
        }
        return rows
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String, fallback: T): T {
        return runCatching { enumValueOf<T>(raw.trim().uppercase()) }.getOrDefault(fallback)
    }
}