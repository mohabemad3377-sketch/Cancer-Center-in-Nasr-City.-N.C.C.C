package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DocumentSignature
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.OfficialSignatureSeal
import com.example.ui.util.OfficialSignerRole
import com.example.ui.viewmodel.UiState
import java.util.Locale

fun decodeBase64PngBitmap(base64: String): ImageBitmap? {
    if (base64.isBlank()) return null
    return try {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
}

private data class InkColorOption(
    val id: String,
    val color: Color,
    val labelEn: String,
    val labelAr: String,
)

private val INK_COLOR_OPTIONS = listOf(
    InkColorOption("navy", Color(0xFF0C304A), "Navy Ink", "حبر كحلي"),
    InkColorOption("black", Color(0xFF111827), "Obsidian", "أسود رسمي"),
    InkColorOption("teal", Color(0xFF0B5D6B), "Clinical Teal", "أزرق طبي"),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DocumentSignatureSheet(
    initialDocumentId: String,
    initialDocumentType: String,
    initialDocumentTitle: String,
    signerName: String,
    signerRole: OfficialSignerRole,
    sessionEmail: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSaveSignature: (
        documentId: String,
        documentType: String,
        documentTitle: String,
        signerName: String,
        signerRole: String,
        signatureImageBase64: String,
        tamperDigest: String,
        signedAtLabel: String,
        onDone: () -> Unit,
    ) -> Unit,
) {
    val strings = LocalClinicStrings.current
    val lang = com.example.ui.localization.LocalClinicLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val padState = rememberSignaturePadState()

    var documentTitle by remember(initialDocumentTitle) { mutableStateOf(initialDocumentTitle) }
    var documentType by remember(initialDocumentType) { mutableStateOf(initialDocumentType) }
    var activeSignerName by remember(signerName) { mutableStateOf(signerName) }
    var selectedInk by remember { mutableStateOf(INK_COLOR_OPTIONS.first()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val actualTimeLabel = remember { OfficialSignatureSeal.currentTimestampFormatted() }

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
                .padding(horizontal = 22.dp)
                .navigationBarsPadding()
                .testTag("document_signature_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Draw,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Column {
                    Text(
                        text = strings.signMedicalDocumentTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = actualTimeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            OutlinedTextField(
                value = documentTitle,
                onValueChange = { documentTitle = it },
                label = { Text(strings.documentTitleLabel) },
                placeholder = { Text(strings.documentTitlePlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("document_signature_title_input"),
            )

            OutlinedTextField(
                value = activeSignerName,
                onValueChange = { activeSignerName = it },
                label = { Text(strings.signerFullNameInputLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("document_signature_signer_input"),
            )

            Text(
                text = strings.documentTypeLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    DocumentSignature.TYPE_MEDICAL_RECORD to strings.docTypeMedicalRecord,
                    DocumentSignature.TYPE_PATIENT_PROFILE to strings.docTypePatientProfile,
                    DocumentSignature.TYPE_VISIT_CONSENT to strings.docTypeVisitConsent,
                ).forEach { (typeCode, label) ->
                    FilterChip(
                        selected = documentType == typeCode,
                        onClick = { documentType = typeCode },
                        label = { Text(label) },
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = strings.signaturePenColorLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                INK_COLOR_OPTIONS.forEach { option ->
                    FilterChip(
                        selected = selectedInk.id == option.id,
                        onClick = { selectedInk = option },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(option.color),
                            )
                        },
                        label = {
                            Text(
                                text = if (lang == com.example.ui.localization.ClinicLanguage.AR) {
                                    option.labelAr
                                } else {
                                    option.labelEn
                                },
                                maxLines = 1,
                            )
                        },
                    )
                }
            }

            SignaturePadCanvas(
                state = padState,
                title = strings.signMedicalDocumentTitle,
                hint = strings.signaturePadDocumentHint,
                clearLabel = strings.clearSignatureAction,
                canvasTag = "document_signature_canvas",
                inkColor = selectedInk.color,
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = "${signerRole.displayLabel(strings)} • ${sessionEmail.ifBlank { "Firebase Auth" }}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            if (!validationError.isNullOrBlank()) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("document_signature_error"),
                )
            }

            Button(
                onClick = {
                    if (!padState.hasSignature) {
                        validationError = strings.signatureDrawRequiredMsg
                        return@Button
                    }
                    val pngBase64 = padState.exportPngBase64()
                    if (pngBase64.length < 20) {
                        validationError = strings.signatureDrawRequiredMsg
                        return@Button
                    }
                    validationError = null
                    val finalTitle = documentTitle.trim().ifBlank { strings.signMedicalDocumentTitle }
                    val finalSigner = activeSignerName.trim().ifBlank { signerName.ifBlank { "Patient" } }
                    val timestampNow = OfficialSignatureSeal.currentTimestampFormatted()
                    val tamperDigest = OfficialSignatureSeal.computeTamperDigest(
                        documentType = documentType,
                        referenceId = initialDocumentId,
                        timestamp = timestampNow,
                        extraPayload = "$finalTitle|$finalSigner|$sessionEmail|${pngBase64.take(96)}",
                    )
                    onSaveSignature(
                        initialDocumentId,
                        documentType,
                        finalTitle,
                        finalSigner,
                        signerRole.id,
                        pngBase64,
                        tamperDigest,
                        timestampNow,
                        onDismiss,
                    )
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(bottom = 8.dp)
                    .testTag("save_document_signature_button"),
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(strings.saveSignatureToFirestoreAction, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SignedDocumentsGalleryCard(
    signaturesState: UiState<List<DocumentSignature>>,
    onSignNewClick: () -> Unit,
    onDeleteSignature: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalClinicStrings.current
    val signatures = (signaturesState as? UiState.Success)?.data.orEmpty()

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("signed_documents_gallery_card"),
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Draw,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = strings.signedDocumentsGalleryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = strings.signedDocumentsGallerySubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Button(
                    onClick = onSignNewClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_new_document_signature_button"),
                ) {
                    Icon(Icons.Filled.Draw, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.signMedicalDocumentAction, maxLines = 1)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

            when (signaturesState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }

                is UiState.Error -> {
                    Text(
                        text = signaturesState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                is UiState.Success -> {
                    if (signatures.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = strings.noSignedDocumentsTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = strings.noSignedDocumentsBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            signatures.forEach { sig ->
                                SignedDocumentSignatureRow(
                                    signature = sig,
                                    onDelete = { onDeleteSignature(sig.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SignedDocumentSignatureRow(
    signature: DocumentSignature,
    onDelete: (() -> Unit)? = null,
) {
    val strings = LocalClinicStrings.current
    val bitmap = remember(signature.signatureImageBase64) {
        decodeBase64PngBitmap(signature.signatureImageBase64)
    }
    val typeLabel = when (signature.documentType) {
        DocumentSignature.TYPE_PATIENT_PROFILE -> strings.docTypePatientProfile
        DocumentSignature.TYPE_VISIT_CONSENT -> strings.docTypeVisitConsent
        else -> strings.docTypeMedicalRecord
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("signed_document_card_${signature.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = typeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = strings.documentSignedBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }
                    Text(
                        text = signature.documentTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_signed_document_${signature.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = strings.deleteRecordAction,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            if (bitmap != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp),
                ) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = signature.documentTitle,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                    )
                }
            }

            Text(
                text = String.format(
                    Locale.getDefault(),
                    strings.signedBySessionFormat,
                    signature.signerName,
                    signature.sessionEmail.ifBlank { signature.userId.take(10) },
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = signature.signedAtLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = signature.tamperDigest.take(16),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
