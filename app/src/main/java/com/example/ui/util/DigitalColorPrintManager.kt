package com.example.ui.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.Appointment
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.HealthRecord
import com.example.data.model.OutpatientBooking
import com.example.ui.localization.AppStrings
import com.example.ui.localization.ClinicLanguage
import java.io.FileOutputStream

enum class OfficialSignerRole(
    val id: String,
    val labelEn: String,
    val labelAr: String,
) {
    PATIENT_USER(
        id = "patient_user",
        labelEn = "User / Patient",
        labelAr = "مستخدم / مريض",
    ),
    ADMIN(
        id = "admin",
        labelEn = "Administrator",
        labelAr = "إداري",
    ),
    STAFF_EMPLOYEE(
        id = "staff_employee",
        labelEn = "Employee / Staff",
        labelAr = "موظف",
    ),
    DOCTOR(
        id = "doctor",
        labelEn = "Treating Doctor",
        labelAr = "دكتور",
    ),
    CONSULTANT(
        id = "consultant",
        labelEn = "Senior Consultant",
        labelAr = "استشاري",
    ),
    ;

    fun displayLabel(strings: AppStrings): String = when (this) {
        PATIENT_USER -> strings.rolePatientUserLabel
        ADMIN -> strings.roleAdminLabel
        STAFF_EMPLOYEE -> strings.roleStaffEmployeeLabel
        DOCTOR -> strings.roleDoctorLabel
        CONSULTANT -> strings.roleConsultantLabel
    }

    fun bilingualTag(): String = "$labelEn ($labelAr)"
}

data class OfficialSignatureConfirmation(
    val role: OfficialSignerRole,
    val signerName: String,
    val actualTimestamp: String,
    val tamperDigest: String,
    val privacyConfirmed: Boolean,
    val electronicSignatureConfirmed: Boolean,
    val additionalSignatureBitmap: Bitmap? = null,
)

data class ColorPrintSection(
    val title: String,
    val subtitle: String = "",
    val lines: List<String>,
    val badgeText: String = "",
)

data class ColorPrintDocumentSpec(
    val jobName: String,
    val headerTitle: String,
    val headerSubtitle: String,
    val documentType: String,
    val referenceId: String,
    val sections: List<ColorPrintSection>,
    val patientSignature: Bitmap? = null,
    val physicianSignature: Bitmap? = null,
    val physicianSignerLabel: String = "",
    val defaultRole: OfficialSignerRole = OfficialSignerRole.PATIENT_USER,
)

object DigitalColorPrintManager {

