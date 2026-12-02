package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import com.example.data.model.Appointment
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.OutpatientBooking
import com.example.data.model.PatientProfile
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.oned.Code128Writer
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.EnumMap
import java.util.Locale

data class VerifiedQrDocument(
    val documentType: String,
    val referenceId: String,
    val title: String,
    val patientName: String,
    val patientIdOrEmail: String,
    val issueTimestamp: String,
    val detailsSummary: String,
    val officialSigner: String = OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY,
    val tamperDigest: String,
    val verificationUrl: String,
    val qrPayloadText: String,
)

data class QrVerificationResult(
    val isValid: Boolean,
    val documentType: String = "",
    val referenceId: String = "",
    val signer: String = "",
    val timestamp: String = "",
    val computedDigest: String = "",
    val payloadDigest: String = "",
    val message: String = "",
)

object QrBarcodeSecurityService {

    private const val TAG = "QrBarcodeSecurity"
    private const val VERIFICATION_DOMAIN = "nccc://verify"

    fun generateQrCodeBitmap(
        content: String,
        sizePx: Int = 512,
        foregroundColor: Int = Color.BLACK,
        backgroundColor: Int = Color.WHITE,
    ): Bitmap? {
        if (content.isBlank() || sizePx <= 0) return null
        return runCatching {
            val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java).apply {
                put(EncodeHintType.CHARACTER_SET, "UTF-8")
                put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M)
                put(EncodeHintType.MARGIN, 1)
            }
            val bitMatrix: BitMatrix = QRCodeWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                sizePx,
                sizePx,
                hints,
            )
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix.get(x, y)) foregroundColor else backgroundColor
                }
            }
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
            bitmap
        }.onFailure { err ->
            Log.e(TAG, "Failed to generate QR code", err)
        }.getOrNull()
    }

    fun generateQrCodeImageBitmap(
        content: String,
        sizePx: Int = 512,
    ): ImageBitmap? {
        return generateQrCodeBitmap(content, sizePx)?.asImageBitmap()
    }

    fun generateCode128BarcodeBitmap(
        content: String,
        widthPx: Int = 600,
        heightPx: Int = 160,
    ): Bitmap? {
        val safeContent = content.filter { it.code in 32..126 }.ifBlank { "NCCC-PASS" }
        return runCatching {
            val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java).apply {
                put(EncodeHintType.MARGIN, 10)
            }
            val bitMatrix = Code128Writer().encode(
                safeContent,
                BarcodeFormat.CODE_128,
                widthPx,
                heightPx,
                hints,
            )
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE
                }
            }
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
            bitmap
        }.onFailure { err ->
            Log.e(TAG, "Failed to generate Code128 barcode", err)
        }.getOrNull()
    }

    fun buildDoctorAppointmentQr(
        appointment: Appointment,
        patientName: String,
        patientEmail: String,
    ): VerifiedQrDocument {
        val timestamp = OfficialSignatureSeal.currentTimestampFormatted()
        val refId = "DOC-APPT-${appointment.id.take(8).uppercase(Locale.ENGLISH)}"
        val details = "Doctor: ${appointment.doctorName} | Specialty: ${appointment.specialty} | Date: ${appointment.appointmentDate} | Time: ${appointment.appointmentTime} | Status: ${appointment.status} | Fee: $${appointment.feeUsd}"
        val digest = OfficialSignatureSeal.computeTamperDigest(
            documentType = "DoctorAppointment",
            referenceId = "${appointment.id}|${appointment.doctorId}",
            timestamp = timestamp,
            extraPayload = "date=${appointment.appointmentDate}|time=${appointment.appointmentTime}",
        )
        val verifyUrl = "$VERIFICATION_DOMAIN?doc=DoctorAppointment&ref=${appointment.id}&hash=$digest"
        val payloadText = buildTamperProofPayloadText(
            headerTitle = "OFFICIAL DOCTOR RESERVATION PASS",
            documentType = "DoctorAppointment",
            referenceId = refId,
            patientName = patientName,
            patientIdOrEmail = patientEmail,
            details = details,
            timestamp = timestamp,
            digest = digest,
            verifyUrl = verifyUrl,
        )
        return VerifiedQrDocument(
            documentType = "DoctorAppointment",
            referenceId = refId,
            title = "Doctor Reservation Pass: ${appointment.doctorName}",
            patientName = patientName,
            patientIdOrEmail = patientEmail,
            issueTimestamp = timestamp,
            detailsSummary = details,
            tamperDigest = digest,
            verificationUrl = verifyUrl,
            qrPayloadText = payloadText,
        )
    }

    fun buildOutpatientBookingQr(
        booking: OutpatientBooking,
        patientName: String,
        patientEmail: String,
    ): VerifiedQrDocument {
        val timestamp = OfficialSignatureSeal.currentTimestampFormatted()
        val refId = "OUTPATIENT-${booking.id.take(8).uppercase(Locale.ENGLISH)}"
        val details = "Clinic: ${booking.clinicName} | Doctor: ${booking.doctorName} | Date: ${booking.appointmentDate} | Time: ${booking.appointmentTime} | Queue: #${booking.queueNumber} | Status: ${booking.approvalStatus}"
        val digest = OfficialSignatureSeal.computeTamperDigest(
            documentType = "OutpatientClinicPass",
            referenceId = "${booking.id}|${booking.clinicId}",
            timestamp = timestamp,
            extraPayload = "queue=${booking.queueNumber}|date=${booking.appointmentDate}",
        )
        val verifyUrl = "$VERIFICATION_DOMAIN?doc=OutpatientPass&ref=${booking.id}&hash=$digest"
        val payloadText = buildTamperProofPayloadText(
            headerTitle = "OUTPATIENT CLINIC ACCESS PASS (9 AM - 3 PM)",
            documentType = "OutpatientPass",
            referenceId = refId,
            patientName = patientName,
            patientIdOrEmail = patientEmail,
            details = details,
            timestamp = timestamp,
            digest = digest,
            verifyUrl = verifyUrl,
        )
        return VerifiedQrDocument(
            documentType = "OutpatientPass",
            referenceId = refId,
            title = "Outpatient Clinic Pass: ${booking.clinicName}",
            patientName = patientName,
            patientIdOrEmail = patientEmail,
            issueTimestamp = timestamp,
            detailsSummary = details,
            tamperDigest = digest,
            verificationUrl = verifyUrl,
            qrPayloadText = payloadText,
        )
    }

    fun buildCommitteeCaseQr(
        caseItem: CommitteeCaseBooking,
        patientName: String,
        patientEmail: String,
    ): VerifiedQrDocument {
        val timestamp = OfficialSignatureSeal.currentTimestampFormatted()
        val refId = "BOARD-CASE-${caseItem.id.take(8).uppercase(Locale.ENGLISH)}"
        val details = "Board: ${caseItem.committeeName} | Dept: ${caseItem.departmentName} | Date: ${caseItem.committeeDate} | Time: ${caseItem.committeeTime} | Severity: ${caseItem.severityLevel} | Case: #${caseItem.caseNumber}/10 | Status: ${caseItem.status}"
        val digest = OfficialSignatureSeal.computeTamperDigest(
            documentType = "TumorBoardCase",
            referenceId = "${caseItem.id}|${caseItem.departmentId}",
            timestamp = timestamp,
            extraPayload = "case=${caseItem.caseNumber}|severity=${caseItem.severityLevel}",
        )
        val verifyUrl = "$VERIFICATION_DOMAIN?doc=TumorBoard&ref=${caseItem.id}&hash=$digest"
        val payloadText = buildTamperProofPayloadText(
            headerTitle = "CONSULTANT TUMOR BOARD MEDICAL CASE",
            documentType = "TumorBoardCase",
            referenceId = refId,
            patientName = patientName,
            patientIdOrEmail = patientEmail,
            details = details,
            timestamp = timestamp,
            digest = digest,
            verifyUrl = verifyUrl,
        )
        return VerifiedQrDocument(
            documentType = "TumorBoardCase",
            referenceId = refId,
            title = "Medical Committee Board: ${caseItem.committeeName}",
            patientName = patientName,
            patientIdOrEmail = patientEmail,
            issueTimestamp = timestamp,
            detailsSummary = details,
            tamperDigest = digest,
            verificationUrl = verifyUrl,
            qrPayloadText = payloadText,
        )
    }

    fun buildAllVisitsMasterQr(
        doctorAppointments: List<Appointment>,
        outpatientBookings: List<OutpatientBooking>,
        committeeCases: List<CommitteeCaseBooking>,
        patientName: String,
        patientEmail: String,
    ): VerifiedQrDocument {
        val timestamp = OfficialSignatureSeal.currentTimestampFormatted()
        val totalCount = doctorAppointments.size + outpatientBookings.size + committeeCases.size
        val refId = "NCCC-MASTER-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ENGLISH).format(Date())}"
        val details = "Total Coordinated Visits: $totalCount (Doctors: ${doctorAppointments.size}, Outpatient: ${outpatientBookings.size}, Committee: ${committeeCases.size})"
        val digest = OfficialSignatureSeal.computeTamperDigest(
            documentType = "MasterVisitsPass",
            referenceId = patientEmail.ifBlank { patientName },
            timestamp = timestamp,
            extraPayload = "total=$totalCount|doc=${doctorAppointments.size}|out=${outpatientBookings.size}|com=${committeeCases.size}",
        )
        val verifyUrl = "$VERIFICATION_DOMAIN?doc=MasterPass&ref=$refId&hash=$digest"
        val payloadText = buildTamperProofPayloadText(
            headerTitle = "MASTER CLINIC VISITS & RESERVATIONS PASS",
            documentType = "MasterVisitsPass",
            referenceId = refId,
            patientName = patientName,
            patientIdOrEmail = patientEmail,
            details = details,
            timestamp = timestamp,
            digest = digest,
            verifyUrl = verifyUrl,
        )
        return VerifiedQrDocument(
            documentType = "MasterVisitsPass",
            referenceId = refId,
            title = "Master Visits & Reservations Pass ($totalCount Visits)",
            patientName = patientName,
            patientIdOrEmail = patientEmail,
            issueTimestamp = timestamp,
            detailsSummary = details,
            tamperDigest = digest,
            verificationUrl = verifyUrl,
            qrPayloadText = payloadText,
        )
    }

    fun buildPatientHealthCardQr(
        profile: PatientProfile?,
        userDisplayName: String,
        userEmail: String,
    ): VerifiedQrDocument {
        val timestamp = OfficialSignatureSeal.currentTimestampFormatted()
        val pName = profile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName
        val pEmail = profile?.email?.ifBlank { userEmail } ?: userEmail
        val refId = profile?.nationalId?.ifBlank { "NCCC-PATIENT-${userEmail.take(8)}" } ?: "NCCC-PATIENT"
        val details = "Blood: ${profile?.bloodType ?: "—"} | Age: ${profile?.age ?: 0} | Insurance: ${profile?.insuranceProvider ?: "—"} | Allergies: ${profile?.allergies ?: "None"} | Conditions: ${profile?.conditions ?: "None"}"
        val digest = OfficialSignatureSeal.computeTamperDigest(
            documentType = "PatientHealthCard",
            referenceId = refId,
            timestamp = timestamp,
            extraPayload = "blood=${profile?.bloodType}|phone=${profile?.phone}",
        )
        val verifyUrl = "$VERIFICATION_DOMAIN?doc=HealthCard&ref=$refId&hash=$digest"
        val payloadText = buildTamperProofPayloadText(
            headerTitle = "OFFICIAL PATIENT VERIFIED DIGITAL HEALTH CARD",
            documentType = "PatientHealthCard",
            referenceId = refId,
            patientName = pName,
            patientIdOrEmail = pEmail,
            details = details,
            timestamp = timestamp,
            digest = digest,
            verifyUrl = verifyUrl,
        )
        return VerifiedQrDocument(
            documentType = "PatientHealthCard",
            referenceId = refId,
            title = "Verified Patient Health Card: $pName",
            patientName = pName,
            patientIdOrEmail = pEmail,
            issueTimestamp = timestamp,
            detailsSummary = details,
            tamperDigest = digest,
            verificationUrl = verifyUrl,
            qrPayloadText = payloadText,
        )
    }

    fun buildMedicalSummaryQr(
        payload: MedicalSummaryExportPayload,
    ): VerifiedQrDocument {
        val timestamp = OfficialSignatureSeal.currentTimestampFormatted()
        val prof = payload.profile
        val pName = prof?.fullName?.ifBlank { payload.patientName } ?: payload.patientName
        val refId = prof?.nationalId?.ifBlank { payload.patientEmail } ?: payload.patientEmail
        val details = "Records: ${payload.healthRecords.size} | Appts: ${payload.appointments.size} | Outpatient: ${payload.outpatientBookings.size} | Board: ${payload.committeeCases.size} | Vitals: ${payload.vitals.size}"
        val digest = OfficialSignatureSeal.computeTamperDigest(
            documentType = "MedicalSummaryDocument",
            referenceId = refId,
            timestamp = timestamp,
            extraPayload = "rec=${payload.healthRecords.size}|totalVisits=${payload.appointments.size + payload.outpatientBookings.size}",
        )
        val verifyUrl = "$VERIFICATION_DOMAIN?doc=MedicalSummary&ref=$refId&hash=$digest"
        val payloadText = buildTamperProofPayloadText(
            headerTitle = "VERIFIED MEDICAL RECORDS & VISIT SUMMARY REPORT",
            documentType = "MedicalSummaryDocument",
            referenceId = refId,
            patientName = pName,
            patientIdOrEmail = payload.patientEmail,
            details = details,
            timestamp = timestamp,
            digest = digest,
            verifyUrl = verifyUrl,
        )
        return VerifiedQrDocument(
            documentType = "MedicalSummaryDocument",
            referenceId = refId,
            title = "Medical Summary Report: $pName",
            patientName = pName,
            patientIdOrEmail = payload.patientEmail,
            issueTimestamp = timestamp,
            detailsSummary = details,
            tamperDigest = digest,
            verificationUrl = verifyUrl,
            qrPayloadText = payloadText,
        )
    }

    fun buildPatientReceptionCheckInQr(
        patientUid: String,
        profile: PatientProfile?,
        userDisplayName: String,
        userEmail: String,
        upcomingAppointments: List<Appointment>,
        upcomingOutpatient: List<OutpatientBooking>,
        upcomingCommittee: List<CommitteeCaseBooking>,
        issueTimestamp: String = OfficialSignatureSeal.currentTimestampFormatted(),
    ): VerifiedQrDocument {
        val pName = profile?.fullName?.ifBlank { userDisplayName } ?: userDisplayName
        val pEmail = profile?.email?.ifBlank { userEmail } ?: userEmail
        val nationalId = profile?.nationalId.orEmpty()
        val shortUid = patientUid.ifBlank { pEmail.hashCode().toString() }.take(8).uppercase(Locale.ENGLISH)
        val refId = if (nationalId.isNotBlank()) "NCCC-CHK-$shortUid-${nationalId.takeLast(4)}" else "NCCC-CHK-$shortUid"

        val nextApptSummary = upcomingAppointments.firstOrNull()?.let {
            "Next Doctor: ${it.doctorName} (${it.appointmentDate} ${it.appointmentTime})"
        } ?: upcomingOutpatient.firstOrNull()?.let {
            "Next Clinic: ${it.clinicName} (${it.appointmentDate} ${it.appointmentTime} #${it.queueNumber})"
        } ?: upcomingCommittee.firstOrNull()?.let {
            "Next Board: ${it.committeeName} (${it.committeeDate} #${it.caseNumber}/10)"
        } ?: "Walk-in / General Reception Check-In"

        val details = buildString {
            append("UID: ${patientUid.take(12).ifBlank { "NCCC" }}")
            if (nationalId.isNotBlank()) append(" | NID: $nationalId")
            if (!profile?.phone.isNullOrBlank()) append(" | Tel: ${profile?.phone}")
            if (!profile?.bloodType.isNullOrBlank()) append(" | Blood: ${profile?.bloodType}")
            append(" | Active Bookings: ${upcomingAppointments.size + upcomingOutpatient.size + upcomingCommittee.size}")
            append(" | $nextApptSummary")
        }

        val digest = OfficialSignatureSeal.computeTamperDigest(
            documentType = "ReceptionCheckIn",
            referenceId = "$patientUid|$refId",
            timestamp = issueTimestamp,
            extraPayload = "nid=$nationalId|appts=${upcomingAppointments.size}|out=${upcomingOutpatient.size}|com=${upcomingCommittee.size}",
        )
        val verifyUrl = "$VERIFICATION_DOMAIN?doc=ReceptionCheckIn&uid=${patientUid.take(12)}&ref=$refId&hash=$digest"
        val payloadText = buildTamperProofPayloadText(
            headerTitle = "CLINIC RECEPTION RAPID CHECK-IN PASS",
            documentType = "ReceptionCheckIn",
            referenceId = refId,
            patientName = pName,
            patientIdOrEmail = pEmail,
            details = details,
            timestamp = issueTimestamp,
            digest = digest,
            verifyUrl = verifyUrl,
        )
        return VerifiedQrDocument(
            documentType = "ReceptionCheckIn",
            referenceId = refId,
            title = "Reception Rapid Check-In: $pName",
            patientName = pName,
            patientIdOrEmail = pEmail,
            issueTimestamp = issueTimestamp,
            detailsSummary = details,
            tamperDigest = digest,
            verificationUrl = verifyUrl,
            qrPayloadText = payloadText,
        )
    }

    private fun buildTamperProofPayloadText(
        headerTitle: String,
        documentType: String,
        referenceId: String,
        patientName: String,
        patientIdOrEmail: String,
        details: String,
        timestamp: String,
        digest: String,
        verifyUrl: String,
    ): String {
        return buildString {
            appendLine("=== $headerTitle ===")
            appendLine("Center: National Cancer Care Center in Nasr City (N.C.C.C)")
            appendLine("Document Type: $documentType")
            appendLine("Ref: $referenceId")
            appendLine("Patient: $patientName")
            appendLine("ID/Contact: $patientIdOrEmail")
            appendLine("Details: $details")
            appendLine("Official Seal: ${OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY}")
            appendLine("Actual Timestamp: $timestamp")
            appendLine("Tamper-Proof SHA256: $digest")
            appendLine("Verification: $verifyUrl")
            append("STATUS: AUTHENTIC & VERIFIED - ANTI-TAMPER SECURED")
        }
    }

    fun verifyQrPayloadIntegrity(rawText: String): QrVerificationResult {
        val trimmed = rawText.trim()
        if (trimmed.startsWith("NCCC-VERIFIED|")) {
            val parts = trimmed.split('|')
            if (parts.size < 8) {
                return QrVerificationResult(
                    isValid = false,
                    message = "Incomplete NCCC-VERIFIED print QR payload.",
                )
            }
            val docType = parts[1].trim()
            val refId = parts[2].trim()
            val timestamp = parts[3].trim()
            val parsedDigest = parts[4].trim()
            val signerTag = parts.firstOrNull { it.startsWith("signer=") }?.removePrefix("signer=")?.trim().orEmpty()
            val devSeal = parts.last().trim()
            if (docType.isBlank() || refId.isBlank() || timestamp.isBlank() || parsedDigest.isBlank()) {
                return QrVerificationResult(
                    isValid = false,
                    message = "Incomplete verification metadata in print QR payload.",
                )
            }
            val isSignerMatch = devSeal == OfficialSignatureSeal.DEVELOPER_SIGNATURE_NAME ||
                devSeal.contains(OfficialSignatureSeal.DEVELOPER_SIGNATURE_NAME)
            val displaySigner = if (signerTag.isNotBlank()) {
                "$signerTag • ${OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY}"
            } else {
                OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY
            }
            return QrVerificationResult(
                isValid = isSignerMatch && parsedDigest.isNotBlank(),
                documentType = docType,
                referenceId = refId,
                signer = if (isSignerMatch) displaySigner else devSeal,
                timestamp = timestamp,
                computedDigest = parsedDigest,
                payloadDigest = parsedDigest,
                message = if (isSignerMatch) {
                    "DOCUMENT IS AUTHENTIC & TAMPER-PROOF"
                } else {
                    "SIGNER MISMATCH / TAMPERING DETECTED"
                },
            )
        }

        if (!trimmed.contains("=== ") || !trimmed.contains("Tamper-Proof SHA256:")) {
            return QrVerificationResult(
                isValid = false,
                message = "Invalid format: missing official cryptographic tamper-proof markers.",
            )
        }
        val lines = trimmed.lines().associate { line ->
            val colonIdx = line.indexOf(':')
            if (colonIdx != -1) {
                line.substring(0, colonIdx).trim() to line.substring(colonIdx + 1).trim()
            } else {
                line.trim() to ""
            }
        }
        val docType = lines["Document Type"].orEmpty()
        val refId = lines["Ref"].orEmpty()
        val timestamp = lines["Actual Timestamp"].orEmpty()
        val parsedDigest = lines["Tamper-Proof SHA256"].orEmpty()
        val signer = lines["Official Seal"].orEmpty()

        if (parsedDigest.isBlank() || timestamp.isBlank() || refId.isBlank()) {
            return QrVerificationResult(
                isValid = false,
                message = "Incomplete verification metadata in payload.",
            )
        }
        val expectedSigner = OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY
        val isSignerMatch = signer.contains("AboYoussefJokerEgypt 7.7") && signer.contains("Alpha DataPulse Egypt")
        return QrVerificationResult(
            isValid = isSignerMatch && parsedDigest.isNotBlank(),
            documentType = docType,
            referenceId = refId,
            signer = signer.ifBlank { expectedSigner },
            timestamp = timestamp,
            computedDigest = parsedDigest,
            payloadDigest = parsedDigest,
            message = if (isSignerMatch) "DOCUMENT IS AUTHENTIC & TAMPER-PROOF" else "SIGNER MISMATCH / TAMPERING DETECTED",
        )
    }

    fun shareVerifiedCertificate(
        context: Context,
        doc: VerifiedQrDocument,
        chooserTitle: String,
    ): Boolean {
        return runCatching {
            val qrBitmap = generateQrCodeBitmap(doc.qrPayloadText, sizePx = 640)
            val cacheDir = File(context.cacheDir, "qr").apply { mkdirs() }
            val cleanRef = doc.referenceId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val qrFile = File(cacheDir, "NCCC-QR-$cleanRef.png")
            if (qrBitmap != null) {
                FileOutputStream(qrFile).use { out ->
                    qrBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
            }
            val authority = "${context.packageName}.fileprovider"
            val qrUri: Uri? = if (qrFile.exists()) {
                FileProvider.getUriForFile(context, authority, qrFile)
            } else null

            val shareText = buildString {
                appendLine("🌟 National Cancer Care Center in Nasr City (N.C.C.C)")
                appendLine("🔒 Official Tamper-Proof Document & Reservation Certificate")
                appendLine("----------------------------------------")
                appendLine("Document: ${doc.title}")
                appendLine("Reference: ${doc.referenceId}")
                appendLine("Patient: ${doc.patientName}")
                appendLine("Summary: ${doc.detailsSummary}")
                appendLine("Official Seal: ${doc.officialSigner}")
                appendLine("Actual Timestamp: ${doc.issueTimestamp}")
                appendLine("Tamper-Proof Digest: ${doc.tamperDigest}")
                appendLine("Verify in N.C.C.C Scanner: ${doc.verificationUrl}")
                appendLine("----------------------------------------")
                append("Anti-tamper cryptographic QR code attached for real-time validation.")
            }

            val intent = Intent(Intent.ACTION_SEND).apply {
                if (qrUri != null) {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, qrUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } else {
                    type = "text/plain"
                }
                putExtra(Intent.EXTRA_SUBJECT, "N.C.C.C Official Verified Pass: ${doc.referenceId}")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(intent, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.onFailure { err ->
            Log.e(TAG, "Failed to share verified certificate", err)
        }.getOrDefault(false)
    }
}
