package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Appointment
import com.example.data.model.Doctor
import com.example.data.model.DoctorDailySchedule
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CalendarBookingSectionCard(
    selectedDoctor: Doctor,
    doctorSchedules: Map<String, DoctorDailySchedule> = emptyMap(),
    isSubmitting: Boolean,
    onDoctorScheduleObserved: (String) -> Unit = {},
    onConfirmBooking: (
        doctor: Doctor,
        appointmentDate: String,
        appointmentTime: String,
        visitType: String,
        reason: String,
        notes: String,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current

    val todayIso = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Calendar.getInstance().time)
    }

    var selectedDate by remember { mutableStateOf(todayIso) }
    var selectedTime by remember(selectedDoctor.id) {
        mutableStateOf(selectedDoctor.availableSlots.firstOrNull() ?: "10:30 AM")
    }
    var visitType by remember { mutableStateOf(Appointment.VISIT_TYPE_IN_CLINIC) }
    var reason by remember { mutableStateOf(strings.quickReasons.first()) }
    var notes by remember { mutableStateOf("") }
    var showTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(selectedDoctor.id) {
        onDoctorScheduleObserved(selectedDoctor.id)
        if (selectedTime !in selectedDoctor.availableSlots) {
            selectedTime = selectedDoctor.availableSlots.firstOrNull() ?: "10:30 AM"
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("doctors_calendar_booking_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = strings.calendarBookingSectionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            // Selected Doctor Header
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(id = selectedDoctor.imageRes),
                        contentDescription = if (lang == ClinicLanguage.AR) selectedDoctor.nameAr else selectedDoctor.nameEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.selectedDoctorLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = if (lang == ClinicLanguage.AR) selectedDoctor.nameAr else selectedDoctor.nameEn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (lang == ClinicLanguage.AR) selectedDoctor.specialtyAr else selectedDoctor.specialtyEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = "$${selectedDoctor.feeUsd}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Interactive Month Calendar
            ClinicMonthCalendar(
                selectedIsoDate = selectedDate,
                onDateSelected = { selectedDate = it },
            )

            // N.C.C.C 20/day doctor quota & automatic carryover preview
            DoctorCapacityBanner(
                doctorId = selectedDoctor.id,
                selectedDate = selectedDate,
                doctorSchedules = doctorSchedules,
            )

            // Time Slots + Custom Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.selectTimeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = { showTimePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("doctors_calendar_time_picker_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = strings.pickTimeAction,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(selectedTime, style = MaterialTheme.typography.labelMedium)
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                selectedDoctor.availableSlots.forEach { slot ->
                    FilterChip(
                        selected = selectedTime == slot,
                        onClick = { selectedTime = slot },
                        label = { Text(slot) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }

            // Visit Mode
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilterChip(
                    selected = visitType == Appointment.VISIT_TYPE_IN_CLINIC,
                    onClick = { visitType = Appointment.VISIT_TYPE_IN_CLINIC },
                    label = { Text(strings.inClinicLabel) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.LocalHospital,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
                FilterChip(
                    selected = visitType == Appointment.VISIT_TYPE_VIDEO,
                    onClick = { visitType = Appointment.VISIT_TYPE_VIDEO },
                    label = { Text(strings.videoConsultLabel) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.VideoCall,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            // Reason + Notes
            OutlinedTextField(
                value = reason,
                onValueChange = { if (it.length <= 280) reason = it },
                label = { Text(strings.reasonLabel) },
                placeholder = { Text(strings.reasonPlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("doctors_calendar_reason_input"),
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= 450) notes = it },
                label = { Text(strings.notesLabel) },
                placeholder = { Text(strings.notesPlaceholder) },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("doctors_calendar_notes_input"),
            )

            Button(
                onClick = {
                    onConfirmBooking(
                        selectedDoctor,
                        selectedDate,
                        selectedTime,
                        visitType,
                        reason.ifBlank { strings.quickReasons.first() },
                        notes,
                    )
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("doctors_calendar_confirm_button"),
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("${strings.confirmAndSaveBooking} • $selectedDate")
                }
            }
        }
    }

    if (showTimePicker) {
        val initialHourMin = remember(selectedTime) {
            runCatching {
                val parser = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
                val parsed = parser.parse(selectedTime.trim()) ?: return@runCatching 10 to 30
                val cal = Calendar.getInstance().apply { time = parsed }
                cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
            }.getOrElse { 10 to 30 }
        }
        val timePickerState = rememberTimePickerState(
            initialHour = initialHourMin.first,
            initialMinute = initialHourMin.second,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(strings.pickTimeAction) },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                            set(Calendar.MINUTE, timePickerState.minute)
                        }
                        selectedTime = SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(cal.time)
                        showTimePicker = false
                    },
                ) {
                    Text(strings.confirmText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(strings.cancel)
                }
            },
        )
    }
}