    fun buildMedicalSummarySpec(
        context: Context,
        payload: MedicalSummaryExportPayload,
        patientSignatureBitmap: Bitmap? = null,
    ): ColorPrintDocumentSpec {
        val prof = payload.profile
        val displayName = prof?.fullName?.ifBlank { payload.patientName } ?: payload.patientName
        val patientSig = patientSignatureBitmap ?: OfficialSignatureSeal.loadPatientSignatureBitmap(
            context,
            prof?.nationalId.orEmpty(),
        )
        val sections = buildList {
            add(
                ColorPrintSection(
                    title = "1. Patient Profile & Contact Information",
                    lines = listOf(
                        "Name: ${displayName.ifBlank { "—" }}   |   Email: ${(prof?.email?.ifBlank { payload.patientEmail } ?: payload.patientEmail).ifBlank { "—" }}",
                        "Phone: ${prof?.phone?.ifBlank { "—" } ?: "—"}   |   National ID: ${prof?.nationalId?.ifBlank { "—" } ?: "—"}",
                        "Blood Type: ${prof?.bloodType?.ifBlank { "—" } ?: "—"}   |   Age: ${if ((prof?.age ?: 0L) > 0L) prof?.age else "—"}   |   Insurance: ${prof?.insuranceProvider?.ifBlank { "—" } ?: "—"}",
                        "Allergies: ${prof?.allergies?.ifBlank { "None recorded" } ?: "None recorded"}",
                        "Conditions: ${prof?.conditions?.ifBlank { "None recorded" } ?: "None recorded"}",
                    ),
                )
            )
            add(
                ColorPrintSection(
                    title = "2. Documented Medical Records (${payload.healthRecords.size})",
                    lines = if (payload.healthRecords.isEmpty()) {
                        listOf("No clinical diagnosis or treatment records documented yet.")
                    } else {
                        payload.healthRecords.take(8).mapIndexed { i, rec ->
                            "${i + 1}. [${rec.visitDate}] ${rec.diagnosis} — ${rec.doctorName}: ${rec.treatmentNotes}"
                        }
                    },
                )
            )
            val totalVisits = payload.appointments.size + payload.outpatientBookings.size + payload.committeeCases.size
            add(
                ColorPrintSection(
                    title = "3. Coordinated Visits & Reservations ($totalVisits)",
                    lines = if (totalVisits == 0) {
                        listOf("No scheduled or past appointments found.")
                    } else {
                        buildList {
                            payload.appointments.take(6).forEach { appt ->
                                add("[Doctor] ${appt.appointmentDate} ${appt.appointmentTime} • ${appt.doctorName} (${appt.specialty}) • ${appt.status}")
                            }
                            payload.outpatientBookings.take(5).forEach { clinic ->
                                add("[Outpatient] ${clinic.appointmentDate} ${clinic.appointmentTime} • ${clinic.clinicName} • #${clinic.queueNumber} (${clinic.approvalStatus})")
                            }
                            payload.committeeCases.take(5).forEach { board ->
                                add("[Committee] ${board.committeeDate} ${board.committeeTime} • ${board.committeeName} • Severity: ${board.severityLevel} (#${board.caseNumber}/10)")
                            }
                        }
                    },
                )
            )
            if (payload.vitals.isNotEmpty()) {
                add(
                    ColorPrintSection(
                        title = "4. Recent Vital Signs (${payload.vitals.size})",
                        lines = payload.vitals.take(6).map { v ->
                            "${v.recordedDate}: BP ${v.systolic}/${v.diastolic} mmHg | HR ${v.heartRate} bpm | Glucose ${v.bloodGlucose} mg/dL | Weight ${v.weightKg} kg"
                        },
                    )
                )
            }
        }
        return ColorPrintDocumentSpec(
            jobName = "NCCC-Medical-Summary-${displayName.ifBlank { "Patient" }}",
            headerTitle = "Oncology Center in Nasr City (N.C.C.C)",
            headerSubtitle = "Official Color Medical Records & Visit History Summary",
            documentType = "MedicalSummary",
            referenceId = prof?.nationalId?.ifBlank { payload.patientEmail } ?: payload.patientEmail,
            sections = sections,
            patientSignature = patientSig,
            defaultRole = OfficialSignerRole.PATIENT_USER,
        )
    }

    fun buildAppointmentTicketSpec(
        context: Context,
        appointment: Appointment,
        patientName: String,
        patientSignatureBitmap: Bitmap? = null,
    ): ColorPrintDocumentSpec {
        val sig = patientSignatureBitmap ?: OfficialSignatureSeal.loadPatientSignatureBitmap(
            context,
            appointment.id,
            "appt_${appointment.doctorId}_${appointment.appointmentDate}_${appointment.appointmentTime}",
        )
        val mode = if (appointment.visitType == Appointment.VISIT_TYPE_VIDEO) "Video Consultation" else "In-Clinic Visit"
        val sections = listOf(
            ColorPrintSection(
                title = "Specialist Appointment Pass",
                badgeText = appointment.status.uppercase(),
                lines = buildList {
                    if (patientName.isNotBlank()) add("Patient: $patientName")
                    add("Doctor: ${appointment.doctorName}")
                    add("Department / Specialty: ${appointment.specialty}")
                    add("Date & Time: ${appointment.appointmentDate} at ${appointment.appointmentTime} ($mode)")
                    if (appointment.dailyQueueNumber > 0L) add("Daily Queue Slot: #${appointment.dailyQueueNumber} / 20")
                    if (appointment.wasCarriedOver && appointment.requestedDate.isNotBlank()) {
                        add("Carried Over From: ${appointment.requestedDate}")
                    }
                    add("Consultation Fee: $${appointment.feeUsd}")
                    if (appointment.reason.isNotBlank()) add("Reason: ${appointment.reason}")
                    if (appointment.notes.isNotBlank()) add("Notes & Verification: ${appointment.notes}")
                },
            ),
        )
        return ColorPrintDocumentSpec(
            jobName = "NCCC-Appointment-${appointment.id}",
            headerTitle = "Oncology Center in Nasr City (N.C.C.C)",
            headerSubtitle = "Official Appointment Confirmation Pass • Color Preview",
            documentType = "DoctorAppointment",
            referenceId = appointment.id,
            sections = sections,
            patientSignature = sig,
            defaultRole = OfficialSignerRole.PATIENT_USER,
        )
    }

