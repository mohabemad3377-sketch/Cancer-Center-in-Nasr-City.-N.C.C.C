package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.Appointment
import com.example.data.model.Doctor
import com.example.data.model.RegistrationRequest
import com.example.data.preferences.ClinicThemeMode
import com.example.data.preferences.LanguagePreferences
import com.example.data.repository.ClinicRepository
import com.example.notifications.AppointmentReminderScheduler
import com.example.notifications.MedicationReminderScheduler
import com.example.notifications.NotificationHelper
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.PendingRegistrationData
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutUser
import com.example.ui.components.BookingBottomSheet
import com.example.ui.components.ClinicGlobalTopBar
import com.example.ui.components.ColorPrintPreviewDialog
import com.example.ui.components.LocalColorPrintPreview
import com.example.ui.components.OfficialElectronicSignatureBanner
import com.example.ui.components.rememberColorPrintPreviewController
import com.example.ui.localization.ArabicStrings
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.EnglishStrings
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.screens.AppointmentsScreen
import com.example.ui.screens.AvailableOncologistsScreen
import com.example.ui.screens.BookAppointmentScreen
import com.example.ui.screens.DeveloperDashboardScreen
import com.example.ui.screens.DoctorsScreen
import com.example.ui.screens.HealthRecordsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MedicalCommitteeScreen
import com.example.ui.screens.OutpatientClinicsScreen
import com.example.ui.screens.PatientHealthProfileScreen
import com.example.ui.screens.PatientProfileScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReceptionCheckInQrScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VisitHistoryScreen
import com.example.ui.security.BiometricProtectedGate
import com.example.ui.theme.CareClinicTheme
import com.example.ui.util.MedicalSummaryExportPayload
import com.example.ui.util.OfficialSignerRole
import com.example.ui.viewmodel.ClinicEvent
import com.example.ui.viewmodel.ClinicViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

object ClinicRoutes {
    const val HOME = "home"
    const val DOCTORS = "doctors"
    const val APPOINTMENTS = "appointments"
    const val RECORDS = "records"
    const val PROFILE = "profile"
    const val BOOK_APPOINTMENT = "book_appointment"
    const val HEALTH_PROFILE = "health_profile"
    const val DEVELOPER_DASHBOARD = "developer_dashboard"
    const val AVAILABLE_ONCOLOGISTS = "available_oncologists"
    const val OUTPATIENT_CLINICS = "outpatient_clinics"
    const val MEDICAL_COMMITTEE = "medical_committee"
    const val RECEPTION_QR = "reception_qr"
    const val VISIT_HISTORY = "visit_history"
    const val PATIENT_PROFILE = "patient_profile"
    const val SETTINGS = "settings"
}

private data class ClinicNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CareClinicApp()
        }
    }
}

@Composable
fun CareClinicApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val languagePrefs = remember(context) { LanguagePreferences(context.applicationContext) }
    val initialLang = remember {
        if (Locale.getDefault().language == "ar") ClinicLanguage.AR else ClinicLanguage.EN
    }
    val currentLanguage by languagePrefs.languageFlow.collectAsStateWithLifecycle(
        initialValue = initialLang
    )
    val currentThemeMode by languagePrefs.themeModeFlow.collectAsStateWithLifecycle(
        initialValue = ClinicThemeMode.SYSTEM
    )
    val biometricLockEnabled by languagePrefs.biometricLockEnabledFlow.collectAsStateWithLifecycle(
        initialValue = true
    )
    val strings = if (currentLanguage == ClinicLanguage.AR) ArabicStrings else EnglishStrings
    val layoutDirection = if (currentLanguage == ClinicLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var pendingRegistration by remember { mutableStateOf<PendingRegistrationData?>(null) }

    val onToggleLanguage: (ClinicLanguage) -> Unit = { lang ->
        scope.launch { languagePrefs.setLanguage(lang) }
    }
    val onToggleThemeMode: (ClinicThemeMode) -> Unit = { mode ->
        scope.launch { languagePrefs.setThemeMode(mode) }
    }
    val onToggleBiometricLock: (Boolean) -> Unit = { enabled ->
        scope.launch { languagePrefs.setBiometricLockEnabled(enabled) }
    }

    CareClinicTheme(themeMode = currentThemeMode) {
        CompositionLocalProvider(
            LocalClinicStrings provides strings,
            LocalClinicLanguage provides currentLanguage,
            LocalLayoutDirection provides layoutDirection,
        ) {
            val user = currentUser
            if (user == null) {
                AuthScreen(
                    themeMode = currentThemeMode,
                    onToggleThemeMode = onToggleThemeMode,
                    onToggleLanguage = onToggleLanguage,
                    onPendingRegistration = { pendingRegistration = it },
                    onAuthSuccess = {},
                )
            } else {
                key(user.uid) {
                    ClinicAuthenticatedShell(
                        currentUserId = user.uid,
                        userDisplayName = user.displayName.orEmpty(),
                        userEmail = user.email.orEmpty(),
                        pendingRegistration = pendingRegistration,
                        themeMode = currentThemeMode,
                        biometricLockEnabled = biometricLockEnabled,
                        onToggleThemeMode = onToggleThemeMode,
                        onToggleBiometricLock = onToggleBiometricLock,
                        onConsumePendingRegistration = { pendingRegistration = null },
                        onToggleLanguage = onToggleLanguage,
                    )
                }
            }
        }
    }
}

