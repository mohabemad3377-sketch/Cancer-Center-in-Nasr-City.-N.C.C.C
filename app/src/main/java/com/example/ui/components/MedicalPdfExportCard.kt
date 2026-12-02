package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.DigitalColorPrintManager
import com.example.ui.util.MedicalSummaryExportPayload
import com.example.ui.util.MedicalSummaryPdfExporter
import com.example.ui.util.QrBarcodeSecurityService
import com.example.ui.util.VerifiedQrDocument
import kotlinx.coroutines.launch

@Composable
fun MedicalPdfExportCard(
    payload: MedicalSummaryExportPayload,
    onNotifyMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val strings = LocalClinicStrings.current
    val printPreview = LocalColorPrintPreview.current
    val scope = rememberCoroutineScope()
    var isExporting by remember { mutableStateOf(false) }
    var activeQrDoc by remember { mutableStateOf<VerifiedQrDocument?>(null) }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isExporting = true
                val ok = MedicalSummaryPdfExporter.writePdfToUri(
                    context = context,
                    destinationUri = uri,
                    payload = payload,
                )
                isExporting = false
                onNotifyMessage(if (ok) strings.pdfSavedSuccessMsg else strings.pdfExportErrorMsg)
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .testTag("medical_pdf_export_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = strings.exportPdfTitle,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.exportPdfTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = strings.exportPdfSubtitle,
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
                    onClick = {
                        savePdfLauncher.launch(MedicalSummaryPdfExporter.defaultPdfFileName())
                    },
                    enabled = !isExporting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("export_pdf_save_button"),
                ) {
                    Icon(Icons.Filled.SaveAlt, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.savePdfLocallyAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            isExporting = true
                            val intent = MedicalSummaryPdfExporter.createSharePdfIntent(
                                context = context,
                                chooserTitle = strings.sharePdfAction,
                                payload = payload,
                            )
                            isExporting = false
                            if (intent != null) {
                                runCatching { context.startActivity(intent) }
                                    .onFailure { onNotifyMessage(strings.pdfExportErrorMsg) }
                            } else {
                                onNotifyMessage(strings.pdfExportErrorMsg)
                            }
                        }
                    },
                    enabled = !isExporting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("export_pdf_share_button"),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.sharePdfAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        if (printPreview != null) {
                            printPreview.previewMedicalSummary(payload)
                        } else {
                            val launched = DigitalColorPrintManager.printMedicalSummary(context, payload)
                            onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                        }
                    },
                    enabled = !isExporting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("export_pdf_color_print_button"),
                ) {
                    Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.printColorPreviewAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        activeQrDoc = QrBarcodeSecurityService.buildMedicalSummaryQr(payload)
                    },
                    enabled = !isExporting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(48.dp)
                        .testTag("export_pdf_qr_pass_button"),
                ) {
                    Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.viewQrPassAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            OfficialElectronicSignatureBanner(
                documentTitle = strings.exportPdfTitle,
                referenceId = payload.profile?.nationalId?.ifBlank { payload.patientEmail } ?: payload.patientEmail,
                compact = true,
            )
        }
    }

    activeQrDoc?.let { doc ->
        QrVerificationDialog(
            document = doc,
            onDismiss = { activeQrDoc = null },
            onPrintDocument = {
                if (printPreview != null) {
                    printPreview.previewMedicalSummary(payload)
                } else {
                    val launched = DigitalColorPrintManager.printMedicalSummary(context, payload)
                    onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                }
            },
            onNotifyMessage = onNotifyMessage,
        )
    }
}
