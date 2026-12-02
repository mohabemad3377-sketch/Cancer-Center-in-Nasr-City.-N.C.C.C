package com.example.ui.screens

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DocumentSignature
import com.example.data.model.PatientMedication
import com.example.data.model.PatientProfile
import com.example.ui.components.DocumentSignatureSheet
import com.example.ui.components.LocalColorPrintPreview
import com.example.ui.components.MyMedicationsSection
import com.example.ui.components.OfficialElectronicSignatureBanner
import com.example.ui.components.QrVerificationDialog
import com.example.ui.components.SignedDocumentsGalleryCard
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.DigitalColorPrintManager
import com.example.ui.util.MedicalSummaryExportPayload
import com.example.ui.util.OfficialSignerRole
import com.example.ui.util.QrBarcodeSecurityService
import com.example.ui.util.VerifiedQrDocument
import com.example.ui.viewmodel.UiState

private val BLOOD_TYPE_OPTIONS = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PatientProfileScreen(
    userDisplayName: String,
    userEmail: String,
    profileState: UiState<PatientProfile?>,
    medicationsState: UiState<List<PatientMedication>> = UiState.Success(emptyList()),
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onNotifyMessage: (String) -> Unit = {},
    onSaveBasicMedicalInfo: (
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
    documentSignaturesState: UiState<List<DocumentSignature>> = UiState.Success(emptyList()),
    defaultSignerRole: OfficialSignerRole = OfficialSignerRole.PATIENT_USER,
    onSaveDocumentSignature: (
        documentId: String,
        documentType: String,
        documentTitle: String,
        signerName: String,
        signerRole: String,
        signatureImageBase64: String,
        tamperDigest: String,
        signedAtLabel: String,
        onDone: () -> Unit,
    ) -> Unit = { _, _, _, _, _, _, _, _, onDone -> onDone() },
    onDeleteDocumentSignature: (String) -> Unit = {},
) {
    val strings = LocalClinicStrings.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val printPreview = LocalColorPrintPreview.current
    val existingProfile = (profileState as? UiState.Success)?.data
    var isEditing by rememberSaveable(profileState is UiState.Success) {
        mutableStateOf(profileState is UiState.Success && existingProfile == null)
    }
    var activeQrDoc by remember { mutableStateOf<VerifiedQrDocument?>(null) }
    var showSignSheet by remember { mutableStateOf(false) }

    BackHandler {
        if (isEditing && existingProfile != null) {
            isEditing = false
        } else {
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0.dp),
                title = {
                    Column {
                        Text(
                            text = strings.patientProfileScreenTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.patientProfileScreenSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (isEditing && existingProfile != null) {
                                isEditing = false
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier.testTag("patient_profile_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.cancel,
                        )
                    }
                },
                actions = {
                    if (profileState is UiState.Success) {
                        if (isEditing && existingProfile != null) {
                            TextButton(
                                onClick = { isEditing = false },
                                modifier = Modifier.testTag("patient_profile_cancel_edit_button"),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.cancel)
                            }
                        } else if (!isEditing) {
                            TextButton(
                                onClick = { isEditing = true },
                                modifier = Modifier.testTag("edit_patient_profile_button"),
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.editBasicMedicalInfoAction)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.testTag("patient_profile_screen"),
    ) { innerPadding ->
        when (profileState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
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
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp),
                    ) {
                        Text(
                            text = profileState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }
            }

            is UiState.Success -> {
                val profile = profileState.data
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isEditing) {
                        PatientBasicMedicalEditor(
                            initialProfile = profile,
                            defaultName = userDisplayName,
                            medicationsState = medicationsState,
                            isSubmitting = isSubmitting,
                            canCancel = profile != null,
                            onCancel = { isEditing = false },
                            onNotifyMessage = onNotifyMessage,
                            onAddMedication = onAddMedication,
                            onToggleMedicationReminder = onToggleMedicationReminder,
                            onDeleteMedication = onDeleteMedication,
                            onSave = { fullName, phone, age, bloodType, allergies, conditions, emergency, insurance ->
                                onSaveBasicMedicalInfo(
                                    fullName,
                                    phone,
                                    age,
                                    bloodType,
                                    allergies,
                                    conditions,
                                    emergency,
                                    insurance,
                                ) {
                                    isEditing = false
                                }
                            },
                        )
                    } else {
                        PatientBasicMedicalViewer(
                            profile = profile,
                            defaultName = userDisplayName,
                            defaultEmail = userEmail,
                            medicationsState = medicationsState,
                            documentSignaturesState = documentSignaturesState,
                            isSubmitting = isSubmitting,
                            onEditClick = { isEditing = true },
                            onNotifyMessage = onNotifyMessage,
                            onAddMedication = onAddMedication,
                            onToggleMedicationReminder = onToggleMedicationReminder,
                            onDeleteMedication = onDeleteMedication,
                            onSignProfileClick = { showSignSheet = true },
                            onDeleteDocumentSignature = onDeleteDocumentSignature,
                            onShowQrClick = {
                                activeQrDoc = QrBarcodeSecurityService.buildPatientHealthCardQr(
                                    profile = profile,
                                    userDisplayName = userDisplayName,
                                    userEmail = userEmail,
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    activeQrDoc?.let { doc ->
        QrVerificationDialog(
            document = doc,
            onDismiss = { activeQrDoc = null },
            onPrintDocument = {
                val payload = MedicalSummaryExportPayload(
                    patientName = existingProfile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName,
                    patientEmail = existingProfile?.email?.ifBlank { userEmail } ?: userEmail,
                    profile = existingProfile,
                    appointments = emptyList(),
                    outpatientBookings = emptyList(),
                    committeeCases = emptyList(),
                    healthRecords = emptyList(),
                    vitals = emptyList(),
                )
                if (printPreview != null) {
                    printPreview.previewMedicalSummary(payload)
                } else {
                    val ok = DigitalColorPrintManager.printMedicalSummary(context, payload)
                    onNotifyMessage(if (ok) strings.printStartedMsg else strings.printUnavailableMsg)
                }
            },
            onNotifyMessage = onNotifyMessage,
        )
    }

    if (showSignSheet) {
        val signerDisplayName = existingProfile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName
        DocumentSignatureSheet(
            initialDocumentId = existingProfile?.id?.ifBlank { "patient_profile" } ?: "patient_profile",
            initialDocumentType = DocumentSignature.TYPE_PATIENT_PROFILE,
            initialDocumentTitle = strings.patientProfileScreenTitle,
            signerName = signerDisplayName,
            signerRole = defaultSignerRole,
            sessionEmail = userEmail,
            isSubmitting = isSubmitting,
            onDismiss = { showSignSheet = false },
            onSaveSignature = onSaveDocumentSignature,
        )
    }
}

@Composable
private fun PatientBasicMedicalViewer(
    profile: PatientProfile?,
    defaultName: String,
    defaultEmail: String,
    medicationsState: UiState<List<PatientMedication>>,
    documentSignaturesState: UiState<List<DocumentSignature>>,
    isSubmitting: Boolean,
    onEditClick: () -> Unit,
    onNotifyMessage: (String) -> Unit,
    onAddMedication: (
        name: String,
        dosage: String,
        frequency: String,
        dosageTimes: List<String>,
        instructions: String,
        remindersEnabled: Boolean,
        onDone: () -> Unit,
    ) -> Unit,
    onToggleMedicationReminder: (medicationId: String, enabled: Boolean) -> Unit,
    onDeleteMedication: (medicationId: String) -> Unit,
    onSignProfileClick: () -> Unit,
    onDeleteDocumentSignature: (String) -> Unit,
    onShowQrClick: () -> Unit,
) {
    val strings = LocalClinicStrings.current
    val resolvedName = profile?.fullName?.ifBlank { defaultName } ?: defaultName
    val resolvedEmail = profile?.email?.ifBlank { defaultEmail } ?: defaultEmail

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Patient Identity & Blood Type Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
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
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(52.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = resolvedName.ifBlank { strings.patientProfileScreenTitle },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (resolvedEmail.isNotBlank()) {
                                    Text(
                                        text = resolvedEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = strings.firestoreSyncBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        BasicMedicalMetricPill(
                            label = strings.bloodTypeLabel,
                            value = profile?.bloodType?.ifBlank { "—" } ?: "—",
                            modifier = Modifier.weight(1f),
                        )
                        BasicMedicalMetricPill(
                            label = strings.ageLabel,
                            value = if (profile != null && profile.age > 0L) "${profile.age}" else "—",
                            modifier = Modifier.weight(1f),
                        )
                        BasicMedicalMetricPill(
                            label = strings.insuranceLabel,
                            value = profile?.insuranceProvider?.ifBlank { "—" } ?: "—",
                            modifier = Modifier.weight(1.3f),
                        )
                    }
                }
            }
        }

        // Core Medical Alert Summary (Allergies, Blood Type, Chronic Conditions)
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("patient_medical_alert_card"),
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
                            imageVector = Icons.Filled.MedicalInformation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = strings.medicalAlertSummaryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    MedicalAlertBox(
                        icon = Icons.Filled.Bloodtype,
                        title = strings.bloodTypeLabel,
                        value = profile?.bloodType?.ifBlank { "—" } ?: "—",
                        highlight = true,
                    )

                    MedicalAlertBox(
                        icon = Icons.Filled.WarningAmber,
                        title = strings.allergiesLabel,
                        value = profile?.allergies?.ifBlank { strings.noAllergiesRecorded } ?: strings.noAllergiesRecorded,
                        highlight = !profile?.allergies.isNullOrBlank(),
                    )

                    MedicalAlertBox(
                        icon = Icons.Filled.MedicalInformation,
                        title = strings.conditionsLabel,
                        value = profile?.conditions?.ifBlank { strings.noConditionsRecorded } ?: strings.noConditionsRecorded,
                        highlight = false,
                    )

                    MedicalAlertBox(
                        icon = Icons.Filled.ContactPhone,
                        title = strings.emergencyContactLabel,
                        value = profile?.emergencyContact?.ifBlank { "—" } ?: "—",
                        highlight = false,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onEditClick,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("patient_profile_edit_cta"),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.editBasicMedicalInfoAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onShowQrClick,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .height(48.dp)
                                .testTag("patient_profile_qr_button"),
                        ) {
                            Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.viewQrPassAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // My Medications Section (Daily Prescribed Medications & Dosage Reminders)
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

        // Digital Signature PNG Gallery & Sign Medical Profile CTA
        item {
            SignedDocumentsGalleryCard(
                signaturesState = documentSignaturesState,
                onSignNewClick = onSignProfileClick,
                onDeleteSignature = onDeleteDocumentSignature,
            )
        }

        item {
            OfficialElectronicSignatureBanner(
                documentTitle = strings.patientProfileScreenTitle,
                referenceId = profile?.nationalId?.ifBlank { resolvedEmail } ?: resolvedEmail,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatientBasicMedicalEditor(
    initialProfile: PatientProfile?,
    defaultName: String,
    medicationsState: UiState<List<PatientMedication>>,
    isSubmitting: Boolean,
    canCancel: Boolean,
    onCancel: () -> Unit,
    onNotifyMessage: (String) -> Unit,
    onAddMedication: (
        name: String,
        dosage: String,
        frequency: String,
        dosageTimes: List<String>,
        instructions: String,
        remindersEnabled: Boolean,
        onDone: () -> Unit,
    ) -> Unit,
    onToggleMedicationReminder: (medicationId: String, enabled: Boolean) -> Unit,
    onDeleteMedication: (medicationId: String) -> Unit,
    onSave: (
        fullName: String,
        phone: String,
        age: Int,
        bloodType: String,
        allergies: String,
        conditions: String,
        emergencyContact: String,
        insuranceProvider: String,
    ) -> Unit,
) {
    val strings = LocalClinicStrings.current

    var fullName by remember(initialProfile) {
        mutableStateOf(initialProfile?.fullName?.ifBlank { defaultName } ?: defaultName)
    }
    var phone by remember(initialProfile) { mutableStateOf(initialProfile?.phone ?: "") }
    var ageText by remember(initialProfile) {
        mutableStateOf((initialProfile?.age ?: 30L).toString())
    }
    var bloodType by remember(initialProfile) {
        mutableStateOf(initialProfile?.bloodType?.ifBlank { "O+" } ?: "O+")
    }
    var allergies by remember(initialProfile) { mutableStateOf(initialProfile?.allergies ?: "") }
    var conditions by remember(initialProfile) { mutableStateOf(initialProfile?.conditions ?: "") }
    var emergencyContact by remember(initialProfile) { mutableStateOf(initialProfile?.emergencyContact ?: "") }
    var insuranceProvider by remember(initialProfile) { mutableStateOf(initialProfile?.insuranceProvider ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = strings.editBasicMedicalInfoAction,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )

                Text(
                    text = strings.bloodTypeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BLOOD_TYPE_OPTIONS.forEach { option ->
                        FilterChip(
                            selected = bloodType == option,
                            onClick = { bloodType = option },
                            label = { Text(option, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.testTag("blood_type_chip_$option"),
                        )
                    }
                }

                OutlinedTextField(
                    value = allergies,
                    onValueChange = { if (it.length <= 250) allergies = it },
                    label = { Text(strings.allergiesLabel) },
                    placeholder = { Text(strings.noAllergiesRecorded) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("patient_profile_allergies_input"),
                )

                OutlinedTextField(
                    value = conditions,
                    onValueChange = { if (it.length <= 350) conditions = it },
                    label = { Text(strings.conditionsLabel) },
                    placeholder = { Text(strings.noConditionsRecorded) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("patient_profile_conditions_input"),
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { if (it.length <= 120) fullName = it },
                    label = { Text(strings.fullNameLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text(strings.ageLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.8f),
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { if (it.length <= 30) phone = it },
                        label = { Text(strings.phoneLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.4f),
                    )
                }

                OutlinedTextField(
                    value = emergencyContact,
                    onValueChange = { if (it.length <= 120) emergencyContact = it },
                    label = { Text(strings.emergencyContactLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = insuranceProvider,
                    onValueChange = { if (it.length <= 120) insuranceProvider = it },
                    label = { Text(strings.insuranceLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (canCancel) {
                        OutlinedButton(
                            onClick = onCancel,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                        ) {
                            Text(strings.cancel)
                        }
                    }
                    Button(
                        onClick = {
                            onSave(
                                fullName.trim().ifBlank { defaultName },
                                phone.trim(),
                                (ageText.toIntOrNull() ?: 30).coerceIn(1, 130),
                                bloodType,
                                allergies.trim(),
                                conditions.trim(),
                                emergencyContact.trim(),
                                insuranceProvider.trim(),
                            )
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(50.dp)
                            .testTag("save_patient_profile_button"),
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.saveChanges)
                        }
                    }
                }
            }
        }

        MyMedicationsSection(
            medicationsState = medicationsState,
            isSubmitting = isSubmitting,
            onAddMedication = onAddMedication,
            onToggleReminder = onToggleMedicationReminder,
            onDeleteMedication = onDeleteMedication,
            onNotifyMessage = onNotifyMessage,
        )
    }
}

@Composable
private fun BasicMedicalMetricPill(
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MedicalAlertBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    highlight: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (highlight) {
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlight) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
