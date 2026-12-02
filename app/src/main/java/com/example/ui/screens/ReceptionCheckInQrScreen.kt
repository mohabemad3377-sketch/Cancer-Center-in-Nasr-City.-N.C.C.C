package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Appointment
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.HealthRecord
import com.example.data.model.OutpatientBooking
import com.example.data.model.PatientProfile
import com.example.data.model.VitalRecord
import com.example.ui.components.LocalColorPrintPreview
import com.example.ui.components.OfficialElectronicSignatureBanner
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.util.DigitalColorPrintManager
import com.example.ui.util.MedicalSummaryExportPayload
import com.example.ui.util.OfficialSignatureSeal
import com.example.ui.util.QrBarcodeSecurityService
import com.example.ui.util.QrVerificationResult
import com.example.ui.util.VerifiedQrDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed interface CheckInTarget {
    val key: String
    data object MasterPatientPass : CheckInTarget {
        override val key: String = "master_patient_pass"
    }
    data class DoctorVisit(val appointment: Appointment) : CheckInTarget {
        override val key: String = "doc_${appointment.id}"
    }
    data class OutpatientVisit(val booking: OutpatientBooking) : CheckInTarget {
        override val key: String = "out_${booking.id}"
    }
    data class CommitteeVisit(val caseBooking: CommitteeCaseBooking) : CheckInTarget {
        override val key: String = "com_${caseBooking.id}"
    }
}