    fun buildOutpatientPassSpec(
        context: Context,
        booking: OutpatientBooking,
        patientSignatureBitmap: Bitmap? = null,
    ): ColorPrintDocumentSpec {
        val patientSig = patientSignatureBitmap ?: OfficialSignatureSeal.loadPatientSignatureBitmap(
            context,
            booking.id,
            "clinic_${booking.clinicId}_${booking.appointmentDate}_${booking.appointmentTime}",
        )
        val physicianSig = OfficialSignatureSeal.decodeBase64Bitmap(booking.physicianSignatureBase64)
        val isEmergency = booking.bookingTier == OutpatientBooking.TIER_EMERGENCY
        val maxSlots = if (isEmergency) 5 else 25
        val sections = listOf(
            ColorPrintSection(
                title = "Outpatient Clinic Reservation Pass",
                badgeText = booking.approvalStatus.uppercase(),
                lines = buildList {
                    add("Clinic: ${booking.clinicName} (9:00 AM – 3:00 PM)")
                    add("Lead Physician: ${booking.doctorName}")
                    add("Patient: ${booking.patientName}   |   Phone: ${booking.patientPhone.ifBlank { "—" }}")
                    add("Date & Time: ${booking.appointmentDate} at ${booking.appointmentTime}")
                    add("Booking Tier: ${if (isEmergency) "Emergency (5/day)" else "Basic Standard (25/day)"} • Queue #${booking.queueNumber}/$maxSlots")
                    if (booking.reason.isNotBlank()) add("Clinical Reason: ${booking.reason}")
                    if (booking.notes.isNotBlank()) add("Notes & Verification: ${booking.notes}")
                },
            ),
        )
        return ColorPrintDocumentSpec(
            jobName = "NCCC-Outpatient-${booking.clinicId}-${booking.queueNumber}",
            headerTitle = "Oncology Center in Nasr City (N.C.C.C)",
            headerSubtitle = "Outpatient Clinics Department Pass • Color Print Preview",
            documentType = "OutpatientBooking",
            referenceId = booking.id,
            sections = sections,
            patientSignature = patientSig,
            physicianSignature = physicianSig,
            physicianSignerLabel = if (booking.physicianSignedBy.isNotBlank()) {
                "Treating Physician: ${booking.physicianSignedBy} (${booking.physicianLicenseId})"
            } else "",
            defaultRole = if (physicianSig != null) OfficialSignerRole.DOCTOR else OfficialSignerRole.PATIENT_USER,
        )
    }

