package com.example.data.model

import androidx.annotation.DrawableRes
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class Appointment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val specialty: String = "",
    val appointmentDate: String = "",
    val appointmentTime: String = "",
    val visitType: String = VISIT_TYPE_IN_CLINIC,
    val status: String = STATUS_CONFIRMED,
    val reason: String = "",
    val notes: String = "",
    val feeUsd: Long = 0L,
    val requestedDate: String = "",
    val wasCarriedOver: Boolean = false,
    val dailyQueueNumber: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    companion object {
        const val VISIT_TYPE_IN_CLINIC = "in_clinic"
        const val VISIT_TYPE_VIDEO = "video"

        const val STATUS_CONFIRMED = "confirmed"
        const val STATUS_COMPLETED = "completed"
        const val STATUS_CANCELLED = "cancelled"

        const val MAX_DAILY_APPOINTMENTS_PER_DOCTOR = 20L
    }
}

@IgnoreExtraProperties
data class DoctorDailySchedule(
    @DocumentId val id: String = "",
    val doctorId: String = "",
    val dateIso: String = "",
    val bookedCount: Long = 0L,
    val maxDailyCapacity: Long = Appointment.MAX_DAILY_APPOINTMENTS_PER_DOCTOR,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class BookingOutcome(
    val appointmentId: String,
    val bookedDate: String,
    val bookedTime: String,
    val requestedDate: String,
    val wasCarriedOver: Boolean,
    val dailyQueueNumber: Long,
)

@IgnoreExtraProperties
data class PatientProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val phone: String = "",
    val age: Long = 30L,
    val bloodType: String = "O+",
    val allergies: String = "",
    val conditions: String = "",
    val emergencyContact: String = "",
    val insuranceProvider: String = "",
    val email: String = "",
    val nationalId: String = "",
    val personalPhoto: String = "",
    val idPhoto: String = "",
    val idFrontPhoto: String = "",
    val idBackPhoto: String = "",
    val personalPhotoVerified: Boolean = false,
    val personalPhotoVerificationMethod: String = "",
    val personalPhotoCapturedAt: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class VitalRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val systolic: Long = 120L,
    val diastolic: Long = 80L,
    val heartRate: Long = 72L,
    val weightKg: Double = 70.0,
    val bloodGlucose: Long = 95L,
    val recordedDate: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class HealthRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val visitDate: String = "",
    val doctorName: String = "",
    val specialty: String = "",
    val diagnosis: String = "",
    val treatmentNotes: String = "",
    val medications: String = "",
    val followUpDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class PatientMedication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val dosage: String = "",
    val frequency: String = FREQ_ONCE_DAILY,
    val dosageTimes: List<String> = emptyList(),
    val instructions: String = "",
    val remindersEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    companion object {
        const val FREQ_ONCE_DAILY = "once_daily"
        const val FREQ_TWICE_DAILY = "twice_daily"
        const val FREQ_THREE_TIMES = "three_times_daily"
        const val FREQ_AS_NEEDED = "as_needed"
    }
}

data class Department(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val subtitleEn: String,
    val subtitleAr: String,
    val doctorCount: Int,
)

data class Doctor(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val specialtyId: String,
    val specialtyEn: String,
    val specialtyAr: String,
    val experienceYears: Int,
    val rating: Double,
    val reviewCount: Int,
    val feeUsd: Int,
    val nextSlotEn: String,
    val nextSlotAr: String,
    val languagesEn: String,
    val languagesAr: String,
    val bioEn: String,
    val bioAr: String,
    @param:DrawableRes val imageRes: Int,
    val availableSlots: List<String>,
)

data class OncologyService(
    val id: String,
    val categoryKey: String,
    val departmentId: String,
    val titleEn: String,
    val titleAr: String,
    val subtitleEn: String,
    val subtitleAr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val badgeEn: String,
    val badgeAr: String,
    val highlightsEn: List<String>,
    val highlightsAr: List<String>,
)

