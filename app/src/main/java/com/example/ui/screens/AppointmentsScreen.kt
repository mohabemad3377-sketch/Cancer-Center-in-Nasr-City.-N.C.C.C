package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Upcoming
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Appointment
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.OutpatientBooking
import com.example.ui.components.AppointmentReminderCard
import com.example.ui.components.AppointmentTimelineCard
import com.example.ui.components.CommitteeVisitTimelineCard
import com.example.ui.components.LocalColorPrintPreview
import com.example.ui.components.OutpatientVisitTimelineCard
import com.example.ui.components.QrVerificationDialog
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.DigitalColorPrintManager
import com.example.ui.util.QrBarcodeSecurityService
import com.example.ui.util.VerifiedQrDocument
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class VisitStatusFilter {
    ALL,
    UPCOMING,
    COMPLETED,
    CANCELLED,
}

private enum class CoordinatedBookingCategory {
    ALL,
    DOCTORS,
    OUTPATIENT,
    COMMITTEE,
}

private sealed interface CoordinatedVisitItem {
    val key: String
    val dateIso: String
    val timeLabel: String
    val category: CoordinatedBookingCategory
    val isUpcoming: Boolean
    val statusFilter: VisitStatusFilter

    data class DoctorVisit(
        val appointment: Appointment,
        override val isUpcoming: Boolean,
        override val statusFilter: VisitStatusFilter,
    ) : CoordinatedVisitItem {
        override val key = "doc_${appointment.id}"
        override val dateIso = appointment.appointmentDate
        override val timeLabel = appointment.appointmentTime
        override val category = CoordinatedBookingCategory.DOCTORS
    }

    data class OutpatientVisit(
        val booking: OutpatientBooking,
        override val isUpcoming: Boolean,
        override val statusFilter: VisitStatusFilter,
    ) : CoordinatedVisitItem {
        override val key = "outpatient_${booking.id}"
        override val dateIso = booking.appointmentDate
        override val timeLabel = booking.appointmentTime
        override val category = CoordinatedBookingCategory.OUTPATIENT
    }

    data class CommitteeVisit(
        val caseBooking: CommitteeCaseBooking,
        override val isUpcoming: Boolean,
        override val statusFilter: VisitStatusFilter,
    ) : CoordinatedVisitItem {
        override val key = "committee_${caseBooking.id}"
        override val dateIso = caseBooking.committeeDate
        override val timeLabel = caseBooking.committeeTime
        override val category = CoordinatedBookingCategory.COMMITTEE
    }
}

