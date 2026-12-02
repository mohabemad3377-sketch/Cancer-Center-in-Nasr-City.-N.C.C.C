package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.AppReleaseConfig
import com.example.data.model.Appointment
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.HealthRecord
import com.example.data.model.OutpatientBooking
import com.example.data.model.PatientMedication
import com.example.data.model.PatientProfile
import com.example.data.model.RegistrationRequest
import com.example.data.model.VitalRecord
import com.example.data.preferences.ClinicThemeMode
import com.example.ui.components.ApkDownloadCard
import com.example.ui.components.AppointmentReminderCard
import com.example.ui.components.LocalColorPrintPreview
import com.example.ui.components.MedicalPdfExportCard
import com.example.ui.components.MyMedicationsSection
import com.example.ui.components.OfficialElectronicSignatureBanner
import com.example.ui.components.QrVerificationDialog
import com.example.ui.components.ThemeModeSelectorCard
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.DigitalColorPrintManager
import com.example.ui.util.MedicalSummaryExportPayload
import com.example.ui.util.PhotoCodec
import com.example.ui.util.QrBarcodeSecurityService
import com.example.ui.util.VerifiedQrDocument
import com.example.ui.viewmodel.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ProfileUpcomingVisitSummary(
    val id: String,
    val title: String,
    val subtitle: String,
    val dateIso: String,
    val timeLabel: String,
    val channelBadge: String,
)

