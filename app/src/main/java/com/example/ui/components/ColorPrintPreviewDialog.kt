package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Appointment
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.HealthRecord
import com.example.data.model.OutpatientBooking
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.ColorPrintDocumentSpec
import com.example.ui.util.DigitalColorPrintManager
import com.example.ui.util.MedicalSummaryExportPayload
import com.example.ui.util.OfficialSignatureConfirmation
import com.example.ui.util.OfficialSignatureSeal
import com.example.ui.util.OfficialSignerRole
import com.example.ui.util.QrBarcodeSecurityService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class ColorPrintPreviewRequest(
    val spec: ColorPrintDocumentSpec,
    val initialRole: OfficialSignerRole,
    val initialSignerName: String,
)

class ColorPrintPreviewController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val defaultSignerNameProvider: () -> String,
    private val defaultRoleProvider: () -> OfficialSignerRole,
    private val confirmedMessageProvider: () -> String,
    private val unavailableMessageProvider: () -> String,
    private val onNotifyMessage: (String) -> Unit,
) {
    var activeRequest by mutableStateOf<ColorPrintPreviewRequest?>(null)
        private set

    fun openWithSpecBuilder(builder: () -> ColorPrintDocumentSpec) {
        scope.launch {
            val spec = withContext(Dispatchers.IO) { builder() }
            val userRole = defaultRoleProvider()
            val resolvedRole = if (userRole != OfficialSignerRole.PATIENT_USER) userRole else spec.defaultRole
            activeRequest = ColorPrintPreviewRequest(
                spec = spec,
                initialRole = resolvedRole,
                initialSignerName = defaultSignerNameProvider().ifBlank { resolvedRole.labelEn },
            )
        }
    }

    fun previewMedicalSummary(
        payload: MedicalSummaryExportPayload,
        patientSignatureBitmap: Bitmap? = null,
    ) {
        openWithSpecBuilder {
            DigitalColorPrintManager.buildMedicalSummarySpec(
                context = context,
                payload = payload,
                patientSignatureBitmap = patientSignatureBitmap,
            )
        }
    }

    fun previewAppointmentTicket(
        appointment: Appointment,
        patientName: String,
        patientSignatureBitmap: Bitmap? = null,
    ) {
        openWithSpecBuilder {
            DigitalColorPrintManager.buildAppointmentTicketSpec(
                context = context,
                appointment = appointment,
                patientName = patientName,
                patientSignatureBitmap = patientSignatureBitmap,
            )
        }
    }

    fun previewOutpatientPass(
        booking: OutpatientBooking,
        patientSignatureBitmap: Bitmap? = null,
    ) {
        openWithSpecBuilder {
            DigitalColorPrintManager.buildOutpatientPassSpec(
                context = context,
                booking = booking,
                patientSignatureBitmap = patientSignatureBitmap,
            )
        }
    }

    fun previewCommitteeDossier(
        caseBooking: CommitteeCaseBooking,
        patientSignatureBitmap: Bitmap? = null,
    ) {
        openWithSpecBuilder {
            DigitalColorPrintManager.buildCommitteeDossierSpec(
                context = context,
                caseBooking = caseBooking,
                patientSignatureBitmap = patientSignatureBitmap,
            )
        }
    }

    fun previewClinicServicesDirectory(lang: ClinicLanguage) {
        openWithSpecBuilder {
            DigitalColorPrintManager.buildClinicServicesDirectorySpec(lang)
        }
    }

    fun previewHealthRecord(
        record: HealthRecord,
        patientName: String = "",
        patientEmail: String = "",
        patientSignatureBitmap: Bitmap? = null,
    ) {
        openWithSpecBuilder {
            DigitalColorPrintManager.buildHealthRecordSpec(
                context = context,
                record = record,
                patientName = patientName,
                patientEmail = patientEmail,
                patientSignatureBitmap = patientSignatureBitmap,
            )
        }
    }

    fun dismiss() {
        activeRequest = null
    }

    fun confirmAndLaunchPrint(
        spec: ColorPrintDocumentSpec,
        confirmation: OfficialSignatureConfirmation,
    ) {
        val started = DigitalColorPrintManager.launchConfirmedColorPrint(
            context = context,
            spec = spec,
            confirmation = confirmation,
        )
        activeRequest = null
        onNotifyMessage(if (started) confirmedMessageProvider() else unavailableMessageProvider())
    }
}

val LocalColorPrintPreview = staticCompositionLocalOf<ColorPrintPreviewController?> { null }

