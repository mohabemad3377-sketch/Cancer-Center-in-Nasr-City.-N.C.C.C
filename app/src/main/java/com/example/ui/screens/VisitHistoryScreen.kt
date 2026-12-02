package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Appointment
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.HealthRecord
import com.example.data.model.OutpatientBooking
import com.example.ui.components.LocalColorPrintPreview
import com.example.ui.components.OfficialElectronicSignatureBanner
import com.example.ui.components.QrVerificationDialog
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.theme.LocalClinicDarkTheme
import com.example.ui.theme.StatusCancelledBg
import com.example.ui.theme.StatusCancelledBgDark
import com.example.ui.theme.StatusCancelledText
import com.example.ui.theme.StatusCancelledTextDark
import com.example.ui.theme.StatusCompletedBg
import com.example.ui.theme.StatusCompletedBgDark
import com.example.ui.theme.StatusCompletedText
import com.example.ui.theme.StatusCompletedTextDark
import com.example.ui.util.DigitalColorPrintManager
import com.example.ui.util.QrBarcodeSecurityService
import com.example.ui.util.VerifiedQrDocument
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class PastVisitFilter {
    ALL,
    COMPLETED,
    CANCELLED,
}

private data class PastVisitHistoryEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val channelBadge: String,
    val dateIso: String,
    val timeLabel: String,
    val statusLabel: String,
    val isCancelled: Boolean,
    val visitNotes: String,
    val linkedHealthRecords: List<HealthRecord>,
    val sourceAppointment: Appointment? = null,
    val sourceOutpatient: OutpatientBooking? = null,
    val sourceCommittee: CommitteeCaseBooking? = null,
)

