package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.ClinicDailySchedule
import com.example.data.model.OutpatientBooking
import com.example.data.model.OutpatientClinic
import com.example.ui.components.LocalColorPrintPreview
import com.example.ui.components.OfficialElectronicSignatureBanner
import com.example.ui.components.OptionalEmergencySignatureSection
import com.example.ui.components.SignaturePadCanvas
import com.example.ui.components.rememberSignaturePadState
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.DigitalColorPrintManager
import com.example.ui.util.OfficialSignatureSeal
import com.example.ui.util.OfficialSignerRole
import com.example.ui.util.PhotoCodec
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private data class OutpatientBookingTarget(
    val clinic: OutpatientClinic,
    val tier: String,
    val slot: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutpatientClinicsScreen(
    selectedDate: String,
    schedulesByClinicForDate: Map<String, ClinicDailySchedule>,
    ownBookingsState: UiState<List<OutpatientBooking>>,
    allBookingsState: UiState<List<OutpatientBooking>>,
    isTreatingPhysician: Boolean,
    defaultPatientName: String,
    defaultPatientPhone: String,
    isSubmitting: Boolean,
    onSelectDate: (String) -> Unit,
    onBack: () -> Unit,
    onConfirmBooking: (
        clinic: OutpatientClinic,
        clinicDisplayName: String,
        doctorDisplayName: String,
        patientName: String,
        patientPhone: String,
        dateIso: String,
        timeSlot: String,
        tier: String,
        reason: String,
        notes: String,
        onDone: () -> Unit,
    ) -> Unit,
    onCancelBooking: (bookingId: String) -> Unit,
    onSignBooking: (
        bookingId: String,
        approve: Boolean,
        channel: String,
        signatureBase64: String,
        signerName: String,
        licenseId: String,
        physicianNote: String,
        onDone: () -> Unit,
    ) -> Unit,
    onNotifyMessage: (String) -> Unit,
) {
    BackHandler(onBack = onBack)

    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current
    val context = LocalContext.current
    val printPreview = LocalColorPrintPreview.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var bookingTarget by remember { mutableStateOf<OutpatientBookingTarget?>(null) }
    var signingTarget by remember { mutableStateOf<OutpatientBooking?>(null) }

    val filteredClinics by remember(searchQuery) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) {
                ClinicCatalog.outpatientClinics
            } else {
                ClinicCatalog.outpatientClinics.filter { c ->
                    c.nameEn.lowercase().contains(q) ||
                        c.nameAr.lowercase().contains(q) ||
                        c.leadDoctorNameEn.lowercase().contains(q) ||
                        c.leadDoctorNameAr.lowercase().contains(q)
                }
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

    val ownBookings = (ownBookingsState as? UiState.Success)?.data.orEmpty()
    val physicianQueue = (allBookingsState as? UiState.Success)?.data.orEmpty()
    val pendingSignatureCount = physicianQueue.count {
        it.approvalStatus == OutpatientBooking.APPROVAL_PENDING_SIGNATURE
    }

    Scaffold(
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0.dp),
                title = {
                    Column {
                        Text(
                            text = strings.outpatientClinicsTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.outpatientClinicsSubtitle,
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
                        modifier = Modifier.testTag("outpatient_clinics_back_button"),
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
                    text = { Text(strings.outpatientClinicsTab, maxLines = 1) },
                    modifier = Modifier.testTag("outpatient_tab_clinics"),
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("${strings.myOutpatientBookingsTab} (${ownBookings.size})", maxLines = 1) },
                    modifier = Modifier.testTag("outpatient_tab_my_bookings"),
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        val badgeSuffix = if (pendingSignatureCount > 0) " ($pendingSignatureCount)" else ""
                        Text("${strings.doctorSignaturePortalTab}$badgeSuffix", maxLines = 1)
                    },
                    modifier = Modifier.testTag("outpatient_tab_doctor_sign"),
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
                            OutpatientPolicyBannerCard()
                        }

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
                                    Text(
                                        text = "${strings.selectDateLabel}: $selectedDate",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    OutlinedButton(
                                        onClick = { showDatePicker = true },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("outpatient_pick_date_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.EditCalendar,
                                            contentDescription = strings.pickDateAction,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.pickDateAction)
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

                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text(strings.searchDoctorsHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(Icons.Filled.Close, contentDescription = strings.clearSearchContentDesc)
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(22.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("outpatient_clinics_search_input"),
                                )
                            }
                        }

                        items(filteredClinics, key = { it.id }) { clinic ->
                            val schedule = schedulesByClinicForDate[clinic.id]
                            val regBooked = (schedule?.regularBookedCount ?: 0L)
                                .coerceIn(0L, ClinicDailySchedule.MAX_REGULAR_PER_DAY)
                            val emgBooked = (schedule?.emergencyBookedCount ?: 0L)
                                .coerceIn(0L, ClinicDailySchedule.MAX_EMERGENCY_PER_DAY)
                            OutpatientClinicCard(
                                clinic = clinic,
                                lang = lang,
                                selectedDate = selectedDate,
                                regularBooked = regBooked,
                                emergencyBooked = emgBooked,
                                onBookTier = { tier, slot ->
                                    bookingTarget = OutpatientBookingTarget(clinic, tier, slot)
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
                        when (ownBookingsState) {
                            is UiState.Loading -> item {
                                CircularProgressIndicator(modifier = Modifier.padding(32.dp))
                            }
                            is UiState.Error -> item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                                ) {
                                    Text(
                                        text = ownBookingsState.message,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(16.dp),
                                    )
                                }
                            }
                            is UiState.Success -> {
                                if (ownBookings.isEmpty()) {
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
                                                    imageVector = Icons.Filled.LocalHospital,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(36.dp),
                                                )
                                                Text(strings.emptyOutpatientBookingsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text(strings.emptyOutpatientBookingsBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                } else {
                                    items(ownBookings, key = { it.id }) { booking ->
                                        OutpatientBookingCard(
                                            booking = booking,
                                            canCancel = true,
                                            canSign = isTreatingPhysician && booking.approvalStatus == OutpatientBooking.APPROVAL_PENDING_SIGNATURE,
                                            onCopyWebLink = { url ->
                                                clipboard.setText(AnnotatedString(url))
                                                onNotifyMessage(strings.webLinkCopiedMsg)
                                            },
                                            onCancel = { onCancelBooking(booking.id) },
                                            onOpenSignSheet = { signingTarget = booking },
                                            onPrintClick = {
                                                if (printPreview != null) {
                                                    printPreview.previewOutpatientPass(booking)
                                                } else {
                                                    val ok = DigitalColorPrintManager.printOutpatientPass(context, booking)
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
                        if (!isTreatingPhysician) {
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
                                            Text(strings.physicianPortalRestrictedTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(strings.physicianPortalRestrictedBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                            items(ownBookings, key = { "self_${it.id}" }) { booking ->
                                OutpatientBookingCard(
                                    booking = booking,
                                    canCancel = false,
                                    canSign = false,
                                    onCopyWebLink = { url ->
                                        clipboard.setText(AnnotatedString(url))
                                        onNotifyMessage(strings.webLinkCopiedMsg)
                                    },
                                    onCancel = {},
                                    onOpenSignSheet = {},
                                    onPrintClick = {
                                        if (printPreview != null) {
                                            printPreview.previewOutpatientPass(booking)
                                        } else {
                                            val ok = DigitalColorPrintManager.printOutpatientPass(context, booking)
                                            onNotifyMessage(if (ok) strings.printStartedMsg else strings.printUnavailableMsg)
                                        }
                                    },
                                )
                            }
                        } else {
                            items(physicianQueue, key = { "doc_${it.id}" }) { booking ->
                                OutpatientBookingCard(
                                    booking = booking,
                                    canCancel = false,
                                    canSign = booking.approvalStatus in listOf(
                                        OutpatientBooking.APPROVAL_PENDING_SIGNATURE,
                                        OutpatientBooking.APPROVAL_CONFIRMED,
                                    ),
                                    onCopyWebLink = { url ->
                                        clipboard.setText(AnnotatedString(url))
                                        onNotifyMessage(strings.webLinkCopiedMsg)
                                    },
                                    onCancel = {},
                                    onOpenSignSheet = { signingTarget = booking },
                                    onPrintClick = {
                                        if (printPreview != null) {
                                            printPreview.previewOutpatientPass(booking)
                                        } else {
                                            val ok = DigitalColorPrintManager.printOutpatientPass(context, booking)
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

    val activeTarget = bookingTarget
    if (activeTarget != null) {
        OutpatientBookingSheet(
            target = activeTarget,
            lang = lang,
            selectedDate = selectedDate,
            defaultPatientName = defaultPatientName,
            defaultPatientPhone = defaultPatientPhone,
            isSubmitting = isSubmitting,
            onDismiss = { bookingTarget = null },
            onConfirm = { pName, pPhone, reason, notes ->
                val clinicName = if (lang == ClinicLanguage.AR) activeTarget.clinic.nameAr else activeTarget.clinic.nameEn
                val docName = if (lang == ClinicLanguage.AR) activeTarget.clinic.leadDoctorNameAr else activeTarget.clinic.leadDoctorNameEn
                onConfirmBooking(
                    activeTarget.clinic,
                    clinicName,
                    docName,
                    pName,
                    pPhone,
                    selectedDate,
                    activeTarget.slot,
                    activeTarget.tier,
                    reason,
                    notes,
                ) {
                    bookingTarget = null
                    selectedTab = 1
                }
            },
        )
    }

    val activeSignTarget = signingTarget
    if (activeSignTarget != null) {
        PhysicianElectronicSignatureSheet(
            booking = activeSignTarget,
            isSubmitting = isSubmitting,
            onDismiss = { signingTarget = null },
            onSubmitDecision = { approve, channel, sigB64, signerName, licenseId, note ->
                onSignBooking(
                    activeSignTarget.id,
                    approve,
                    channel,
                    sigB64,
                    signerName,
                    licenseId,
                    note,
                ) {
                    signingTarget = null
                }
            },
            onMissingSignature = {
                onNotifyMessage(strings.signatureRequiredMsg)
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
private fun OutpatientPolicyBannerCard() {
    val strings = LocalClinicStrings.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp)
            .testTag("outpatient_policy_banner"),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.52f),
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
                        imageVector = Icons.Filled.MedicalServices,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.outpatientPolicyTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.outpatientPolicyBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OutpatientClinicCard(
    clinic: OutpatientClinic,
    lang: ClinicLanguage,
    selectedDate: String,
    regularBooked: Long,
    emergencyBooked: Long,
    onBookTier: (tier: String, slot: String) -> Unit,
) {
    val strings = LocalClinicStrings.current
    var chosenSlot by remember(clinic.id) { mutableStateOf(clinic.availableSlots.first()) }
    val regularFull = regularBooked >= clinic.regularCapacity
    val emergencyFull = emergencyBooked >= clinic.emergencyCapacity

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp)
            .testTag("outpatient_clinic_card_${clinic.clinicNumber}"),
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (lang == ClinicLanguage.AR) clinic.nameAr else clinic.nameEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (lang == ClinicLanguage.AR) clinic.leadDoctorNameAr else clinic.leadDoctorNameEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = "#${clinic.clinicNumber}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Filled.MeetingRoom, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = if (lang == ClinicLanguage.AR) clinic.floorRoomAr else clinic.floorRoomEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Icon(Icons.Filled.AccessTime, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = if (lang == ClinicLanguage.AR) clinic.workingHoursAr else clinic.workingHoursEn,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            // Dual capacity bars: 25 Basic + 5 Emergency
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = String.format(Locale.getDefault(), strings.regularSlotsFormat, regularBooked.toInt()),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (regularFull) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        )
                        Text(selectedDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LinearProgressIndicator(
                        progress = { (regularBooked.toFloat() / clinic.regularCapacity.toFloat()).coerceIn(0f, 1f) },
                        color = if (regularFull) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = String.format(Locale.getDefault(), strings.emergencySlotsFormat, emergencyBooked.toInt()),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                        Text(
                            text = strings.doctorSignaturePortalTab,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (emergencyBooked.toFloat() / clinic.emergencyCapacity.toFloat()).coerceIn(0f, 1f) },
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                clinic.availableSlots.forEach { slot ->
                    FilterChip(
                        selected = chosenSlot == slot,
                        onClick = { chosenSlot = slot },
                        label = { Text(slot, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { onBookTier(OutpatientBooking.TIER_REGULAR, chosenSlot) },
                    enabled = !regularFull,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("book_regular_clinic_${clinic.clinicNumber}"),
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.bookRegularClinicAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { onBookTier(OutpatientBooking.TIER_EMERGENCY, chosenSlot) },
                    enabled = !emergencyFull,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("book_emergency_clinic_${clinic.clinicNumber}"),
                ) {
                    Icon(Icons.Filled.Emergency, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.bookEmergencyClinicAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun OutpatientBookingCard(
    booking: OutpatientBooking,
    canCancel: Boolean,
    canSign: Boolean,
    onCopyWebLink: (String) -> Unit,
    onCancel: () -> Unit,
    onOpenSignSheet: () -> Unit,
    onPrintClick: () -> Unit = {},
) {
    val strings = LocalClinicStrings.current
    val isEmergency = booking.bookingTier == OutpatientBooking.TIER_EMERGENCY
    val webSigningUrl = "https://nccc-nasrcity.web.app/doctor-sign?bookingId=${booking.id}&clinic=${booking.clinicId}"
    val signatureBitmap = remember(booking.physicianSignatureBase64) {
        PhotoCodec.decodeBase64ToImageBitmap(booking.physicianSignatureBase64)
    }

    val (statusLabel, statusContainer, statusText) = when (booking.approvalStatus) {
        OutpatientBooking.APPROVAL_SIGNED -> Triple(
            strings.doctorSignedApprovedBadge,
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        OutpatientBooking.APPROVAL_PENDING_SIGNATURE -> Triple(
            strings.pendingDoctorSignatureBadge,
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
        )
        OutpatientBooking.APPROVAL_REJECTED -> Triple(
            strings.rejectedBadge,
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
        )
        OutpatientBooking.APPROVAL_CANCELLED -> Triple(
            strings.statusCancelled,
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
        else -> Triple(
            strings.statusConfirmed,
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp)
            .testTag("outpatient_booking_card_${booking.id}"),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(booking.clinicName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${booking.doctorName} • ${booking.patientName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(color = statusContainer, shape = RoundedCornerShape(50)) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    IconButton(
                        onClick = onPrintClick,
                        modifier = Modifier.testTag("print_outpatient_${booking.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Print,
                            contentDescription = strings.printClinicPassAction,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Text("${booking.appointmentDate} • ${booking.appointmentTime}", style = MaterialTheme.typography.bodySmall)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isEmergency) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    val maxSlot = if (isEmergency) 5 else 25
                    val tierName = if (isEmergency) strings.emergencyTierLabel else strings.regularTierLabel
                    Text(
                        text = "$tierName #${booking.queueNumber}/$maxSlot",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            if (booking.reason.isNotBlank()) {
                Text(booking.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (booking.approvalStatus == OutpatientBooking.APPROVAL_PENDING_SIGNATURE) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.webPortalLinkTitle, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text(webSigningUrl, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onCopyWebLink(webSigningUrl) }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = strings.copyWebLinkAction, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            if (signatureBitmap != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${strings.signerNameLabel}: ${booking.physicianSignedBy}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                            )
                            Text(
                                text = if (booking.approvalChannel == OutpatientBooking.CHANNEL_WEB) strings.channelWebLabel else strings.channelAppLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Image(
                            bitmap = signatureBitmap,
                            contentDescription = strings.signaturePadTitle,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(84.dp),
                        )
                        Text(
                            text = "${booking.physicianSignatureCode} • ${booking.physicianLicenseId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.DarkGray,
                        )
                    }
                }
            }

            if (canSign || (canCancel && booking.approvalStatus in listOf(OutpatientBooking.APPROVAL_CONFIRMED, OutpatientBooking.APPROVAL_PENDING_SIGNATURE))) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (canSign) {
                        Button(
                            onClick = onOpenSignSheet,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_sign_sheet_${booking.id}"),
                        ) {
                            Icon(Icons.Filled.Draw, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.signAndApproveAction)
                        }
                    }
                    if (canCancel && booking.approvalStatus in listOf(OutpatientBooking.APPROVAL_CONFIRMED, OutpatientBooking.APPROVAL_PENDING_SIGNATURE)) {
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("cancel_outpatient_${booking.id}"),
                        ) {
                            Icon(Icons.Filled.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.cancelVisitAction)
                        }
                    }
                }
            }

            OfficialElectronicSignatureBanner(
                documentTitle = booking.clinicName,
                referenceId = booking.id.ifBlank { "${booking.clinicId}_${booking.appointmentDate}" },
                compact = true,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OutpatientBookingSheet(
    target: OutpatientBookingTarget,
    lang: ClinicLanguage,
    selectedDate: String,
    defaultPatientName: String,
    defaultPatientPhone: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (patientName: String, patientPhone: String, reason: String, notes: String) -> Unit,
) {
    val strings = LocalClinicStrings.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEmergency = target.tier == OutpatientBooking.TIER_EMERGENCY

    var patientName by remember { mutableStateOf(defaultPatientName) }
    var patientPhone by remember { mutableStateOf(defaultPatientPhone) }
    var reason by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var wishToSign by remember { mutableStateOf(isEmergency) }
    var showMissingSigError by remember { mutableStateOf(false) }
    val patientSigState = rememberSignaturePadState()
    val effectiveEmergency = isEmergency || OfficialSignatureSeal.isEmergencyOrUrgentReason("$reason $notes")

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (isEmergency) strings.emergencyTierLabel else strings.regularTierLabel,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (isEmergency) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "${if (lang == ClinicLanguage.AR) target.clinic.nameAr else target.clinic.nameEn} • $selectedDate • ${target.slot}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = patientName,
                onValueChange = { patientName = it },
                label = { Text(strings.fullNameLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = patientPhone,
                onValueChange = { patientPhone = it },
                label = { Text(strings.phoneLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text(strings.emergencyJustificationLabel) },
                placeholder = { Text(strings.emergencyJustificationPlaceholder) },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("outpatient_booking_reason_input"),
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.notesLabel) },
                placeholder = { Text(strings.notesPlaceholder) },
                singleLine = true,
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
                referenceId = "${target.clinic.id}_${selectedDate}_${target.slot}",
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
                                key = "clinic_${target.clinic.id}_${selectedDate}_${target.slot}",
                                signatureBase64 = b64,
                            )
                        }
                    }
                    val stampedNotes = OfficialSignatureSeal.appendSignatureMetadataNote(
                        baseNotes = notes,
                        documentType = "OutpatientBooking",
                        referenceKey = "${target.clinic.id}|$selectedDate|${target.slot}",
                        timestamp = OfficialSignatureSeal.currentTimestampFormatted(),
                        hasPatientEsign = hasPatientSig,
                        isEmergency = effectiveEmergency,
                    )
                    onConfirm(patientName, patientPhone, reason.ifBlank { strings.bookVisitAction }, stampedNotes)
                },
                enabled = !isSubmitting && patientName.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_outpatient_booking_button"),
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(strings.confirmAndSaveBooking)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhysicianElectronicSignatureSheet(
    booking: OutpatientBooking,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmitDecision: (
        approve: Boolean,
        channel: String,
        signatureBase64: String,
        signerName: String,
        licenseId: String,
        physicianNote: String,
    ) -> Unit,
    onMissingSignature: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sigState = rememberSignaturePadState()

    var signerName by remember { mutableStateOf(booking.doctorName) }
    var licenseId by remember { mutableStateOf("NCCC-MD-2026") }
    var channel by remember { mutableStateOf(OutpatientBooking.CHANNEL_APP) }
    var note by remember { mutableStateOf("") }
    var signerRole by remember { mutableStateOf(OfficialSignerRole.DOCTOR) }
    var officialEsignConfirmed by remember { mutableStateOf(false) }
    var showConfirmError by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(strings.signaturePadTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                text = "${booking.clinicName} • ${booking.patientName} (${booking.appointmentDate} ${booking.appointmentTime})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = signerName,
                onValueChange = { signerName = it },
                label = { Text(strings.signerNameLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = licenseId,
                onValueChange = { licenseId = it },
                label = { Text(strings.licenseIdLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(strings.approvalChannelLabel, style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = channel == OutpatientBooking.CHANNEL_APP,
                    onClick = { channel = OutpatientBooking.CHANNEL_APP },
                    leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(strings.channelAppLabel) },
                )
                FilterChip(
                    selected = channel == OutpatientBooking.CHANNEL_WEB,
                    onClick = { channel = OutpatientBooking.CHANNEL_WEB },
                    leadingIcon = { Icon(Icons.Filled.Language, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(strings.channelWebLabel) },
                )
            }

            SignaturePadCanvas(
                state = sigState,
                title = strings.signaturePadTitle,
                hint = strings.signaturePadHint,
                clearLabel = strings.clearSignatureAction,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(OfficialSignerRole.DOCTOR, OfficialSignerRole.CONSULTANT).forEach { role ->
                    FilterChip(
                        selected = signerRole == role,
                        onClick = { signerRole = role },
                        label = { Text(role.displayLabel(strings)) },
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(strings.reviewNoteLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (officialEsignConfirmed) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (showConfirmError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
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
                            text = "${signerRole.displayLabel(strings)} — ${strings.officialSignatureSealTitle}",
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
                        checked = officialEsignConfirmed,
                        onCheckedChange = {
                            officialEsignConfirmed = it
                            if (it) showConfirmError = false
                        },
                        modifier = Modifier.testTag("physician_confirm_esign_switch"),
                    )
                }
            }

            if (showConfirmError) {
                Text(
                    text = strings.confirmEsignBeforePrintError,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            OfficialElectronicSignatureBanner(
                documentTitle = "${signerRole.labelEn} E-SIGN",
                referenceId = booking.id,
                compact = true,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        if (!officialEsignConfirmed) {
                            showConfirmError = true
                        } else {
                            val stamped = OfficialSignatureSeal.appendSignatureMetadataNote(
                                baseNotes = note,
                                documentType = "${signerRole.id.uppercase(Locale.ENGLISH)}_REJECT",
                                referenceKey = booking.id,
                                timestamp = OfficialSignatureSeal.currentTimestampFormatted(),
                                hasPatientEsign = true,
                                isEmergency = booking.bookingTier == OutpatientBooking.TIER_EMERGENCY,
                            )
                            onSubmitDecision(
                                false,
                                channel,
                                sigState.exportPngBase64(),
                                signerName,
                                licenseId,
                                stamped,
                            )
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Icon(Icons.Filled.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.rejectEmergencyAction)
                }

                Button(
                    onClick = {
                        val b64 = sigState.exportPngBase64()
                        if (signerName.isBlank() || b64.isBlank()) {
                            onMissingSignature()
                        } else if (!officialEsignConfirmed) {
                            showConfirmError = true
                        } else {
                            val stamped = OfficialSignatureSeal.appendSignatureMetadataNote(
                                baseNotes = note,
                                documentType = "${signerRole.id.uppercase(Locale.ENGLISH)}_SIGN",
                                referenceKey = booking.id,
                                timestamp = OfficialSignatureSeal.currentTimestampFormatted(),
                                hasPatientEsign = true,
                                isEmergency = booking.bookingTier == OutpatientBooking.TIER_EMERGENCY,
                            )
                            onSubmitDecision(true, channel, b64, signerName, licenseId, stamped)
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("submit_physician_esignature_button"),
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.signAndApproveAction)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