@Composable
fun rememberColorPrintPreviewController(
    defaultSignerName: String,
    defaultRole: OfficialSignerRole,
    onNotifyMessage: (String) -> Unit,
): ColorPrintPreviewController {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalClinicStrings.current
    val currentName by rememberUpdatedState(defaultSignerName)
    val currentRole by rememberUpdatedState(defaultRole)
    val currentStrings by rememberUpdatedState(strings)
    val currentOnNotify by rememberUpdatedState(onNotifyMessage)

    return remember(context, scope) {
        ColorPrintPreviewController(
            context = context,
            scope = scope,
            defaultSignerNameProvider = { currentName },
            defaultRoleProvider = { currentRole },
            confirmedMessageProvider = { currentStrings.colorPrintConfirmedMsg },
            unavailableMessageProvider = { currentStrings.printUnavailableMsg },
            onNotifyMessage = { msg -> currentOnNotify(msg) },
        )
    }
}

// High-contrast physical A4 paper ink tokens matching PrintedPdfDocument color palette
private val PrintPaperBg = Color(0xFFFCFEFE)
private val PrintHeaderTeal = Color(0xFF0A756B)
private val PrintHeaderSapphire = Color(0xFF154D86)
private val PrintSectionCardBg = Color(0xFFF3F9F9)
private val PrintSectionCardBorder = Color(0xFFBEDAD6)
private val PrintBadgeBg = Color(0xFFCFF2ED)
private val PrintBadgeText = Color(0xFF03342F)
private val PrintInkDark = Color(0xFF182A2E)
private val PrintPrivacyBg = Color(0xFFECF4FF)
private val PrintSealBg = Color(0xFFE8F7F4)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPrintPreviewDialog(
    spec: ColorPrintDocumentSpec,
    initialRole: OfficialSignerRole,
    initialSignerName: String,
    onDismiss: () -> Unit,
    onConfirmAndPrint: (OfficialSignatureConfirmation) -> Unit,
) {
    val strings = LocalClinicStrings.current

    var selectedRole by remember(spec.referenceId, initialRole) { mutableStateOf(initialRole) }
    var signerName by remember(spec.referenceId, initialSignerName) {
        mutableStateOf(initialSignerName.ifBlank { initialRole.labelEn })
    }
    var esignConfirmed by remember(spec.referenceId) { mutableStateOf(false) }
    var showHandwrittenPad by remember(spec.referenceId) { mutableStateOf(false) }
    var validationError by remember(spec.referenceId) { mutableStateOf(false) }
    val signaturePadState = rememberSignaturePadState()

    var liveTimestamp by remember { mutableStateOf(OfficialSignatureSeal.currentTimestampFormatted()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            liveTimestamp = OfficialSignatureSeal.currentTimestampFormatted()
        }
    }

    val digest = remember(spec.documentType, spec.referenceId, liveTimestamp.take(16), selectedRole, signerName) {
        OfficialSignatureSeal.computeTamperDigest(
            documentType = spec.documentType,
            referenceId = spec.referenceId,
            timestamp = liveTimestamp.take(16),
            extraPayload = "COLOR_PRINT_PREVIEW|${selectedRole.id}|${signerName.trim()}",
        )
    }

    val qrPayload = remember(spec.documentType, spec.referenceId, digest, selectedRole, signerName, liveTimestamp.take(16)) {
        "NCCC-VERIFIED|${spec.documentType}|${spec.referenceId}|$liveTimestamp|$digest|role=${selectedRole.id}|signer=${signerName.trim()}|${OfficialSignatureSeal.DEVELOPER_SIGNATURE_NAME}"
    }

    val previewQrBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = qrPayload) {
        value = withContext(Dispatchers.Default) {
            QrBarcodeSecurityService.generateQrCodeImageBitmap(qrPayload, sizePx = 220)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 16.dp)
                .fillMaxWidth()
                .widthIn(max = 820.dp)
                .fillMaxHeight(0.94f)
                .testTag("color_print_preview_dialog"),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top 2030 Luxury Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary,
                                ),
                            ),
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.18f),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Print,
                                    contentDescription = strings.colorPrintPreviewDialogTitle,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(22.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = strings.colorPrintPreviewDialogTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = strings.colorPrintPreviewSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_print_preview_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = strings.cancel,
                                tint = Color.White,
                            )
                        }
                    }
                }

                // Scrollable A4 Color Preview & Role E-Signature Confirmation
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Live Actual Date/Time & Privacy Shield Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("privacy_shield_banner"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = strings.privacyShieldTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                            Text(
                                text = strings.privacyShieldBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = "${strings.actualDateTimeLiveLabel}: $liveTimestamp • SHA-256: $digest",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    // Simulated Full-Color A4 Document Sheet (1-to-1 Color Print Output)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PrintPaperBg,
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.2.dp, PrintSectionCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("color_print_preview_sheet"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            // Color PDF Banner
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(PrintHeaderTeal, PrintHeaderSapphire),
                                        ),
                                    )
                                    .padding(14.dp),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = spec.headerTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = "${spec.headerSubtitle} • $liveTimestamp",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                    )
                                }
                            }

                            // PDF Privacy & Anti-Tamper Strip
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = PrintPrivacyBg,
                                border = BorderStroke(1.dp, PrintHeaderSapphire.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "PRIVACY & ANTI-TAMPER LOCK • وثيقة طبية سرية محمية ضد التلاعب ($liveTimestamp)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrintHeaderSapphire,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                )
                            }

                            // Color Document Sections
                            spec.sections.forEach { sec ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = PrintSectionCardBg,
                                    border = BorderStroke(1.dp, PrintSectionCardBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = sec.title,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = PrintHeaderSapphire,
                                                modifier = Modifier.weight(1f),
                                            )
                                            if (sec.badgeText.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = PrintBadgeBg,
                                                ) {
                                                    Text(
                                                        text = sec.badgeText,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PrintBadgeText,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    )
                                                }
                                            }
                                        }
                                        sec.lines.forEach { line ->
                                            Text(
                                                text = line,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = PrintInkDark,
                                            )
                                        }
                                    }
                                }
                            }

                            // Existing Patient / Physician / Live Handwritten Signatures Preview
                            val liveDrawnBitmap = remember(showHandwrittenPad, signaturePadState.strokeVersion) {
                                if (showHandwrittenPad && signaturePadState.hasSignature) {
                                    signaturePadState.renderBitmap()?.asImageBitmap()
                                } else {
                                    null
                                }
                            }
                            if (spec.patientSignature != null || spec.physicianSignature != null || liveDrawnBitmap != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = PrintSectionCardBg,
                                    border = BorderStroke(1.dp, PrintSectionCardBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        if (spec.patientSignature != null || spec.physicianSignature != null) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            ) {
                                                spec.patientSignature?.let { bmp ->
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                                    ) {
                                                        Text(
                                                            text = strings.patientEsignSectionTitle,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = PrintHeaderTeal,
                                                            fontWeight = FontWeight.Bold,
                                                        )
                                                        Image(
                                                            bitmap = bmp.asImageBitmap(),
                                                            contentDescription = strings.patientEsignSectionTitle,
                                                            contentScale = ContentScale.Fit,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(64.dp),
                                                        )
                                                    }
                                                }
                                                spec.physicianSignature?.let { bmp ->
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                                    ) {
                                                        Text(
                                                            text = spec.physicianSignerLabel.ifBlank { strings.signaturePadTitle },
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = PrintHeaderTeal,
                                                            fontWeight = FontWeight.Bold,
                                                        )
                                                        Image(
                                                            bitmap = bmp.asImageBitmap(),
                                                            contentDescription = strings.signaturePadTitle,
                                                            contentScale = ContentScale.Fit,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(64.dp),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        liveDrawnBitmap?.let { drawnImg ->
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("print_preview_live_drawn_signature"),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Text(
                                                    text = "${selectedRole.displayLabel(strings)}: ${signerName.ifBlank { selectedRole.labelEn }}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = PrintHeaderSapphire,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                Image(
                                                    bitmap = drawnImg,
                                                    contentDescription = strings.patientEsignSectionTitle,
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(60.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Official Anti-Tamper Developer & Role Seal + Scannable QR Preview
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PrintSealBg,
                                border = BorderStroke(1.dp, PrintHeaderTeal.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = strings.officialSignatureSealTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PrintHeaderTeal,
                                        )
                                        Text(
                                            text = OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PrintHeaderSapphire,
                                        )
                                        Text(
                                            text = "${selectedRole.displayLabel(strings)} — ${signerName.ifBlank { selectedRole.labelEn }}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = PrintInkDark,
                                        )
                                        Text(
                                            text = "$liveTimestamp • SHA-256: $digest",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = FontFamily.Monospace,
                                            color = PrintInkDark.copy(alpha = 0.8f),
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, PrintSectionCardBorder),
                                        modifier = Modifier.size(72.dp),
                                    ) {
                                        val bmp = previewQrBitmap
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp,
                                                contentDescription = strings.viewQrPassAction,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(4.dp),
                                            )
                                        } else {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.QrCode2,
                                                    contentDescription = strings.viewQrPassAction,
                                                    tint = PrintHeaderTeal,
                                                    modifier = Modifier.size(34.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

                    // Universal Role & Signer Identity Confirmation Panel
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = strings.signerRoleSelectorTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OfficialSignerRole.entries.forEach { role ->
                                    val roleIcon = when (role) {
                                        OfficialSignerRole.PATIENT_USER -> Icons.Filled.Person
                                        OfficialSignerRole.ADMIN -> Icons.Filled.AdminPanelSettings
                                        OfficialSignerRole.STAFF_EMPLOYEE -> Icons.Filled.Badge
                                        OfficialSignerRole.DOCTOR -> Icons.Filled.MedicalServices
                                        OfficialSignerRole.CONSULTANT -> Icons.Filled.WorkspacePremium
                                    }
                                    FilterChip(
                                        selected = selectedRole == role,
                                        onClick = {
                                            selectedRole = role
                                            validationError = false
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = roleIcon,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = role.displayLabel(strings),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("print_role_chip_${role.id}"),
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = signerName,
                                onValueChange = {
                                    signerName = it
                                    validationError = false
                                },
                                label = { Text(strings.signerFullNameInputLabel) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("print_signer_name_input"),
                            )

                            // Optional Drawn Handwritten Signature Attachment
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Draw,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = strings.addHandwrittenEsignToggle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Switch(
                                    checked = showHandwrittenPad,
                                    onCheckedChange = { showHandwrittenPad = it },
                                    modifier = Modifier.testTag("print_draw_esign_toggle"),
                                )
                            }

                            AnimatedVisibility(visible = showHandwrittenPad) {
                                SignaturePadCanvas(
                                    state = signaturePadState,
                                    title = "${selectedRole.displayLabel(strings)} — ${strings.patientEsignSectionTitle}",
                                    hint = strings.signaturePadHint,
                                    clearLabel = strings.clearSignatureAction,
                                    canvasTag = "print_preview_signature_canvas",
                                )
                            }

                            // Mandatory Universal Electronic Signature & Privacy Confirmation Switch
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (esignConfirmed) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (validationError) 1.5.dp else 1.dp,
                                    color = when {
                                        validationError -> MaterialTheme.colorScheme.error
                                        esignConfirmed -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.outline
                                    },
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Text(
                                            text = strings.universalEsignConfirmationLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "${strings.roleEsignAttestationLabel} • ${OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    Switch(
                                        checked = esignConfirmed,
                                        onCheckedChange = {
                                            esignConfirmed = it
                                            if (it) validationError = false
                                        },
                                        modifier = Modifier.testTag("print_preview_confirm_esign_switch"),
                                    )
                                }
                            }

                            if (validationError) {
                                Text(
                                    text = strings.confirmEsignBeforePrintError,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.testTag("print_preview_error_text"),
                                )
                            }
                        }
                    }
                }

                // Bottom Sticky Confirm & Print Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("cancel_print_preview_button"),
                        ) {
                            Text(strings.cancel)
                        }
                        Button(
                            onClick = {
                                val cleanName = signerName.trim()
                                if (!esignConfirmed || cleanName.isEmpty()) {
                                    validationError = true
                                    return@Button
                                }
                                val actualNow = OfficialSignatureSeal.currentTimestampFormatted()
                                val finalDigest = OfficialSignatureSeal.computeTamperDigest(
                                    documentType = spec.documentType,
                                    referenceId = spec.referenceId,
                                    timestamp = actualNow,
                                    extraPayload = "COLOR_PRINT_PREVIEW|${selectedRole.id}|$cleanName",
                                )
                                val drawnBitmap = if (showHandwrittenPad && signaturePadState.hasSignature) {
                                    OfficialSignatureSeal.decodeBase64Bitmap(signaturePadState.exportPngBase64())
                                } else {
                                    null
                                }
                                onConfirmAndPrint(
                                    OfficialSignatureConfirmation(
                                        role = selectedRole,
                                        signerName = cleanName,
                                        actualTimestamp = actualNow,
                                        tamperDigest = finalDigest,
                                        privacyConfirmed = true,
                                        electronicSignatureConfirmed = true,
                                        additionalSignatureBitmap = drawnBitmap,
                                    ),
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("confirm_and_print_color_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Print,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.confirmAndPrintColorAction,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