@Composable
fun VisitHistoryScreen(
    appointmentsState: UiState<List<Appointment>>,
    ownOutpatientBookingsState: UiState<List<OutpatientBooking>> = UiState.Success(emptyList()),
    ownCommitteeCasesState: UiState<List<CommitteeCaseBooking>> = UiState.Success(emptyList()),
    healthRecordsState: UiState<List<HealthRecord>> = UiState.Success(emptyList()),
    patientName: String = "",
    patientEmail: String = "",
    onBack: () -> Unit,
    onBookFollowUp: (doctorId: String?) -> Unit = {},
    onNotifyMessage: (String) -> Unit = {},
) {
    val strings = LocalClinicStrings.current
    val context = LocalContext.current
    val isDark = LocalClinicDarkTheme.current
    val printPreview = LocalColorPrintPreview.current
    BackHandler(onBack = onBack)
    val todayIso = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(PastVisitFilter.ALL) }
    var activeQrDoc by remember { mutableStateOf<VerifiedQrDocument?>(null) }
    var activeQrPrintAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val allAppointments = (appointmentsState as? UiState.Success)?.data.orEmpty()
    val allOutpatient = (ownOutpatientBookingsState as? UiState.Success)?.data.orEmpty()
    val allCommittee = (ownCommitteeCasesState as? UiState.Success)?.data.orEmpty()
    val allRecords = (healthRecordsState as? UiState.Success)?.data.orEmpty()

    val historyEntries = remember(
        allAppointments,
        allOutpatient,
        allCommittee,
        allRecords,
        todayIso,
        strings,
    ) {
        val matchedRecordIds = mutableSetOf<String>()
        val entries = mutableListOf<PastVisitHistoryEntry>()

        // 1. Past or Completed/Cancelled Doctor Appointments
        allAppointments
            .filter {
                it.status == Appointment.STATUS_COMPLETED ||
                    it.status == Appointment.STATUS_CANCELLED ||
                    it.appointmentDate < todayIso
            }
            .forEach { appt ->
                val linked = allRecords.filter { rec ->
                    (rec.visitDate.isNotBlank() && rec.visitDate == appt.appointmentDate) ||
                        (rec.doctorName.isNotBlank() && rec.doctorName.equals(appt.doctorName, ignoreCase = true))
                }
                linked.forEach { matchedRecordIds.add(it.id) }

                val noteParts = listOfNotNull(
                    appt.reason.takeIf { it.isNotBlank() }?.let { "${strings.reasonLabel}: $it" },
                    appt.notes.takeIf { it.isNotBlank() },
                )
                val isCancelled = appt.status == Appointment.STATUS_CANCELLED
                entries.add(
                    PastVisitHistoryEntry(
                        id = "doc_${appt.id}",
                        title = appt.doctorName,
                        subtitle = appt.specialty,
                        channelBadge = strings.doctorVisitBadge,
                        dateIso = appt.appointmentDate,
                        timeLabel = appt.appointmentTime,
                        statusLabel = if (isCancelled) strings.statusCancelled else strings.statusCompleted,
                        isCancelled = isCancelled,
                        visitNotes = noteParts.joinToString("\n"),
                        linkedHealthRecords = linked,
                        sourceAppointment = appt,
                    )
                )
            }

        // 2. Past or Cancelled/Rejected Outpatient Clinic Visits
        allOutpatient
            .filter {
                it.approvalStatus in listOf(
                    OutpatientBooking.APPROVAL_CANCELLED,
                    OutpatientBooking.APPROVAL_REJECTED,
                ) || it.appointmentDate < todayIso
            }
            .forEach { booking ->
                val linked = allRecords.filter { rec ->
                    (rec.visitDate.isNotBlank() && rec.visitDate == booking.appointmentDate) ||
                        (rec.doctorName.isNotBlank() && rec.doctorName.equals(booking.doctorName, ignoreCase = true))
                }
                linked.forEach { matchedRecordIds.add(it.id) }

                val noteParts = listOfNotNull(
                    booking.reason.takeIf { it.isNotBlank() }?.let { "${strings.reasonLabel}: $it" },
                    booking.notes.takeIf { it.isNotBlank() },
                    booking.physicianNote.takeIf { it.isNotBlank() }?.let { "${strings.physicianNotesSectionLabel}: $it" },
                )
                val isCancelled = booking.approvalStatus in listOf(
                    OutpatientBooking.APPROVAL_CANCELLED,
                    OutpatientBooking.APPROVAL_REJECTED,
                )
                entries.add(
                    PastVisitHistoryEntry(
                        id = "out_${booking.id}",
                        title = booking.clinicName,
                        subtitle = booking.doctorName,
                        channelBadge = strings.outpatientVisitBadge,
                        dateIso = booking.appointmentDate,
                        timeLabel = booking.appointmentTime,
                        statusLabel = if (isCancelled) strings.statusCancelled else strings.statusCompleted,
                        isCancelled = isCancelled,
                        visitNotes = noteParts.joinToString("\n"),
                        linkedHealthRecords = linked,
                        sourceOutpatient = booking,
                    )
                )
            }

        // 3. Past, Reviewed, or Cancelled Medical Committee Boards
        allCommittee
            .filter {
                it.status == CommitteeCaseBooking.STATUS_CANCELLED ||
                    it.status == CommitteeCaseBooking.STATUS_REVIEWED ||
                    it.committeeDate < todayIso
            }
            .forEach { board ->
                val linked = allRecords.filter { rec ->
                    rec.visitDate.isNotBlank() && rec.visitDate == board.committeeDate
                }
                linked.forEach { matchedRecordIds.add(it.id) }

                val noteParts = listOfNotNull(
                    board.diagnosisSummary.takeIf { it.isNotBlank() },
                    board.committeeDecisionNote.takeIf { it.isNotBlank() }?.let { "${strings.committeeDecisionLabel}: $it" },
                    board.pathologyNotes.takeIf { it.isNotBlank() },
                )
                val isCancelled = board.status == CommitteeCaseBooking.STATUS_CANCELLED
                entries.add(
                    PastVisitHistoryEntry(
                        id = "com_${board.id}",
                        title = board.committeeName,
                        subtitle = board.departmentName,
                        channelBadge = strings.committeeVisitBadge,
                        dateIso = board.committeeDate,
                        timeLabel = board.committeeTime,
                        statusLabel = if (isCancelled) strings.statusCancelled else strings.statusReviewed,
                        isCancelled = isCancelled,
                        visitNotes = noteParts.joinToString("\n"),
                        linkedHealthRecords = linked,
                        sourceCommittee = board,
                    )
                )
            }

        // 4. Standalone Documented Physician Clinical Notes (HealthRecords) not linked above
        allRecords
            .filter { it.id !in matchedRecordIds }
            .forEach { rec ->
                entries.add(
                    PastVisitHistoryEntry(
                        id = "rec_${rec.id}",
                        title = rec.doctorName.ifBlank { rec.diagnosis },
                        subtitle = rec.specialty.ifBlank { rec.diagnosis },
                        channelBadge = strings.healthRecordsTitle,
                        dateIso = rec.visitDate,
                        timeLabel = strings.clinicAbbreviation,
                        statusLabel = strings.statusCompleted,
                        isCancelled = false,
                        visitNotes = "",
                        linkedHealthRecords = listOf(rec),
                    )
                )
            }

        entries.sortedByDescending { it.dateIso }
    }

    val filteredEntries = remember(historyEntries, selectedFilter, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        historyEntries.filter { entry ->
            val matchesStatus = when (selectedFilter) {
                PastVisitFilter.ALL -> true
                PastVisitFilter.COMPLETED -> !entry.isCancelled
                PastVisitFilter.CANCELLED -> entry.isCancelled
            }
            val matchesQuery = q.isEmpty() ||
                entry.title.lowercase(Locale.getDefault()).contains(q) ||
                entry.subtitle.lowercase(Locale.getDefault()).contains(q) ||
                entry.dateIso.lowercase(Locale.getDefault()).contains(q) ||
                entry.visitNotes.lowercase(Locale.getDefault()).contains(q) ||
                entry.linkedHealthRecords.any { rec ->
                    rec.diagnosis.lowercase(Locale.getDefault()).contains(q) ||
                        rec.treatmentNotes.lowercase(Locale.getDefault()).contains(q) ||
                        rec.medications.lowercase(Locale.getDefault()).contains(q)
                }
            matchesStatus && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("visit_history_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header + Search + Filters
        Surface(
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(48.dp),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("visit_history_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.cancel,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(50),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudDone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp),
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
                            text = strings.visitHistoryTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.visitHistorySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = strings.searchVisitHistoryHint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = strings.searchVisitHistoryHint,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("clear_visit_history_search"),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = strings.clearSearchContentDesc)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_visit_history_input"),
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val chips = listOf(
                        PastVisitFilter.ALL to "${strings.allPastFilter} (${historyEntries.size})",
                        PastVisitFilter.COMPLETED to "${strings.completedStatusFilter} (${historyEntries.count { !it.isCancelled }})",
                        PastVisitFilter.CANCELLED to "${strings.cancelledStatusFilter} (${historyEntries.count { it.isCancelled }})",
                    )
                    items(chips, key = { it.first.name }) { (filter, label) ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.testTag("visit_history_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        if (appointmentsState is UiState.Loading || healthRecordsState is UiState.Loading) {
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
        } else if (filteredEntries.isEmpty()) {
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
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Text(
                        text = strings.emptyVisitHistoryTitle,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = strings.emptyVisitHistoryBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = { onBookFollowUp(null) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text(strings.bookNow)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(filteredEntries, key = { it.id }) { entry ->
                    val badgeBg = when {
                        entry.isCancelled && isDark -> StatusCancelledBgDark
                        entry.isCancelled -> StatusCancelledBg
                        isDark -> StatusCompletedBgDark
                        else -> StatusCompletedBg
                    }
                    val badgeFg = when {
                        entry.isCancelled && isDark -> StatusCancelledTextDark
                        entry.isCancelled -> StatusCancelledText
                        isDark -> StatusCompletedTextDark
                        else -> StatusCompletedText
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                            .testTag("visit_history_card_${entry.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(50),
                                    ) {
                                        Text(
                                            text = entry.channelBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = entry.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Surface(
                                    color = badgeBg,
                                    shape = RoundedCornerShape(50),
                                ) {
                                    Text(
                                        text = entry.statusLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeFg,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarMonth,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(text = entry.dateIso, style = MaterialTheme.typography.labelLarge)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccessTime,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(text = entry.timeLabel, style = MaterialTheme.typography.labelLarge)
                                }
                            }

                            // Associated Physician Clinical Notes Box
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Notes,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = strings.physicianNotesSectionLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                    }

                                    if (entry.visitNotes.isNotBlank()) {
                                        Text(
                                            text = entry.visitNotes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }

                                    if (entry.linkedHealthRecords.isNotEmpty()) {
                                        entry.linkedHealthRecords.forEach { rec ->
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    Text(
                                                        text = "${strings.diagnosisLabel}: ${rec.diagnosis}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                    if (rec.treatmentNotes.isNotBlank()) {
                                                        Text(
                                                            text = "${strings.treatmentNotesLabel}: ${rec.treatmentNotes}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        )
                                                    }
                                                    if (rec.medications.isNotBlank()) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.Medication,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(14.dp),
                                                            )
                                                            Text(
                                                                text = "${strings.medicationsLabel}: ${rec.medications}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.primary,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else if (entry.visitNotes.isBlank()) {
                                        Text(
                                            text = strings.noPhysicianNotesRecorded,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedButton(
                                    onClick = { onBookFollowUp(entry.sourceAppointment?.doctorId) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalHospital,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.bookFollowUpAction)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (entry.sourceAppointment != null || entry.sourceOutpatient != null || entry.sourceCommittee != null) {
                                        IconButton(
                                            onClick = {
                                                val pName = patientName.ifBlank { "Patient" }
                                                when {
                                                    entry.sourceAppointment != null -> {
                                                        val a = entry.sourceAppointment
                                                        activeQrDoc = QrBarcodeSecurityService.buildDoctorAppointmentQr(a, pName, patientEmail)
                                                        activeQrPrintAction = {
                                                            if (printPreview != null) {
                                                                printPreview.previewAppointmentTicket(a, pName)
                                                            } else {
                                                                val ok = DigitalColorPrintManager.printAppointmentTicket(context, a, pName)
                                                                onNotifyMessage(if (ok) strings.printStartedMsg else strings.printUnavailableMsg)
                                                            }
                                                        }
                                                    }
                                                    entry.sourceOutpatient != null -> {
                                                        val o = entry.sourceOutpatient
                                                        activeQrDoc = QrBarcodeSecurityService.buildOutpatientBookingQr(o, pName, patientEmail)
                                                        activeQrPrintAction = {
                                                            if (printPreview != null) {
                                                                printPreview.previewOutpatientPass(o)
                                                            } else {
                                                                val ok = DigitalColorPrintManager.printOutpatientPass(context, o)
                                                                onNotifyMessage(if (ok) strings.printStartedMsg else strings.printUnavailableMsg)
                                                            }
                                                        }
                                                    }
                                                    entry.sourceCommittee != null -> {
                                                        val c = entry.sourceCommittee
                                                        activeQrDoc = QrBarcodeSecurityService.buildCommitteeCaseQr(c, pName, patientEmail)
                                                        activeQrPrintAction = {
                                                            if (printPreview != null) {
                                                                printPreview.previewCommitteeDossier(c)
                                                            } else {
                                                                val ok = DigitalColorPrintManager.printCommitteeDossier(context, c)
                                                                onNotifyMessage(if (ok) strings.printStartedMsg else strings.printUnavailableMsg)
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                            modifier = Modifier.testTag("history_qr_${entry.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.QrCode2,
                                                contentDescription = strings.viewQrPassAction,
                                                tint = MaterialTheme.colorScheme.secondary,
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (printPreview != null) {
                                                    when {
                                                        entry.sourceAppointment != null -> printPreview.previewAppointmentTicket(entry.sourceAppointment, patientName)
                                                        entry.sourceOutpatient != null -> printPreview.previewOutpatientPass(entry.sourceOutpatient)
                                                        entry.sourceCommittee != null -> printPreview.previewCommitteeDossier(entry.sourceCommittee)
                                                        else -> onNotifyMessage(strings.printUnavailableMsg)
                                                    }
                                                } else {
                                                    val launched = when {
                                                        entry.sourceAppointment != null -> DigitalColorPrintManager.printAppointmentTicket(
                                                            context,
                                                            entry.sourceAppointment,
                                                            patientName,
                                                        )
                                                        entry.sourceOutpatient != null -> DigitalColorPrintManager.printOutpatientPass(
                                                            context,
                                                            entry.sourceOutpatient,
                                                        )
                                                        entry.sourceCommittee != null -> DigitalColorPrintManager.printCommitteeDossier(
                                                            context,
                                                            entry.sourceCommittee,
                                                        )
                                                        else -> false
                                                    }
                                                    onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                                                }
                                            },
                                            modifier = Modifier.testTag("history_print_${entry.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Print,
                                                contentDescription = strings.printAppointmentAction,
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    OfficialElectronicSignatureBanner(
                        documentTitle = strings.visitHistoryTitle,
                        referenceId = patientEmail.ifBlank { "NCCC-VISIT-HISTORY" },
                    )
                }
            }
        }
    }

    activeQrDoc?.let { doc ->
        QrVerificationDialog(
            document = doc,
            onDismiss = {
                activeQrDoc = null
                activeQrPrintAction = null
            },
            onPrintDocument = activeQrPrintAction,
            onNotifyMessage = onNotifyMessage,
        )
    }
}