@IgnoreExtraProperties
data class RegistrationRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val nationalId: String = "",
    val age: Long = 30L,
    val bloodType: String = "O+",
    val insuranceProvider: String = "",
    val personalPhoto: String = "",
    val idFrontPhoto: String = "",
    val idBackPhoto: String = "",
    val personalPhotoVerified: Boolean = false,
    val personalPhotoVerificationMethod: String = "",
    val personalPhotoCapturedAt: Long = 0L,
    val status: String = STATUS_PENDING,
    val reviewNote: String = "",
    val reviewedBy: String = "",
    @ServerTimestamp val reviewedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_APPROVED = "approved"
        const val STATUS_REJECTED = "rejected"
    }
}

data class OutpatientClinic(
    val id: String,
    val clinicNumber: Int,
    val nameEn: String,
    val nameAr: String,
    val departmentId: String,
    val leadDoctorId: String,
    val leadDoctorNameEn: String,
    val leadDoctorNameAr: String,
    val floorRoomEn: String,
    val floorRoomAr: String,
    val workingHoursEn: String,
    val workingHoursAr: String,
    val availableSlots: List<String>,
    val regularCapacity: Long = ClinicDailySchedule.MAX_REGULAR_PER_DAY,
    val emergencyCapacity: Long = ClinicDailySchedule.MAX_EMERGENCY_PER_DAY,
)

@IgnoreExtraProperties
data class ClinicDailySchedule(
    @DocumentId val id: String = "",
    val clinicId: String = "",
    val dateIso: String = "",
    val regularBookedCount: Long = 0L,
    val maxRegularCapacity: Long = MAX_REGULAR_PER_DAY,
    val emergencyBookedCount: Long = 0L,
    val maxEmergencyCapacity: Long = MAX_EMERGENCY_PER_DAY,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    companion object {
        const val MAX_REGULAR_PER_DAY = 25L
        const val MAX_EMERGENCY_PER_DAY = 5L
    }
}

@IgnoreExtraProperties
data class OutpatientBooking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val patientName: String = "",
    val patientPhone: String = "",
    val clinicId: String = "",
    val clinicName: String = "",
    val clinicNumber: Long = 1L,
    val doctorId: String = "",
    val doctorName: String = "",
    val appointmentDate: String = "",
    val appointmentTime: String = "",
    val bookingTier: String = TIER_REGULAR,
    val queueNumber: Long = 1L,
    val reason: String = "",
    val notes: String = "",
    val approvalStatus: String = APPROVAL_CONFIRMED,
    val approvalChannel: String = "",
    val physicianSignatureBase64: String = "",
    val physicianSignedBy: String = "",
    val physicianLicenseId: String = "",
    val physicianSignatureCode: String = "",
    val physicianNote: String = "",
    @ServerTimestamp val physicianSignedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    companion object {
        const val TIER_REGULAR = "regular"
        const val TIER_EMERGENCY = "emergency"

        const val APPROVAL_CONFIRMED = "confirmed"
        const val APPROVAL_PENDING_SIGNATURE = "pending_doctor_signature"
        const val APPROVAL_SIGNED = "doctor_signed_approved"
        const val APPROVAL_REJECTED = "rejected"
        const val APPROVAL_CANCELLED = "cancelled"

        const val CHANNEL_APP = "app"
        const val CHANNEL_WEB = "web"
    }
}

data class OutpatientBookingOutcome(
    val bookingId: String,
    val clinicId: String,
    val dateIso: String,
    val bookingTier: String,
    val queueNumber: Long,
    val approvalStatus: String,
)

data class ConsultantMemberCv(
    val doctorId: String,
    val nameEn: String,
    val nameAr: String,
    val roleEn: String,
    val roleAr: String,
    val qualificationsEn: String,
    val qualificationsAr: String,
    val experienceYears: Int,
    val publicationsCount: Int,
    val bioHighlightEn: String,
    val bioHighlightAr: String,
)