    fun buildCommitteeDossierSpec(
        context: Context,
        caseBooking: CommitteeCaseBooking,
        patientSignatureBitmap: Bitmap? = null,
    ): ColorPrintDocumentSpec {
        val patientSig = patientSignatureBitmap ?: OfficialSignatureSeal.loadPatientSignatureBitmap(
            context,
            caseBooking.id,
            "committee_${caseBooking.committeeId}_${caseBooking.committeeDate}_${caseBooking.committeeTime}",
        )
        val sections = listOf(
            ColorPrintSection(
                title = "Consultant Medical Committee Dossier",
                badgeText = "CASE #${caseBooking.caseNumber}/10",
                lines = buildList {
                    add("Committee: ${caseBooking.committeeName}")
                    add("Department: ${caseBooking.departmentName}   |   Selected Consultant: ${caseBooking.selectedByCvDoctor}")
                    add("Patient: ${caseBooking.patientName}   |   Phone: ${caseBooking.patientPhone.ifBlank { "—" }}")
                    add("Session Schedule: ${caseBooking.committeeDate} at ${caseBooking.committeeTime}")
                    add("Severity Priority: ${caseBooking.severityLevel} (Rank #${caseBooking.severityRank})   |   Status: ${caseBooking.status}")
                    if (caseBooking.diagnosisSummary.isNotBlank()) add("Diagnosis Summary: ${caseBooking.diagnosisSummary}")
                    if (caseBooking.clinicalStage.isNotBlank()) add("Clinical Stage: ${caseBooking.clinicalStage}")
                    if (caseBooking.pathologyNotes.isNotBlank()) add("Pathology & Verification: ${caseBooking.pathologyNotes}")
                    if (caseBooking.committeeDecisionNote.isNotBlank()) add("Board Decision: ${caseBooking.committeeDecisionNote}")
                },
            ),
        )
        return ColorPrintDocumentSpec(
            jobName = "NCCC-Committee-${caseBooking.id}",
            headerTitle = "Oncology Center in Nasr City (N.C.C.C)",
            headerSubtitle = "Consultant Tumor Board Case Dossier • Color Preview",
            documentType = "MedicalCommitteeCase",
            referenceId = caseBooking.id,
            sections = sections,
            patientSignature = patientSig,
            defaultRole = OfficialSignerRole.CONSULTANT,
        )
    }

    fun buildClinicServicesDirectorySpec(lang: ClinicLanguage): ColorPrintDocumentSpec {
        val isAr = lang == ClinicLanguage.AR
        val sections = ClinicCatalog.oncologyServices.mapIndexed { idx, svc ->
            ColorPrintSection(
                title = "${idx + 1}. ${svc.titleAr} — ${svc.titleEn}",
                badgeText = if (isAr) svc.badgeAr else svc.badgeEn,
                lines = listOf(
                    svc.descriptionAr,
                    svc.descriptionEn,
                    "Protocols: ${svc.highlightsEn.joinToString(" • ")}",
                ),
            )
        }
        return ColorPrintDocumentSpec(
            jobName = "NCCC-Oncology-Services-Directory",
            headerTitle = "Oncology Center in Nasr City (N.C.C.C)",
            headerSubtitle = "Specialized Oncology Services & Clinical Protocols (${ClinicCatalog.oncologyServices.size} Services)",
            documentType = "ServicesDirectory",
            referenceId = "NCCC-SERVICES-${ClinicCatalog.oncologyServices.size}",
            sections = sections,
            defaultRole = OfficialSignerRole.ADMIN,
        )
    }

    fun printMedicalSummary(
        context: Context,
        payload: MedicalSummaryExportPayload,
        patientSignatureBitmap: Bitmap? = null,
    ): Boolean = launchConfirmedColorPrint(
        context = context,
        spec = buildMedicalSummarySpec(context, payload, patientSignatureBitmap),
        confirmation = null,
    )

    fun printAppointmentTicket(
        context: Context,
        appointment: Appointment,
        patientName: String,
        patientSignatureBitmap: Bitmap? = null,
    ): Boolean = launchConfirmedColorPrint(
        context = context,
        spec = buildAppointmentTicketSpec(context, appointment, patientName, patientSignatureBitmap),
        confirmation = null,
    )

    fun printOutpatientPass(
        context: Context,
        booking: OutpatientBooking,
        patientSignatureBitmap: Bitmap? = null,
    ): Boolean = launchConfirmedColorPrint(
        context = context,
        spec = buildOutpatientPassSpec(context, booking, patientSignatureBitmap),
        confirmation = null,
    )

    fun printCommitteeDossier(
        context: Context,
        caseBooking: CommitteeCaseBooking,
        patientSignatureBitmap: Bitmap? = null,
    ): Boolean = launchConfirmedColorPrint(
        context = context,
        spec = buildCommitteeDossierSpec(context, caseBooking, patientSignatureBitmap),
        confirmation = null,
    )

