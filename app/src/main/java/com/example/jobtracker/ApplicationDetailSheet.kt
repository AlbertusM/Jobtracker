package com.jobtracker.ui.components

import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jobtracker.data.local.entity.ApplicationStage
import com.jobtracker.data.local.entity.InterviewMode
import com.jobtracker.data.local.entity.JobApplicationEntity
import com.jobtracker.data.local.entity.WorkModel
import com.jobtracker.domain.FollowUpTemplateBuilder
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ApplicationDetailSheet(
    application: JobApplicationEntity,
    onDismiss: () -> Unit,
    onSaveChanges: (
        stage: ApplicationStage,
        workModel: WorkModel,
        compensation: String?,
        viewedAt: Long?,
        receivedCallback: Boolean,
        interviewMode: InterviewMode,
        interviewAt: Long?,
        interviewLocation: String?,
        followUpDueAt: Long?,
        notes: String?
    ) -> Unit,
    onMarkFollowUpSent: (JobApplicationEntity) -> Unit,
    onDelete: (JobApplicationEntity) -> Unit,
    onMessageCopied: (String) -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val zoneId = remember { ZoneId.systemDefault() }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var stage by remember(application.id) { mutableStateOf(application.stage) }
    var workModel by remember(application.id) { mutableStateOf(application.workModel) }
    var compensation by remember(application.id) { mutableStateOf(application.compensation.orEmpty()) }
    var viewedAt by remember(application.id) { mutableStateOf(application.viewedAt) }
    var receivedCallback by remember(application.id) { mutableStateOf(application.receivedCallback) }
    var interviewMode by remember(application.id) { mutableStateOf(application.interviewMode) }
    var interviewAt by remember(application.id) { mutableStateOf(application.interviewAt) }
    var interviewLocation by remember(application.id) { mutableStateOf(application.interviewLocation.orEmpty()) }
    var followUpDueAt by remember(application.id) { mutableStateOf(application.followUpDueAt) }
    var notes by remember(application.id) { mutableStateOf(application.notes.orEmpty()) }

    var showViewedDatePicker by remember { mutableStateOf(false) }
    var showInterviewDatePicker by remember { mutableStateOf(false) }
    var showInterviewTimePicker by remember { mutableStateOf(false) }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d, yyyy") }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = application.roleTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${application.companyName} · ${application.source.displayName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Work Model",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WorkModel.entries.forEach { model ->
                        FilterChip(
                            selected = workModel == model,
                            onClick = { workModel = model },
                            label = { Text(model.displayName) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = compensation,
                onValueChange = { compensation = it },
                label = { Text("Salary / Rate (Optional)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Viewed / Email Read toggle + date picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Application Viewed / Email Read",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = viewedAt?.let { millis ->
                                val d = Instant.ofEpochMilli(millis).atZone(zoneId).toLocalDate().format(dateFormatter)
                                "Opened on $d (schedules 3d follow-up)"
                            } ?: "Toggle on when LinkedIn or email shows viewed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = viewedAt != null,
                        onCheckedChange = { checked ->
                            viewedAt = if (checked) System.currentTimeMillis() else null
                        }
                    )
                }

                if (viewedAt != null) {
                    val viewedDateText = Instant.ofEpochMilli(viewedAt!!)
                        .atZone(zoneId)
                        .toLocalDate()
                        .format(dateFormatter)
                    OutlinedButton(
                        onClick = { showViewedDatePicker = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text("Viewed Date: $viewedDateText", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Callback Received",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Phone or voicemail outreach from employer",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = receivedCallback,
                    onCheckedChange = { checked ->
                        receivedCallback = checked
                        if (checked && stage == ApplicationStage.APPLIED) {
                            stage = ApplicationStage.CALLBACK
                        }
                    }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Interview Format",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InterviewMode.entries.forEach { mode ->
                        FilterChip(
                            selected = interviewMode == mode,
                            onClick = {
                                interviewMode = mode
                                if (mode != InterviewMode.NONE) {
                                    if (stage == ApplicationStage.APPLIED || stage == ApplicationStage.CALLBACK) {
                                        stage = ApplicationStage.INTERVIEW
                                    }
                                    if (interviewAt == null) {
                                        interviewAt = ZonedDateTime.now(zoneId)
                                            .plusDays(2)
                                            .withHour(10)
                                            .withMinute(0)
                                            .withSecond(0)
                                            .toInstant()
                                            .toEpochMilli()
                                    }
                                }
                            },
                            label = { Text(mode.displayName) }
                        )
                    }
                }

                if (interviewMode != InterviewMode.NONE) {
                    val startMillis = interviewAt ?: System.currentTimeMillis()
                    val zoned = Instant.ofEpochMilli(startMillis).atZone(zoneId)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showInterviewDatePicker = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Text(zoned.format(dateFormatter), style = MaterialTheme.typography.labelMedium)
                        }

                        OutlinedButton(
                            onClick = { showInterviewTimePicker = true },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Text(zoned.format(timeFormatter), style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    OutlinedTextField(
                        value = interviewLocation,
                        onValueChange = { interviewLocation = it },
                        label = {
                            Text(
                                if (interviewMode == InterviewMode.ONLINE) {
                                    "Platform / Link (e.g. Google Meet, Teams)"
                                } else {
                                    "Address / Office Floor"
                                }
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_INSERT).apply {
                                data = CalendarContract.Events.CONTENT_URI
                                putExtra(CalendarContract.Events.TITLE, "Interview: ${application.roleTitle} @ ${application.companyName}")
                                putExtra(CalendarContract.Events.EVENT_LOCATION, interviewLocation.ifBlank { interviewMode.displayName })
                                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
                                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, startMillis + TimeUnit.HOURS.toMillis(1))
                            }
                            runCatching { context.startActivity(intent) }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventAvailable,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text("Add to Calendar", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Follow-Up Reminder & Message",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val statusText = followUpDueAt?.let { due ->
                    val formatted = Instant.ofEpochMilli(due)
                        .atZone(zoneId)
                        .toLocalDate()
                        .format(dateFormatter)
                    "Scheduled for $formatted"
                } ?: if (application.followUpSentAt != null) {
                    "Follow-up already sent"
                } else {
                    "No active follow-up reminder"
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            followUpDueAt = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(3)
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Remind in 3d")
                    }
                    OutlinedButton(
                        onClick = { onMarkFollowUpSent(application) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Mark Sent")
                    }
                    OutlinedButton(
                        onClick = {
                            val msg = FollowUpTemplateBuilder.buildMessage(application)
                            clipboard.setText(AnnotatedString(msg))
                            onMessageCopied("Copied follow-up for ${application.companyName}")
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text("Copy Follow-Up")
                    }
                    if (followUpDueAt != null) {
                        OutlinedButton(
                            onClick = { followUpDueAt = null },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Clear")
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Pipeline Stage",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ApplicationStage.entries.forEach { option ->
                        FilterChip(
                            selected = stage == option,
                            onClick = { stage = option },
                            label = { Text(option.displayName) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Interview / Recruiter Notes") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSaveChanges(
                        stage,
                        workModel,
                        compensation,
                        viewedAt,
                        receivedCallback,
                        interviewMode,
                        interviewAt,
                        interviewLocation,
                        followUpDueAt,
                        notes
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Save Changes",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = { onDelete(application) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(
                    text = "Delete Application",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showViewedDatePicker) {
        val currentMillis = viewedAt ?: System.currentTimeMillis()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = currentMillis)
        DatePickerDialog(
            onDismissRequest = { showViewedDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { pickedUtcMillis ->
                            val pickedDate = Instant.ofEpochMilli(pickedUtcMillis)
                                .atZone(ZoneId.of("UTC"))
                                .toLocalDate()
                            viewedAt = pickedDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
                        }
                        showViewedDatePicker = false
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showViewedDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showInterviewDatePicker) {
        val currentMillis = interviewAt ?: System.currentTimeMillis()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = currentMillis)
        DatePickerDialog(
            onDismissRequest = { showInterviewDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { pickedUtcMillis ->
                            val pickedDate = Instant.ofEpochMilli(pickedUtcMillis)
                                .atZone(ZoneId.of("UTC"))
                                .toLocalDate()
                            val existingTime = Instant.ofEpochMilli(currentMillis)
                                .atZone(zoneId)
                                .toLocalTime()
                            interviewAt = ZonedDateTime.of(pickedDate, existingTime, zoneId)
                                .toInstant()
                                .toEpochMilli()
                        }
                        showInterviewDatePicker = false
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInterviewDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showInterviewTimePicker) {
        val currentZoned = Instant.ofEpochMilli(interviewAt ?: System.currentTimeMillis())
            .atZone(zoneId)
        val timeState = rememberTimePickerState(
            initialHour = currentZoned.hour,
            initialMinute = currentZoned.minute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showInterviewTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updatedTime = LocalTime.of(timeState.hour, timeState.minute)
                        interviewAt = ZonedDateTime.of(currentZoned.toLocalDate(), updatedTime, zoneId)
                            .toInstant()
                            .toEpochMilli()
                        showInterviewTimePicker = false
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInterviewTimePicker = false }) {
                    Text("Cancel")
                }
            },
            text = {
                TimePicker(state = timeState)
            }
        )
    }
}