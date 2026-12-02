package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.Appointment
import com.example.data.model.Department
import com.example.data.model.Doctor
import com.example.data.model.DoctorDailySchedule
import com.example.ui.components.ClinicMonthCalendar
import com.example.ui.components.DoctorCapacityBanner
import com.example.ui.components.OptionalEmergencySignatureSection
import com.example.ui.components.rememberSignaturePadState
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.theme.ClinicStarGold
import com.example.ui.util.OfficialSignatureSeal
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookAppointmentScreen(
    initialDepartmentId: String? = null,
    initialDoctorId: String? = null,
    doctorSchedules: Map<String, DoctorDailySchedule> = emptyMap(),
    isSubmitting: Boolean,
    onWatchDoctorSchedule: (String) -> Unit = {},
    onBack: () -> Unit,
    onConfirmBooking: (
        doctor: Doctor,
        appointmentDate: String,
        appointmentTime: String,
        visitType: String,
        reason: String,
        notes: String,
    ) -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current

    val allDepartmentsKey = "all"

    val resolvedInitialDoctor = remember(initialDoctorId, initialDepartmentId) {
        ClinicCatalog.doctors.find { it.id == initialDoctorId }
            ?: ClinicCatalog.doctors.find { it.specialtyId == initialDepartmentId }
            ?: ClinicCatalog.doctors.first()
    }

    var selectedDepartmentId by remember(initialDepartmentId, initialDoctorId) {
        mutableStateOf(
            when {
                !initialDepartmentId.isNullOrBlank() -> initialDepartmentId
                !initialDoctorId.isNullOrBlank() -> resolvedInitialDoctor.specialtyId
                else -> allDepartmentsKey
            }
        )
    }

    val doctorsInDepartment = remember(selectedDepartmentId) {
        if (selectedDepartmentId == allDepartmentsKey) {
            ClinicCatalog.doctors
        } else {
            ClinicCatalog.doctors.filter { it.specialtyId == selectedDepartmentId }
                .ifEmpty { ClinicCatalog.doctors }
        }
    }

    var selectedDoctor by remember(resolvedInitialDoctor) {
        mutableStateOf(resolvedInitialDoctor)
    }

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

    var selectedDate by remember { mutableStateOf(upcomingDates.first().first) }
    var selectedTime by remember { mutableStateOf(selectedDoctor.availableSlots.first()) }
    var visitType by remember { mutableStateOf(Appointment.VISIT_TYPE_IN_CLINIC) }
    var reason by remember { mutableStateOf(strings.quickReasons.first()) }
    var notes by remember { mutableStateOf("") }
    var wishToSign by remember { mutableStateOf(false) }
    var showMissingSigError by remember { mutableStateOf(false) }
    val patientSigState = rememberSignaturePadState()
    val isEmergencyReason = remember(reason, notes) {
        OfficialSignatureSeal.isEmergencyOrUrgentReason("$reason $notes")
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val selectedDepartment: Department? = remember(selectedDepartmentId) {
        ClinicCatalog.departments.find { it.id == selectedDepartmentId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.bookAppointmentScreenTitle) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("book_screen_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.cancel,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                windowInsets = WindowInsets(0.dp),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Step 1: Select Department
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = strings.stepDepartmentTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        item(key = allDepartmentsKey) {
                            val isAllSelected = selectedDepartmentId == allDepartmentsKey
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isAllSelected) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (isAllSelected) 0.dp else 1.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                                ),
                                modifier = Modifier
                                    .width(176.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { selectedDepartmentId = allDepartmentsKey }
                                    .testTag("book_dept_all"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = strings.allDepartmentsOption,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isAllSelected) {
                                            MaterialTheme.colorScheme.onSecondary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = strings.preBookAllDoctorsSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isAllSelected) {
                                            MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.88f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        items(ClinicCatalog.departments, key = { it.id }) { dept ->
                            val isSelected = dept.id == selectedDepartmentId
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 0.dp else 1.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                                ),
                                modifier = Modifier
                                    .width(176.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        selectedDepartmentId = dept.id
                                        val matchingDoctors = ClinicCatalog.doctors.filter { it.specialtyId == dept.id }
                                        if (matchingDoctors.isNotEmpty() && selectedDoctor.specialtyId != dept.id) {
                                            selectedDoctor = matchingDoctors.first()
                                            selectedTime = selectedDoctor.availableSlots.first()
                                        }
                                    }
                                    .testTag("book_dept_${dept.id}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = if (lang == ClinicLanguage.AR) dept.nameAr else dept.nameEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = if (lang == ClinicLanguage.AR) dept.subtitleAr else dept.subtitleEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.86f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Step 2: Choose Doctor
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.stepDoctorTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = "${doctorsInDepartment.size} ${strings.matchingDoctorsLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        doctorsInDepartment.forEach { doc ->
                            val isSelected = selectedDoctor.id == doc.id
                            Card(
                                onClick = {
                                    selectedDoctor = doc
                                    if (selectedTime !in doc.availableSlots) {
                                        selectedTime = doc.availableSlots.first()
                                    }
                                },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                    },
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("book_doctor_${doc.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Image(
                                        painter = painterResource(id = doc.imageRes),
                                        contentDescription = if (lang == ClinicLanguage.AR) doc.nameAr else doc.nameEn,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (lang == ClinicLanguage.AR) doc.nameAr else doc.nameEn,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = if (lang == ClinicLanguage.AR) doc.specialtyAr else doc.specialtyEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = ClinicStarGold,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Text(
                                                text = "${doc.rating} • ${doc.experienceYears} ${strings.yearsExp}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "$${doc.feeUsd}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Step 3: Pick Date & Time
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = strings.stepDateTimeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = strings.advanceBookingWindowHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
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
                                    .testTag("screen_open_date_picker_button"),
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
                                    .testTag("screen_open_time_picker_button"),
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

                        ClinicMonthCalendar(
                            selectedIsoDate = selectedDate,
                            onDateSelected = { selectedDate = it },
                        )

                        DoctorCapacityBanner(
                            doctorId = selectedDoctor.id,
                            selectedDate = selectedDate,
                            doctorSchedules = doctorSchedules,
                        )

                        Text(
                            text = strings.selectTimeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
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
                }
            }

            // Step 4: Details, Summary & Confirm
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = strings.stepDetailsConfirmTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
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
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }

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
                            label = { Text(strings.reasonLabel) },
                            placeholder = { Text(strings.reasonPlaceholder) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("screen_booking_reason_input"),
                        )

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
                                .testTag("screen_booking_notes_input"),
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

                        // Summary box
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = strings.bookingSummaryTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                val summaryDeptLabel = selectedDepartment?.let {
                                    if (lang == ClinicLanguage.AR) it.nameAr else it.nameEn
                                } ?: if (lang == ClinicLanguage.AR) selectedDoctor.specialtyAr else selectedDoctor.specialtyEn
                                Text(
                                    text = "$summaryDeptLabel • ${if (lang == ClinicLanguage.AR) selectedDoctor.nameAr else selectedDoctor.nameEn}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "$selectedDate • $selectedTime • $${selectedDoctor.feeUsd}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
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
                                onConfirmBooking(
                                    selectedDoctor,
                                    selectedDate,
                                    selectedTime,
                                    visitType,
                                    effectiveReason,
                                    stampedNotes,
                                )
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("confirm_book_appointment_screen_button"),
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.5.dp,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.confirmAndSaveBooking,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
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
                SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(selectedDate)?.time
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