    fun buildHealthRecordSpec(
        context: Context,
        record: HealthRecord,
        patientName: String = "",
        patientEmail: String = "",
        patientSignatureBitmap: Bitmap? = null,
    ): ColorPrintDocumentSpec {
        val sig = patientSignatureBitmap ?: OfficialSignatureSeal.loadPatientSignatureBitmap(
            context,
            record.id,
            "rec_${record.visitDate}_${record.diagnosis}",
        )
        val sections = listOf(
            ColorPrintSection(
                title = "Clinical Record & Physician Notes",
                badgeText = record.visitDate.ifBlank { "VERIFIED" },
                lines = buildList {
                    if (patientName.isNotBlank()) {
                        add("Patient: $patientName${if (patientEmail.isNotBlank()) " ($patientEmail)" else ""}")
                    }
                    add("Visit Date: ${record.visitDate.ifBlank { "—" }}")
                    add("Physician: ${record.doctorName}${if (record.specialty.isNotBlank()) " (${record.specialty})" else ""}")
                    add("Diagnosis: ${record.diagnosis}")
                    add("Treatment Notes: ${record.treatmentNotes}")
                    if (record.medications.isNotBlank()) add("Medications: ${record.medications}")
                    if (record.followUpDate.isNotBlank()) add("Follow-up Date: ${record.followUpDate}")
                },
            ),
        )
        return ColorPrintDocumentSpec(
            jobName = "NCCC-Record-${record.id.ifBlank { record.visitDate }}",
            headerTitle = "Oncology Center in Nasr City (N.C.C.C)",
            headerSubtitle = "Official Clinical Health Record • Color Print Preview",
            documentType = "HealthRecord",
            referenceId = record.id.ifBlank { "REC-${record.visitDate}" },
            sections = sections,
            patientSignature = sig,
            defaultRole = OfficialSignerRole.DOCTOR,
        )
    }

    fun printClinicServicesDirectory(
        context: Context,
        lang: ClinicLanguage,
    ): Boolean = launchConfirmedColorPrint(
        context = context,
        spec = buildClinicServicesDirectorySpec(lang),
        confirmation = null,
    )

    fun printHealthRecord(
        context: Context,
        record: HealthRecord,
        patientName: String = "",
        patientEmail: String = "",
        patientSignatureBitmap: Bitmap? = null,
    ): Boolean = launchConfirmedColorPrint(
        context = context,
        spec = buildHealthRecordSpec(context, record, patientName, patientEmail, patientSignatureBitmap),
        confirmation = null,
    )

    fun launchConfirmedColorPrint(
        context: Context,
        spec: ColorPrintDocumentSpec,
        confirmation: OfficialSignatureConfirmation?,
    ): Boolean {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .build()
        return runCatching {
            printManager.print(
                spec.jobName,
                ColorSpecPrintAdapter(context.applicationContext, spec, confirmation),
                attributes,
            )
            true
        }.getOrDefault(false)
    }

