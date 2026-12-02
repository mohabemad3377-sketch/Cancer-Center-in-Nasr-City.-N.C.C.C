package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.CommitteeDailySchedule
import com.example.data.model.ConsultantMemberCv
import com.example.data.model.MedicalCommittee
import com.example.ui.components.LocalColorPrintPreview
import com.example.ui.components.OfficialElectronicSignatureBanner
import com.example.ui.components.OptionalEmergencySignatureSection
import com.example.ui.components.rememberSignaturePadState
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.DigitalColorPrintManager
import com.example.ui.util.OfficialSignatureSeal
import com.example.ui.util.OfficialSignerRole
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private data class CommitteeBookingTarget(
    val committee: MedicalCommittee,
    val selectedCvDoctorName: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalCommitteeScreen(
    selectedDate: String,
    schedulesByCommitteeForDate: Map<String, CommitteeDailySchedule>,
    ownCasesState: UiState<List<CommitteeCaseBooking>>,
    allCasesState: UiState<List<CommitteeCaseBooking>>,
    isConsultantReviewer: Boolean,
    defaultPatientName: String,
    defaultPatientPhone: String,
    isSubmitting: Boolean,
    onSelectDate: (String) -> Unit,
    onBack: () -> Unit,
    onSubmitCase: (
        committee: MedicalCommittee,
        committeeDisplayName: String,
        departmentDisplayName: String,
        selectedByCvDoctor: String,
        patientName: String,
        patientPhone: String,
        committeeDate: String,
        committeeTime: String,
        severityLevel: String,
        severityScore: Long,
        diagnosisSummary: String,
        clinicalStage: String,
        pathologyNotes: String,
        onDone: () -> Unit,
    ) -> Unit,
    onCancelCase: (caseId: String) -> Unit,
    onReviewCase: (
        caseId: String,
        committeeDate: String,
        committeeTime: String,
        severityLevel: String,
        severityScore: Long,
        newStatus: String,
        decisionNote: String,
        onDone: () -> Unit,
    ) -> Unit,
    onNotifyMessage: (String) -> Unit = {},
) {
    BackHandler(onBack = onBack)

    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current
    val context = LocalContext.current
    val printPreview = LocalColorPrintPreview.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedDeptFilter by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var cvInspectTarget by remember { mutableStateOf<MedicalCommittee?>(null) }
    var bookingTarget by remember { mutableStateOf<CommitteeBookingTarget?>(null) }
    var reviewTarget by remember { mutableStateOf<CommitteeCaseBooking?>(null) }

    val filteredCommittees by remember(selectedDeptFilter) {
        derivedStateOf {
            if (selectedDeptFilter == null) {
                ClinicCatalog.medicalCommittees
            } else {
                ClinicCatalog.medicalCommittees.filter { it.departmentId == selectedDeptFilter }
            }
        }
    }

    val quickDates = remember(lang) {
        val displayFmt = SimpleDateFormat("EEE, MMM d", Locale.ENGLISH)
        val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        List(4) { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            val iso = isoFmt.format(cal.time)
            val label = when {
                offset == 0 && lang == ClinicLanguage.AR -> "اليوم"
                offset == 0 -> "Today"
                offset == 1 && lang == ClinicLanguage.AR -> "غداً"
                offset == 1 -> "Tomorrow"
                else -> displayFmt.format(cal.time)
            }
            iso to label
        }
    }

    val ownCases = (ownCasesState as? UiState.Success)?.data.orEmpty()
    val priorityQueueCases = (allCasesState as? UiState.Success)?.data.orEmpty()
    val scheduledCount = priorityQueueCases.count {
        it.status == CommitteeCaseBooking.STATUS_SCHEDULED || it.status == CommitteeCaseBooking.STATUS_URGENT_ESCALATED
    }

    Scaffold(
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0.dp),
                title = {
                    Column {
                        Text(
                            text = strings.medicalCommitteeTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.medicalCommitteeSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("medical_committee_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.cancel,
                        )
                    }
                },
                actions = {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.padding(end = 12.dp),
                    ) {
                        Text(
                            text = strings.clinicAbbreviation,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(strings.committeesCvTab, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("committee_tab_boards"),
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("${strings.myCommitteeCasesTab} (${ownCases.size})", maxLines = 1) },
                    modifier = Modifier.testTag("committee_tab_my_cases"),
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        val badge = if (scheduledCount > 0) " ($scheduledCount)" else ""
                        Text("${strings.committeePriorityQueueTab}$badge", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    },
                    modifier = Modifier.testTag("committee_tab_priority_queue"),
                )
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        item {
                            CommitteePolicyBannerCard()
                        }

                        // Date selector + Department filter chips
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 760.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CalendarMonth,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "${strings.selectDateLabel}: $selectedDate",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { showDatePicker = true },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("committee_pick_date_button"),
                                    ) {
                                        Icon(Icons.Filled.EditCalendar, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.pickDateAction, style = MaterialTheme.typography.labelMedium)
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    quickDates.forEach { (iso, label) ->
                                        FilterChip(
                                            selected = selectedDate == iso,
                                            onClick = { onSelectDate(iso) },
                                            label = { Text(label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                            ),
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    FilterChip(
                                        selected = selectedDeptFilter == null,
                                        onClick = { selectedDeptFilter = null },
                                        label = { Text(strings.allSpecialties) },
                                    )
                                    ClinicCatalog.departments.forEach { dept ->
                                        FilterChip(
                                            selected = selectedDeptFilter == dept.id,
                                            onClick = { selectedDeptFilter = dept.id },
                                            label = {
                                                Text(if (lang == ClinicLanguage.AR) dept.nameAr else dept.nameEn)
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        items(filteredCommittees, key = { it.id }) { committee ->
                            val schedule = schedulesByCommitteeForDate[committee.id]
                            val bookedCount = (schedule?.bookedCasesCount ?: 0L)
                                .coerceIn(0L, CommitteeDailySchedule.MAX_CASES_PER_DAY)
                            MedicalCommitteeCard(
                                committee = committee,
                                lang = lang,
                                selectedDate = selectedDate,
                                bookedCasesCount = bookedCount,
                                onViewCv = { cvInspectTarget = committee },
                                onSelectAndBook = {
                                    val defaultDoc = if (lang == ClinicLanguage.AR) committee.chairNameAr else committee.chairNameEn
                                    bookingTarget = CommitteeBookingTarget(committee, defaultDoc)
                                },
                            )
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        when (ownCasesState) {
                            is UiState.Loading -> item { CircularProgressIndicator(modifier = Modifier.padding(32.dp)) }
                            is UiState.Error -> item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                                ) {
                                    Text(
                                        text = ownCasesState.message,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(16.dp),
                                    )
                                }
                            }
                            is UiState.Success -> {
                                if (ownCases.isEmpty()) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(22.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                            modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(24.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Groups,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(36.dp),
                                                )
                                                Text(strings.emptyCommitteeCasesTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(strings.emptyCommitteeCasesBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                } else {
                                    items(ownCases, key = { it.id }) { itemCase ->
                                        CommitteeCaseCard(
                                            caseItem = itemCase,
                                            canCancel = itemCase.status == CommitteeCaseBooking.STATUS_SCHEDULED,
                                            canReview = false,
                                            onCancel = { onCancelCase(itemCase.id) },
                                            onOpenReview = {},
                                            onPrintClick = {
                                                if (printPreview != null) {
                                                    printPreview.previewCommitteeDossier(itemCase)
                                                } else {
                                                    val ok = DigitalColorPrintManager.printCommitteeDossier(context, itemCase)
                                                    onNotifyMessage(if (ok) strings.printStartedMsg else strings.printUnavailableMsg)
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (!isConsultantReviewer) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(18.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(strings.committeeReviewerRestrictedTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(strings.committeeReviewerRestrictedBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                            items(ownCases, key = { "self_case_${it.id}" }) { itemCase ->
                                CommitteeCaseCard(
                                    caseItem = itemCase,
                                    canCancel = false,
                                    canReview = false,
                                    onCancel = {},
                                    onOpenReview = {},
                                    onPrintClick = {
                                        if (printPreview != null) {
                                            printPreview.previewCommitteeDossier(itemCase)
                                        } else {
                                            val ok = DigitalColorPrintManager.printCommitteeDossier(context, itemCase)
                                            onNotifyMessage(if (ok) strings.printStartedMsg else strings.printUnavailableMsg)
                                        }
                                    },
                                )
                            }
                        } else {
                            items(priorityQueueCases, key = { "queue_${it.id}" }) { itemCase ->
                                CommitteeCaseCard(
                                    caseItem = itemCase,
                                    canCancel = false,
                                    canReview = itemCase.status != CommitteeCaseBooking.STATUS_CANCELLED,
                                    onCancel = {},
                                    onOpenReview = { reviewTarget = itemCase },
                                    onPrintClick = {
                                        if (printPreview != null) {
                                            printPreview.previewCommitteeDossier(itemCase)
                                        } else {
                                            val ok = DigitalColorPrintManager.printCommitteeDossier(context, itemCase)
                                            onNotifyMessage(if (ok) strings.printStartedMsg else strings.printUnavailableMsg)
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

    val activeCvCommittee = cvInspectTarget
    if (activeCvCommittee != null) {
        CommitteeCvBottomSheet(
            committee = activeCvCommittee,
            lang = lang,
            onDismiss = { cvInspectTarget = null },
            onSelectConsultantForBooking = { chosenDoctorName ->
                cvInspectTarget = null
                bookingTarget = CommitteeBookingTarget(activeCvCommittee, chosenDoctorName)
            },
        )
    }

    val activeBookTarget = bookingTarget
    if (activeBookTarget != null) {
        CommitteeCaseBookingSheet(
            target = activeBookTarget,
            lang = lang,
            selectedDate = selectedDate,
            defaultPatientName = defaultPatientName,
            defaultPatientPhone = defaultPatientPhone,
            isSubmitting = isSubmitting,
            onDismiss = { bookingTarget = null },
            onConfirm = { pName, pPhone, timeSlot, severityLevel, severityScore, diagnosis, stage, pathology ->
                val committeeName = if (lang == ClinicLanguage.AR) activeBookTarget.committee.nameAr else activeBookTarget.committee.nameEn
                val deptName = if (lang == ClinicLanguage.AR) activeBookTarget.committee.departmentNameAr else activeBookTarget.committee.departmentNameEn
                onSubmitCase(
                    activeBookTarget.committee,
                    committeeName,
                    deptName,
                    activeBookTarget.selectedCvDoctorName,
                    pName,
                    pPhone,
                    selectedDate,
                    timeSlot,
                    severityLevel,
                    severityScore,
                    diagnosis,
                    stage,
                    pathology,
                ) {
                    bookingTarget = null
                    selectedTab = 1
                }
            },
        )
    }

    val activeReview = reviewTarget
    if (activeReview != null) {
        CommitteeConsultantReviewSheet(
            caseItem = activeReview,
            isSubmitting = isSubmitting,
            onDismiss = { reviewTarget = null },
            onSaveDecision = { newDate, newTime, newSeverity, newScore, newStatus, decisionNote ->
                onReviewCase(
                    activeReview.id,
                    newDate,
                    newTime,
                    newSeverity,
                    newScore,
                    newStatus,
                    decisionNote,
                ) {
                    reviewTarget = null
                }
            },
        )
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
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= todayUtcStart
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
                            onSelectDate(fmt.format(Date(millis)))
                        }
                        showDatePicker = false
                    },
                ) { Text(strings.confirmText) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
            },
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
private fun CommitteePolicyBannerCard() {
    val strings = LocalClinicStrings.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp)
            .testTag("committee_policy_banner"),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f),
                        )
                    )
                )
                .padding(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.committeePolicyTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.committeePolicyBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun MedicalCommitteeCard(
    committee: MedicalCommittee,
    lang: ClinicLanguage,
    selectedDate: String,
    bookedCasesCount: Long,
    onViewCv: () -> Unit,
    onSelectAndBook: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    val isFull = bookedCasesCount >= committee.maxCasesPerDay

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp)
            .testTag("committee_card_${committee.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = if (lang == ClinicLanguage.AR) committee.departmentNameAr else committee.departmentNameEn,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = String.format(Locale.getDefault(), strings.casesReviewedFormat, committee.casesReviewedCount),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = if (lang == ClinicLanguage.AR) committee.nameAr else committee.nameEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = if (lang == ClinicLanguage.AR) committee.chairNameAr else committee.chairNameEn,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Text(
                text = if (lang == ClinicLanguage.AR) committee.academicDegreesAr else committee.academicDegreesEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = if (lang == ClinicLanguage.AR) committee.cvSummaryAr else committee.cvSummaryEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = if (lang == ClinicLanguage.AR) committee.meetingDaysAr else committee.meetingDaysEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(Icons.Filled.AccessTime, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (lang == ClinicLanguage.AR) committee.sessionHoursAr else committee.sessionHoursEn,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // 10 cases/day meter
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = String.format(Locale.getDefault(), strings.committeeCasesMeterFormat, bookedCasesCount.toInt()),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isFull) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        )
                        Text(selectedDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LinearProgressIndicator(
                        progress = { (bookedCasesCount.toFloat() / committee.maxCasesPerDay.toFloat()).coerceIn(0f, 1f) },
                        color = if (isFull) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onViewCv,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("committee_view_cv_${committee.id}"),
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.viewCommitteeCvAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onSelectAndBook,
                    enabled = !isFull,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(48.dp)
                        .testTag("committee_book_${committee.id}"),
                ) {
                    Icon(Icons.Filled.MedicalServices, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.selectFromCvAndScheduleAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommitteeCvBottomSheet(
    committee: MedicalCommittee,
    lang: ClinicLanguage,
    onDismiss: () -> Unit,
    onSelectConsultantForBooking: (selectedDoctorName: String) -> Unit,
) {
    val strings = LocalClinicStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = strings.committeeCvSheetTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (lang == ClinicLanguage.AR) committee.nameAr else committee.nameEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = if (lang == ClinicLanguage.AR) committee.academicDegreesAr else committee.academicDegreesEn,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (lang == ClinicLanguage.AR) committee.cvSummaryAr else committee.cvSummaryEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = strings.committeeMembersCvTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            committee.members.forEach { member ->
                val memberName = if (lang == ClinicLanguage.AR) member.nameAr else member.nameEn
                ConsultantCvMemberCard(
                    member = member,
                    lang = lang,
                    onSelectForSchedule = { onSelectConsultantForBooking(memberName) },
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ConsultantCvMemberCard(
    member: ConsultantMemberCv,
    lang: ClinicLanguage,
    onSelectForSchedule: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == ClinicLanguage.AR) member.nameAr else member.nameEn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (lang == ClinicLanguage.AR) member.roleAr else member.roleEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = "${member.experienceYears} ${strings.yearsExp}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = if (lang == ClinicLanguage.AR) member.qualificationsAr else member.qualificationsEn,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = if (lang == ClinicLanguage.AR) member.bioHighlightAr else member.bioHighlightEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = String.format(Locale.getDefault(), strings.publicationsCountFormat, member.publicationsCount),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )

            Button(
                onClick = onSelectForSchedule,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("select_cv_member_${member.doctorId}"),
            ) {
                Text(strings.selectFromCvAndScheduleAction)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CommitteeCaseBookingSheet(
    target: CommitteeBookingTarget,
    lang: ClinicLanguage,
    selectedDate: String,
    defaultPatientName: String,
    defaultPatientPhone: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        patientName: String,
        patientPhone: String,
        timeSlot: String,
        severityLevel: String,
        severityScore: Long,
        diagnosisSummary: String,
        clinicalStage: String,
        pathologyNotes: String,
    ) -> Unit,
) {
    val strings = LocalClinicStrings.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var patientName by remember { mutableStateOf(defaultPatientName) }
    var patientPhone by remember { mutableStateOf(defaultPatientPhone) }
    var chosenSlot by remember { mutableStateOf(target.committee.sessionSlots.first()) }
    var severityLevel by remember { mutableStateOf(CommitteeCaseBooking.SEVERITY_HIGH) }
    var diagnosisSummary by remember { mutableStateOf("") }
    var clinicalStage by remember { mutableStateOf("") }
    var pathologyNotes by remember { mutableStateOf("") }
    var wishToSign by remember { mutableStateOf(false) }
    var showMissingSigError by remember { mutableStateOf(false) }
    val patientSigState = rememberSignaturePadState()
    val effectiveEmergency = severityLevel == CommitteeCaseBooking.SEVERITY_CRITICAL ||
        OfficialSignatureSeal.isEmergencyOrUrgentReason("$diagnosisSummary $pathologyNotes")

    val severityOptions = listOf(
        CommitteeCaseBooking.SEVERITY_CRITICAL to strings.severityCriticalLabel,
        CommitteeCaseBooking.SEVERITY_HIGH to strings.severityHighLabel,
        CommitteeCaseBooking.SEVERITY_MODERATE to strings.severityModerateLabel,
        CommitteeCaseBooking.SEVERITY_STABLE to strings.severityStableLabel,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (lang == ClinicLanguage.AR) target.committee.nameAr else target.committee.nameEn,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${strings.selectedDoctorLabel}: ${target.selectedCvDoctorName}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "$selectedDate • ${if (lang == ClinicLanguage.AR) target.committee.sessionHoursAr else target.committee.sessionHoursEn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = strings.selectTimeLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                target.committee.sessionSlots.forEach { slot ->
                    FilterChip(
                        selected = chosenSlot == slot,
                        onClick = { chosenSlot = slot },
                        label = { Text(slot) },
                    )
                }
            }

            Text(
                text = strings.severityLevelLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                severityOptions.forEach { (level, label) ->
                    val isSelected = severityLevel == level
                    val chipColor = when (level) {
                        CommitteeCaseBooking.SEVERITY_CRITICAL -> MaterialTheme.colorScheme.error
                        CommitteeCaseBooking.SEVERITY_HIGH -> MaterialTheme.colorScheme.tertiary
                        CommitteeCaseBooking.SEVERITY_MODERATE -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.secondary
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { severityLevel = level },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = chipColor,
                            selectedLabelColor = Color.White,
                        ),
                        modifier = Modifier.testTag("severity_chip_$level"),
                    )
                }
            }

            OutlinedTextField(
                value = patientName,
                onValueChange = { if (it.length <= 100) patientName = it },
                label = { Text(strings.fullNameLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("committee_patient_name_input"),
            )
            OutlinedTextField(
                value = patientPhone,
                onValueChange = { if (it.length <= 30) patientPhone = it },
                label = { Text(strings.phoneLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("committee_patient_phone_input"),
            )
            OutlinedTextField(
                value = diagnosisSummary,
                onValueChange = { if (it.length <= 450) diagnosisSummary = it },
                label = { Text(strings.diagnosisSummaryLabel) },
                placeholder = { Text(strings.diagnosisSummaryPlaceholder) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("committee_diagnosis_input"),
            )
            OutlinedTextField(
                value = clinicalStage,
                onValueChange = { if (it.length <= 75) clinicalStage = it },
                label = { Text(strings.clinicalStageLabel) },
                placeholder = { Text(strings.clinicalStagePlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = pathologyNotes,
                onValueChange = { if (it.length <= 700) pathologyNotes = it },
                label = { Text(strings.pathologyNotesLabel) },
                placeholder = { Text(strings.pathologyNotesPlaceholder) },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            OptionalEmergencySignatureSection(
                signatureState = patientSigState,
                isEmergencyOrUrgent = effectiveEmergency,
                wishToSign = wishToSign,
                onToggleWishToSign = {
                    wishToSign = it
                    showMissingSigError = false
                },
                showMissingSignatureError = showMissingSigError,
                referenceId = "${target.committee.id}_${selectedDate}_${chosenSlot}",
            )

            Button(
                onClick = {
                    if (effectiveEmergency && !patientSigState.hasSignature) {
                        showMissingSigError = true
                        return@Button
                    }
                    showMissingSigError = false
                    val hasPatientSig = (effectiveEmergency || wishToSign) && patientSigState.hasSignature
                    if (hasPatientSig) {
                        val b64 = patientSigState.exportPngBase64()
                        if (b64.isNotBlank()) {
                            OfficialSignatureSeal.savePatientSignature(
                                context = context,
                                key = "committee_${target.committee.id}_${selectedDate}_${chosenSlot}",
                                signatureBase64 = b64,
                            )
                        }
                    }
                    val stampedPathology = OfficialSignatureSeal.appendSignatureMetadataNote(
                        baseNotes = pathologyNotes,
                        documentType = "MedicalCommitteeCase",
                        referenceKey = "${target.committee.id}|$selectedDate|$chosenSlot",
                        timestamp = OfficialSignatureSeal.currentTimestampFormatted(),
                        hasPatientEsign = hasPatientSig,
                        isEmergency = effectiveEmergency,
                        maxLen = 780,
                    )
                    val score = CommitteeCaseBooking.defaultScoreForSeverity(severityLevel)
                    onConfirm(
                        patientName,
                        patientPhone,
                        chosenSlot,
                        severityLevel,
                        score,
                        diagnosisSummary,
                        clinicalStage,
                        stampedPathology,
                    )
                },
                enabled = !isSubmitting && patientName.isNotBlank() && diagnosisSummary.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_committee_case_button"),
            ) {
                Text(strings.submitCommitteeCaseAction)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CommitteeCaseCard(
    caseItem: CommitteeCaseBooking,
    canCancel: Boolean,
    canReview: Boolean,
    onCancel: () -> Unit,
    onOpenReview: () -> Unit,
    onPrintClick: () -> Unit = {},
) {
    val strings = LocalClinicStrings.current
    val (severityText, severityColor) = when (caseItem.severityLevel) {
        CommitteeCaseBooking.SEVERITY_CRITICAL -> strings.severityCriticalLabel to MaterialTheme.colorScheme.error
        CommitteeCaseBooking.SEVERITY_HIGH -> strings.severityHighLabel to MaterialTheme.colorScheme.tertiary
        CommitteeCaseBooking.SEVERITY_MODERATE -> strings.severityModerateLabel to MaterialTheme.colorScheme.primary
        else -> strings.severityStableLabel to MaterialTheme.colorScheme.secondary
    }

    val (statusText, statusBg, statusFg) = when (caseItem.status) {
        CommitteeCaseBooking.STATUS_REVIEWED -> Triple(
            strings.statusReviewed,
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.primary,
        )
        CommitteeCaseBooking.STATUS_URGENT_ESCALATED -> Triple(
            strings.statusEscalated,
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.error,
        )
        CommitteeCaseBooking.STATUS_CANCELLED -> Triple(
            strings.statusCancelled,
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
        else -> Triple(
            strings.statusScheduled,
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, severityColor.copy(alpha = 0.4f)),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp)
            .testTag("committee_case_card_${caseItem.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = severityColor,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PriorityHigh,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${String.format(Locale.getDefault(), strings.priorityRankFormat, caseItem.severityRank.toInt())} • $severityText",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(shape = RoundedCornerShape(50), color = statusBg) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    IconButton(
                        onClick = onPrintClick,
                        modifier = Modifier.testTag("print_committee_${caseItem.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Print,
                            contentDescription = strings.printCommitteeCaseAction,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Text(
                text = caseItem.committeeName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${caseItem.patientName} • ${caseItem.selectedByCvDoctor} • #${caseItem.caseNumber}/10",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "${caseItem.committeeDate} • ${caseItem.committeeTime}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = caseItem.diagnosisSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (caseItem.clinicalStage.isNotBlank() || caseItem.pathologyNotes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (caseItem.clinicalStage.isNotBlank()) {
                            Text(
                                text = "${strings.clinicalStageLabel}: ${caseItem.clinicalStage}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        if (caseItem.pathologyNotes.isNotBlank()) {
                            Text(
                                text = caseItem.pathologyNotes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (caseItem.committeeDecisionNote.isNotBlank()) {
                HorizontalDivider()
                Text(
                    text = "${strings.committeeDecisionLabel}: ${caseItem.committeeDecisionNote}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (canCancel || canReview) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (canCancel) {
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("cancel_committee_case_${caseItem.id}"),
                        ) {
                            Icon(Icons.Filled.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.cancelVisitAction)
                        }
                    }
                    if (canReview) {
                        Button(
                            onClick = onOpenReview,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("review_committee_case_${caseItem.id}"),
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.reviewCommitteeCaseAction)
                        }
                    }
                }
            }

            OfficialElectronicSignatureBanner(
                documentTitle = caseItem.committeeName,
                referenceId = caseItem.id.ifBlank { "${caseItem.committeeId}_${caseItem.committeeDate}" },
                compact = true,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CommitteeConsultantReviewSheet(
    caseItem: CommitteeCaseBooking,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSaveDecision: (
        committeeDate: String,
        committeeTime: String,
        severityLevel: String,
        severityScore: Long,
        newStatus: String,
        decisionNote: String,
    ) -> Unit,
) {
    val strings = LocalClinicStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var committeeDate by remember(caseItem.id) { mutableStateOf(caseItem.committeeDate) }
    var committeeTime by remember(caseItem.id) { mutableStateOf(caseItem.committeeTime) }
    var severityLevel by remember(caseItem.id) { mutableStateOf(caseItem.severityLevel) }
    var newStatus by remember(caseItem.id) { mutableStateOf(CommitteeCaseBooking.STATUS_REVIEWED) }
    var decisionNote by remember(caseItem.id) { mutableStateOf(caseItem.committeeDecisionNote) }
    var consultantEsignConfirmed by remember(caseItem.id) { mutableStateOf(false) }
    var showConsultantEsignError by remember(caseItem.id) { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.reviewCommitteeCaseAction,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${caseItem.patientName} • ${caseItem.committeeName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            OutlinedTextField(
                value = committeeDate,
                onValueChange = { if (it.length <= 20) committeeDate = it },
                label = { Text(strings.selectDateLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = committeeTime,
                onValueChange = { if (it.length <= 25) committeeTime = it },
                label = { Text(strings.selectTimeLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Text(text = strings.severityLevelLabel, style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    CommitteeCaseBooking.SEVERITY_CRITICAL to strings.severityCriticalLabel,
                    CommitteeCaseBooking.SEVERITY_HIGH to strings.severityHighLabel,
                    CommitteeCaseBooking.SEVERITY_MODERATE to strings.severityModerateLabel,
                    CommitteeCaseBooking.SEVERITY_STABLE to strings.severityStableLabel,
                ).forEach { (level, label) ->
                    FilterChip(
                        selected = severityLevel == level,
                        onClick = { severityLevel = level },
                        label = { Text(label) },
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    CommitteeCaseBooking.STATUS_SCHEDULED to strings.statusScheduled,
                    CommitteeCaseBooking.STATUS_URGENT_ESCALATED to strings.statusEscalated,
                    CommitteeCaseBooking.STATUS_REVIEWED to strings.statusReviewed,
                ).forEach { (status, label) ->
                    FilterChip(
                        selected = newStatus == status,
                        onClick = { newStatus = status },
                        label = { Text(label) },
                    )
                }
            }
            OutlinedTextField(
                value = decisionNote,
                onValueChange = { if (it.length <= 450) decisionNote = it },
                label = { Text(strings.committeeDecisionLabel) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("committee_decision_note_input"),
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (consultantEsignConfirmed) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (showConsultantEsignError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${OfficialSignerRole.CONSULTANT.displayLabel(strings)} — ${strings.officialSignatureSealTitle}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = strings.roleEsignAttestationLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = consultantEsignConfirmed,
                        onCheckedChange = {
                            consultantEsignConfirmed = it
                            if (it) showConsultantEsignError = false
                        },
                        modifier = Modifier.testTag("consultant_confirm_esign_switch"),
                    )
                }
            }

            if (showConsultantEsignError) {
                Text(
                    text = strings.confirmEsignBeforePrintError,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            OfficialElectronicSignatureBanner(
                documentTitle = "CONSULTANT COMMITTEE DECISION",
                referenceId = caseItem.id,
                compact = true,
            )

            Button(
                onClick = {
                    if (!consultantEsignConfirmed) {
                        showConsultantEsignError = true
                    } else {
                        val stampedDecision = OfficialSignatureSeal.appendSignatureMetadataNote(
                            baseNotes = decisionNote,
                            documentType = "CONSULTANT_BOARD_REVIEW",
                            referenceKey = caseItem.id,
                            timestamp = OfficialSignatureSeal.currentTimestampFormatted(),
                            hasPatientEsign = true,
                            isEmergency = severityLevel == CommitteeCaseBooking.SEVERITY_CRITICAL,
                            maxLen = 450,
                        )
                        onSaveDecision(
                            committeeDate,
                            committeeTime,
                            severityLevel,
                            CommitteeCaseBooking.defaultScoreForSeverity(severityLevel),
                            newStatus,
                            stampedDecision,
                        )
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_committee_decision_button"),
            ) {
                Text(strings.saveChanges)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