@Composable
fun AppointmentsScreen(
    appointmentsState: UiState<List<Appointment>>,
    ownOutpatientBookingsState: UiState<List<OutpatientBooking>> = UiState.Success(emptyList()),
    ownCommitteeCasesState: UiState<List<CommitteeCaseBooking>> = UiState.Success(emptyList()),
    onReschedule: (Appointment) -> Unit,
    onMarkCompleted: (Appointment) -> Unit,
    onCancelAppointment: (Appointment) -> Unit,
    onDeleteAppointment: (Appointment) -> Unit,
    onBookNewClick: () -> Unit,
    onBookAgain: (Appointment) -> Unit = { onBookNewClick() },
    onCancelOutpatientBooking: (OutpatientBooking) -> Unit = {},
    onCancelCommitteeCase: (CommitteeCaseBooking) -> Unit = {},
    onOpenOutpatientClinics: () -> Unit = {},
    onOpenMedicalCommittee: () -> Unit = {},
    onOpenReceptionQr: () -> Unit = {},
    onOpenVisitHistory: () -> Unit = {},
    remindersEnabled: Boolean = true,
    scheduledReminderCount: Int = 0,
    fcmToken: String = "",
    onToggleReminders: (Boolean) -> Unit = {},
    onNotifyMessage: (String) -> Unit = {},
    patientName: String = "",
    patientEmail: String = "",
) {
    val context = LocalContext.current
    val strings = LocalClinicStrings.current
    val printPreview = LocalColorPrintPreview.current
    var selectedStatus by remember { mutableStateOf(VisitStatusFilter.ALL) }
    var categoryFilter by remember { mutableStateOf(CoordinatedBookingCategory.ALL) }
    var pendingCancelTarget by remember { mutableStateOf<Appointment?>(null) }
    var activeQrDocument by remember { mutableStateOf<VerifiedQrDocument?>(null) }
    var activeQrPrintAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val todayIso = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Calendar.getInstance().time)
    }

    val allAppointments = (appointmentsState as? UiState.Success)?.data.orEmpty()
    val allOutpatientBookings = (ownOutpatientBookingsState as? UiState.Success)?.data.orEmpty()
    val allCommitteeCases = (ownCommitteeCasesState as? UiState.Success)?.data.orEmpty()

    val coordinatedItems = remember(allAppointments, allOutpatientBookings, allCommitteeCases, todayIso) {
        buildList {
            allAppointments.forEach { appt ->
                val status = when {
                    appt.status == Appointment.STATUS_CANCELLED -> VisitStatusFilter.CANCELLED
                    appt.status == Appointment.STATUS_COMPLETED -> VisitStatusFilter.COMPLETED
                    appt.appointmentDate < todayIso -> VisitStatusFilter.COMPLETED
                    else -> VisitStatusFilter.UPCOMING
                }
                val isUpcoming = status == VisitStatusFilter.UPCOMING
                add(CoordinatedVisitItem.DoctorVisit(appt, isUpcoming, status))
            }
            allOutpatientBookings.forEach { booking ->
                val status = when {
                    booking.approvalStatus in listOf(OutpatientBooking.APPROVAL_CANCELLED, OutpatientBooking.APPROVAL_REJECTED) ->
                        VisitStatusFilter.CANCELLED
                    booking.approvalStatus in listOf(OutpatientBooking.APPROVAL_SIGNED, OutpatientBooking.APPROVAL_CONFIRMED) && booking.appointmentDate < todayIso ->
                        VisitStatusFilter.COMPLETED
                    else -> VisitStatusFilter.UPCOMING
                }
                val isUpcoming = status == VisitStatusFilter.UPCOMING
                add(CoordinatedVisitItem.OutpatientVisit(booking, isUpcoming, status))
            }
            allCommitteeCases.forEach { committeeCase ->
                val status = when {
                    committeeCase.status == CommitteeCaseBooking.STATUS_CANCELLED -> VisitStatusFilter.CANCELLED
                    committeeCase.status == CommitteeCaseBooking.STATUS_REVIEWED || committeeCase.committeeDate < todayIso ->
                        VisitStatusFilter.COMPLETED
                    else -> VisitStatusFilter.UPCOMING
                }
                val isUpcoming = status == VisitStatusFilter.UPCOMING
                add(CoordinatedVisitItem.CommitteeVisit(committeeCase, isUpcoming, status))
            }
        }
    }

    val categoryFiltered = remember(coordinatedItems, categoryFilter) {
        if (categoryFilter == CoordinatedBookingCategory.ALL) {
            coordinatedItems
        } else {
            coordinatedItems.filter { it.category == categoryFilter }
        }
    }

    val upcomingVisits = remember(categoryFiltered) {
        categoryFiltered
            .filter { it.statusFilter == VisitStatusFilter.UPCOMING }
            .sortedWith(compareBy<CoordinatedVisitItem> { it.dateIso }.thenBy { it.timeLabel })
    }
    val completedVisits = remember(categoryFiltered) {
        categoryFiltered
            .filter { it.statusFilter == VisitStatusFilter.COMPLETED }
            .sortedWith(compareByDescending<CoordinatedVisitItem> { it.dateIso }.thenByDescending { it.timeLabel })
    }
    val cancelledVisits = remember(categoryFiltered) {
        categoryFiltered
            .filter { it.statusFilter == VisitStatusFilter.CANCELLED }
            .sortedWith(compareByDescending<CoordinatedVisitItem> { it.dateIso }.thenByDescending { it.timeLabel })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Header with N.C.C.C badge, Firestore sync badge, and Book CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = strings.clinicAbbreviation,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = strings.firestoreSyncBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                    Text(
                        text = strings.myAppointmentsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = strings.myVisitsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onBookNewClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("visits_new_booking_button"),
                ) {
                    Text(strings.preBookAction)
                }
            }

            // Interactive Status Categorization Stat Cards (Upcoming, Completed, Cancelled)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppointmentCountStatCard(
                    icon = Icons.Filled.Upcoming,
                    label = strings.upcomingTab,
                    count = upcomingVisits.size,
                    isHighlighted = selectedStatus == VisitStatusFilter.UPCOMING,
                    onClick = {
                        selectedStatus = if (selectedStatus == VisitStatusFilter.UPCOMING) VisitStatusFilter.ALL else VisitStatusFilter.UPCOMING
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("visits_stat_upcoming"),
                )
                AppointmentCountStatCard(
                    icon = Icons.Filled.CheckCircle,
                    label = strings.completedTab,
                    count = completedVisits.size,
                    isHighlighted = selectedStatus == VisitStatusFilter.COMPLETED,
                    onClick = {
                        selectedStatus = if (selectedStatus == VisitStatusFilter.COMPLETED) VisitStatusFilter.ALL else VisitStatusFilter.COMPLETED
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("visits_stat_completed"),
                )
                AppointmentCountStatCard(
                    icon = Icons.Filled.Cancel,
                    label = strings.cancelledTab,
                    count = cancelledVisits.size,
                    isHighlighted = selectedStatus == VisitStatusFilter.CANCELLED,
                    onClick = {
                        selectedStatus = if (selectedStatus == VisitStatusFilter.CANCELLED) VisitStatusFilter.ALL else VisitStatusFilter.CANCELLED
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("visits_stat_cancelled"),
                )
            }

            // Quick Status Categorization Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val statusChips = listOf(
                    VisitStatusFilter.ALL to "${strings.allVisitsFilter} (${categoryFiltered.size})",
                    VisitStatusFilter.UPCOMING to "${strings.upcomingStatusFilter} (${upcomingVisits.size})",
                    VisitStatusFilter.COMPLETED to "${strings.completedStatusFilter} (${completedVisits.size})",
                    VisitStatusFilter.CANCELLED to "${strings.cancelledStatusFilter} (${cancelledVisits.size})",
                )
                items(statusChips, key = { it.first.name }) { (status, label) ->
                    FilterChip(
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = status },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("visits_status_filter_${status.name.lowercase()}"),
                    )
                }
            }

            // Coordinated Booking Category Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val categories = listOf(
                    CoordinatedBookingCategory.ALL to "${strings.bookingCategoryAll} (${coordinatedItems.size})",
                    CoordinatedBookingCategory.DOCTORS to "${strings.bookingCategoryDoctors} (${allAppointments.size})",
                    CoordinatedBookingCategory.OUTPATIENT to "${strings.bookingCategoryOutpatient} (${allOutpatientBookings.size})",
                    CoordinatedBookingCategory.COMMITTEE to "${strings.bookingCategoryCommittee} (${allCommitteeCases.size})",
                )
                items(categories, key = { it.first.name }) { (cat, label) ->
                    FilterChip(
                        selected = categoryFilter == cat,
                        onClick = { categoryFilter = cat },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                        modifier = Modifier.testTag("visits_category_${cat.name.lowercase()}"),
                    )
                }
            }

            // Master QR Pass & Reception Check-In Quick Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenReceptionQr,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("visits_open_reception_qr_button"),
                ) {
                    Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.receptionCheckInAction,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = {
                        activeQrPrintAction = null
                        activeQrDocument = QrBarcodeSecurityService.buildAllVisitsMasterQr(
                            doctorAppointments = allAppointments,
                            outpatientBookings = allOutpatientBookings,
                            committeeCases = allCommitteeCases,
                            patientName = patientName.ifBlank { "Patient" },
                            patientEmail = patientEmail,
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("visits_master_qr_button"),
                ) {
                    Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.allVisitsMasterQrAction,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenVisitHistory,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("visits_open_history_button"),
            ) {
                Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.visitHistoryTitle,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        when (appointmentsState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = strings.loadingText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = appointmentsState.message,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                            Button(onClick = onBookNewClick) {
                                Text(strings.bookNow)
                            }
                        }
                    }
                }
            }

            is UiState.Success -> {
                val visibleList = when (selectedStatus) {
                    VisitStatusFilter.ALL -> categoryFiltered
                    VisitStatusFilter.UPCOMING -> upcomingVisits
                    VisitStatusFilter.COMPLETED -> completedVisits
                    VisitStatusFilter.CANCELLED -> cancelledVisits
                }

                if (visibleList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.widthIn(max = 360.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = when (selectedStatus) {
                                        VisitStatusFilter.UPCOMING -> Icons.Filled.Upcoming
                                        VisitStatusFilter.COMPLETED -> Icons.Filled.CheckCircle
                                        VisitStatusFilter.CANCELLED -> Icons.Filled.Cancel
                                        VisitStatusFilter.ALL -> Icons.Filled.CalendarMonth
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            Text(
                                text = when (selectedStatus) {
                                    VisitStatusFilter.UPCOMING -> strings.emptyUpcomingAppointmentsTitle
                                    VisitStatusFilter.COMPLETED -> strings.emptyPastAppointmentsTitle
                                    VisitStatusFilter.CANCELLED -> strings.cancelledTab
                                    VisitStatusFilter.ALL -> strings.emptyUpcomingAppointmentsTitle
                                },
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = when (selectedStatus) {
                                    VisitStatusFilter.UPCOMING -> strings.emptyUpcomingAppointmentsBody
                                    VisitStatusFilter.COMPLETED -> strings.emptyPastAppointmentsBody
                                    VisitStatusFilter.CANCELLED -> strings.emptyPastAppointmentsBody
                                    VisitStatusFilter.ALL -> strings.emptyUpcomingAppointmentsBody
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Button(
                                onClick = onBookNewClick,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("empty_visits_book_button"),
                            ) {
                                Text(strings.bookNow)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        item(key = "fcm_reminder_banner") {
                            AppointmentReminderCard(
                                remindersEnabled = remindersEnabled,
                                scheduledCount = scheduledReminderCount,
                                fcmToken = fcmToken,
                                onToggleReminders = onToggleReminders,
                                onNotifyMessage = onNotifyMessage,
                            )
                        }
                        items(visibleList, key = { it.key }) { item ->
                            when (item) {
                                is CoordinatedVisitItem.DoctorVisit -> {
                                    val appt = item.appointment
                                    val isPastDateConfirmed =
                                        appt.status == Appointment.STATUS_CONFIRMED && appt.appointmentDate < todayIso
                                    AppointmentTimelineCard(
                                        appointment = appt,
                                        isUpcomingPeriod = item.isUpcoming,
                                        isPastDateConfirmed = isPastDateConfirmed,
                                        onReschedule = { onReschedule(appt) },
                                        onComplete = { onMarkCompleted(appt) },
                                        onCancelRequest = { pendingCancelTarget = appt },
                                        onBookAgain = { onBookAgain(appt) },
                                        onDelete = { onDeleteAppointment(appt) },
                                        onPrintClick = {
                                            if (printPreview != null) {
                                                printPreview.previewAppointmentTicket(
                                                    appointment = appt,
                                                    patientName = patientName,
                                                )
                                            } else {
                                                val launched = DigitalColorPrintManager.printAppointmentTicket(
                                                    context = context,
                                                    appointment = appt,
                                                    patientName = patientName,
                                                )
                                                onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                                            }
                                        },
                                        onShowQrClick = {
                                            activeQrDocument = QrBarcodeSecurityService.buildDoctorAppointmentQr(
                                                appointment = appt,
                                                patientName = patientName.ifBlank { "Patient" },
                                                patientEmail = patientEmail,
                                            )
                                            activeQrPrintAction = {
                                                if (printPreview != null) {
                                                    printPreview.previewAppointmentTicket(
                                                        appointment = appt,
                                                        patientName = patientName,
                                                    )
                                                } else {
                                                    val launched = DigitalColorPrintManager.printAppointmentTicket(
                                                        context = context,
                                                        appointment = appt,
                                                        patientName = patientName,
                                                    )
                                                    onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                                                }
                                            }
                                        },
                                    )
                                }
                                is CoordinatedVisitItem.OutpatientVisit -> {
                                    OutpatientVisitTimelineCard(
                                        booking = item.booking,
                                        isUpcomingPeriod = item.isUpcoming,
                                        onOpenOutpatientClinics = onOpenOutpatientClinics,
                                        onCancelBooking = { onCancelOutpatientBooking(item.booking) },
                                        onPrintClick = {
                                            if (printPreview != null) {
                                                printPreview.previewOutpatientPass(booking = item.booking)
                                            } else {
                                                val launched = DigitalColorPrintManager.printOutpatientPass(
                                                    context = context,
                                                    booking = item.booking,
                                                )
                                                onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                                            }
                                        },
                                        onShowQrClick = {
                                            activeQrDocument = QrBarcodeSecurityService.buildOutpatientBookingQr(
                                                booking = item.booking,
                                                patientName = patientName.ifBlank { item.booking.patientName },
                                                patientEmail = patientEmail.ifBlank { item.booking.patientPhone },
                                            )
                                            activeQrPrintAction = {
                                                if (printPreview != null) {
                                                    printPreview.previewOutpatientPass(booking = item.booking)
                                                } else {
                                                    val launched = DigitalColorPrintManager.printOutpatientPass(
                                                        context = context,
                                                        booking = item.booking,
                                                    )
                                                    onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                                                }
                                            }
                                        },
                                    )
                                }
                                is CoordinatedVisitItem.CommitteeVisit -> {
                                    CommitteeVisitTimelineCard(
                                        caseBooking = item.caseBooking,
                                        isUpcomingPeriod = item.isUpcoming,
                                        onOpenMedicalCommittee = onOpenMedicalCommittee,
                                        onCancelCase = { onCancelCommitteeCase(item.caseBooking) },
                                        onPrintClick = {
                                            if (printPreview != null) {
                                                printPreview.previewCommitteeDossier(caseBooking = item.caseBooking)
                                            } else {
                                                val launched = DigitalColorPrintManager.printCommitteeDossier(
                                                    context = context,
                                                    caseBooking = item.caseBooking,
                                                )
                                                onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                                            }
                                        },
                                        onShowQrClick = {
                                            activeQrDocument = QrBarcodeSecurityService.buildCommitteeCaseQr(
                                                caseItem = item.caseBooking,
                                                patientName = patientName.ifBlank { item.caseBooking.patientName },
                                                patientEmail = patientEmail,
                                            )
                                            activeQrPrintAction = {
                                                if (printPreview != null) {
                                                    printPreview.previewCommitteeDossier(caseBooking = item.caseBooking)
                                                } else {
                                                    val launched = DigitalColorPrintManager.printCommitteeDossier(
                                                        context = context,
                                                        caseBooking = item.caseBooking,
                                                    )
                                                    onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingCancelTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingCancelTarget = null },
            title = { Text(strings.cancelConfirmTitle) },
            text = { Text(strings.cancelConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelAppointment(target)
                        pendingCancelTarget = null
                    },
                ) {
                    Text(strings.cancelVisitAction)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancelTarget = null }) {
                    Text(strings.cancel)
                }
            },
        )
    }

    activeQrDocument?.let { qrDoc ->
        QrVerificationDialog(
            document = qrDoc,
            onDismiss = {
                activeQrDocument = null
                activeQrPrintAction = null
            },
            onPrintDocument = activeQrPrintAction,
            onNotifyMessage = onNotifyMessage,
        )
    }
}

@Composable
private fun AppointmentCountStatCard(
    icon: ImageVector,
    label: String,
    count: Int,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isHighlighted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else 1.dp,
            color = if (isHighlighted) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            },
        ),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isHighlighted) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isHighlighted) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(18.dp),
                )
            }
            Column {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}