    private class ColorSpecPrintAdapter(
        private val context: Context,
        private val spec: ColorPrintDocumentSpec,
        private val confirmation: OfficialSignatureConfirmation?,
    ) : PrintDocumentAdapter() {

        private var printAttributes: PrintAttributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .build()
        private var totalPages = 1

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?,
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            }
            printAttributes = newAttributes
            val tempDoc = PrintedPdfDocument(context, newAttributes)
            totalPages = try {
                renderSpecToPdf(tempDoc, dryRun = true)
            } finally {
                tempDoc.close()
            }
            val info = PrintDocumentInfo.Builder("${spec.jobName}.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(totalPages.coerceAtLeast(1))
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback,
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onWriteCancelled()
                return
            }
            val doc = PrintedPdfDocument(context, printAttributes)
            try {
                renderSpecToPdf(doc, dryRun = false)
                FileOutputStream(destination.fileDescriptor).use { out ->
                    doc.writeTo(out)
                }
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback.onWriteFailed(e.message ?: "Print failed")
            } finally {
                doc.close()
            }
        }

        private fun renderSpecToPdf(document: PrintedPdfDocument, dryRun: Boolean): Int {
            val timestamp = confirmation?.actualTimestamp?.ifBlank { OfficialSignatureSeal.currentTimestampFormatted() }
                ?: OfficialSignatureSeal.currentTimestampFormatted()
            val roleTag = confirmation?.role?.id ?: spec.defaultRole.id
            val signerTag = confirmation?.signerName?.trim().orEmpty()
            val digest = confirmation?.tamperDigest?.ifBlank {
                OfficialSignatureSeal.computeTamperDigest(
                    documentType = spec.documentType,
                    referenceId = spec.referenceId,
                    timestamp = timestamp,
                    extraPayload = "COLOR_PRINT_PREVIEW|$roleTag|$signerTag",
                )
            } ?: OfficialSignatureSeal.computeTamperDigest(
                documentType = spec.documentType,
                referenceId = spec.referenceId,
                timestamp = timestamp,
                extraPayload = "COLOR_PRINT_PREVIEW",
            )

            val pageWidth = 595f
            val pageHeight = 842f
            val margin = 36f
            val contentWidth = pageWidth - (margin * 2f)

            val tealHeader = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(10, 117, 107)
                style = Paint.Style.FILL
            }
            val sapphireAccent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(21, 77, 134)
                style = Paint.Style.FILL
            }
            val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(207, 242, 237)
                style = Paint.Style.FILL
            }
            val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(3, 52, 47)
                textSize = 9f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 15.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(220, 248, 244)
                textSize = 9.5f
            }
            val sectionTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(21, 77, 134)
                textSize = 11.8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(24, 42, 46)
                textSize = 9.8f
            }
            val sealTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(10, 117, 107)
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val privacyBannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(236, 244, 255)
                style = Paint.Style.FILL
            }
            val privacyBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(21, 77, 134)
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(243, 249, 249)
                style = Paint.Style.FILL
            }
            val sealBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(232, 247, 244)
                style = Paint.Style.FILL
            }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(190, 218, 214)
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(90, 108, 112)
                textSize = 8f
            }

            fun buildStaticLayout(text: String, paint: TextPaint, widthInt: Int): StaticLayout {
                return StaticLayout.Builder
                    .obtain(text, 0, text.length, paint, widthInt.coerceAtLeast(40))
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2f, 1.0f)
                    .setIncludePad(false)
                    .build()
            }

            var pageCount = 0
            var currentPage: PdfDocument.Page? = null
            var canvas: Canvas? = null
            var cursorY = margin

            fun finishPage() {
                val p = currentPage ?: return
                if (!dryRun) {
                    p.canvas.drawText(
                        "${OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY} • $timestamp • SHA-256: $digest • Page $pageCount",
                        margin,
                        pageHeight - 18f,
                        footerPaint,
                    )
                }
                document.finishPage(p)
                currentPage = null
                canvas = null
            }

            fun startPage() {
                finishPage()
                pageCount += 1
                val p = document.startPage(pageCount - 1)
                currentPage = p
                canvas = p.canvas
                cursorY = margin
            }

            fun ensureSpace(needed: Float) {
                if (cursorY + needed > pageHeight - 40f) {
                    startPage()
                }
            }

            startPage()

            // Header Banner (dynamically wrapped via StaticLayout for bilingual AR/EN safety)
            val headerTitleLayout = buildStaticLayout(spec.headerTitle, titlePaint, (contentWidth - 28f).toInt())
            val headerSubtitleLayout = buildStaticLayout("${spec.headerSubtitle} • $timestamp", subtitlePaint, (contentWidth - 28f).toInt())
            val bannerH = (16f + headerTitleLayout.height + 4f + headerSubtitleLayout.height + 16f).coerceAtLeast(60f)
            ensureSpace(bannerH + 12f)
            canvas?.let { c ->
                if (!dryRun) {
                    c.drawRoundRect(margin, cursorY, pageWidth - margin, cursorY + bannerH, 12f, 12f, tealHeader)
                    c.drawRect(margin, cursorY + bannerH - 10f, pageWidth - margin, cursorY + bannerH, sapphireAccent)
                    c.save()
                    c.translate(margin + 14f, cursorY + 12f)
                    headerTitleLayout.draw(c)
                    c.restore()
                    c.save()
                    c.translate(margin + 14f, cursorY + 14f + headerTitleLayout.height)
                    headerSubtitleLayout.draw(c)
                    c.restore()
                }
            }
            cursorY += bannerH + 12f

            // Privacy & Confidentiality Shield Banner
            val privacyLine = buildStaticLayout(
                "PRIVACY & ANTI-TAMPER LOCK • وثيقة طبية سرية محمية ضد التلاعب بالوقت والتاريخ الفعلي ($timestamp)",
                bodyPaint,
                (contentWidth - 24f).toInt(),
            )
            val privacyH = privacyLine.height + 16f
            ensureSpace(privacyH + 8f)
            if (!dryRun) {
                canvas?.let { c ->
                    c.drawRoundRect(margin, cursorY, pageWidth - margin, cursorY + privacyH, 8f, 8f, privacyBannerPaint)
                    c.drawRoundRect(margin, cursorY, pageWidth - margin, cursorY + privacyH, 8f, 8f, privacyBorderPaint)
                    c.save()
                    c.translate(margin + 12f, cursorY + 8f)
                    privacyLine.draw(c)
                    c.restore()
                }
            }
            cursorY += privacyH + 10f

            // Sections (using StaticLayout for clean Arabic RTL & English wrapping)
            spec.sections.forEach { sec ->
                val badgeW = if (sec.badgeText.isNotBlank()) badgeTextPaint.measureText(sec.badgeText) + 18f else 0f
                val titleMaxW = (contentWidth - 24f - badgeW).toInt()
                val titleLayout = buildStaticLayout(sec.title, sectionTitlePaint, titleMaxW)
                val lineLayouts = sec.lines.map { line ->
                    buildStaticLayout(line, bodyPaint, (contentWidth - 24f).toInt())
                }
                val totalLinesH = lineLayouts.sumOf { it.height + 4 }
                val boxH = 14f + titleLayout.height + 8f + totalLinesH + 8f
                ensureSpace(boxH + 10f)
                val top = cursorY
                val bottom = top + boxH
                if (!dryRun) {
                    canvas?.let { c ->
                        c.drawRoundRect(margin, top, pageWidth - margin, bottom, 10f, 10f, cardBg)
                        c.drawRoundRect(margin, top, pageWidth - margin, bottom, 10f, 10f, borderPaint)

                        c.save()
                        c.translate(margin + 12f, top + 10f)
                        titleLayout.draw(c)
                        c.restore()

                        if (sec.badgeText.isNotBlank()) {
                            val bLeft = pageWidth - margin - 12f - badgeW
                            c.drawRoundRect(bLeft, top + 8f, bLeft + badgeW, top + 23f, 8f, 8f, badgeBgPaint)
                            c.drawText(sec.badgeText, bLeft + 8f, top + 18.5f, badgeTextPaint)
                        }

                        var y = top + 14f + titleLayout.height + 4f
                        lineLayouts.forEach { layout ->
                            c.save()
                            c.translate(margin + 12f, y)
                            layout.draw(c)
                            c.restore()
                            y += layout.height + 4f
                        }
                    }
                }
                cursorY = bottom + 10f
            }

            // Drawn Signatures (Patient / Physician / Preview Confirmed Signer)
            val extraSig = confirmation?.additionalSignatureBitmap
            if (spec.patientSignature != null || spec.physicianSignature != null || extraSig != null) {
                ensureSpace(106f)
                val sigTop = cursorY
                val sigBottom = sigTop + 94f
                if (!dryRun) {
                    canvas?.let { c ->
                        c.drawRoundRect(margin, sigTop, pageWidth - margin, sigBottom, 10f, 10f, cardBg)
                        c.drawRoundRect(margin, sigTop, pageWidth - margin, sigBottom, 10f, 10f, borderPaint)
                        var xOffset = margin + 12f
                        val primarySig = spec.patientSignature ?: extraSig
                        primarySig?.let { bmp ->
                            val lbl = if (spec.patientSignature != null) "Patient E-Signature:" else "Authorized E-Signature:"
                            c.drawText(lbl, xOffset, sigTop + 16f, sealTitlePaint)
                            c.drawBitmap(bmp, null, RectF(xOffset, sigTop + 22f, xOffset + 220f, sigTop + 82f), null)
                            xOffset += 248f
                        }
                        val secondarySig = spec.physicianSignature ?: if (spec.patientSignature != null) extraSig else null
                        secondarySig?.let { bmp ->
                            val lbl = spec.physicianSignerLabel.ifBlank {
                                if (confirmation != null) "${confirmation.role.labelEn}: ${confirmation.signerName}"
                                else "Treating Physician E-Signature:"
                            }
                            c.drawText(lbl, xOffset, sigTop + 16f, sealTitlePaint)
                            c.drawBitmap(bmp, null, RectF(xOffset, sigTop + 22f, xOffset + 220f, sigTop + 82f), null)
                        }
                    }
                }
                cursorY = sigBottom + 10f
            }

            // Confirmed Role + Official Developer & Founder Electronic Signature Seal (Tamper-Proof)
            val roleSummaryText = if (confirmation != null) {
                "Verified Role Signer: ${confirmation.role.bilingualTag()} — ${confirmation.signerName.ifBlank { "Authorized Signer" }} • Privacy Confirmed"
            } else {
                "Verified Role Capacity: ${spec.defaultRole.bilingualTag()} • Tamper-Protected Color Print"
            }
            val roleSummaryLayout = buildStaticLayout(roleSummaryText, bodyPaint, (contentWidth - 88f).toInt())
            val sealBoxH = (76f + roleSummaryLayout.height + 6f).coerceAtLeast(94f)
            ensureSpace(sealBoxH + 12f)
            val sealTop = cursorY
            val sealBottom = sealTop + sealBoxH
            if (!dryRun) {
                canvas?.let { c ->
                    c.drawRoundRect(margin, sealTop, pageWidth - margin, sealBottom, 10f, 10f, sealBg)
                    c.drawRoundRect(margin, sealTop, pageWidth - margin, sealBottom, 10f, 10f, borderPaint)

                    // Draw scannable official anti-tamper QR Code on the right
                    val qrSize = 68f
                    val qrLeft = pageWidth - margin - 10f - qrSize
                    val qrTop = sealTop + 10f
                    val qrPayload = "NCCC-VERIFIED|${spec.documentType}|${spec.referenceId}|$timestamp|$digest|role=$roleTag|signer=$signerTag|${OfficialSignatureSeal.DEVELOPER_SIGNATURE_NAME}"
                    val qrBmp = QrBarcodeSecurityService.generateQrCodeBitmap(qrPayload, sizePx = 256)
                    if (qrBmp != null) {
                        c.drawRoundRect(qrLeft - 2f, qrTop - 2f, qrLeft + qrSize + 2f, qrTop + qrSize + 2f, 6f, 6f, cardBg)
                        c.drawBitmap(qrBmp, null, RectF(qrLeft, qrTop, qrLeft + qrSize, qrTop + qrSize), null)
                    }

                    c.drawText(
                        "Official Electronic Signature (Developer & Founder Only):",
                        margin + 12f,
                        sealTop + 18f,
                        sealTitlePaint,
                    )
                    c.drawText(
                        OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY,
                        margin + 12f,
                        sealTop + 34f,
                        sectionTitlePaint,
                    )
                    c.save()
                    c.translate(margin + 12f, sealTop + 40f)
                    roleSummaryLayout.draw(c)
                    c.restore()

                    val afterRoleY = sealTop + 46f + roleSummaryLayout.height
                    c.drawText(
                        "Actual Timestamp: $timestamp   |   Ref: ${spec.referenceId.ifBlank { "NCCC" }}",
                        margin + 12f,
                        afterRoleY + 10f,
                        bodyPaint,
                    )
                    c.drawText(
                        "Tamper-Evident SHA-256 Digest: $digest",
                        margin + 12f,
                        afterRoleY + 24f,
                        bodyPaint,
                    )
                }
            }

            finishPage()
            return pageCount
        }
    }
}