data class MedicalCommittee(
    val id: String,
    val departmentId: String,
    val departmentNameEn: String,
    val departmentNameAr: String,
    val nameEn: String,
    val nameAr: String,
    val chairNameEn: String,
    val chairNameAr: String,
    val academicDegreesEn: String,
    val academicDegreesAr: String,
    val cvSummaryEn: String,
    val cvSummaryAr: String,
    val experienceYears: Int,
    val casesReviewedCount: Int,
    val meetingDaysEn: String,
    val meetingDaysAr: String,
    val sessionHoursEn: String,
    val sessionHoursAr: String,
    val sessionSlots: List<String>,
    val members: List<ConsultantMemberCv>,
    val maxCasesPerDay: Long = CommitteeDailySchedule.MAX_CASES_PER_DAY,
)

@IgnoreExtraProperties
data class CommitteeDailySchedule(
    @DocumentId val id: String = "",
    val committeeId: String = "",
    val dateIso: String = "",
    val bookedCasesCount: Long = 0L,
    val maxCasesCapacity: Long = MAX_CASES_PER_DAY,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    companion object {
        const val MAX_CASES_PER_DAY = 10L
    }
}

@IgnoreExtraProperties
data class CommitteeCaseBooking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val patientName: String = "",
    val patientPhone: String = "",
    val committeeId: String = "",
    val committeeName: String = "",
    val departmentId: String = "",
    val departmentName: String = "",
    val selectedByCvDoctor: String = "",
    val committeeDate: String = "",
    val committeeTime: String = "",
    val severityLevel: String = SEVERITY_HIGH,
    val severityRank: Long = 2L,
    val severityScore: Long = 80L,
    val caseNumber: Long = 1L,
    val diagnosisSummary: String = "",
    val clinicalStage: String = "",
    val pathologyNotes: String = "",
    val status: String = STATUS_SCHEDULED,
    val committeeDecisionNote: String = "",
    val reviewedBy: String = "",
    @ServerTimestamp val reviewedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    companion object {
        const val SEVERITY_CRITICAL = "critical"
        const val SEVERITY_HIGH = "high"
        const val SEVERITY_MODERATE = "moderate"
        const val SEVERITY_STABLE = "stable"

        const val STATUS_SCHEDULED = "scheduled"
        const val STATUS_REVIEWED = "reviewed"
        const val STATUS_URGENT_ESCALATED = "urgent_escalated"
        const val STATUS_CANCELLED = "cancelled"

        fun rankForSeverity(level: String): Long = when (level) {
            SEVERITY_CRITICAL -> 1L
            SEVERITY_HIGH -> 2L
            SEVERITY_MODERATE -> 3L
            else -> 4L
        }

        fun defaultScoreForSeverity(level: String): Long = when (level) {
            SEVERITY_CRITICAL -> 95L
            SEVERITY_HIGH -> 80L
            SEVERITY_MODERATE -> 55L
            else -> 30L
        }
    }
}

data class CommitteeBookingOutcome(
    val caseId: String,
    val committeeId: String,
    val dateIso: String,
    val committeeTime: String,
    val caseNumber: Long,
    val severityLevel: String,
    val severityRank: Long,
)

@IgnoreExtraProperties
data class AppReleaseConfig(
    @DocumentId val id: String = "",
    val versionName: String = "",
    val apkDownloadUrl: String = "",
    val sha256Checksum: String = "",
    val releaseNotes: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@IgnoreExtraProperties
data class DocumentSignature(
    @DocumentId val id: String = "",
    val userId: String = "",
    val documentId: String = "",
    val documentType: String = TYPE_MEDICAL_RECORD,
    val documentTitle: String = "",
    val signerName: String = "",
    val signerRole: String = "patient_user",
    val sessionEmail: String = "",
    val signatureImageBase64: String = "",
    val tamperDigest: String = "",
    val signedAtLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    companion object {
        const val TYPE_MEDICAL_RECORD = "medical_record"
        const val TYPE_PATIENT_PROFILE = "patient_profile"
        const val TYPE_VISIT_CONSENT = "visit_consent"
    }
}

