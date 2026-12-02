package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.example.data.model.Appointment
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.HealthRecord
import com.example.data.model.OutpatientBooking
import com.example.data.model.PatientProfile
import com.example.data.model.VitalRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MedicalSummaryExportPayload(
    val patientName: String,
    val patientEmail: String,
    val profile: PatientProfile?,
    val appointments: List<Appointment>,
    val outpatientBookings: List<OutpatientBooking>,
    val committeeCases: List<CommitteeCaseBooking>,
    val healthRecords: List<HealthRecord>,
    val vitals: List<VitalRecord>,
)

object MedicalSummaryPdfExporter {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN * 2)

    fun defaultPdfFileName(): String {
        val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())
        return "NCCC-Medical-Summary-$stamp.pdf"
    }

    suspend fun writePdfToUri(
        context: Context,
        destinationUri: Uri,
        payload: MedicalSummaryExportPayload,
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openOutputStream(destinationUri)?.use { output ->
                renderPdf(output, payload)
            } ?: return@runCatching false
            true
        }.onFailure { err ->
            Log.e(TAG, "Failed to write PDF to URI", err)
        }.getOrDefault(false)
    }

    suspend fun createSharePdfIntent(
        context: Context,
        chooserTitle: String,
        payload: MedicalSummaryExportPayload,
    ): Intent? = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "pdf").apply { mkdirs() }
            val pdfFile = File(exportDir, defaultPdfFileName())
            FileOutputStream(pdfFile).use { out ->
                renderPdf(out, payload)
            }
            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, pdfFile)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "N.C.C.C Medical Records & Visit History Summary")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            Intent.createChooser(intent, chooserTitle)
        }.onFailure { err ->
            Log.e(TAG, "Failed to create PDF share intent", err)
        }.getOrNull()
    }

    private const val TAG = "MedicalPdfExporter"

    internal fun renderPdf(output: OutputStream, payload: MedicalSummaryExportPayload) {
        val document = PdfDocument()
        try {
            val timestamp = OfficialSignatureSeal.currentTimestampFormatted()
            val prof = payload.profile
            val refId = prof?.nationalId?.ifBlank { payload.patientEmail } ?: payload.patientEmail
            val tamperDigest = OfficialSignatureSeal.computeTamperDigest(
                documentType = "MedicalSummaryPDF",
                referenceId = refId,
                timestamp = timestamp,
                extraPayload = "records=${payload.healthRecords.size}|appts=${payload.appointments.size}",
            )
            val qrDoc = QrBarcodeSecurityService.buildMedicalSummaryQr(payload)
            val qrBitmap = QrBarcodeSecurityService.generateQrCodeBitmap(qrDoc.qrPayloadText, sizePx = 256)
            val writer = PdfPageWriter(
                document = document,
                sealFooter = "${OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY} • $timestamp • SHA-256: $tamperDigest",
            )
            writer.drawHeaderBanner(
                title = "Oncology Center in Nasr City (N.C.C.C)",
                subtitle = "Patient Medical Records & Visit History Summary • Generated $timestamp",
                qrBitmap = qrBitmap,
            )

            // Section 1: Patient Profile & Contact Details
            writer.drawSectionHeading("1. Patient Profile & Contact Details")
            val displayName = prof?.fullName?.ifBlank { payload.patientName } ?: payload.patientName
            val displayEmail = prof?.email?.ifBlank { payload.patientEmail } ?: payload.patientEmail
            writer.drawKeyValueLine("Patient Name", displayName.ifBlank { "—" })
            writer.drawKeyValueLine("Email", displayEmail.ifBlank { "—" })
            writer.drawKeyValueLine("Phone", prof?.phone?.ifBlank { "—" } ?: "—")
            writer.drawKeyValueLine("National ID", prof?.nationalId?.ifBlank { "—" } ?: "—")
            writer.drawKeyValueLine(
                "Demographics",
                "Blood Type: ${prof?.bloodType?.ifBlank { "—" } ?: "—"}  |  Age: ${if ((prof?.age ?: 0L) > 0L) prof?.age else "—"}  |  Insurance: ${prof?.insuranceProvider?.ifBlank { "—" } ?: "—"}",
            )
            writer.drawKeyValueLine("Allergies", prof?.allergies?.ifBlank { "None recorded" } ?: "None recorded")
            writer.drawKeyValueLine("Chronic Conditions", prof?.conditions?.ifBlank { "None recorded" } ?: "None recorded")
            writer.drawKeyValueLine("Emergency Contact", prof?.emergencyContact?.ifBlank { "—" } ?: "—")
            writer.addSpace(10f)

            // Section 2: Medical History Records
            writer.drawSectionHeading("2. Documented Medical Records (${payload.healthRecords.size})")
            if (payload.healthRecords.isEmpty()) {
                writer.drawBodyText("No clinical diagnosis or treatment records documented yet.")
            } else {
                payload.healthRecords.forEachIndexed { idx, rec ->
                    writer.drawRecordBox(
                        title = "${idx + 1}. ${rec.diagnosis} (${rec.visitDate})",
                        lines = buildList {
                            add("Doctor: ${rec.doctorName} (${rec.specialty.ifBlank { "Oncology" }})")
                            add("Treatment: ${rec.treatmentNotes}")
                            if (rec.medications.isNotBlank()) add("Medications: ${rec.medications}")
                            if (rec.followUpDate.isNotBlank()) add("Follow-up: ${rec.followUpDate}")
                        },
                    )
                }
            }
            writer.addSpace(10f)

            // Section 3: Visit History Summary (Doctors, Outpatient Clinics, Medical Committees)
            val totalVisits = payload.appointments.size + payload.outpatientBookings.size + payload.committeeCases.size
            writer.drawSectionHeading("3. Coordinated Visit History Summary ($totalVisits)")
            if (totalVisits == 0) {
                writer.drawBodyText("No scheduled or past appointments found.")
            } else {
                payload.appointments.forEach { appt ->
                    val mode = if (appt.visitType == Appointment.VISIT_TYPE_VIDEO) "Video" else "In-Clinic"
                    val queueTag = if (appt.dailyQueueNumber > 0L) " • Queue #${appt.dailyQueueNumber}/20" else ""
                    val carryover = if (appt.wasCarriedOver && appt.requestedDate.isNotBlank()) {
                        " (Carried over from ${appt.requestedDate})"
                    } else ""
                    writer.drawRecordBox(
                        title = "[Doctor Visit] ${appt.doctorName} — ${appt.specialty}",
                        lines = buildList {
                            add("Date: ${appt.appointmentDate} at ${appt.appointmentTime} • $mode • Status: ${appt.status}$queueTag$carryover")
                            if (appt.reason.isNotBlank()) add("Reason: ${appt.reason}")
                            if (appt.notes.isNotBlank()) add("Notes: ${appt.notes}")
                        },
                    )
                }
                payload.outpatientBookings.forEach { clinic ->
                    writer.drawRecordBox(
                        title = "[Outpatient Clinic] ${clinic.clinicName} — ${clinic.doctorName}",
                        lines = buildList {
                            add("Date: ${clinic.appointmentDate} at ${clinic.appointmentTime} • Tier: ${clinic.bookingTier} (#${clinic.queueNumber}) • Approval: ${clinic.approvalStatus}")
                            if (clinic.reason.isNotBlank()) add("Reason: ${clinic.reason}")
                        },
                    )
                }
                payload.committeeCases.forEach { board ->
                    writer.drawRecordBox(
                        title = "[Medical Committee] ${board.committeeName} — ${board.departmentName}",
                        lines = buildList {
                            add("Date: ${board.committeeDate} at ${board.committeeTime} • Severity: ${board.severityLevel} • Case #${board.caseNumber}/10 • Status: ${board.status}")
                            if (board.diagnosisSummary.isNotBlank()) add("Case Summary: ${board.diagnosisSummary}")
                            if (board.committeeDecisionNote.isNotBlank()) add("Decision: ${board.committeeDecisionNote}")
                        },
                    )
                }
            }
            writer.addSpace(10f)

            // Section 4: Recent Vitals Log
            if (payload.vitals.isNotEmpty()) {
                writer.drawSectionHeading("4. Recent Vital Signs (${payload.vitals.size})")
                payload.vitals.take(10).forEach { vital ->
                    writer.drawBodyText(
                        "• ${vital.recordedDate}: BP ${vital.systolic}/${vital.diastolic} mmHg | HR ${vital.heartRate} bpm | Glucose ${vital.bloodGlucose} mg/dL | Weight ${vital.weightKg} kg${if (vital.note.isNotBlank()) " — ${vital.note}" else ""}",
                    )
                }
            }

            writer.addSpace(10f)
            writer.drawSectionHeading("5. Official Electronic Signature & Anti-Tamper Verification")
            writer.drawRecordBox(
                title = "Official Signer: ${OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY}",
                lines = listOf(
                    "Actual Timestamp: $timestamp",
                    "Document Reference: ${refId.ifBlank { "NCCC-PATIENT" }}",
                    "Tamper-Evident SHA-256 Digest: $tamperDigest",
                    "Notice: Verified against tampering with actual date, time, and developer/founder electronic seal.",
                ),
            )

            writer.finishCurrentPage()
            document.writeTo(output)
        } finally {
            document.close()
        }
    }

    private class PdfPageWriter(
        private val document: PdfDocument,
        private val sealFooter: String,
    ) {
        private var pageNumber = 0
        private var currentPage: PdfDocument.Page? = null
        private var canvas: Canvas? = null
        private var cursorY = MARGIN

        private val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(11, 122, 112) // TealPrimary
            style = Paint.Style.FILL
        }
        private val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val headerSubtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(210, 240, 236)
            textSize = 10f
        }
        private val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(24, 78, 134) // SapphireSecondary
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(16, 32, 34)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(42, 58, 60)
            textSize = 10f
        }
        private val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(244, 249, 249)
            style = Paint.Style.FILL
        }
        private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(201, 220, 217)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        private val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 118, 120)
            textSize = 9f
        }

        init {
            startNewPage()
        }

        private fun startNewPage() {
            finishCurrentPage()
            pageNumber += 1
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = document.startPage(info)
            currentPage = page
            canvas = page.canvas
            cursorY = MARGIN
        }

        fun finishCurrentPage() {
            val page = currentPage ?: return
            page.canvas.drawText(
                "$sealFooter • Page $pageNumber",
                MARGIN,
                PAGE_HEIGHT - 20f,
                footerPaint,
            )
            document.finishPage(page)
            currentPage = null
            canvas = null
        }

        private fun ensureSpace(neededHeight: Float) {
            if (cursorY + neededHeight > PAGE_HEIGHT - 44f) {
                startNewPage()
            }
        }

        fun addSpace(height: Float) {
            cursorY += height
        }

        fun drawHeaderBanner(title: String, subtitle: String, qrBitmap: android.graphics.Bitmap? = null) {
            ensureSpace(64f)
            val c = canvas ?: return
            c.drawRoundRect(MARGIN, cursorY, PAGE_WIDTH - MARGIN, cursorY + 56f, 10f, 10f, headerPaint)
            if (qrBitmap != null) {
                val qrSize = 48f
                val qrRight = PAGE_WIDTH - MARGIN - 6f
                val qrTop = cursorY + 4f
                c.drawBitmap(qrBitmap, null, android.graphics.RectF(qrRight - qrSize, qrTop, qrRight, qrTop + qrSize), null)
            }
            c.drawText(title, MARGIN + 14f, cursorY + 24f, headerTitlePaint)
            c.drawText(subtitle, MARGIN + 14f, cursorY + 42f, headerSubtitlePaint)
            cursorY += 72f
        }

        fun drawSectionHeading(heading: String) {
            ensureSpace(26f)
            val c = canvas ?: return
            c.drawText(heading, MARGIN, cursorY + 12f, sectionPaint)
            c.drawLine(MARGIN, cursorY + 17f, PAGE_WIDTH - MARGIN, cursorY + 17f, borderPaint)
            cursorY += 26f
        }

        fun drawKeyValueLine(label: String, value: String) {
            val fullText = "$label: $value"
            drawWrappedText(fullText, bodyPaint, indent = 0f, boldPrefixLength = label.length + 1)
        }

        fun drawBodyText(text: String) {
            drawWrappedText(text, bodyPaint, indent = 0f, boldPrefixLength = 0)
        }

        fun drawRecordBox(title: String, lines: List<String>) {
            val contentW = (CONTENT_WIDTH - 20f).toInt()
            val titleLayout = android.text.StaticLayout.Builder
                .obtain(title, 0, title.length, android.text.TextPaint(labelPaint), contentW)
                .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(false)
                .build()
            val bodyTextPaint = android.text.TextPaint(bodyPaint)
            val lineLayouts = lines.map { line ->
                android.text.StaticLayout.Builder
                    .obtain(line, 0, line.length, bodyTextPaint, contentW)
                    .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2f, 1.0f)
                    .setIncludePad(false)
                    .build()
            }
            val linesH = lineLayouts.sumOf { it.height + 4 }
            val boxHeight = 14f + titleLayout.height + 6f + linesH + 8f
            ensureSpace(boxHeight + 8f)
            val c = canvas ?: return
            val top = cursorY
            val bottom = top + boxHeight
            c.drawRoundRect(MARGIN, top, PAGE_WIDTH - MARGIN, bottom, 8f, 8f, cardBgPaint)
            c.drawRoundRect(MARGIN, top, PAGE_WIDTH - MARGIN, bottom, 8f, 8f, borderPaint)

            c.save()
            c.translate(MARGIN + 10f, top + 8f)
            titleLayout.draw(c)
            c.restore()

            var lineY = top + 12f + titleLayout.height + 4f
            lineLayouts.forEach { layout ->
                c.save()
                c.translate(MARGIN + 10f, lineY)
                layout.draw(c)
                c.restore()
                lineY += layout.height + 4f
            }
            cursorY = bottom + 8f
        }

        private fun drawWrappedText(
            text: String,
            paint: Paint,
            indent: Float,
            boldPrefixLength: Int,
        ) {
            val widthInt = (CONTENT_WIDTH - indent).toInt().coerceAtLeast(40)
            val layout = android.text.StaticLayout.Builder
                .obtain(text, 0, text.length, android.text.TextPaint(paint), widthInt)
                .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1.0f)
                .setIncludePad(false)
                .build()
            ensureSpace(layout.height + 6f)
            val c = canvas ?: return
            c.save()
            c.translate(MARGIN + indent, cursorY + 2f)
            layout.draw(c)
            c.restore()
            cursorY += layout.height + 5f
        }
    }
}
