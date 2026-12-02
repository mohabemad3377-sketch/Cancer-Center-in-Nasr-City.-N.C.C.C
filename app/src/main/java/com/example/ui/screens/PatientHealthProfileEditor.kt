package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.PatientProfile
import com.example.ui.components.LiveCameraVerificationDialog
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.PhotoCodec
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PatientHealthProfileEditor(
    initialProfile: PatientProfile?,
    defaultName: String,
    defaultEmail: String,
    isSubmitting: Boolean,
    canCancel: Boolean,
    onCancel: () -> Unit,
    onSave: (
        fullName: String,
        phone: String,
        age: Int,
        bloodType: String,
        allergies: String,
        conditions: String,
        emergencyContact: String,
        insuranceProvider: String,
        email: String,
        nationalId: String,
        personalPhoto: String,
        personalPhotoVerified: Boolean,
        personalPhotoVerificationMethod: String,
        personalPhotoCapturedAt: Long,
        idFrontPhoto: String,
        idBackPhoto: String,
    ) -> Unit,
) {
    val strings = LocalClinicStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bloodTypes = remember { listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-") }

    var fullName by remember {
        mutableStateOf(initialProfile?.fullName?.ifBlank { defaultName } ?: defaultName)
    }
    var phone by remember { mutableStateOf(initialProfile?.phone ?: "") }
    var ageText by remember {
        mutableStateOf(
            (initialProfile?.age?.takeIf { it > 0L } ?: 30L).toString()
        )
    }
    var bloodType by remember {
        mutableStateOf(initialProfile?.bloodType?.ifBlank { "O+" } ?: "O+")
    }
    var allergies by remember { mutableStateOf(initialProfile?.allergies ?: "") }
    var conditions by remember { mutableStateOf(initialProfile?.conditions ?: "") }
    var emergencyContact by remember { mutableStateOf(initialProfile?.emergencyContact ?: "") }
    var insuranceProvider by remember { mutableStateOf(initialProfile?.insuranceProvider ?: "") }
    var email by remember {
        mutableStateOf(initialProfile?.email?.ifBlank { defaultEmail } ?: defaultEmail)
    }
    var nationalId by remember { mutableStateOf(initialProfile?.nationalId ?: "") }
    var personalPhoto by remember { mutableStateOf(initialProfile?.personalPhoto ?: "") }
    var personalPhotoVerified by remember { mutableStateOf(initialProfile?.personalPhotoVerified ?: false) }
    var personalPhotoVerificationMethod by remember { mutableStateOf(initialProfile?.personalPhotoVerificationMethod ?: "") }
    var personalPhotoCapturedAt by remember { mutableStateOf(initialProfile?.personalPhotoCapturedAt ?: 0L) }
    var showLiveCameraDialog by remember { mutableStateOf(false) }

    var idFrontPhoto by remember {
        mutableStateOf(initialProfile?.idFrontPhoto?.ifBlank { initialProfile.idPhoto } ?: "")
    }
    var idBackPhoto by remember { mutableStateOf(initialProfile?.idBackPhoto ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(initialProfile?.id) {
        if (initialProfile != null) {
            fullName = initialProfile.fullName.ifBlank { defaultName }
            phone = initialProfile.phone
            ageText = (initialProfile.age.takeIf { it > 0L } ?: 30L).toString()
            bloodType = initialProfile.bloodType.ifBlank { "O+" }
            allergies = initialProfile.allergies
            conditions = initialProfile.conditions
            emergencyContact = initialProfile.emergencyContact
            insuranceProvider = initialProfile.insuranceProvider
            email = initialProfile.email.ifBlank { defaultEmail }
            nationalId = initialProfile.nationalId
            personalPhoto = initialProfile.personalPhoto
            personalPhotoVerified = initialProfile.personalPhotoVerified
            personalPhotoVerificationMethod = initialProfile.personalPhotoVerificationMethod
            personalPhotoCapturedAt = initialProfile.personalPhotoCapturedAt
            idFrontPhoto = initialProfile.idFrontPhoto.ifBlank { initialProfile.idPhoto }
            idBackPhoto = initialProfile.idBackPhoto
        }
    }

    val idFrontPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = PhotoCodec.encodeUriToCompactBase64(context, uri)
                if (!encoded.isNullOrBlank()) idFrontPhoto = encoded
            }
        }
    }

    val idBackPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = PhotoCodec.encodeUriToCompactBase64(context, uri)
                if (!encoded.isNullOrBlank()) idBackPhoto = encoded
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Section 1: Blood Type, Allergies & Chronic Conditions
        item {
            EditorCard(
                icon = Icons.Filled.Bloodtype,
                title = strings.medicalSummaryTitle,
            ) {
                Text(
                    text = strings.bloodTypeLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    bloodTypes.forEach { bt ->
                        FilterChip(
                            selected = bloodType == bt,
                            onClick = { bloodType = bt },
                            leadingIcon = if (bloodType == bt) {
                                {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            } else {
                                null
                            },
                            label = { Text(bt, fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.testTag("blood_type_chip_$bt"),
                        )
                    }
                }

                // Known Allergies + Quick Tag Chips
                OutlinedTextField(
                    value = allergies,
                    onValueChange = { if (it.length <= 380) allergies = it },
                    label = { Text(strings.allergiesLabel) },
                    placeholder = { Text(strings.noAllergiesRecorded) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("health_profile_allergies_input"),
                )
                Text(
                    text = strings.quickSuggestionsHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val activeAllergies = remember(allergies) { parseClinicalTags(allergies) }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    strings.commonAllergiesSuggestions.forEach { suggestion ->
                        val selected = activeAllergies.any { it.equals(suggestion, ignoreCase = true) }
                        FilterChip(
                            selected = selected,
                            onClick = { allergies = toggleClinicalTag(allergies, suggestion) },
                            label = { Text(suggestion) },
                        )
                    }
                }

                // Chronic Conditions + Quick Tag Chips
                OutlinedTextField(
                    value = conditions,
                    onValueChange = { if (it.length <= 380) conditions = it },
                    label = { Text(strings.conditionsLabel) },
                    placeholder = { Text(strings.noConditionsRecorded) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("health_profile_conditions_input"),
                )
                val activeConditions = remember(conditions) { parseClinicalTags(conditions) }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    strings.commonConditionsSuggestions.forEach { suggestion ->
                        val selected = activeConditions.any { it.equals(suggestion, ignoreCase = true) }
                        FilterChip(
                            selected = selected,
                            onClick = { conditions = toggleClinicalTag(conditions, suggestion) },
                            label = { Text(suggestion) },
                        )
                    }
                }
            }
        }

        // Section 2: Emergency & Insurance
        item {
            EditorCard(
                icon = Icons.Filled.ContactPhone,
                title = strings.emergencyInsuranceTitle,
            ) {
                OutlinedTextField(
                    value = emergencyContact,
                    onValueChange = { if (it.length <= 150) emergencyContact = it },
                    label = { Text(strings.emergencyContactLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("health_profile_emergency_input"),
                )
                OutlinedTextField(
                    value = insuranceProvider,
                    onValueChange = { if (it.length <= 110) insuranceProvider = it },
                    label = { Text(strings.insuranceLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("health_profile_insurance_input"),
                )
            }
        }

        // Section 3: Personal & Identity Information
        item {
            EditorCard(
                icon = Icons.Filled.MedicalInformation,
                title = strings.personalIdentityTitle,
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        if (it.length <= 110) {
                            fullName = it
                            validationError = null
                        }
                    },
                    label = { Text(strings.fullNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("health_profile_name_input"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = {
                            if (it.length <= 3) {
                                ageText = it.filter { ch -> ch.isDigit() }
                                validationError = null
                            }
                        },
                        label = { Text(strings.ageLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.8f)
                            .testTag("health_profile_age_input"),
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { if (it.length <= 35) phone = it },
                        label = { Text(strings.phoneLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("health_profile_phone_input"),
                    )
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = { if (it.length <= 150) email = it },
                    label = { Text(strings.emailLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("health_profile_email_input"),
                )
                OutlinedTextField(
                    value = nationalId,
                    onValueChange = { if (it.length <= 40) nationalId = it },
                    label = { Text(strings.nationalIdLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("health_profile_national_id_input"),
                )

                ProfilePhotoPickerCard(
                    title = if (personalPhotoVerified) {
                        "${strings.personalPhotoLabel} (${strings.liveVerifiedBadge})"
                    } else {
                        strings.personalPhotoLabel
                    },
                    base64 = personalPhoto,
                    isCircle = true,
                    placeholderIcon = Icons.Filled.Person,
                    buttonText = if (personalPhoto.isBlank()) strings.liveCameraAction else strings.retakeLivePhotoAction,
                    onClick = { showLiveCameraDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("health_profile_personal_photo_picker"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProfilePhotoPickerCard(
                        title = strings.idFrontPhotoLabel,
                        base64 = idFrontPhoto,
                        isCircle = false,
                        placeholderIcon = Icons.Filled.Badge,
                        buttonText = if (idFrontPhoto.isBlank()) strings.pickPhotoAction else strings.changePhotoAction,
                        onClick = {
                            idFrontPhotoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("health_profile_id_front_photo_picker"),
                    )
                    ProfilePhotoPickerCard(
                        title = strings.idBackPhotoLabel,
                        base64 = idBackPhoto,
                        isCircle = false,
                        placeholderIcon = Icons.Filled.Badge,
                        buttonText = if (idBackPhoto.isBlank()) strings.pickPhotoAction else strings.changePhotoAction,
                        onClick = {
                            idBackPhotoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("health_profile_id_back_photo_picker"),
                    )
                }
            }
        }

        if (validationError != null) {
            item {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                )
            }
        }

        // Save / Cancel Actions
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (canCancel) {
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) {
                        Text(strings.cancel)
                    }
                }
                Button(
                    onClick = {
                        val trimmedName = fullName.trim()
                        val parsedAge = ageText.toIntOrNull()
                        if (trimmedName.isBlank() || parsedAge == null || parsedAge !in 0..130) {
                            validationError = strings.healthProfileValidationMsg
                        } else {
                            validationError = null
                            onSave(
                                trimmedName,
                                phone.trim(),
                                parsedAge,
                                bloodType,
                                allergies.trim(),
                                conditions.trim(),
                                emergencyContact.trim(),
                                insuranceProvider.trim(),
                                email.trim(),
                                nationalId.trim(),
                                personalPhoto,
                                personalPhotoVerified,
                                personalPhotoVerificationMethod,
                                personalPhotoCapturedAt,
                                idFrontPhoto,
                                idBackPhoto,
                            )
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(52.dp)
                        .testTag("health_profile_save_button"),
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(strings.saveHealthProfileAction)
                    }
                }
            }
        }
    }

    if (showLiveCameraDialog) {
        LiveCameraVerificationDialog(
            onDismiss = { showLiveCameraDialog = false },
            onCaptured = { capture ->
                personalPhoto = capture.base64
                personalPhotoVerified = capture.verified
                personalPhotoVerificationMethod = capture.method
                personalPhotoCapturedAt = capture.capturedAtMillis
                showLiveCameraDialog = false
            },
        )
    }
}

@Composable
private fun EditorCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: @Composable () -> Unit,
) {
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            content()
        }
    }
}

@Composable
private fun ProfilePhotoPickerCard(
    title: String,
    base64: String,
    isCircle: Boolean,
    placeholderIcon: androidx.compose.ui.graphics.vector.ImageVector,
    buttonText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bitmap = remember(base64) { PhotoCodec.decodeBase64ToImageBitmap(base64) }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(if (isCircle) CircleShape else RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = placeholderIcon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.AddAPhoto,
                    contentDescription = buttonText,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = buttonText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

private fun toggleClinicalTag(currentRaw: String, tag: String): String {
    val tags = parseClinicalTags(currentRaw).toMutableList()
    val existingIndex = tags.indexOfFirst { it.equals(tag, ignoreCase = true) }
    if (existingIndex >= 0) {
        tags.removeAt(existingIndex)
    } else {
        tags.add(tag)
    }
    return tags.joinToString(", ")
}
