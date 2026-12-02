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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.Appointment
import com.example.data.model.Doctor
import com.example.data.model.DoctorDailySchedule
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.OfficialSignatureSeal
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookingBottomSheet(
    doctor: Doctor,
    existingAppointment: Appointment? = null,
    initialDate: String? = null,
    initialTime: String? = null,
    doctorSchedules: Map<String, DoctorDailySchedule> = emptyMap(),
    isSubmitting: Boolean,
    onWatchDoctorSchedule: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (
        selectedDoctor: Doctor,
        date: String,
        time: String,
        visitType: String,
        reason: String,
        notes: String,
    ) -> Unit,
) {
    val context = LocalContext.current
    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedDoctor by remember(doctor) { mutableStateOf(doctor) }
    LaunchedEffect(selectedDoctor.id) {
        onWatchDoctorSchedule(selectedDoctor.id)
    }

    val upcomingDates = remember(lang) {
        val formatter = SimpleDateFormat("EEE, MMM d", Locale.ENGLISH)
        val isoFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        val offsets = listOf(0, 1, 2, 3, 7, 14)
        offsets.map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            val iso = isoFormatter.format(cal.time)
            val label = when {
                offset == 0 && lang == ClinicLanguage.AR -> "اليوم (${formatter.format(cal.time)})"
                offset == 0 -> "Today (${formatter.format(cal.time)})"
                offset == 1 && lang == ClinicLanguage.AR -> "غداً (${formatter.format(cal.time)})"
                offset == 1 -> "Tomorrow (${formatter.format(cal.time)})"
                offset == 7 && lang == ClinicLanguage.AR -> "بعد أسبوع (${formatter.format(cal.time)})"
                offset == 7 -> "+1 Week (${formatter.format(cal.time)})"
                offset == 14 && lang == ClinicLanguage.AR -> "بعد أسبوعين (${formatter.format(cal.time)})"
                offset == 14 -> "+2 Weeks (${formatter.format(cal.time)})"
                else -> formatter.format(cal.time)
            }
            iso to label
        }
    }

    var selectedDate by remember(doctor, existingAppointment, initialDate) {
        mutableStateOf(
            existingAppointment?.appointmentDate
                ?: initialDate?.takeIf { it.isNotBlank() }
                ?: upcomingDates.first().first
        )
    }
    var selectedTime by remember(doctor, existingAppointment, initialTime) {
        mutableStateOf(
            existingAppointment?.appointmentTime
                ?: initialTime?.takeIf { it.isNotBlank() }
                ?: doctor.availableSlots.first()
        )
    }
    var visitType by remember {
        mutableStateOf(existingAppointment?.visitType ?: Appointment.VISIT_TYPE_IN_CLINIC)
    }
    var reason by remember {
        mutableStateOf(existingAppointment?.reason ?: strings.quickReasons.first())
    }
    var notes by remember {
        mutableStateOf(existingAppointment?.notes ?: "")
    }
    var wishToSign by remember { mutableStateOf(false) }
    var showMissingSigError by remember { mutableStateOf(false) }
    val patientSigState = rememberSignaturePadState()
    val isEmergencyReason = remember(reason, notes) {
        OfficialSignatureSeal.isEmergencyOrUrgentReason("$reason $notes")
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = if (existingAppointment == null) strings.bookAppointmentTitle else strings.rescheduleAppointmentTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Allow switching specialist when creating a new appointment
            if (existingAppointment == null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.selectDoctorLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(ClinicCatalog.doctors, key = { it.id }) { docOption ->
                            FilterChip(
                                selected = selectedDoctor.id == docOption.id,
                                onClick = {
                                    selectedDoctor = docOption
                                    if (selectedTime !in docOption.availableSlots) {
                                        selectedTime = docOption.availableSlots.first()
                                    }
                                },
                                label = {
                                    Text(if (lang == ClinicLanguage.AR) docOption.nameAr else docOption.nameEn)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(id = selectedDoctor.imageRes),
                        contentDescription = if (lang == ClinicLanguage.AR) selectedDoctor.nameAr else selectedDoctor.nameEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == ClinicLanguage.AR) selectedDoctor.nameAr else selectedDoctor.nameEn,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (lang == ClinicLanguage.AR) selectedDoctor.specialtyAr else selectedDoctor.specialtyEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(
                            text = "$${selectedDoctor.feeUsd}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Selected Date & Time Interactive Summary
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = strings.selectedDateTimeSummary,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_date_picker_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EditCalendar,
                                contentDescription = strings.pickDateAction,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(selectedDate, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { showTimePicker = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_time_picker_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = strings.pickTimeAction,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(selectedTime, maxLines = 1)
                        }
                    }
                }
            }

            DoctorCapacityBanner(
                doctorId = selectedDoctor.id,
                selectedDate = selectedDate,
                doctorSchedules = doctorSchedules,
            )

            // Consultation Type
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.visitModeLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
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
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("visit_mode_in_clinic"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                    FilterChip(
                        selected = visitType == Appointment.VISIT_TYPE_VIDEO,
                        onClick = { visitType = Appointment.VISIT_TYPE_VIDEO },
                        label = { Text(strings.videoConsultLabel) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.VideoCall,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("visit_mode_video"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }

            // Date selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.selectDateLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    TextButton(onClick = { showDatePicker = true }) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(strings.pickDateAction)
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    upcomingDates.forEach { (isoDate, label) ->
                        FilterChip(
                            selected = selectedDate == isoDate,
                            onClick = { selectedDate = isoDate },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        )
                    }
                }
            }

            // Time slots
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.selectTimeLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    TextButton(onClick = { showTimePicker = true }) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(strings.pickTimeAction)
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    selectedDoctor.availableSlots.forEach { slot ->
                        FilterChip(
                            selected = selectedTime == slot,
                            onClick = { selectedTime = slot },
                            label = { Text(slot) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            // Quick reason tags + field
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.reasonLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    strings.quickReasons.forEach { tag ->
                        FilterChip(
                            selected = reason == tag,
                            onClick = { reason = tag },
                            label = { Text(tag, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { if (it.length <= 280) reason = it },
                    placeholder = { Text(strings.reasonPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_reason_input"),
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= 360) notes = it },
                label = { Text(strings.notesLabel) },
                placeholder = { Text(strings.notesPlaceholder) },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("booking_notes_input"),
            )

            OptionalEmergencySignatureSection(
                signatureState = patientSigState,
                isEmergencyOrUrgent = isEmergencyReason,
                wishToSign = wishToSign,
                onToggleWishToSign = {
                    wishToSign = it
                    showMissingSigError = false
                },
                showMissingSignatureError = showMissingSigError,
                referenceId = "${selectedDoctor.id}:$selectedDate:$selectedTime",
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                ) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        val effectiveReason = reason.ifBlank { strings.quickReasons.first() }
                        val mustSign = isEmergencyReason || wishToSign
                        if (isEmergencyReason && !patientSigState.hasSignature) {
                            showMissingSigError = true
                            return@Button
                        }
                        showMissingSigError = false
                        val sigB64 = if (mustSign && patientSigState.hasSignature) {
                            patientSigState.exportPngBase64()
                        } else ""
                        val refKey = "appt_${selectedDoctor.id}_${selectedDate}_${selectedTime}"
                        if (sigB64.isNotBlank()) {
                            OfficialSignatureSeal.savePatientSignature(context, refKey, sigB64)
                        }
                        val stampedNotes = OfficialSignatureSeal.appendSignatureMetadataNote(
                            baseNotes = notes,
                            documentType = "DoctorAppointment",
                            referenceKey = refKey,
                            timestamp = OfficialSignatureSeal.currentTimestampFormatted(),
                            hasPatientEsign = sigB64.isNotBlank(),
                            isEmergency = isEmergencyReason,
                        )
                        onConfirm(
                            selectedDoctor,
                            selectedDate,
                            selectedTime,
                            visitType,
                            effectiveReason,
                            stampedNotes,
                        )
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp)
                        .testTag("confirm_booking_button"),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = if (existingAppointment == null) strings.confirmBooking else strings.saveChanges,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val todayUtcStart = remember {
            val localCal = Calendar.getInstance()
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(localCal.get(Calendar.YEAR), localCal.get(Calendar.MONTH), localCal.get(Calendar.DAY_OF_MONTH))
            }.timeInMillis
        }
        val initialMillis = remember(selectedDate) {
            runCatching {
                val parser = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                parser.parse(selectedDate)?.time
            }.getOrNull() ?: todayUtcStart
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayUtcStart
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            selectedDate = fmt.format(Date(millis))
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("date_picker_confirm"),
                ) {
                    Text(strings.confirmText)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancel)
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val initialHourMin = remember(selectedTime) {
            parseTimeTo24Hour(selectedTime)
        }
        val timePickerState = rememberTimePickerState(
            initialHour = initialHourMin.first,
            initialMinute = initialHourMin.second,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(strings.pickTimeAction) },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedTime = format12HourTime(timePickerState.hour, timePickerState.minute)
                        showTimePicker = false
                    },
                    modifier = Modifier.testTag("time_picker_confirm"),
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

private fun parseTimeTo24Hour(timeLabel: String): Pair<Int, Int> {
    return runCatching {
        val parser = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
        val parsed = parser.parse(timeLabel.trim()) ?: return 10 to 30
        val cal = Calendar.getInstance().apply { time = parsed }
        cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
    }.getOrElse { 10 to 30 }
}

private fun format12HourTime(hour24: Int, minute: Int): String {
    val cal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour24)
        set(Calendar.MINUTE, minute)
    }
    return SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(cal.time)
}