@Composable
private fun ClinicAuthenticatedShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    pendingRegistration: PendingRegistrationData?,
    themeMode: ClinicThemeMode,
    biometricLockEnabled: Boolean,
    onToggleThemeMode: (ClinicThemeMode) -> Unit,
    onToggleBiometricLock: (Boolean) -> Unit,
    onConsumePendingRegistration: () -> Unit,
    onToggleLanguage: (ClinicLanguage) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val strings = LocalClinicStrings.current
    var isMedicalVaultUnlocked by remember(currentUserId) { mutableStateOf(false) }

    val viewModel: ClinicViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ClinicViewModel(
                    repository = ClinicRepository(db),
                    currentUserId = currentUserId,
                )
            }
        },
    )

    val appointmentsState by viewModel.appointmentsState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val vitalsState by viewModel.vitalsState.collectAsStateWithLifecycle()
    val healthRecordsState by viewModel.healthRecordsState.collectAsStateWithLifecycle()
    val medicationsState by viewModel.medicationsState.collectAsStateWithLifecycle()
    val documentSignaturesState by viewModel.documentSignaturesState.collectAsStateWithLifecycle()
    val ownRegistrationRequestState by viewModel.ownRegistrationRequestState.collectAsStateWithLifecycle()
    val isDeveloperReviewer by viewModel.isDeveloperReviewer.collectAsStateWithLifecycle()
    val allRegistrationRequestsState by viewModel.allRegistrationRequestsState.collectAsStateWithLifecycle()
    val doctorSchedules by viewModel.doctorSchedules.collectAsStateWithLifecycle()
    val oncologistSelectedDate by viewModel.oncologistSelectedDate.collectAsStateWithLifecycle()
    val oncologistSchedulesForDate by viewModel.oncologistSchedulesForDate.collectAsStateWithLifecycle()
    val clinicSelectedDate by viewModel.clinicSelectedDate.collectAsStateWithLifecycle()
    val clinicSchedulesForDate by viewModel.clinicSchedulesForDate.collectAsStateWithLifecycle()
    val ownOutpatientBookingsState by viewModel.ownOutpatientBookingsState.collectAsStateWithLifecycle()
    val allOutpatientBookingsState by viewModel.allOutpatientBookingsState.collectAsStateWithLifecycle()
    val isTreatingPhysician by viewModel.isTreatingPhysician.collectAsStateWithLifecycle()
    val committeeSelectedDate by viewModel.committeeSelectedDate.collectAsStateWithLifecycle()
    val committeeSchedulesForDate by viewModel.committeeSchedulesForDate.collectAsStateWithLifecycle()
    val ownCommitteeCasesState by viewModel.ownCommitteeCasesState.collectAsStateWithLifecycle()
    val allCommitteeCasesState by viewModel.allCommitteeCasesState.collectAsStateWithLifecycle()
    val latestAppRelease by viewModel.latestAppReleaseState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    var remindersEnabled by remember { mutableStateOf(true) }
    var fcmToken by remember { mutableStateOf("") }
    var scheduledReminderCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(currentUserId) {
        val (enabledPref, cachedToken) = withContext(Dispatchers.IO) {
            NotificationHelper.ensureChannel(context)
            NotificationHelper.isRemindersEnabled(context) to NotificationHelper.getCachedFcmToken(context)
        }
        remindersEnabled = enabledPref
        if (cachedToken.isNotBlank()) {
            fcmToken = cachedToken
        }
        val syncedToken = withContext(Dispatchers.IO) {
            NotificationHelper.syncFcmRegistration(context, currentUserId)
        }
        if (syncedToken.isNotBlank()) {
            fcmToken = syncedToken
        }
    }

    LaunchedEffect(
        appointmentsState,
        ownOutpatientBookingsState,
        ownCommitteeCasesState,
        remindersEnabled,
    ) {
        val hasLoadedAny = appointmentsState is UiState.Success ||
            ownOutpatientBookingsState is UiState.Success ||
            ownCommitteeCasesState is UiState.Success
        if (!hasLoadedAny && remindersEnabled) return@LaunchedEffect
        val docList = (appointmentsState as? UiState.Success)?.data.orEmpty()
        val clinicList = (ownOutpatientBookingsState as? UiState.Success)?.data.orEmpty()
        val boardList = (ownCommitteeCasesState as? UiState.Success)?.data.orEmpty()
        scheduledReminderCount = withContext(Dispatchers.IO) {
            AppointmentReminderScheduler.syncUpcomingOneHourReminders(
                context = context,
                enabled = remindersEnabled,
                appointments = docList,
                outpatientBookings = clinicList,
                committeeCases = boardList,
            )
        }
    }

    LaunchedEffect(medicationsState, remindersEnabled) {
        if (medicationsState !is UiState.Success && remindersEnabled) return@LaunchedEffect
        val meds = (medicationsState as? UiState.Success)?.data.orEmpty()
        withContext(Dispatchers.IO) {
            MedicationReminderScheduler.syncMedicationReminders(
                context = context,
                medications = meds,
                globalEnabled = remindersEnabled,
            )
        }
    }

    val onToggleReminders: (Boolean) -> Unit = { enabled ->
        remindersEnabled = enabled
        scope.launch(Dispatchers.IO) {
            NotificationHelper.setRemindersEnabled(context, enabled)
        }
    }

    val pdfExportPayload = remember(
        userDisplayName,
        userEmail,
        profileState,
        appointmentsState,
        ownOutpatientBookingsState,
        ownCommitteeCasesState,
        healthRecordsState,
        vitalsState,
    ) {
        MedicalSummaryExportPayload(
            patientName = userDisplayName,
            patientEmail = userEmail,
            profile = (profileState as? UiState.Success)?.data,
            appointments = (appointmentsState as? UiState.Success)?.data.orEmpty(),
            outpatientBookings = (ownOutpatientBookingsState as? UiState.Success)?.data.orEmpty(),
            committeeCases = (ownCommitteeCasesState as? UiState.Success)?.data.orEmpty(),
            healthRecords = (healthRecordsState as? UiState.Success)?.data.orEmpty(),
            vitals = (vitalsState as? UiState.Success)?.data.orEmpty(),
        )
    }

    LaunchedEffect(pendingRegistration, currentUserId) {
        val pending = pendingRegistration
        if (pending != null) {
            onConsumePendingRegistration()
            viewModel.savePatientProfile(
                fullName = pending.fullName,
                phone = pending.phone,
                age = pending.age,
                bloodType = pending.bloodType,
                allergies = "",
                conditions = "",
                emergencyContact = "",
                insuranceProvider = pending.insuranceProvider,
                email = pending.email,
                nationalId = pending.nationalId,
                personalPhoto = pending.personalPhotoBase64,
                idFrontPhoto = pending.idFrontPhotoBase64,
                idBackPhoto = pending.idBackPhotoBase64,
                personalPhotoVerified = pending.personalPhotoVerified,
                personalPhotoVerificationMethod = pending.personalPhotoVerificationMethod,
                personalPhotoCapturedAt = pending.personalPhotoCapturedAt,
                successMessage = strings.profileSavedMsg,
                onComplete = {
                    viewModel.submitRegistrationRequest(
                        fullName = pending.fullName,
                        phone = pending.phone,
                        email = pending.email,
                        nationalId = pending.nationalId,
                        age = pending.age,
                        bloodType = pending.bloodType,
                        insuranceProvider = pending.insuranceProvider,
                        personalPhoto = pending.personalPhotoBase64,
                        idFrontPhoto = pending.idFrontPhotoBase64,
                        idBackPhoto = pending.idBackPhotoBase64,
                        personalPhotoVerified = pending.personalPhotoVerified,
                        personalPhotoVerificationMethod = pending.personalPhotoVerificationMethod,
                        personalPhotoCapturedAt = pending.personalPhotoCapturedAt,
                        successMessage = strings.requestSubmittedMsg,
                    )
                },
            )
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ClinicEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ClinicRoutes.HOME

    var selectedDepartmentId by remember { mutableStateOf<String?>(null) }
    var bookingInitialDeptId by remember { mutableStateOf<String?>(null) }
    var bookingInitialDoctorId by remember { mutableStateOf<String?>(null) }
    var bookingDoctor by remember { mutableStateOf<Doctor?>(null) }
    var bookingInitialDate by remember { mutableStateOf<String?>(null) }
    var bookingInitialTime by remember { mutableStateOf<String?>(null) }
    var editingAppointment by remember { mutableStateOf<Appointment?>(null) }

    val navItems = listOf(
        ClinicNavItem(ClinicRoutes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
        ClinicNavItem(ClinicRoutes.DOCTORS, strings.navDoctors, Icons.Filled.MedicalServices, Icons.Outlined.MedicalServices),
        ClinicNavItem(ClinicRoutes.APPOINTMENTS, strings.navAppointments, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
        ClinicNavItem(ClinicRoutes.RECORDS, strings.navRecords, Icons.Filled.Description, Icons.Outlined.Description),
        ClinicNavItem(ClinicRoutes.PROFILE, strings.navProfile, Icons.Filled.Badge, Icons.Outlined.Badge),
    )

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val resolvedSignerName = (profileState as? UiState.Success)?.data?.fullName
        ?.ifBlank { userDisplayName }
        ?: userDisplayName
    val activeUserRole = when {
        isDeveloperReviewer -> OfficialSignerRole.ADMIN
        isTreatingPhysician -> OfficialSignerRole.DOCTOR
        else -> OfficialSignerRole.PATIENT_USER
    }
    val printPreviewController = rememberColorPrintPreviewController(
        defaultSignerName = resolvedSignerName,
        defaultRole = activeUserRole,
        onNotifyMessage = { msg ->
            scope.launch { snackbarHostState.showSnackbar(msg) }
        },
    )

    CompositionLocalProvider(LocalColorPrintPreview provides printPreviewController) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 640.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OfficialElectronicSignatureBanner(
                            documentTitle = currentRoute.replace('_', ' ').uppercase(Locale.ENGLISH),
                            referenceId = currentUserId,
                            compact = true,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                        NavigationBar(
                            modifier = Modifier.navigationBarsPadding(),
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label,
                                        )
                                    },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${item.route}"),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label,
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_rail_${item.route}"),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    ClinicGlobalTopBar(
                        themeMode = themeMode,
                        activeRole = activeUserRole,
                        onToggleThemeMode = onToggleThemeMode,
                        onToggleLanguage = onToggleLanguage,
                        onOpenSettings = {
                            if (currentRoute != ClinicRoutes.SETTINGS) {
                                navController.navigate(ClinicRoutes.SETTINGS)
                            }
                        },
                    )
                    NavHost(
                        navController = navController,
                        startDestination = ClinicRoutes.HOME,
                        modifier = Modifier.weight(1f),
                    ) {
                        composable(ClinicRoutes.HOME) {
                            val ownReq = (ownRegistrationRequestState as? UiState.Success)?.data
                            HomeScreen(
                                patientName = userDisplayName,
                                appointmentsState = appointmentsState,
                                ownOutpatientBookingsState = ownOutpatientBookingsState,
                                ownCommitteeCasesState = ownCommitteeCasesState,
                                doctorSchedules = doctorSchedules,
                                ownRegistrationRequest = ownReq,
                                isDeveloperReviewer = isDeveloperReviewer,
                                latestAppRelease = latestAppRelease,
                                themeMode = themeMode,
                                onToggleThemeMode = onToggleThemeMode,
                                onToggleLanguage = onToggleLanguage,
                            onNavigateToDoctors = { deptId ->
                                selectedDepartmentId = deptId
                                navigateToTab(ClinicRoutes.DOCTORS)
                            },
                            onNavigateToVisits = { navigateToTab(ClinicRoutes.APPOINTMENTS) },
                            onNavigateToProfile = { navigateToTab(ClinicRoutes.PROFILE) },
                            onOpenBookingForm = {
                                bookingInitialDeptId = null
                                bookingInitialDoctorId = null
                                navController.navigate(ClinicRoutes.BOOK_APPOINTMENT)
                            },
                            onBookService = { deptId ->
                                bookingInitialDeptId = deptId
                                bookingInitialDoctorId = null
                                navController.navigate(ClinicRoutes.BOOK_APPOINTMENT)
                            },
                            onOpenDeveloperDashboard = {
                                navController.navigate(ClinicRoutes.DEVELOPER_DASHBOARD)
                            },
                            onOpenAvailableOncologists = {
                                navController.navigate(ClinicRoutes.AVAILABLE_ONCOLOGISTS)
                            },
                            onOpenOutpatientClinics = {
                                navController.navigate(ClinicRoutes.OUTPATIENT_CLINICS)
                            },
                            onOpenMedicalCommittee = {
                                navController.navigate(ClinicRoutes.MEDICAL_COMMITTEE)
                            },
                            onOpenReceptionQr = {
                                navController.navigate(ClinicRoutes.RECEPTION_QR)
                            },
                            onNotifyMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                            onBookDoctor = { doc ->
                                editingAppointment = null
                                bookingInitialDate = null
                                bookingInitialTime = null
                                bookingDoctor = doc
                            },
                        )
                    }
                    composable(ClinicRoutes.DOCTORS) {
                        val currentLang = LocalClinicLanguage.current
                        DoctorsScreen(
                            selectedDepartmentId = selectedDepartmentId,
                            doctorSchedules = doctorSchedules,
                            appointments = (appointmentsState as? UiState.Success)?.data.orEmpty(),
                            isSubmitting = isSubmitting,
                            onSelectDepartment = { selectedDepartmentId = it },
                            onWatchDoctorSchedule = { viewModel.watchDoctorSchedule(it) },
                            onOpenAvailableOncologists = {
                                navController.navigate(ClinicRoutes.AVAILABLE_ONCOLOGISTS)
                            },
                            onOpenOutpatientClinics = {
                                navController.navigate(ClinicRoutes.OUTPATIENT_CLINICS)
                            },
                            onOpenMedicalCommittee = {
                                navController.navigate(ClinicRoutes.MEDICAL_COMMITTEE)
                            },
                            onPreBookDoctor = { doc ->
                                editingAppointment = null
                                bookingInitialDate = null
                                bookingInitialTime = null
                                bookingDoctor = doc
                            },
                            onConfirmCalendarBooking = { chosenDoctor, date, time, visitType, reason, notes ->
                                val doctorName = if (currentLang == ClinicLanguage.AR) chosenDoctor.nameAr else chosenDoctor.nameEn
                                val specialty = if (currentLang == ClinicLanguage.AR) chosenDoctor.specialtyAr else chosenDoctor.specialtyEn
                                viewModel.bookAppointment(
                                    doctorId = chosenDoctor.id,
                                    doctorName = doctorName,
                                    specialty = specialty,
                                    appointmentDate = date,
                                    appointmentTime = time,
                                    visitType = visitType,
                                    reason = reason,
                                    notes = notes,
                                    feeUsd = chosenDoctor.feeUsd,
                                    successMessage = strings.bookingSuccessMsg,
                                    carryoverMessageFormatter = { bookedDate, queueNumber ->
                                        String.format(
                                            Locale.getDefault(),
                                            strings.carryoverBookingMsgFormat,
                                            bookedDate,
                                            queueNumber.toInt(),
                                        )
                                    },
                                    queueMessageFormatter = { bookedDate, queueNumber ->
                                        String.format(
                                            Locale.getDefault(),
                                            strings.confirmedWithQueueMsgFormat,
                                            bookedDate,
                                            queueNumber.toInt(),
                                        )
                                    },
                                    onComplete = { navigateToTab(ClinicRoutes.APPOINTMENTS) },
                                )
                            },
                        )
                    }
                    composable(ClinicRoutes.APPOINTMENTS) {
                        val resolvedPatientName = (profileState as? UiState.Success)?.data?.fullName
                            ?.ifBlank { userDisplayName }
                            ?: userDisplayName
                        AppointmentsScreen(
                            appointmentsState = appointmentsState,
                            ownOutpatientBookingsState = ownOutpatientBookingsState,
                            ownCommitteeCasesState = ownCommitteeCasesState,
                            patientName = resolvedPatientName,
                            onReschedule = { appt ->
                                val matchedDoc = ClinicCatalog.doctors.find { it.id == appt.doctorId }
                                    ?: ClinicCatalog.doctors.first()
                                editingAppointment = appt
                                bookingDoctor = matchedDoc
                            },
                            onMarkCompleted = { appt ->
                                viewModel.updateAppointmentStatus(appt.id, Appointment.STATUS_COMPLETED)
                            },
                            onCancelAppointment = { appt ->
                                viewModel.updateAppointmentStatus(appt.id, Appointment.STATUS_CANCELLED)
                            },
                            onDeleteAppointment = { appt ->
                                viewModel.deleteAppointment(appt.id)
                            },
                            onBookNewClick = {
                                bookingInitialDeptId = null
                                bookingInitialDoctorId = null
                                navController.navigate(ClinicRoutes.BOOK_APPOINTMENT)
                            },
                            onBookAgain = { appt ->
                                val matchedDoc = ClinicCatalog.doctors.find { it.id == appt.doctorId }
                                bookingInitialDeptId = matchedDoc?.specialtyId
                                bookingInitialDoctorId = matchedDoc?.id
                                navController.navigate(ClinicRoutes.BOOK_APPOINTMENT)
                            },
                            onCancelOutpatientBooking = { booking ->
                                viewModel.cancelOutpatientBooking(booking.id)
                            },
                            onCancelCommitteeCase = { caseItem ->
                                viewModel.cancelCommitteeCase(caseItem.id)
                            },
                            onOpenOutpatientClinics = {
                                navController.navigate(ClinicRoutes.OUTPATIENT_CLINICS)
                            },
                            onOpenMedicalCommittee = {
                                navController.navigate(ClinicRoutes.MEDICAL_COMMITTEE)
                            },
                            onOpenReceptionQr = {
                                navController.navigate(ClinicRoutes.RECEPTION_QR)
                            },
                            onOpenVisitHistory = {
                                navController.navigate(ClinicRoutes.VISIT_HISTORY)
                            },
                            patientEmail = userEmail,
                            remindersEnabled = remindersEnabled,
                            scheduledReminderCount = scheduledReminderCount,
                            fcmToken = fcmToken,
                            onToggleReminders = onToggleReminders,
                            onNotifyMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                        )
                    }
                    composable(ClinicRoutes.BOOK_APPOINTMENT) {
                        val currentLang = LocalClinicLanguage.current
                        BookAppointmentScreen(
                            initialDepartmentId = bookingInitialDeptId,
                            initialDoctorId = bookingInitialDoctorId,
                            doctorSchedules = doctorSchedules,
                            isSubmitting = isSubmitting,
                            onWatchDoctorSchedule = { viewModel.watchDoctorSchedule(it) },
                            onBack = { navController.popBackStack() },
                            onConfirmBooking = { chosenDoctor, date, time, visitType, reason, notes ->
                                val doctorName = if (currentLang == ClinicLanguage.AR) chosenDoctor.nameAr else chosenDoctor.nameEn
                                val specialty = if (currentLang == ClinicLanguage.AR) chosenDoctor.specialtyAr else chosenDoctor.specialtyEn
                                viewModel.bookAppointment(
                                    doctorId = chosenDoctor.id,
                                    doctorName = doctorName,
                                    specialty = specialty,
                                    appointmentDate = date,
                                    appointmentTime = time,
                                    visitType = visitType,
                                    reason = reason,
                                    notes = notes,
                                    feeUsd = chosenDoctor.feeUsd,
                                    successMessage = strings.bookingSuccessMsg,
                                    carryoverMessageFormatter = { bookedDate, queueNumber ->
                                        String.format(
                                            Locale.getDefault(),
                                            strings.carryoverBookingMsgFormat,
                                            bookedDate,
                                            queueNumber.toInt(),
                                        )
                                    },
                                    queueMessageFormatter = { bookedDate, queueNumber ->
                                        String.format(
                                            Locale.getDefault(),
                                            strings.confirmedWithQueueMsgFormat,
                                            bookedDate,
                                            queueNumber.toInt(),
                                        )
                                    },
                                    onComplete = {
                                        navController.popBackStack()
                                        navigateToTab(ClinicRoutes.APPOINTMENTS)
                                    },
                                )
                            },
                        )
                    }
                    composable(ClinicRoutes.RECORDS) {
                        BiometricProtectedGate(
                            biometricLockEnabled = biometricLockEnabled,
                            isUnlocked = isMedicalVaultUnlocked,
                            onUnlocked = { isMedicalVaultUnlocked = true },
                        ) {
                            HealthRecordsScreen(
                                recordsState = healthRecordsState,
                                isSubmitting = isSubmitting,
                                onAddRecord = { visitDate, doctorName, specialty, diagnosis, treatmentNotes, medications, followUpDate, onDone ->
                                    viewModel.addHealthRecord(
                                        visitDate = visitDate,
                                        doctorName = doctorName,
                                        specialty = specialty,
                                        diagnosis = diagnosis,
                                        treatmentNotes = treatmentNotes,
                                        medications = medications,
                                        followUpDate = followUpDate,
                                        successMessage = strings.recordSavedMsg,
                                        onComplete = onDone,
                                    )
                                },
                                onUpdateRecord = { recordId, visitDate, doctorName, specialty, diagnosis, treatmentNotes, medications, followUpDate, onDone ->
                                    viewModel.updateHealthRecord(
                                        recordId = recordId,
                                        visitDate = visitDate,
                                        doctorName = doctorName,
                                        specialty = specialty,
                                        diagnosis = diagnosis,
                                        treatmentNotes = treatmentNotes,
                                        medications = medications,
                                        followUpDate = followUpDate,
                                        successMessage = strings.recordUpdatedMsg,
                                        onComplete = onDone,
                                    )
                                },
                                onDeleteRecord = { recordId ->
                                    viewModel.deleteHealthRecord(
                                        recordId = recordId,
                                        successMessage = strings.recordDeletedMsg,
                                    )
                                },
                                pdfExportPayload = pdfExportPayload,
                                onNotifyMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                                documentSignaturesState = documentSignaturesState,
                                defaultSignerName = resolvedSignerName,
                                defaultSignerRole = activeUserRole,
                                sessionEmail = userEmail,
                                onSaveDocumentSignature = { docId, docType, docTitle, sName, sRole, pngBase64, digest, signedAt, onDone ->
                                    viewModel.saveDocumentSignature(
                                        documentId = docId,
                                        documentType = docType,
                                        documentTitle = docTitle,
                                        signerName = sName,
                                        signerRole = sRole,
                                        signatureImageBase64 = pngBase64,
                                        tamperDigest = digest,
                                        signedAtLabel = signedAt,
                                        successMessage = strings.signatureSavedFirestoreMsg,
                                        onComplete = onDone,
                                    )
                                },
                                onDeleteDocumentSignature = { sigId ->
                                    viewModel.deleteDocumentSignature(sigId, strings.signatureDeletedFirestoreMsg)
                                },
                            )
                        }
                    }
                    composable(ClinicRoutes.PROFILE) {
                        val allRequests = (allRegistrationRequestsState as? UiState.Success)?.data.orEmpty()
                        val pendingCount = allRequests.count { it.status == RegistrationRequest.STATUS_PENDING }
                        val ownReq = (ownRegistrationRequestState as? UiState.Success)?.data
                        BiometricProtectedGate(
                            biometricLockEnabled = biometricLockEnabled,
                            isUnlocked = isMedicalVaultUnlocked,
                            onUnlocked = { isMedicalVaultUnlocked = true },
                        ) {
                            ProfileScreen(
                                userDisplayName = userDisplayName,
                                userEmail = userEmail,
                                profileState = profileState,
                                vitalsState = vitalsState,
                                appointmentsState = appointmentsState,
                                ownOutpatientBookingsState = ownOutpatientBookingsState,
                                ownCommitteeCasesState = ownCommitteeCasesState,
                                healthRecordsState = healthRecordsState,
                                medicationsState = medicationsState,
                                isSubmitting = isSubmitting,
                                isDeveloperReviewer = isDeveloperReviewer,
                                pendingApprovalCount = pendingCount,
                                ownRegistrationRequest = ownReq,
                                latestAppRelease = latestAppRelease,
                                pdfExportPayload = pdfExportPayload,
                                remindersEnabled = remindersEnabled,
                                scheduledReminderCount = scheduledReminderCount,
                                fcmToken = fcmToken,
                                themeMode = themeMode,
                                onSelectThemeMode = onToggleThemeMode,
                                onToggleReminders = onToggleReminders,
                                onToggleLanguage = onToggleLanguage,
                                onOpenHealthRecords = { navigateToTab(ClinicRoutes.RECORDS) },
                                onOpenHealthProfile = { navController.navigate(ClinicRoutes.HEALTH_PROFILE) },
                                onOpenPatientProfile = { navController.navigate(ClinicRoutes.PATIENT_PROFILE) },
                                onOpenVisitHistory = { navController.navigate(ClinicRoutes.VISIT_HISTORY) },
                                onOpenAppointments = { navigateToTab(ClinicRoutes.APPOINTMENTS) },
                                onBookAppointment = {
                                    bookingInitialDeptId = null
                                    bookingInitialDoctorId = null
                                    navController.navigate(ClinicRoutes.BOOK_APPOINTMENT)
                                },
                                onOpenDeveloperDashboard = { navController.navigate(ClinicRoutes.DEVELOPER_DASHBOARD) },
                                onOpenReceptionQr = { navController.navigate(ClinicRoutes.RECEPTION_QR) },
                                onOpenSettings = { navController.navigate(ClinicRoutes.SETTINGS) },
                                onNotifyMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                                onSaveProfile = { fullName, phone, age, bloodType, allergies, conditions, emergency, insurance, onDone ->
                                    viewModel.savePatientProfile(
                                        fullName = fullName,
                                        phone = phone,
                                        age = age,
                                        bloodType = bloodType,
                                        allergies = allergies,
                                        conditions = conditions,
                                        emergencyContact = emergency,
                                        insuranceProvider = insurance,
                                        successMessage = strings.profileSavedMsg,
                                        onComplete = onDone,
                                    )
                                },
                                onAddRecord = { visitDate, doctorName, specialty, diagnosis, treatmentNotes, medications, followUpDate, onDone ->
                                    viewModel.addHealthRecord(
                                        visitDate = visitDate,
                                        doctorName = doctorName,
                                        specialty = specialty,
                                        diagnosis = diagnosis,
                                        treatmentNotes = treatmentNotes,
                                        medications = medications,
                                        followUpDate = followUpDate,
                                        successMessage = strings.recordSavedMsg,
                                        onComplete = onDone,
                                    )
                                },
                                onLogVitals = { sys, dia, hr, weight, glucose, date, note, onDone ->
                                    viewModel.logVitals(
                                        systolic = sys,
                                        diastolic = dia,
                                        heartRate = hr,
                                        weightKg = weight,
                                        bloodGlucose = glucose,
                                        recordedDate = date,
                                        note = note,
                                        successMessage = strings.vitalsSavedMsg,
                                        onComplete = onDone,
                                    )
                                },
                                onDeleteVital = { vitalId ->
                                    viewModel.deleteVital(vitalId)
                                },
                                onAddMedication = { name, dosage, frequency, dosageTimes, instructions, remEnabled, onDone ->
                                    viewModel.addMedication(
                                        name = name,
                                        dosage = dosage,
                                        frequency = frequency,
                                        dosageTimes = dosageTimes,
                                        instructions = instructions,
                                        remindersEnabled = remEnabled,
                                        successMessage = strings.medicationSavedMsg,
                                        onComplete = onDone,
                                    )
                                },
                                onToggleMedicationReminder = { medId, enabled ->
                                    viewModel.toggleMedicationReminder(medId, enabled)
                                },
                                onDeleteMedication = { medId ->
                                    viewModel.deleteMedication(medId, strings.medicationDeletedMsg)
                                },
                                onSignOut = {
                                    isMedicalVaultUnlocked = false
                                    signOutUser(credentialManager, scope)
                                },
                            )
                        }
                    }
                    composable(ClinicRoutes.HEALTH_PROFILE) {
                        val ownReq = (ownRegistrationRequestState as? UiState.Success)?.data
                        BiometricProtectedGate(
                            biometricLockEnabled = biometricLockEnabled,
                            isUnlocked = isMedicalVaultUnlocked,
                            onUnlocked = { isMedicalVaultUnlocked = true },
                        ) {
                            PatientHealthProfileScreen(
                                userDisplayName = userDisplayName,
                                userEmail = userEmail,
                                profileState = profileState,
                                isSubmitting = isSubmitting,
                                onBack = { navController.popBackStack() },
                                onSaveProfile = { fullName, phone, age, bloodType, allergies, conditions, emergency, insurance, email, nationalId, personalPhoto, personalVerified, verificationMethod, capturedAt, idFrontPhoto, idBackPhoto, onDone ->
                                    viewModel.savePatientProfile(
                                        fullName = fullName,
                                        phone = phone,
                                        age = age,
                                        bloodType = bloodType,
                                        allergies = allergies,
                                        conditions = conditions,
                                        emergencyContact = emergency,
                                        insuranceProvider = insurance,
                                        email = email,
                                        nationalId = nationalId,
                                        personalPhoto = personalPhoto,
                                        idFrontPhoto = idFrontPhoto,
                                        idBackPhoto = idBackPhoto,
                                        personalPhotoVerified = personalVerified,
                                        personalPhotoVerificationMethod = verificationMethod,
                                        personalPhotoCapturedAt = capturedAt,
                                        successMessage = strings.healthProfileUpdatedMsg,
                                        onComplete = {
                                            if (idFrontPhoto.isNotBlank() && idBackPhoto.isNotBlank() &&
                                                ownReq?.status != RegistrationRequest.STATUS_APPROVED
                                            ) {
                                                viewModel.submitRegistrationRequest(
                                                    fullName = fullName,
                                                    phone = phone,
                                                    email = email.ifBlank { userEmail },
                                                    nationalId = nationalId,
                                                    age = age,
                                                    bloodType = bloodType,
                                                    insuranceProvider = insurance,
                                                    personalPhoto = personalPhoto,
                                                    idFrontPhoto = idFrontPhoto,
                                                    idBackPhoto = idBackPhoto,
                                                    personalPhotoVerified = personalVerified,
                                                    personalPhotoVerificationMethod = verificationMethod,
                                                    personalPhotoCapturedAt = capturedAt,
                                                    successMessage = strings.requestSubmittedMsg,
                                                )
                                            }
                                            onDone()
                                        },
                                    )
                                },
                            )
                        }
                    }
                    composable(ClinicRoutes.DEVELOPER_DASHBOARD) {
                        val currentProfile = (profileState as? UiState.Success)?.data
                        DeveloperDashboardScreen(
                            isDeveloperReviewer = isDeveloperReviewer,
                            allRequestsState = allRegistrationRequestsState,
                            ownRequestState = ownRegistrationRequestState,
                            latestAppRelease = latestAppRelease,
                            isSubmitting = isSubmitting,
                            onBack = { navController.popBackStack() },
                            onReviewDecision = { requestId, approve, reviewNote ->
                                viewModel.reviewRegistrationRequest(
                                    requestId = requestId,
                                    approve = approve,
                                    reviewNote = reviewNote,
                                    successMessage = if (approve) strings.requestApprovedMsg else strings.requestRejectedMsg,
                                )
                            },
                            onPublishAppRelease = { ver, url, sha, notes ->
                                viewModel.publishAppRelease(
                                    versionName = ver,
                                    apkDownloadUrl = url,
                                    sha256Checksum = sha,
                                    releaseNotes = notes,
                                    successMessage = strings.apkReleasePublishedMsg,
                                )
                            },
                            onNotifyMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                            onSubmitOwnProfileForReview = {
                                if (currentProfile != null) {
                                    viewModel.submitRegistrationRequest(
                                        fullName = currentProfile.fullName.ifBlank { userDisplayName.ifBlank { "Patient" } },
                                        phone = currentProfile.phone,
                                        email = currentProfile.email.ifBlank { userEmail },
                                        nationalId = currentProfile.nationalId,
                                        age = currentProfile.age.toInt(),
                                        bloodType = currentProfile.bloodType,
                                        insuranceProvider = currentProfile.insuranceProvider,
                                        personalPhoto = currentProfile.personalPhoto,
                                        idFrontPhoto = currentProfile.idFrontPhoto.ifBlank { currentProfile.idPhoto },
                                        idBackPhoto = currentProfile.idBackPhoto,
                                        personalPhotoVerified = currentProfile.personalPhotoVerified,
                                        personalPhotoVerificationMethod = currentProfile.personalPhotoVerificationMethod,
                                        personalPhotoCapturedAt = currentProfile.personalPhotoCapturedAt,
                                        successMessage = strings.requestSubmittedMsg,
                                    )
                                } else {
                                    navController.navigate(ClinicRoutes.HEALTH_PROFILE)
                                }
                            },
                            onOpenProfileForResubmit = {
                                navController.navigate(ClinicRoutes.HEALTH_PROFILE)
                            },
                        )
                    }
                    composable(ClinicRoutes.AVAILABLE_ONCOLOGISTS) {
                        AvailableOncologistsScreen(
                            selectedDate = oncologistSelectedDate,
                            schedulesByDoctorForDate = oncologistSchedulesForDate,
                            onSelectDate = { viewModel.setOncologistSelectedDate(it) },
                            onBack = { navController.popBackStack() },
                            onBookOncologist = { doc, dateIso, preferredTime ->
                                editingAppointment = null
                                bookingInitialDate = dateIso
                                bookingInitialTime = preferredTime
                                bookingDoctor = doc
                            },
                        )
                    }
                    composable(ClinicRoutes.OUTPATIENT_CLINICS) {
                        val currentProfile = (profileState as? UiState.Success)?.data
                        OutpatientClinicsScreen(
                            selectedDate = clinicSelectedDate,
                            schedulesByClinicForDate = clinicSchedulesForDate,
                            ownBookingsState = ownOutpatientBookingsState,
                            allBookingsState = allOutpatientBookingsState,
                            isTreatingPhysician = isTreatingPhysician,
                            defaultPatientName = currentProfile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName,
                            defaultPatientPhone = currentProfile?.phone.orEmpty(),
                            isSubmitting = isSubmitting,
                            onSelectDate = { viewModel.setClinicSelectedDate(it) },
                            onBack = { navController.popBackStack() },
                            onConfirmBooking = { clinic, clinicName, docName, pName, pPhone, dateIso, slot, tier, reason, notes, onDone ->
                                viewModel.bookOutpatientClinic(
                                    clinic = clinic,
                                    clinicDisplayName = clinicName,
                                    doctorDisplayName = docName,
                                    patientName = pName,
                                    patientPhone = pPhone,
                                    appointmentDate = dateIso,
                                    appointmentTime = slot,
                                    bookingTier = tier,
                                    reason = reason,
                                    notes = notes,
                                    regularSuccessMessage = strings.clinicBookingSuccessMsg,
                                    emergencyMessageFormatter = { qNum ->
                                        String.format(
                                            Locale.getDefault(),
                                            strings.clinicEmergencySubmittedMsg,
                                            qNum.toInt(),
                                        )
                                    },
                                    onComplete = onDone,
                                )
                            },
                            onCancelBooking = { bookingId ->
                                viewModel.cancelOutpatientBooking(bookingId)
                            },
                            onSignBooking = { bookingId, approve, channel, sigB64, signerName, licenseId, note, onDone ->
                                viewModel.signOutpatientBooking(
                                    bookingId = bookingId,
                                    approve = approve,
                                    approvalChannel = channel,
                                    signatureBase64 = sigB64,
                                    signerName = signerName,
                                    licenseId = licenseId,
                                    physicianNote = note,
                                    successMessage = strings.clinicSignedSuccessMsg,
                                    onComplete = onDone,
                                )
                            },
                            onNotifyMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                        )
                    }
                    composable(ClinicRoutes.MEDICAL_COMMITTEE) {
                        val currentProfile = (profileState as? UiState.Success)?.data
                        MedicalCommitteeScreen(
                            selectedDate = committeeSelectedDate,
                            schedulesByCommitteeForDate = committeeSchedulesForDate,
                            ownCasesState = ownCommitteeCasesState,
                            allCasesState = allCommitteeCasesState,
                            isConsultantReviewer = isTreatingPhysician,
                            defaultPatientName = currentProfile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName,
                            defaultPatientPhone = currentProfile?.phone.orEmpty(),
                            isSubmitting = isSubmitting,
                            onSelectDate = { viewModel.setCommitteeSelectedDate(it) },
                            onBack = { navController.popBackStack() },
                            onSubmitCase = { committee, committeeName, deptName, selectedCvDoctor, pName, pPhone, dateIso, timeSlot, severityLevel, severityScore, diagnosis, stage, pathology, onDone ->
                                viewModel.submitCommitteeCase(
                                    committee = committee,
                                    committeeDisplayName = committeeName,
                                    departmentDisplayName = deptName,
                                    selectedByCvDoctor = selectedCvDoctor,
                                    patientName = pName,
                                    patientPhone = pPhone,
                                    committeeDate = dateIso,
                                    committeeTime = timeSlot,
                                    severityLevel = severityLevel,
                                    severityScore = severityScore,
                                    diagnosisSummary = diagnosis,
                                    clinicalStage = stage,
                                    pathologyNotes = pathology,
                                    messageFormatter = { caseNum, bookedDate ->
                                        String.format(
                                            Locale.getDefault(),
                                            strings.committeeBookedMsgFormat,
                                            caseNum.toInt(),
                                            bookedDate,
                                        )
                                    },
                                    onComplete = onDone,
                                )
                            },
                            onCancelCase = { caseId ->
                                viewModel.cancelCommitteeCase(caseId)
                            },
                            onReviewCase = { caseId, dateIso, timeSlot, severityLevel, severityScore, newStatus, decisionNote, onDone ->
                                viewModel.reviewCommitteeCase(
                                    caseId = caseId,
                                    committeeDate = dateIso,
                                    committeeTime = timeSlot,
                                    severityLevel = severityLevel,
                                    severityScore = severityScore,
                                    newStatus = newStatus,
                                    decisionNote = decisionNote,
                                    successMessage = strings.committeeReviewedMsg,
                                    onComplete = onDone,
                                )
                            },
                            onNotifyMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                        )
                    }
                    composable(ClinicRoutes.RECEPTION_QR) {
                        val currentProfile = (profileState as? UiState.Success)?.data
                        ReceptionCheckInQrScreen(
                            patientUid = currentUserId,
                            userDisplayName = userDisplayName,
                            userEmail = userEmail,
                            profile = currentProfile,
                            appointments = (appointmentsState as? UiState.Success)?.data.orEmpty(),
                            outpatientBookings = (ownOutpatientBookingsState as? UiState.Success)?.data.orEmpty(),
                            committeeCases = (ownCommitteeCasesState as? UiState.Success)?.data.orEmpty(),
                            healthRecords = (healthRecordsState as? UiState.Success)?.data.orEmpty(),
                            vitals = (vitalsState as? UiState.Success)?.data.orEmpty(),
                            onBack = { navController.popBackStack() },
                            onNotifyMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                        )
                    }
                    composable(ClinicRoutes.VISIT_HISTORY) {
                        val resolvedPatientName = (profileState as? UiState.Success)?.data?.fullName
                            ?.ifBlank { userDisplayName }
                            ?: userDisplayName
                        BiometricProtectedGate(
                            biometricLockEnabled = biometricLockEnabled,
                            isUnlocked = isMedicalVaultUnlocked,
                            onUnlocked = { isMedicalVaultUnlocked = true },
                        ) {
                            VisitHistoryScreen(
                                appointmentsState = appointmentsState,
                                ownOutpatientBookingsState = ownOutpatientBookingsState,
                                ownCommitteeCasesState = ownCommitteeCasesState,
                                healthRecordsState = healthRecordsState,
                                patientName = resolvedPatientName,
                                patientEmail = userEmail,
                                onBack = { navController.popBackStack() },
                                onBookFollowUp = { docId ->
                                    val matchedDoc = docId?.let { id -> ClinicCatalog.doctors.find { it.id == id } }
                                    bookingInitialDeptId = matchedDoc?.specialtyId
                                    bookingInitialDoctorId = matchedDoc?.id
                                    navController.navigate(ClinicRoutes.BOOK_APPOINTMENT)
                                },
                                onNotifyMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                            )
                        }
                    }
                    composable(ClinicRoutes.PATIENT_PROFILE) {
                        val currentProfile = (profileState as? UiState.Success)?.data
                        BiometricProtectedGate(
                            biometricLockEnabled = biometricLockEnabled,
                            isUnlocked = isMedicalVaultUnlocked,
                            onUnlocked = { isMedicalVaultUnlocked = true },
                        ) {
                            PatientProfileScreen(
                                userDisplayName = userDisplayName,
                                userEmail = userEmail,
                                profileState = profileState,
                                medicationsState = medicationsState,
                                isSubmitting = isSubmitting,
                                onBack = { navController.popBackStack() },
                                onNotifyMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                },
                                onSaveBasicMedicalInfo = { fullName, phone, age, bloodType, allergies, conditions, emergency, insurance, onDone ->
                                    viewModel.savePatientProfile(
                                        fullName = fullName,
                                        phone = phone,
                                        age = age,
                                        bloodType = bloodType,
                                        allergies = allergies,
                                        conditions = conditions,
                                        emergencyContact = emergency,
                                        insuranceProvider = insurance,
                                        email = currentProfile?.email?.ifBlank { userEmail } ?: userEmail,
                                        nationalId = currentProfile?.nationalId.orEmpty(),
                                        personalPhoto = currentProfile?.personalPhoto.orEmpty(),
                                        idPhoto = currentProfile?.idPhoto.orEmpty(),
                                        idFrontPhoto = currentProfile?.idFrontPhoto.orEmpty(),
                                        idBackPhoto = currentProfile?.idBackPhoto.orEmpty(),
                                        personalPhotoVerified = currentProfile?.personalPhotoVerified ?: false,
                                        personalPhotoVerificationMethod = currentProfile?.personalPhotoVerificationMethod.orEmpty(),
                                        personalPhotoCapturedAt = currentProfile?.personalPhotoCapturedAt ?: 0L,
                                        successMessage = strings.profileSavedMsg,
                                        onComplete = onDone,
                                    )
                                },
                                onAddMedication = { name, dosage, frequency, dosageTimes, instructions, remEnabled, onDone ->
                                    viewModel.addMedication(
                                        name = name,
                                        dosage = dosage,
                                        frequency = frequency,
                                        dosageTimes = dosageTimes,
                                        instructions = instructions,
                                        remindersEnabled = remEnabled,
                                        successMessage = strings.medicationSavedMsg,
                                        onComplete = onDone,
                                    )
                                },
                                onToggleMedicationReminder = { medId, enabled ->
                                    viewModel.toggleMedicationReminder(medId, enabled)
                                },
                                onDeleteMedication = { medId ->
                                    viewModel.deleteMedication(medId, strings.medicationDeletedMsg)
                                },
                                documentSignaturesState = documentSignaturesState,
                                defaultSignerRole = activeUserRole,
                                onSaveDocumentSignature = { docId, docType, docTitle, sName, sRole, pngBase64, digest, signedAt, onDone ->
                                    viewModel.saveDocumentSignature(
                                        documentId = docId,
                                        documentType = docType,
                                        documentTitle = docTitle,
                                        signerName = sName,
                                        signerRole = sRole,
                                        signatureImageBase64 = pngBase64,
                                        tamperDigest = digest,
                                        signedAtLabel = signedAt,
                                        successMessage = strings.signatureSavedFirestoreMsg,
                                        onComplete = onDone,
                                    )
                                },
                                onDeleteDocumentSignature = { sigId ->
                                    viewModel.deleteDocumentSignature(sigId, strings.signatureDeletedFirestoreMsg)
                                },
                            )
                        }
                    }
                    composable(ClinicRoutes.SETTINGS) {
                        SettingsScreen(
                            userDisplayName = resolvedSignerName,
                            userEmail = userEmail,
                            activeRole = activeUserRole,
                            themeMode = themeMode,
                            biometricLockEnabled = biometricLockEnabled,
                            isMedicalVaultUnlocked = isMedicalVaultUnlocked,
                            onSelectThemeMode = onToggleThemeMode,
                            onSelectLanguage = onToggleLanguage,
                            onToggleBiometricLock = { enabled ->
                                onToggleBiometricLock(enabled)
                                if (enabled) {
                                    isMedicalVaultUnlocked = false
                                }
                            },
                            onRelockVault = {
                                isMedicalVaultUnlocked = false
                            },
                            onSignOut = {
                                isMedicalVaultUnlocked = false
                                signOutUser(credentialManager, scope)
                            },
                            onBack = { navController.popBackStack() },
                            onNotifyMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                        )
                    }
                }
                if (useRail) {
                    OfficialElectronicSignatureBanner(
                        documentTitle = currentRoute.replace('_', ' ').uppercase(Locale.ENGLISH),
                        referenceId = currentUserId,
                        compact = true,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

    val activeDoctor = bookingDoctor
    if (activeDoctor != null) {
        val currentLang = LocalClinicLanguage.current
        val activeAppt = editingAppointment
        BookingBottomSheet(
            doctor = activeDoctor,
            existingAppointment = activeAppt,
            initialDate = bookingInitialDate,
            initialTime = bookingInitialTime,
            doctorSchedules = doctorSchedules,
            isSubmitting = isSubmitting,
            onWatchDoctorSchedule = { viewModel.watchDoctorSchedule(it) },
            onDismiss = {
                bookingDoctor = null
                bookingInitialDate = null
                bookingInitialTime = null
                editingAppointment = null
            },
            onConfirm = { chosenDoctor, date, time, visitType, reason, notes ->
                if (activeAppt == null) {
                    val doctorName = if (currentLang == ClinicLanguage.AR) chosenDoctor.nameAr else chosenDoctor.nameEn
                    val specialty = if (currentLang == ClinicLanguage.AR) chosenDoctor.specialtyAr else chosenDoctor.specialtyEn
                    viewModel.bookAppointment(
                        doctorId = chosenDoctor.id,
                        doctorName = doctorName,
                        specialty = specialty,
                        appointmentDate = date,
                        appointmentTime = time,
                        visitType = visitType,
                        reason = reason,
                        notes = notes,
                        feeUsd = chosenDoctor.feeUsd,
                        successMessage = strings.bookingSuccessMsg,
                        carryoverMessageFormatter = { bookedDate, queueNumber ->
                            String.format(
                                Locale.getDefault(),
                                strings.carryoverBookingMsgFormat,
                                bookedDate,
                                queueNumber.toInt(),
                            )
                        },
                        queueMessageFormatter = { bookedDate, queueNumber ->
                            String.format(
                                Locale.getDefault(),
                                strings.confirmedWithQueueMsgFormat,
                                bookedDate,
                                queueNumber.toInt(),
                            )
                        },
                        onComplete = {
                            bookingDoctor = null
                            bookingInitialDate = null
                            bookingInitialTime = null
                            navigateToTab(ClinicRoutes.APPOINTMENTS)
                        },
                    )
                } else {
                    viewModel.rescheduleAppointment(
                        appointmentId = activeAppt.id,
                        newDate = date,
                        newTime = time,
                        visitType = visitType,
                        reason = reason,
                        notes = notes,
                        successMessage = strings.rescheduleSuccessMsg,
                        carryoverMessageFormatter = { bookedDate, queueNumber ->
                            String.format(
                                Locale.getDefault(),
                                strings.carryoverBookingMsgFormat,
                                bookedDate,
                                queueNumber.toInt(),
                            )
                        },
                        onComplete = {
                            bookingDoctor = null
                            editingAppointment = null
                        },
                    )
                }
            },
        )
    }

    val activePrintPreview = printPreviewController.activeRequest
    if (activePrintPreview != null) {
        ColorPrintPreviewDialog(
            spec = activePrintPreview.spec,
            initialRole = activePrintPreview.initialRole,
            initialSignerName = activePrintPreview.initialSignerName,
            onDismiss = { printPreviewController.dismiss() },
            onConfirmAndPrint = { confirmation ->
                printPreviewController.confirmAndLaunchPrint(
                    spec = activePrintPreview.spec,
                    confirmation = confirmation,
                )
            },
        )
    }
    }
}
