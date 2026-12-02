package com.example.ui.auth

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.preferences.ClinicThemeMode
import com.example.ui.components.LiveCameraVerificationDialog
import com.example.ui.components.OfficialElectronicSignatureBanner
import com.example.ui.components.ThemeToggleChipButton
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.theme.LocalClinicDarkTheme
import com.example.ui.util.PhotoCodec
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class PendingRegistrationData(
    val fullName: String,
    val phone: String,
    val email: String,
    val nationalId: String,
    val personalPhotoBase64: String,
    val personalPhotoVerified: Boolean,
    val personalPhotoVerificationMethod: String,
    val personalPhotoCapturedAt: Long,
    val idFrontPhotoBase64: String,
    val idBackPhotoBase64: String,
    val age: Int,
    val bloodType: String,
    val insuranceProvider: String,
)

private enum class AuthMode {
    MANDATORY_VERIFIED_LOGIN,
    QUICK_SIGN_IN,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    themeMode: ClinicThemeMode = ClinicThemeMode.SYSTEM,
    onToggleThemeMode: (ClinicThemeMode) -> Unit = {},
    onToggleLanguage: (ClinicLanguage) -> Unit,
    onPendingRegistration: (PendingRegistrationData) -> Unit,
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val strings = LocalClinicStrings.current
    val currentLang = LocalClinicLanguage.current

    var authMode by remember { mutableStateOf(AuthMode.MANDATORY_VERIFIED_LOGIN) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Mandatory patient identity fields
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var nationalId by remember { mutableStateOf("") }
    var personalPhotoBase64 by remember { mutableStateOf("") }
    var personalPhotoVerified by remember { mutableStateOf(false) }
    var personalPhotoVerificationMethod by remember { mutableStateOf("") }
    var personalPhotoCapturedAt by remember { mutableStateOf(0L) }
    var showLiveCameraDialog by remember { mutableStateOf(false) }

    var idFrontPhotoBase64 by remember { mutableStateOf("") }
    var idBackPhotoBase64 by remember { mutableStateOf("") }
    var isProcessingIdFrontPhoto by remember { mutableStateOf(false) }
    var isProcessingIdBackPhoto by remember { mutableStateOf(false) }

    // Additional health card fields
    var ageText by remember { mutableStateOf("30") }
    var bloodType by remember { mutableStateOf("O+") }
    var insuranceProvider by remember { mutableStateOf("") }
    val bloodTypes = remember { listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-") }

    val idFrontPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingIdFrontPhoto = true
            scope.launch {
                val encoded = PhotoCodec.encodeUriToCompactBase64(context, uri)
                if (encoded != null) {
                    idFrontPhotoBase64 = encoded
                    errorMessage = null
                }
                isProcessingIdFrontPhoto = false
            }
        }
    }