@Composable
fun ProfileScreen(
    userDisplayName: String,
    userEmail: String,
    profileState: UiState<PatientProfile?>,
    vitalsState: UiState<List<VitalRecord>>,
    appointmentsState: UiState<List<Appointment>> = UiState.Success(emptyList()),
    ownOutpatientBookingsState: UiState<List<OutpatientBooking>> = UiState.Success(emptyList()),
    ownCommitteeCasesState: UiState<List<CommitteeCaseBooking>> = UiState.Success(emptyList()),
    healthRecordsState: UiState<List<HealthRecord>> = UiState.Success(emptyList()),
    medicationsState: UiState<List<PatientMedication>> = UiState.Success(emptyList()),
    isSubmitting: Boolean,
    isDeveloperReviewer: Boolean = false,
    pendingApprovalCount: Int = 0,
    ownRegistrationRequest: RegistrationRequest? = null,
    latestAppRelease: AppReleaseConfig? = null,
    pdfExportPayload: MedicalSummaryExportPayload? = null,
    remindersEnabled: Boolean = true,
    scheduledReminderCount: Int = 0,
    fcmToken: String = "",
    themeMode: ClinicThemeMode = ClinicThemeMode.SYSTEM,
    onSelectThemeMode: (ClinicThemeMode) -> Unit = {},
    onToggleReminders: (Boolean) -> Unit = {},
    onToggleLanguage: (ClinicLanguage) -> Unit,
    onOpenHealthRecords: () -> Unit,
    onOpenHealthProfile: () -> Unit,
    onOpenPatientProfile: () -> Unit = {},
    onOpenVisitHistory: () -> Unit = {},
    onOpenAppointments: () -> Unit = {},
    onBookAppointment: () -> Unit = {},
    onOpenDeveloperDashboard: () -> Unit = {},
    onOpenReceptionQr: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onNotifyMessage: (String) -> Unit = {},
    onSaveProfile: (
        fullName: String,
        phone: String,
        age: Int,
        bloodType: String,
        allergies: String,
        conditions: String,
        emergencyContact: String,
        insuranceProvider: String,
        onDone: () -> Unit,
    ) -> Unit,
    onAddRecord: (
        visitDate: String,
        doctorName: String,
        specialty: String,
        diagnosis: String,
        treatmentNotes: String,
        medications: String,
        followUpDate: String,
        onDone: () -> Unit,
    ) -> Unit = { _, _, _, _, _, _, _, onDone -> onDone() },
    onLogVitals: (
        systolic: Int,
        diastolic: Int,
        heartRate: Int,
        weightKg: Double,
        bloodGlucose: Int,
        recordedDate: String,
        note: String,
        onDone: () -> Unit,
    ) -> Unit,
    onDeleteVital: (String) -> Unit,
    onAddMedication: (
        name: String,
        dosage: String,
        frequency: String,
        dosageTimes: List<String>,
        instructions: String,
        remindersEnabled: Boolean,
        onDone: () -> Unit,
    ) -> Unit = { _, _, _, _, _, _, onDone -> onDone() },
    onToggleMedicationReminder: (medicationId: String, enabled: Boolean) -> Unit = { _, _ -> },
    onDeleteMedication: (medicationId: String) -> Unit = {},
    onSignOut: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val printPreview = LocalColorPrintPreview.current

    var showEditProfileSheet by remember { mutableStateOf(false) }
    var showLogVitalsSheet by remember { mutableStateOf(false) }
    var showAddRecordSheet by remember { mutableStateOf(false) }
    var activeQrDocument by remember { mutableStateOf<VerifiedQrDocument?>(null) }

    val profile = (profileState as? UiState.Success)?.data
    val vitalsList = (vitalsState as? UiState.Success)?.data.orEmpty()
    val healthRecords = (healthRecordsState as? UiState.Success)?.data.orEmpty()
    val todayIso = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())
    }
    val upcomingVisits = remember(
        appointmentsState,
        ownOutpatientBookingsState,
        ownCommitteeCasesState,
        todayIso,
        strings,
    ) {
        val doctorAppts = (appointmentsState as? UiState.Success)?.data.orEmpty()
            .filter { it.status == Appointment.STATUS_CONFIRMED && it.appointmentDate >= todayIso }
            .map { appt ->
                ProfileUpcomingVisitSummary(
                    id = "doc_${appt.id}",
                    title = appt.doctorName,
                    subtitle = appt.specialty,
                    dateIso = appt.appointmentDate,
                    timeLabel = appt.appointmentTime,
                    channelBadge = strings.doctorVisitBadge,
                )
            }
        val outpatientVisits = (ownOutpatientBookingsState as? UiState.Success)?.data.orEmpty()
            .filter {
                it.approvalStatus != OutpatientBooking.APPROVAL_CANCELLED &&
                    it.approvalStatus != OutpatientBooking.APPROVAL_REJECTED &&
                    it.appointmentDate >= todayIso
            }
            .map { booking ->
                ProfileUpcomingVisitSummary(
                    id = "outpatient_${booking.id}",
                    title = booking.clinicName,
                    subtitle = booking.doctorName,
                    dateIso = booking.appointmentDate,
                    timeLabel = booking.appointmentTime,
                    channelBadge = strings.outpatientVisitBadge,
                )
            }
        val committeeVisits = (ownCommitteeCasesState as? UiState.Success)?.data.orEmpty()
            .filter {
                it.status != CommitteeCaseBooking.STATUS_CANCELLED &&
                    it.status != CommitteeCaseBooking.STATUS_REVIEWED &&
                    it.committeeDate >= todayIso
            }
            .map { item ->
                ProfileUpcomingVisitSummary(
                    id = "committee_${item.id}",
                    title = item.committeeName,
                    subtitle = item.departmentName,
                    dateIso = item.committeeDate,
                    timeLabel = item.committeeTime,
                    channelBadge = strings.committeeVisitBadge,
                )
            }
        (doctorAppts + outpatientVisits + committeeVisits).sortedBy { it.dateIso }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // User account header card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    val personalBitmap = remember(profile?.personalPhoto) {
                        PhotoCodec.decodeBase64ToImageBitmap(profile?.personalPhoto.orEmpty())
                    }
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (personalBitmap != null) {
                            Image(
                                bitmap = personalBitmap,
                                contentDescription = strings.personalPhotoLabel,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Text(
                                text = (profile?.fullName?.firstOrNull() ?: userDisplayName.firstOrNull() ?: 'P')
                                    .uppercaseChar()
                                    .toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName.ifBlank { "Patient" },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        val displayEmail = profile?.email?.ifBlank { userEmail } ?: userEmail
                        if (displayEmail.isNotBlank()) {
                            Text(
                                text = displayEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (profile?.personalPhotoVerified == true) {
                            Text(
                                text = "✓ ${strings.liveVerifiedBadge}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("sign_out_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = strings.signOut,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Reception Check-In QR & Verified Digital Health QR Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("profile_qr_services_card"),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.receptionCheckInTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = strings.qrBarcodeServiceSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onOpenReceptionQr,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("profile_open_reception_qr_button"),
                        ) {
                            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.receptionCheckInAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                activeQrDocument = QrBarcodeSecurityService.buildPatientHealthCardQr(
                                    profile = profile,
                                    userDisplayName = userDisplayName,
                                    userEmail = userEmail,
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_health_card_qr_button"),
                        ) {
                            Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.viewQrPassAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Dedicated Settings Screen Card (Theme, Language & Biometric Security)
        item {
            Surface(
                onClick = onOpenSettings,
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("profile_open_settings_card"),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = strings.settingsTitle,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.settingsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = strings.settingsSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = strings.settingsTitle,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Language preference card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = strings.languageSettingTitle,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = lang == ClinicLanguage.EN,
                            onClick = { onToggleLanguage(ClinicLanguage.EN) },
                            label = { Text("English") },
                        )
                        FilterChip(
                            selected = lang == ClinicLanguage.AR,
                            onClick = { onToggleLanguage(ClinicLanguage.AR) },
                            label = { Text("العربية") },
                        )
                    }
                }
            }
        }

        // Theme Mode Switcher (System / Light / Dark Mode)
        item {
            ThemeModeSelectorCard(
                themeMode = themeMode,
                onSelectThemeMode = onSelectThemeMode,
            )
        }

        // Patient Health Profile Dedicated Page Card
        item {
            Surface(
                onClick = onOpenHealthProfile,
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("profile_open_health_profile_card"),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Bloodtype,
                                contentDescription = strings.healthProfileTitle,
                                tint = MaterialTheme.colorScheme.onTertiary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.healthProfileTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = strings.healthProfileSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = strings.healthProfileTitle,
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }

        // Developer Review Dashboard & Membership Verification Card
        item {
            Surface(
                onClick = onOpenDeveloperDashboard,
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("profile_developer_dashboard_card"),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = strings.developerDashboardTitle,
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.developerDashboardTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (isDeveloperReviewer) {
                                String.format(
                                    Locale.getDefault(),
                                    strings.pendingApprovalCountFormat,
                                    pendingApprovalCount,
                                )
                            } else {
                                strings.membershipStatusTitle
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!isDeveloperReviewer && ownRegistrationRequest != null) {
                        RegistrationStatusBadge(status = ownRegistrationRequest.status)
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = strings.developerDashboardTitle,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }

        // Past Health Records Shortcut Card
        item {
            Surface(
                onClick = onOpenHealthRecords,
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("profile_open_health_records_card"),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Description,
                                contentDescription = strings.healthRecordsTitle,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.healthRecordsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = strings.healthRecordsSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = strings.healthRecordsTitle,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Upcoming Appointment Summaries Card (Firestore Live)
        item {
            ProfileUpcomingAppointmentsSummaryCard(
                upcomingVisits = upcomingVisits,
                onViewAllVisits = onOpenAppointments,
                onBookAppointment = onBookAppointment,
            )
        }

        // Inline Patient Medical History Summary Card
        item {
            ProfileMedicalHistorySummaryCard(
                records = healthRecords,
                allergies = profile?.allergies.orEmpty(),
                conditions = profile?.conditions.orEmpty(),
                onAddRecordClick = { showAddRecordSheet = true },
                onOpenFullRecords = onOpenHealthRecords,
                onOpenVisitHistory = onOpenVisitHistory,
            )
        }

        // My Medications (Daily Prescribed Medications & Dosage Reminders)
        item {
            MyMedicationsSection(
                medicationsState = medicationsState,
                isSubmitting = isSubmitting,
                onAddMedication = onAddMedication,
                onToggleReminder = onToggleMedicationReminder,
                onDeleteMedication = onDeleteMedication,
                onNotifyMessage = onNotifyMessage,
            )
        }

        // Local PDF Medical Records & Visit History Summary Export
        item {
            val exportPayload = remember(
                pdfExportPayload,
                userDisplayName,
                userEmail,
                profile,
                appointmentsState,
                ownOutpatientBookingsState,
                ownCommitteeCasesState,
                healthRecords,
                vitalsList,
            ) {
                pdfExportPayload ?: MedicalSummaryExportPayload(
                    patientName = userDisplayName,
                    patientEmail = userEmail,
                    profile = profile,
                    appointments = (appointmentsState as? UiState.Success)?.data.orEmpty(),
                    outpatientBookings = (ownOutpatientBookingsState as? UiState.Success)?.data.orEmpty(),
                    committeeCases = (ownCommitteeCasesState as? UiState.Success)?.data.orEmpty(),
                    healthRecords = healthRecords,
                    vitals = vitalsList,
                )
            }
            MedicalPdfExportCard(
                payload = exportPayload,
                onNotifyMessage = onNotifyMessage,
            )
        }

        // FCM + 1-Hour-Before Appointment Reminders Control Card
        item {
            AppointmentReminderCard(
                remindersEnabled = remindersEnabled,
                scheduledCount = scheduledReminderCount,
                fcmToken = fcmToken,
                onToggleReminders = onToggleReminders,
                onNotifyMessage = onNotifyMessage,
            )
        }

        // Real Signed APK Download & Share Card
        item {
            ApkDownloadCard(
                latestCloudRelease = latestAppRelease,
                onNotifyMessage = onNotifyMessage,
            )
        }

        // Patient Health & Contact Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("patient_health_card"),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bloodtype,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                            )
                            Text(
                                text = strings.patientHealthCardTitle,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        TextButton(
                            onClick = { showEditProfileSheet = true },
                            modifier = Modifier.testTag("edit_health_card_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(strings.editHealthCard)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        HealthStatChip(
                            label = strings.bloodTypeLabel,
                            value = profile?.bloodType?.ifBlank { "—" } ?: "—",
                            modifier = Modifier.weight(1f),
                        )
                        HealthStatChip(
                            label = strings.ageLabel,
                            value = if (profile != null && profile.age > 0) "${profile.age}" else "—",
                            modifier = Modifier.weight(1f),
                        )
                        HealthStatChip(
                            label = strings.insuranceLabel,
                            value = profile?.insuranceProvider?.ifBlank { "—" } ?: "—",
                            modifier = Modifier.weight(1.3f),
                        )
                    }

                    Text(
                        text = strings.profileContactDetailsTitle,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    ProfileDetailLine(strings.phoneLabel, profile?.phone.orEmpty())
                    ProfileDetailLine(strings.emailLabel, profile?.email?.ifBlank { userEmail } ?: userEmail)
                    ProfileDetailLine(strings.nationalIdLabel, profile?.nationalId.orEmpty())
                    ProfileDetailLine(strings.allergiesLabel, profile?.allergies.orEmpty())
                    ProfileDetailLine(strings.conditionsLabel, profile?.conditions.orEmpty())
                    ProfileDetailLine(strings.emergencyContactLabel, profile?.emergencyContact.orEmpty())

                    val idFrontBase64 = profile?.idFrontPhoto?.ifBlank { profile.idPhoto }.orEmpty()
                    val idBackBase64 = profile?.idBackPhoto.orEmpty()
                    val idFrontBitmap = remember(idFrontBase64) {
                        PhotoCodec.decodeBase64ToImageBitmap(idFrontBase64)
                    }
                    val idBackBitmap = remember(idBackBase64) {
                        PhotoCodec.decodeBase64ToImageBitmap(idBackBase64)
                    }
                    if (idFrontBitmap != null || idBackBitmap != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (idFrontBitmap != null) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = strings.idFrontPhotoLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Image(
                                        bitmap = idFrontBitmap,
                                        contentDescription = strings.idFrontPhotoLabel,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(110.dp)
                                            .clip(RoundedCornerShape(14.dp)),
                                    )
                                }
                            }
                            if (idBackBitmap != null) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = strings.idBackPhotoLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Image(
                                        bitmap = idBackBitmap,
                                        contentDescription = strings.idBackPhotoLabel,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(110.dp)
                                            .clip(RoundedCornerShape(14.dp)),
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onOpenPatientProfile,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_patient_profile_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MedicalInformation,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.openBasicMedicalProfileAction,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenHealthProfile,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_health_profile_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bloodtype,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.openHealthProfileAction,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Vitals Tracker Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MonitorHeart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = strings.vitalsTrackerTitle,
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                Button(
                    onClick = { showLogVitalsSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("log_vitals_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(strings.logVitalsAction)
                }
            }
        }

        if (vitalsList.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                ) {
                    Text(
                        text = strings.noVitalsYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp),
                    )
                }
            }
        } else {
            items(vitalsList, key = { it.id }) { vital ->
                VitalRecordCard(
                    vital = vital,
                    onDelete = { onDeleteVital(vital.id) },
                )
            }
        }

        item {
            OfficialElectronicSignatureBanner(
                documentTitle = strings.myProfileTitle,
                referenceId = profile?.nationalId?.ifBlank { userEmail } ?: userEmail,
            )
        }
    }

    if (showEditProfileSheet) {
        EditHealthCardSheet(
            initialProfile = profile,
            defaultName = userDisplayName,
            isSubmitting = isSubmitting,
            onDismiss = { showEditProfileSheet = false },
            onSave = { fullName, phone, age, bloodType, allergies, conditions, emergency, insurance ->
                onSaveProfile(
                    fullName,
                    phone,
                    age,
                    bloodType,
                    allergies,
                    conditions,
                    emergency,
                    insurance,
                ) {
                    showEditProfileSheet = false
                }
            },
        )
    }

    if (showLogVitalsSheet) {
        LogVitalsSheet(
            isSubmitting = isSubmitting,
            onDismiss = { showLogVitalsSheet = false },
            onSave = { sys, dia, hr, weight, glucose, date, note ->
                onLogVitals(sys, dia, hr, weight, glucose, date, note) {
                    showLogVitalsSheet = false
                }
            },
        )
    }

    if (showAddRecordSheet) {
        ProfileAddHealthRecordSheet(
            isSubmitting = isSubmitting,
            onDismiss = { showAddRecordSheet = false },
            onSave = { visitDate, doctorName, specialty, diagnosis, treatmentNotes, medications, followUpDate ->
                onAddRecord(
                    visitDate,
                    doctorName,
                    specialty,
                    diagnosis,
                    treatmentNotes,
                    medications,
                    followUpDate,
                ) {
                    showAddRecordSheet = false
                }
            },
        )
    }

    activeQrDocument?.let { qrDoc ->
        QrVerificationDialog(
            document = qrDoc,
            onDismiss = { activeQrDocument = null },
            onPrintDocument = {
                val payload = pdfExportPayload ?: MedicalSummaryExportPayload(
                    patientName = userDisplayName,
                    patientEmail = userEmail,
                    profile = profile,
                    appointments = (appointmentsState as? UiState.Success)?.data.orEmpty(),
                    outpatientBookings = (ownOutpatientBookingsState as? UiState.Success)?.data.orEmpty(),
                    committeeCases = (ownCommitteeCasesState as? UiState.Success)?.data.orEmpty(),
                    healthRecords = healthRecords,
                    vitals = vitalsList,
                )
                if (printPreview != null) {
                    printPreview.previewMedicalSummary(payload)
                } else {
                    val launched = DigitalColorPrintManager.printMedicalSummary(
                        context = context,
                        payload = payload,
                    )
                    onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                }
            },
            onNotifyMessage = onNotifyMessage,
        )
    }
}

@Composable
private fun ProfileUpcomingAppointmentsSummaryCard(
    upcomingVisits: List<ProfileUpcomingVisitSummary>,
    onViewAllVisits: () -> Unit,
    onBookAppointment: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("profile_upcoming_appointments_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column {
                        Text(
                            text = strings.profileUpcomingSummaryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = String.format(
                                Locale.getDefault(),
                                strings.profileUpcomingCountFormat,
                                upcomingVisits.size,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                TextButton(
                    onClick = onViewAllVisits,
                    modifier = Modifier.testTag("profile_view_all_visits_button"),
                ) {
                    Text(strings.viewAllVisitsAction)
                }
            }

            if (upcomingVisits.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = strings.noUpcomingTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        Button(
                            onClick = onBookAppointment,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("profile_book_appointment_button"),
                        ) {
                            Text(strings.bookVisitAction)
                        }
                    }
                }
            } else {
                upcomingVisits.take(3).forEach { visit ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_upcoming_item_${visit.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = visit.channelBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = visit.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (visit.subtitle.isNotBlank()) {
                                    Text(
                                        text = visit.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = visit.dateIso,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccessTime,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = visit.timeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMedicalHistorySummaryCard(
    records: List<HealthRecord>,
    allergies: String,
    conditions: String,
    onAddRecordClick: () -> Unit,
    onOpenFullRecords: () -> Unit,
    onOpenVisitHistory: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("profile_medical_history_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    Column {
                        Text(
                            text = strings.profileMedicalHistoryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = String.format(
                                Locale.getDefault(),
                                strings.profileMedicalHistoryCountFormat,
                                records.size,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                TextButton(
                    onClick = onOpenFullRecords,
                    modifier = Modifier.testTag("profile_manage_records_button"),
                ) {
                    Text(strings.manageRecordsAction)
                }
            }

            ProfileDetailLine(
                label = strings.conditionsLabel,
                value = conditions.ifBlank { strings.noConditionsRecorded },
            )
            ProfileDetailLine(
                label = strings.allergiesLabel,
                value = allergies.ifBlank { strings.noAllergiesRecorded },
            )

            if (records.isEmpty()) {
                Text(
                    text = strings.emptyRecordsBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                records.take(2).forEach { record ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = record.diagnosis,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = record.visitDate,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "${record.doctorName} • ${record.treatmentNotes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onAddRecordClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_add_record_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addMedicalRecordAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenVisitHistory,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_open_visit_history_button"),
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.openVisitHistoryAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun HealthStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ProfileDetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value.ifBlank { "—" },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun VitalRecordCard(
    vital: VitalRecord,
    onDelete: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = vital.recordedDate,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = strings.deleteRecordAction,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HealthStatChip(
                    label = strings.bloodPressureLabel,
                    value = "${vital.systolic}/${vital.diastolic}",
                    modifier = Modifier.weight(1f),
                )
                HealthStatChip(
                    label = strings.heartRateLabel,
                    value = "${vital.heartRate}",
                    modifier = Modifier.weight(1f),
                )
                HealthStatChip(
                    label = strings.glucoseLabel,
                    value = "${vital.bloodGlucose}",
                    modifier = Modifier.weight(1f),
                )
            }
            if (vital.note.isNotBlank()) {
                Text(
                    text = vital.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditHealthCardSheet(
    initialProfile: PatientProfile?,
    defaultName: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, String, String, String, String, String) -> Unit,
) {
    val strings = LocalClinicStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val bloodTypes = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-")

    var fullName by remember { mutableStateOf(initialProfile?.fullName?.ifBlank { defaultName } ?: defaultName) }
    var phone by remember { mutableStateOf(initialProfile?.phone ?: "") }
    var ageText by remember { mutableStateOf((initialProfile?.age ?: 30L).toString()) }
    var bloodType by remember { mutableStateOf(initialProfile?.bloodType?.ifBlank { "O+" } ?: "O+") }
    var allergies by remember { mutableStateOf(initialProfile?.allergies ?: "") }
    var conditions by remember { mutableStateOf(initialProfile?.conditions ?: "") }
    var emergency by remember { mutableStateOf(initialProfile?.emergencyContact ?: "") }
    var insurance by remember { mutableStateOf(initialProfile?.insuranceProvider ?: "") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(strings.patientHealthCardTitle, style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField(
                value = fullName,
                onValueChange = { if (it.length <= 100) fullName = it },
                label = { Text(strings.fullNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 35) phone = it },
                    label = { Text(strings.phoneLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.weight(1.4f),
                )
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { if (it.length <= 3) ageText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(strings.ageLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.8f),
                )
            }

            Text(strings.bloodTypeLabel, style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                bloodTypes.forEach { bt ->
                    FilterChip(
                        selected = bloodType == bt,
                        onClick = { bloodType = bt },
                        label = { Text(bt) },
                    )
                }
            }

            OutlinedTextField(
                value = allergies,
                onValueChange = { if (it.length <= 350) allergies = it },
                label = { Text(strings.allergiesLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = conditions,
                onValueChange = { if (it.length <= 350) conditions = it },
                label = { Text(strings.conditionsLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = emergency,
                onValueChange = { if (it.length <= 150) emergency = it },
                label = { Text(strings.emergencyContactLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = insurance,
                onValueChange = { if (it.length <= 100) insurance = it },
                label = { Text(strings.insuranceLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        onSave(
                            fullName.ifBlank { "Patient" },
                            phone,
                            ageText.toIntOrNull()?.coerceIn(0, 130) ?: 30,
                            bloodType,
                            allergies,
                            conditions,
                            emergency,
                            insurance,
                        )
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("save_health_card_button"),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(strings.saveChanges)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogVitalsSheet(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, Double, Int, String, String) -> Unit,
) {
    val strings = LocalClinicStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val todayLabel = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())
    }

    var systolic by remember { mutableStateOf("120") }
    var diastolic by remember { mutableStateOf("80") }
    var heartRate by remember { mutableStateOf("72") }
    var weight by remember { mutableStateOf("70") }
    var glucose by remember { mutableStateOf("95") }
    var note by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(strings.logVitalsAction, style = MaterialTheme.typography.headlineSmall)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = systolic,
                    onValueChange = { systolic = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text(strings.systolicLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = diastolic,
                    onValueChange = { diastolic = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text(strings.diastolicLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = heartRate,
                    onValueChange = { heartRate = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text(strings.heartRateLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = glucose,
                    onValueChange = { glucose = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text(strings.glucoseLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it.take(5) },
                label = { Text(strings.weightLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 180) note = it },
                label = { Text(strings.notesLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        onSave(
                            (systolic.toIntOrNull() ?: 120).coerceIn(40, 300),
                            (diastolic.toIntOrNull() ?: 80).coerceIn(20, 200),
                            (heartRate.toIntOrNull() ?: 72).coerceIn(20, 260),
                            (weight.toDoubleOrNull() ?: 70.0).coerceIn(1.0, 400.0),
                            (glucose.toIntOrNull() ?: 95).coerceIn(20, 800),
                            todayLabel,
                            note,
                        )
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("save_vitals_button"),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(strings.saveChanges)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileAddHealthRecordSheet(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        visitDate: String,
        doctorName: String,
        specialty: String,
        diagnosis: String,
        treatmentNotes: String,
        medications: String,
        followUpDate: String,
    ) -> Unit,
) {
    val strings = LocalClinicStrings.current
    val lang = LocalClinicLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val todayIso = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())
    }
    val defaultDoc = remember(lang) { ClinicCatalog.doctors.first() }

    var visitDate by remember { mutableStateOf(todayIso) }
    var doctorName by remember {
        mutableStateOf(if (lang == ClinicLanguage.AR) defaultDoc.nameAr else defaultDoc.nameEn)
    }
    var specialty by remember {
        mutableStateOf(if (lang == ClinicLanguage.AR) defaultDoc.specialtyAr else defaultDoc.specialtyEn)
    }
    var diagnosis by remember { mutableStateOf("") }
    var treatmentNotes by remember { mutableStateOf("") }
    var medications by remember { mutableStateOf("") }
    var followUpDate by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.newHealthRecordTitle,
                style = MaterialTheme.typography.headlineSmall,
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ClinicCatalog.doctors, key = { it.id }) { doc ->
                    val docDisplay = if (lang == ClinicLanguage.AR) doc.nameAr else doc.nameEn
                    val specDisplay = if (lang == ClinicLanguage.AR) doc.specialtyAr else doc.specialtyEn
                    FilterChip(
                        selected = doctorName == docDisplay,
                        onClick = {
                            doctorName = docDisplay
                            specialty = specDisplay
                        },
                        label = { Text(docDisplay) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }

            OutlinedTextField(
                value = visitDate,
                onValueChange = { if (it.length <= 20) visitDate = it },
                label = { Text(strings.visitDateLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = doctorName,
                onValueChange = { if (it.length <= 120) doctorName = it },
                label = { Text(strings.doctorNameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = specialty,
                onValueChange = { if (it.length <= 80) specialty = it },
                label = { Text(strings.specialtyLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = diagnosis,
                onValueChange = {
                    if (it.length <= 250) {
                        diagnosis = it
                        validationError = null
                    }
                },
                label = { Text(strings.diagnosisLabel) },
                placeholder = { Text(strings.diagnosisPlaceholder) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_record_diagnosis_input"),
            )
            OutlinedTextField(
                value = treatmentNotes,
                onValueChange = {
                    if (it.length <= 1000) {
                        treatmentNotes = it
                        validationError = null
                    }
                },
                label = { Text(strings.treatmentNotesLabel) },
                placeholder = { Text(strings.treatmentNotesPlaceholder) },
                minLines = 3,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_record_treatment_input"),
            )
            OutlinedTextField(
                value = medications,
                onValueChange = { if (it.length <= 400) medications = it },
                label = { Text(strings.medicationsLabel) },
                placeholder = { Text(strings.medicationsPlaceholder) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = followUpDate,
                onValueChange = { if (it.length <= 20) followUpDate = it },
                label = { Text(strings.followUpDateLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        if (visitDate.isBlank() || doctorName.isBlank() || diagnosis.isBlank() || treatmentNotes.isBlank()) {
                            validationError = strings.recordValidationMsg
                        } else {
                            onSave(
                                visitDate,
                                doctorName,
                                specialty,
                                diagnosis,
                                treatmentNotes,
                                medications,
                                followUpDate,
                            )
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("profile_save_health_record_button"),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(strings.saveChanges)
                    }
                }
            }
        }
    }
}