@Composable
fun ReceptionCheckInQrScreen(
    patientUid: String,
    userDisplayName: String,
    userEmail: String,
    profile: PatientProfile?,
    appointments: List<Appointment>,
    outpatientBookings: List<OutpatientBooking>,
    committeeCases: List<CommitteeCaseBooking>,
    healthRecords: List<HealthRecord>,
    vitals: List<VitalRecord>,
    onBack: () -> Unit,
    onNotifyMessage: (String) -> Unit,
) {
    val strings = LocalClinicStrings.current
    val context = LocalContext.current
    val printPreview = LocalColorPrintPreview.current
    val todayIso = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())
    }

    val upcomingAppointments = remember(appointments, todayIso) {
        appointments.filter {
            it.status == Appointment.STATUS_CONFIRMED && it.appointmentDate >= todayIso
        }.sortedWith(compareBy<Appointment> { it.appointmentDate }.thenBy { it.appointmentTime })
    }
    val upcomingOutpatient = remember(outpatientBookings, todayIso) {
        outpatientBookings.filter {
            it.approvalStatus != OutpatientBooking.APPROVAL_CANCELLED &&
                it.approvalStatus != OutpatientBooking.APPROVAL_REJECTED &&
                it.appointmentDate >= todayIso
        }.sortedWith(compareBy<OutpatientBooking> { it.appointmentDate }.thenBy { it.appointmentTime })
    }
    val upcomingCommittee = remember(committeeCases, todayIso) {
        committeeCases.filter {
            it.status != CommitteeCaseBooking.STATUS_CANCELLED &&
                it.status != CommitteeCaseBooking.STATUS_REVIEWED &&
                it.committeeDate >= todayIso
        }.sortedBy { it.committeeDate }
    }

    val targets = remember(upcomingAppointments, upcomingOutpatient, upcomingCommittee) {
        buildList<CheckInTarget> {
            add(CheckInTarget.MasterPatientPass)
            upcomingAppointments.forEach { add(CheckInTarget.DoctorVisit(it)) }
            upcomingOutpatient.forEach { add(CheckInTarget.OutpatientVisit(it)) }
            upcomingCommittee.forEach { add(CheckInTarget.CommitteeVisit(it)) }
        }
    }

    var selectedTargetKey by remember { mutableStateOf(CheckInTarget.MasterPatientPass.key) }
    var issueTimestamp by remember { mutableStateOf(OfficialSignatureSeal.currentTimestampFormatted()) }
    var verificationResult by remember { mutableStateOf<QrVerificationResult?>(null) }

    val selectedTarget = targets.firstOrNull { it.key == selectedTargetKey } ?: CheckInTarget.MasterPatientPass
    val resolvedName = profile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName
    val resolvedEmail = profile?.email?.ifBlank { userEmail } ?: userEmail

    val activeQrDoc: VerifiedQrDocument = remember(
        selectedTarget,
        patientUid,
        profile,
        resolvedName,
        resolvedEmail,
        upcomingAppointments,
        upcomingOutpatient,
        upcomingCommittee,
        issueTimestamp,
    ) {
        when (selectedTarget) {
            is CheckInTarget.MasterPatientPass -> QrBarcodeSecurityService.buildPatientReceptionCheckInQr(
                patientUid = patientUid,
                profile = profile,
                userDisplayName = resolvedName,
                userEmail = resolvedEmail,
                upcomingAppointments = upcomingAppointments,
                upcomingOutpatient = upcomingOutpatient,
                upcomingCommittee = upcomingCommittee,
                issueTimestamp = issueTimestamp,
            )
            is CheckInTarget.DoctorVisit -> QrBarcodeSecurityService.buildDoctorAppointmentQr(
                appointment = selectedTarget.appointment,
                patientName = resolvedName,
                patientEmail = resolvedEmail,
            )
            is CheckInTarget.OutpatientVisit -> QrBarcodeSecurityService.buildOutpatientBookingQr(
                booking = selectedTarget.booking,
                patientName = resolvedName,
                patientEmail = resolvedEmail,
            )
            is CheckInTarget.CommitteeVisit -> QrBarcodeSecurityService.buildCommitteeCaseQr(
                caseItem = selectedTarget.caseBooking,
                patientName = resolvedName,
                patientEmail = resolvedEmail,
            )
        }
    }

    val qrImageBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = activeQrDoc.qrPayloadText) {
        value = withContext(Dispatchers.Default) {
            QrBarcodeSecurityService.generateQrCodeImageBitmap(activeQrDoc.qrPayloadText, sizePx = 560)
        }
    }

    val barcodeImageBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = activeQrDoc.referenceId) {
        value = withContext(Dispatchers.Default) {
            QrBarcodeSecurityService.generateCode128BarcodeBitmap(activeQrDoc.referenceId, widthPx = 640, heightPx = 150)
                ?.asImageBitmap()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("reception_checkin_qr_screen"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Navigation Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(48.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reception_qr_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.cancel,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.receptionCheckInTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = strings.receptionCheckInSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(48.dp),
                ) {
                    IconButton(
                        onClick = {
                            issueTimestamp = OfficialSignatureSeal.currentTimestampFormatted()
                            verificationResult = null
                        },
                        modifier = Modifier.testTag("refresh_qr_timestamp_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = strings.refreshCheckInCodeAction,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }

        // Select Check-In Target Chips
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = strings.receptionUpcomingApptsLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(targets, key = { it.key }) { target ->
                        val chipLabel = when (target) {
                            is CheckInTarget.MasterPatientPass -> strings.receptionMasterPassChip
                            is CheckInTarget.DoctorVisit -> "${target.appointment.doctorName} (${target.appointment.appointmentDate})"
                            is CheckInTarget.OutpatientVisit -> "${target.booking.clinicName} (#${target.booking.queueNumber})"
                            is CheckInTarget.CommitteeVisit -> "${target.caseBooking.committeeName} (${target.caseBooking.committeeDate})"
                        }
                        FilterChip(
                            selected = selectedTarget.key == target.key,
                            onClick = {
                                selectedTargetKey = target.key
                                verificationResult = null
                            },
                            label = {
                                Text(
                                    text = chipLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (target is CheckInTarget.MasterPatientPass) Icons.Filled.Badge else Icons.Filled.QrCode2,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier.testTag("reception_target_${target.key}"),
                        )
                    }
                }
            }
        }

        // Main Scannable QR & Reception Barcode Card
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                tonalElevation = 2.dp,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .testTag("reception_qr_pass_card"),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Ready Badge Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.QrCodeScanner,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = strings.receptionCheckInReadyBadge,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondary,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = strings.clinicAbbreviation,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    // Patient Name & Pass Title
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = resolvedName.ifBlank { resolvedEmail },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = activeQrDoc.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )
                    }

                    // Pure White High-Contrast QR Code Frame
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White,
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(252.dp)
                            .testTag("reception_qr_bitmap_box"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(14.dp),
                        ) {
                            val bmp = qrImageBitmap
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = strings.receptionCheckInTitle,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(224.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                )
                            } else {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(36.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    Text(
                        text = strings.receptionCheckInInstructions,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    // Standard 1D Code-128 Barcode Strip for Hardware Reception Scanners
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = strings.receptionBarcodeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .testTag("reception_code128_barcode_box"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            ) {
                                val bar = barcodeImageBitmap
                                if (bar != null) {
                                    Image(
                                        bitmap = bar,
                                        contentDescription = strings.receptionBarcodeLabel,
                                        contentScale = ContentScale.FillBounds,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(60.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = activeQrDoc.referenceId,
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    // Tamper-Proof Cryptographic Metadata
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ReceptionMetaRow(strings.qrActualTimestampLabel, activeQrDoc.issueTimestamp)
                            ReceptionMetaRow(strings.qrVerificationDigestLabel, activeQrDoc.tamperDigest, monospace = true)
                            ReceptionMetaRow(strings.notesLabel, activeQrDoc.detailsSummary)
                        }
                    }

                    // Anti-Tamper Live Integrity Check Button & Result
                    OutlinedButton(
                        onClick = {
                            verificationResult = QrBarcodeSecurityService.verifyQrPayloadIntegrity(activeQrDoc.qrPayloadText)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("verify_qr_integrity_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(strings.receptionVerifyPassButton)
                    }

                    verificationResult?.let { res ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (res.isValid) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qr_integrity_result_banner"),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = if (res.isValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = res.message,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${res.signer} • SHA-256: ${res.computedDigest}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Publish/Share, Copy & Color Print Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                val ok = QrBarcodeSecurityService.shareVerifiedCertificate(
                                    context = context,
                                    doc = activeQrDoc,
                                    chooserTitle = strings.publishAndShareQrAction,
                                )
                                if (ok) onNotifyMessage(strings.qrCertificateSharedMsg)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("reception_qr_share_button"),
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.publishAndShareQrAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                clipboard?.setPrimaryClip(
                                    ClipData.newPlainText("NCCC-Reception-QR", activeQrDoc.qrPayloadText)
                                )
                                onNotifyMessage(strings.verificationTextCopiedMsg)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reception_qr_copy_button"),
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.copyVerificationTextAction, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                if (printPreview != null) {
                                    when (selectedTarget) {
                                        is CheckInTarget.DoctorVisit -> printPreview.previewAppointmentTicket(
                                            appointment = selectedTarget.appointment,
                                            patientName = resolvedName,
                                        )
                                        is CheckInTarget.OutpatientVisit -> printPreview.previewOutpatientPass(
                                            booking = selectedTarget.booking,
                                        )
                                        is CheckInTarget.CommitteeVisit -> printPreview.previewCommitteeDossier(
                                            caseBooking = selectedTarget.caseBooking,
                                        )
                                        is CheckInTarget.MasterPatientPass -> printPreview.previewMedicalSummary(
                                            payload = MedicalSummaryExportPayload(
                                                patientName = resolvedName,
                                                patientEmail = resolvedEmail,
                                                profile = profile,
                                                appointments = appointments,
                                                outpatientBookings = outpatientBookings,
                                                committeeCases = committeeCases,
                                                healthRecords = healthRecords,
                                                vitals = vitals,
                                            ),
                                        )
                                    }
                                } else {
                                    val launched = when (selectedTarget) {
                                        is CheckInTarget.DoctorVisit -> DigitalColorPrintManager.printAppointmentTicket(
                                            context = context,
                                            appointment = selectedTarget.appointment,
                                            patientName = resolvedName,
                                        )
                                        is CheckInTarget.OutpatientVisit -> DigitalColorPrintManager.printOutpatientPass(
                                            context = context,
                                            booking = selectedTarget.booking,
                                        )
                                        is CheckInTarget.CommitteeVisit -> DigitalColorPrintManager.printCommitteeDossier(
                                            context = context,
                                            caseBooking = selectedTarget.caseBooking,
                                        )
                                        is CheckInTarget.MasterPatientPass -> DigitalColorPrintManager.printMedicalSummary(
                                            context = context,
                                            payload = MedicalSummaryExportPayload(
                                                patientName = resolvedName,
                                                patientEmail = resolvedEmail,
                                                profile = profile,
                                                appointments = appointments,
                                                outpatientBookings = outpatientBookings,
                                                committeeCases = committeeCases,
                                                healthRecords = healthRecords,
                                                vitals = vitals,
                                            ),
                                        )
                                    }
                                    onNotifyMessage(if (launched) strings.printStartedMsg else strings.printUnavailableMsg)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reception_qr_print_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Print,
                                contentDescription = strings.printAppointmentAction,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        // Official Electronic Signature Seal Banner
        item {
            OfficialElectronicSignatureBanner(
                documentTitle = strings.receptionCheckInTitle,
                referenceId = activeQrDoc.referenceId,
            )
        }
    }
}

@Composable
private fun ReceptionMetaRow(
    label: String,
    value: String,
    monospace: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.9f),
        )
        Text(
            text = value.ifBlank { "—" },
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.5f),
        )
    }
}