    val idBackPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingIdBackPhoto = true
            scope.launch {
                val encoded = PhotoCodec.encodeUriToCompactBase64(context, uri)
                if (encoded != null) {
                    idBackPhotoBase64 = encoded
                    errorMessage = null
                }
                isProcessingIdBackPhoto = false
            }
        }
    }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        delay(350L)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background,
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(42.dp),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_clinic_launcher_merged_1794646598249),
                                contentDescription = strings.clinicName,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(3.dp),
                            )
                        }
                        Text(
                            text = strings.globalTopBarBadge,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ThemeToggleChipButton(
                            themeMode = themeMode,
                            isDarkActive = LocalClinicDarkTheme.current,
                            onToggleThemeMode = onToggleThemeMode,
                        )
                        Surface(
                            onClick = {
                                val next = if (currentLang == ClinicLanguage.EN) ClinicLanguage.AR else ClinicLanguage.EN
                                onToggleLanguage(next)
                            },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("auth_language_toggle"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Translate,
                                    contentDescription = strings.languageSettingTitle,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (currentLang == ClinicLanguage.EN) "العربية" else "EN",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Official merged institutional brand logo card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .height(152.dp)
                    .testTag("auth_merged_brand_logo"),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_clinic_brand_logo_1794646599975),
                    contentDescription = strings.clinicName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SegmentedButton(
                        selected = authMode == AuthMode.MANDATORY_VERIFIED_LOGIN,
                        onClick = {
                            authMode = AuthMode.MANDATORY_VERIFIED_LOGIN
                            errorMessage = null
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("auth_tab_register"),
                    ) {
                        Text(strings.registerTab, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    SegmentedButton(
                        selected = authMode == AuthMode.QUICK_SIGN_IN,
                        onClick = {
                            authMode = AuthMode.QUICK_SIGN_IN
                            errorMessage = null
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("auth_tab_login"),
                    ) {
                        Text(strings.loginTab, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = if (authMode == AuthMode.MANDATORY_VERIFIED_LOGIN) {
                        strings.mandatoryLoginTitle
                    } else {
                        strings.signInTitle
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (authMode == AuthMode.MANDATORY_VERIFIED_LOGIN) {
                        strings.mandatoryLoginSubtitle
                    } else {
                        strings.signInSubtitle
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(16.dp))

                if (authMode == AuthMode.QUICK_SIGN_IN) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            BenefitRow(
                                icon = Icons.Filled.CalendarMonth,
                                text = strings.signInBenefit1,
                            )
                            BenefitRow(
                                icon = Icons.Filled.VideoCall,
                                text = strings.signInBenefit2,
                            )
                            BenefitRow(
                                icon = Icons.Filled.Favorite,
                                text = strings.signInBenefit3,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_provider_notice"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = strings.authProviderNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // 1. Full Name
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { if (it.length <= 100) fullName = it },
                                label = { Text("${strings.fullNameLabel} *") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Person, contentDescription = null)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_fullname_input"),
                            )

                            // 2. Phone Number
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { if (it.length <= 35) phone = it },
                                label = { Text("${strings.phoneLabel} *") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Phone, contentDescription = null)
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_phone_input"),
                            )

                            // 3. Email Address
                            OutlinedTextField(
                                value = email,
                                onValueChange = { if (it.length <= 150) email = it },
                                label = { Text("${strings.emailLabel} *") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Email, contentDescription = null)
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_email_input"),
                            )

                            // 4. National ID Number
                            OutlinedTextField(
                                value = nationalId,
                                onValueChange = { if (it.length <= 40) nationalId = it },
                                label = { Text("${strings.nationalIdLabel} *") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Badge, contentDescription = null)
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_national_id_input"),
                            )

                            // 5. Live-Camera Anti-Bot Personal Photo
                            PhotoPickerTile(
                                title = "${strings.personalPhotoLabel} * (${strings.liveVerifiedBadge})",
                                photoBase64 = personalPhotoBase64,
                                isProcessing = false,
                                placeholderIcon = Icons.Filled.PhotoCamera,
                                uploadLabel = strings.liveCameraAction,
                                changeLabel = strings.retakeLivePhotoAction,
                                readyLabel = if (personalPhotoVerified) strings.liveVerifiedBadge else strings.photoAttachedBadge,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("upload_personal_photo_button"),
                                onClick = { showLiveCameraDialog = true },
                            )

                            // 6. National ID Front & Back Photo Pickers (Zero-permission Photo Picker)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                PhotoPickerTile(
                                    title = "${strings.idFrontPhotoLabel} *",
                                    photoBase64 = idFrontPhotoBase64,
                                    isProcessing = isProcessingIdFrontPhoto,
                                    placeholderIcon = Icons.Filled.AccountBox,
                                    uploadLabel = strings.pickPhotoAction,
                                    changeLabel = strings.changePhotoAction,
                                    readyLabel = strings.photoAttachedBadge,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("upload_id_front_photo_button"),
                                    onClick = {
                                        idFrontPhotoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                )

                                PhotoPickerTile(
                                    title = "${strings.idBackPhotoLabel} *",
                                    photoBase64 = idBackPhotoBase64,
                                    isProcessing = isProcessingIdBackPhoto,
                                    placeholderIcon = Icons.Filled.Badge,
                                    uploadLabel = strings.pickPhotoAction,
                                    changeLabel = strings.changePhotoAction,
                                    readyLabel = strings.photoAttachedBadge,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("upload_id_back_photo_button"),
                                    onClick = {
                                        idBackPhotoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                )
                            }

                            // Optional clinical card details
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedTextField(
                                    value = ageText,
                                    onValueChange = {
                                        if (it.length <= 3) ageText = it.filter { ch -> ch.isDigit() }
                                    },
                                    label = { Text(strings.ageLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(0.75f)
                                        .testTag("register_age_input"),
                                )
                                OutlinedTextField(
                                    value = insuranceProvider,
                                    onValueChange = { if (it.length <= 100) insuranceProvider = it },
                                    label = { Text(strings.insuranceLabel) },
                                    leadingIcon = {
                                        Icon(Icons.Filled.VerifiedUser, contentDescription = null)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1.45f)
                                        .testTag("register_insurance_input"),
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = strings.bloodTypeLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    bloodTypes.forEach { bt ->
                                        FilterChip(
                                            selected = bloodType == bt,
                                            onClick = { bloodType = bt },
                                            label = { Text(bt) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (authMode == AuthMode.MANDATORY_VERIFIED_LOGIN) {
                                "${strings.registrationSecurityNote} • ${strings.developerDashboardSubtitle}"
                            } else {
                                strings.registrationSecurityNote
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (errorMessage != null) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = errorMessage ?: "",
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        errorMessage = null
                        if (authMode == AuthMode.MANDATORY_VERIFIED_LOGIN) {
                            val trimmedEmail = email.trim()
                            val emailValid = trimmedEmail.contains("@") && trimmedEmail.contains(".")
                            if (
                                fullName.isBlank() ||
                                phone.isBlank() ||
                                !emailValid ||
                                nationalId.isBlank() ||
                                personalPhotoBase64.isBlank() ||
                                !personalPhotoVerified ||
                                idFrontPhotoBase64.isBlank() ||
                                idBackPhotoBase64.isBlank()
                            ) {
                                errorMessage = strings.mandatoryFieldsUpdatedValidationMsg
                                return@Button
                            }
                            onPendingRegistration(
                                PendingRegistrationData(
                                    fullName = fullName.trim(),
                                    phone = phone.trim(),
                                    email = trimmedEmail,
                                    nationalId = nationalId.trim(),
                                    personalPhotoBase64 = personalPhotoBase64,
                                    personalPhotoVerified = personalPhotoVerified,
                                    personalPhotoVerificationMethod = personalPhotoVerificationMethod,
                                    personalPhotoCapturedAt = personalPhotoCapturedAt,
                                    idFrontPhotoBase64 = idFrontPhotoBase64,
                                    idBackPhotoBase64 = idBackPhotoBase64,
                                    age = ageText.toIntOrNull()?.coerceIn(0, 130) ?: 30,
                                    bloodType = bloodType,
                                    insuranceProvider = insuranceProvider.trim(),
                                )
                            )
                        }
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            },
                        )
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag(
                            if (authMode == AuthMode.QUICK_SIGN_IN) "google_sign_in_button" else "google_register_button"
                        ),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp,
                        )
                    } else {
                        Text(
                            text = if (authMode == AuthMode.QUICK_SIGN_IN) {
                                strings.signInWithGoogle
                            } else {
                                strings.registerWithGoogle
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                OfficialElectronicSignatureBanner(
                    documentTitle = strings.signInTitle,
                    referenceId = "NCCC-AUTH",
                )

                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showLiveCameraDialog) {
        LiveCameraVerificationDialog(
            onDismiss = { showLiveCameraDialog = false },
            onCaptured = { capture ->
                personalPhotoBase64 = capture.base64
                personalPhotoVerified = capture.verified
                personalPhotoVerificationMethod = capture.method
                personalPhotoCapturedAt = capture.capturedAtMillis
                errorMessage = null
                showLiveCameraDialog = false
            },
        )
    }
}

@Composable
private fun PhotoPickerTile(
    title: String,
    photoBase64: String,
    isProcessing: Boolean,
    placeholderIcon: ImageVector,
    uploadLabel: String,
    changeLabel: String,
    readyLabel: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val previewBitmap = remember(photoBase64) { PhotoCodec.decodeBase64ToImageBitmap(photoBase64) }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (previewBitmap != null) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (previewBitmap != null) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            },
        ),
        modifier = modifier.height(132.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (isProcessing) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
            } else if (previewBitmap != null) {
                Image(
                    bitmap = previewBitmap,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
            } else {
                Icon(
                    imageVector = placeholderIcon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (previewBitmap != null) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "$readyLabel • $changeLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Text(
                        text = uploadLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun BenefitRow(
    icon: ImageVector,
    text: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
