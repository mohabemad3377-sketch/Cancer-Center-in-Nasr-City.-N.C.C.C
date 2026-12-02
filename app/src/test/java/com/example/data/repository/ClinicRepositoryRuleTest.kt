package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.Appointment
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.CommitteeDailySchedule
import com.example.data.model.OutpatientBooking
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClinicRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun createAndObserveAppointment_owner_succeeds() = runBlocking {
        signInTestUser(ALICE_EMAIL)
        val repository = ClinicRepository(firestore, auth)

        val createResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.createAppointment(
                doctorId = "dr_sarah",
                doctorName = "Dr. Sarah Jenkins",
                specialty = "Cardiology",
                appointmentDate = "2026-11-18",
                appointmentTime = "10:30 AM",
                visitType = Appointment.VISIT_TYPE_IN_CLINIC,
                reason = "Routine heart screening",
                notes = "Morning slot preferred",
                feeUsd = 120,
            )
        }
        assertTrue(createResult.isSuccess)
        val appointmentId = createResult.getOrThrow()
        assertTrue(appointmentId.isNotBlank())

        val observed = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeAppointments().first { list -> list.any { it.id == appointmentId } }
        }
        val created = observed.first { it.id == appointmentId }
        assertEquals("Dr. Sarah Jenkins", created.doctorName)
        assertEquals(Appointment.STATUS_CONFIRMED, created.status)

        val rescheduleResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.rescheduleAppointment(
                appointmentId = appointmentId,
                newDate = "2026-11-19",
                newTime = "02:30 PM",
                visitType = Appointment.VISIT_TYPE_VIDEO,
                reason = "Updated screening",
                notes = "Video follow-up",
            )
        }
        assertTrue(rescheduleResult.isSuccess)

        val cancelResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.updateAppointmentStatus(appointmentId, Appointment.STATUS_CANCELLED)
        }
        assertTrue(cancelResult.isSuccess)
    }

    @Test
    fun saveProfileAndLogVital_owner_succeeds() = runBlocking {
        signInTestUser(ALICE_EMAIL)
        val repository = ClinicRepository(firestore, auth)

        val saveResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.savePatientProfile(
                fullName = "Alice Care",
                phone = "+1 555 1234",
                age = 29,
                bloodType = "A+",
                allergies = "Penicillin",
                conditions = "None",
                emergencyContact = "John Care +1 555 5678",
                insuranceProvider = "CarePlus",
                email = "alice@care.com",
                nationalId = "29701011234567",
                personalPhoto = "personal_b64_sample",
                idFrontPhoto = "id_front_b64_sample",
                idBackPhoto = "id_back_b64_sample",
                personalPhotoVerified = true,
                personalPhotoVerificationMethod = "camerax_mlkit_liveness",
                personalPhotoCapturedAt = 1731570000000L,
            )
        }
        assertTrue(saveResult.isSuccess)

        val profile = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observePatientProfile().first { it != null }
        }
        assertNotNull(profile)
        assertEquals("Alice Care", profile?.fullName)
        assertEquals("29701011234567", profile?.nationalId)
        assertEquals("alice@care.com", profile?.email)
        assertEquals("id_front_b64_sample", profile?.idFrontPhoto)
        assertEquals("id_back_b64_sample", profile?.idBackPhoto)
        assertEquals(true, profile?.personalPhotoVerified)
        assertEquals("camerax_mlkit_liveness", profile?.personalPhotoVerificationMethod)

        val vitalResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.addVitalRecord(
                systolic = 118,
                diastolic = 78,
                heartRate = 70,
                weightKg = 64.5,
                bloodGlucose = 92,
                recordedDate = "2026-11-14",
                note = "Resting",
            )
        }
        assertTrue(vitalResult.isSuccess)
    }

    @Test
    fun getAppointment_crossUser_failsWithPermissionDenied() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = ClinicRepository(firestore, auth)
        val appointmentId = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.createAppointment(
                doctorId = "dr_marcus",
                doctorName = "Dr. Marcus Vance",
                specialty = "General Medicine",
                appointmentDate = "2026-11-20",
                appointmentTime = "09:30 AM",
                visitType = Appointment.VISIT_TYPE_IN_CLINIC,
                reason = "General checkup",
                notes = "",
                feeUsd = 85,
            ).getOrThrow()
        }

        signInTestUser(BOB_EMAIL)
        var failure: Throwable? = null
        try {
            withTimeout(DEFAULT_TIMEOUT_MS) {
                firestore.collection("users").document(aliceUid)
                    .collection("appointments").document(appointmentId)
                    .get()
                    .await()
            }
        } catch (e: Throwable) {
            failure = e
        }
        val firestoreException = failure?.unwrapFirestoreException()
        assertNotNull(firestoreException)
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreException?.code)
    }

    @Test
    fun observeAppointments_unauthenticated_failsWithPermissionDenied() = runBlocking {
        signInTestUser(ALICE_EMAIL)
        val uid = checkNotNull(auth.currentUser?.uid)
        auth.signOut()

        var failure: Throwable? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                firestore.collection("users").document(uid)
                    .collection("appointments")
                    .get()
                    .await()
            }
        } catch (e: Throwable) {
            failure = e
        }
        val firestoreException = failure?.unwrapFirestoreException()
        assertNotNull(firestoreException)
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreException?.code)
    }

    @Test
    fun healthRecords_crudAndCrossUserIsolation_enforced() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = ClinicRepository(firestore, auth)

        val createResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.addHealthRecord(
                visitDate = "2026-10-18",
                doctorName = "Dr. Sarah Jenkins",
                specialty = "Cardiology",
                diagnosis = "Mild Hypertension",
                treatmentNotes = "Low-sodium diet and 30m daily walk.",
                medications = "Lisinopril 10mg",
                followUpDate = "2026-11-28",
            )
        }
        assertTrue(createResult.isSuccess)
        val recordId = createResult.getOrThrow()

        val observed = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeHealthRecords().first { list -> list.any { it.id == recordId } }
        }
        val created = observed.first { it.id == recordId }
        assertEquals("Mild Hypertension", created.diagnosis)
        assertEquals("2026-10-18", created.visitDate)

        val updateResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.updateHealthRecord(
                recordId = recordId,
                visitDate = "2026-10-18",
                doctorName = "Dr. Sarah Jenkins",
                specialty = "Cardiology",
                diagnosis = "Borderline Hypertension",
                treatmentNotes = "Blood pressure improving; continue monitoring.",
                medications = "Lisinopril 10mg",
                followUpDate = "2026-12-10",
            )
        }
        assertTrue(updateResult.isSuccess)

        val fetched = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.getHealthRecordById(recordId).getOrThrow()
        }
        assertEquals("Borderline Hypertension", fetched?.diagnosis)

        // Cross-user read must fail with PERMISSION_DENIED
        signInTestUser(BOB_EMAIL)
        var crossUserFailure: Throwable? = null
        try {
            withTimeout(DEFAULT_TIMEOUT_MS) {
                firestore.collection("users").document(aliceUid)
                    .collection("healthRecords").document(recordId)
                    .get()
                    .await()
            }
        } catch (e: Throwable) {
            crossUserFailure = e
        }
        val crossUserEx = crossUserFailure?.unwrapFirestoreException()
        assertNotNull(crossUserEx)
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, crossUserEx?.code)

        // Owner can delete
        signInTestUser(ALICE_EMAIL)
        val deleteResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.deleteHealthRecord(recordId)
        }
        assertTrue(deleteResult.isSuccess)
    }

    @Test
    fun twentyAppointmentsPerDay_automaticallyCarriesOverToNextDay_andCancelFreesSlot() = runBlocking {
        signInTestUser(ALICE_EMAIL)
        val repository = ClinicRepository(firestore, auth)
        val doctorId = "dr_ahmed_elshazly"
        val day1 = "2026-12-01"
        val day2 = "2026-12-02"

        // Fill all 20 daily slots for the doctor on day1
        for (slotIndex in 1..20) {
            val outcome = withTimeout(DEFAULT_TIMEOUT_MS) {
                repository.createAppointmentDetailed(
                    doctorId = doctorId,
                    doctorName = "Dr. Ahmed El-Shazly",
                    specialty = "Medical Oncology",
                    appointmentDate = day1,
                    appointmentTime = "09:00 AM",
                    visitType = Appointment.VISIT_TYPE_IN_CLINIC,
                    reason = "Oncology consultation #$slotIndex",
                    notes = "",
                    feeUsd = 140,
                ).getOrThrow()
            }
            assertEquals(day1, outcome.bookedDate)
            assertEquals(false, outcome.wasCarriedOver)
            assertEquals(slotIndex.toLong(), outcome.dailyQueueNumber)
        }

        // 21st appointment on day1 must automatically carry over to day2
        val carriedOverOutcome = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.createAppointmentDetailed(
                doctorId = doctorId,
                doctorName = "Dr. Ahmed El-Shazly",
                specialty = "Medical Oncology",
                appointmentDate = day1,
                appointmentTime = "09:00 AM",
                visitType = Appointment.VISIT_TYPE_IN_CLINIC,
                reason = "21st booking carryover check",
                notes = "",
                feeUsd = 140,
            ).getOrThrow()
        }
        assertEquals(day2, carriedOverOutcome.bookedDate)
        assertEquals(day1, carriedOverOutcome.requestedDate)
        assertEquals(true, carriedOverOutcome.wasCarriedOver)
        assertEquals(1L, carriedOverOutcome.dailyQueueNumber)

        val day2ScheduleBeforeCancel = withTimeout(DEFAULT_TIMEOUT_MS) {
            firestore.collection("doctorSchedules").document("${doctorId}_$day2").get().await()
        }
        assertEquals(1L, day2ScheduleBeforeCancel.getLong("bookedCount"))

        // Cancelling the carried-over appointment frees the day2 slot
        val cancelResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.updateAppointmentStatus(carriedOverOutcome.appointmentId, Appointment.STATUS_CANCELLED)
        }
        assertTrue(cancelResult.isSuccess)

        val day2ScheduleAfterCancel = withTimeout(DEFAULT_TIMEOUT_MS) {
            firestore.collection("doctorSchedules").document("${doctorId}_$day2").get().await()
        }
        assertEquals(0L, day2ScheduleAfterCancel.getLong("bookedCount"))
    }

    @Test
    fun readDoctorSchedules_unauthenticated_failsWithPermissionDenied() = runBlocking {
        auth.signOut()
        var failure: Throwable? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                firestore.collection("doctorSchedules")
                    .whereEqualTo("doctorId", "dr_ahmed_elshazly")
                    .get()
                    .await()
            }
        } catch (e: Throwable) {
            failure = e
        }
        val firestoreException = failure?.unwrapFirestoreException()
        assertNotNull(firestoreException)
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreException?.code)
    }

    @Test
    fun observeDoctorSchedulesForDate_returnsLiveCountsByDoctor_andDeniesUnauth() = runBlocking {
        signInTestUser(ALICE_EMAIL)
        val repository = ClinicRepository(firestore, auth)
        val targetDate = "2026-12-15"

        val doc1Outcome = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.createAppointmentDetailed(
                doctorId = "dr_hany_farouk",
                doctorName = "Dr. Hany Farouk",
                specialty = "Radiation Oncology",
                appointmentDate = targetDate,
                appointmentTime = "10:00 AM",
                visitType = Appointment.VISIT_TYPE_IN_CLINIC,
                reason = "Radiotherapy planning",
                notes = "",
                feeUsd = 145,
            ).getOrThrow()
        }
        assertEquals(1L, doc1Outcome.dailyQueueNumber)

        val doc2Outcome = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.createAppointmentDetailed(
                doctorId = "dr_yasmine_tarek",
                doctorName = "Dr. Yasmine Tarek",
                specialty = "Breast & Targeted Oncology",
                appointmentDate = targetDate,
                appointmentTime = "11:00 AM",
                visitType = Appointment.VISIT_TYPE_IN_CLINIC,
                reason = "Targeted therapy consult",
                notes = "",
                feeUsd = 150,
            ).getOrThrow()
        }
        assertEquals(1L, doc2Outcome.dailyQueueNumber)

        val mapForDate = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeDoctorSchedulesForDate(targetDate).first { map ->
                map["dr_hany_farouk"]?.bookedCount == 1L &&
                    map["dr_yasmine_tarek"]?.bookedCount == 1L
            }
        }
        assertEquals(20L, mapForDate["dr_hany_farouk"]?.maxDailyCapacity)
        assertEquals(20L, mapForDate["dr_yasmine_tarek"]?.maxDailyCapacity)

        auth.signOut()
        var unauthFailure: Throwable? = null
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                firestore.collection("doctorSchedules")
                    .whereEqualTo("dateIso", targetDate)
                    .get()
                    .await()
            }
        } catch (e: Throwable) {
            unauthFailure = e
        }
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            unauthFailure?.unwrapFirestoreException()?.code,
        )
    }

    @Test
    fun registrationRequests_ownerSubmitsAndDeveloperApproves_enforcesRules() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = ClinicRepository(firestore, auth)

        val submitResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.submitRegistrationRequest(
                fullName = "Alice Oncology",
                phone = "+201001234567",
                email = "alice@nccc.org",
                nationalId = "29501011234567",
                age = 34,
                bloodType = "A+",
                insuranceProvider = "CarePlus",
                personalPhoto = "live_selfie_b64",
                idFrontPhoto = "id_front_b64",
                idBackPhoto = "id_back_b64",
                personalPhotoVerified = true,
                personalPhotoVerificationMethod = "camerax_mlkit_liveness",
                personalPhotoCapturedAt = 1731570000000L,
            )
        }
        assertTrue(submitResult.isSuccess)

        val ownRequest = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeOwnRegistrationRequest().first { it != null }
        }
        assertEquals("pending", ownRequest?.status)
        assertEquals("id_front_b64", ownRequest?.idFrontPhoto)
        assertEquals("id_back_b64", ownRequest?.idBackPhoto)
        assertEquals(true, ownRequest?.personalPhotoVerified)

        // Non-developer cannot list all requests
        var listFailure: Throwable? = null
        try {
            withTimeout(DEFAULT_TIMEOUT_MS) {
                firestore.collection("registrationRequests").get().await()
            }
        } catch (e: Throwable) {
            listFailure = e
        }
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            listFailure?.unwrapFirestoreException()?.code,
        )

        // Non-developer cannot self-approve
        var selfApproveFailure: Throwable? = null
        try {
            withTimeout(DEFAULT_TIMEOUT_MS) {
                firestore.collection("registrationRequests").document(aliceUid)
                    .update("status", "approved")
                    .await()
            }
        } catch (e: Throwable) {
            selfApproveFailure = e
        }
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            selfApproveFailure?.unwrapFirestoreException()?.code,
        )

        // Sign in as authorized developer reviewer and verify email in Auth Emulator
        signInVerifiedDeveloperReviewer()
        val devRepo = ClinicRepository(firestore, auth)

        val isReviewer = withTimeout(FLOW_TIMEOUT_MS) {
            devRepo.observeIsDeveloperReviewer().first { it }
        }
        assertTrue(isReviewer)

        val queue = withTimeout(FLOW_TIMEOUT_MS) {
            devRepo.observeAllRegistrationRequests().first { list -> list.any { it.id == aliceUid } }
        }
        assertEquals("Alice Oncology", queue.first { it.id == aliceUid }.fullName)

        val approveResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            devRepo.reviewRegistrationRequest(
                requestId = aliceUid,
                newStatus = "approved",
                reviewNote = "National ID front/back and live photo verified.",
            )
        }
        assertTrue(approveResult.isSuccess)

        // Owner sees approved status
        signInTestUser(ALICE_EMAIL)
        val approvedOwn = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeOwnRegistrationRequest().first { it?.status == "approved" }
        }
        assertEquals("National ID front/back and live photo verified.", approvedOwn?.reviewNote)
    }

    @Test
    fun outpatientClinics_25RegularAnd5Emergency_andDoctorESignature_enforced() = runBlocking {
        assertEquals(8, ClinicCatalog.outpatientClinics.size)
        val clinic = ClinicCatalog.outpatientClinics.first()
        val targetDate = "2026-12-28"

        signInTestUser(ALICE_EMAIL)
        val aliceRepo = ClinicRepository(firestore, auth)

        // Book all 25 standard slots for Clinic 1 on targetDate
        for (i in 1..25) {
            val outcome = withTimeout(DEFAULT_TIMEOUT_MS) {
                aliceRepo.createOutpatientBooking(
                    clinic = clinic,
                    clinicDisplayName = clinic.nameEn,
                    doctorDisplayName = clinic.leadDoctorNameEn,
                    patientName = "Alice Care",
                    patientPhone = "+201001234567",
                    appointmentDate = targetDate,
                    appointmentTime = "09:00 AM",
                    bookingTier = OutpatientBooking.TIER_REGULAR,
                    reason = "Standard clinic follow-up #$i",
                    notes = "",
                ).getOrThrow()
            }
            assertEquals(i.toLong(), outcome.queueNumber)
            assertEquals(OutpatientBooking.APPROVAL_CONFIRMED, outcome.approvalStatus)
        }

        // 26th regular booking on the same clinic/date must fail
        val overflowRegular = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.createOutpatientBooking(
                clinic = clinic,
                clinicDisplayName = clinic.nameEn,
                doctorDisplayName = clinic.leadDoctorNameEn,
                patientName = "Alice Care",
                patientPhone = "+201001234567",
                appointmentDate = targetDate,
                appointmentTime = "09:00 AM",
                bookingTier = OutpatientBooking.TIER_REGULAR,
                reason = "26th regular attempt",
                notes = "",
            )
        }
        assertTrue(overflowRegular.isFailure)

        // Book 5 emergency slots on the same clinic/date (each starts awaiting Doctor E-Signature)
        var firstEmergencyId = ""
        for (e in 1..5) {
            val emgOutcome = withTimeout(DEFAULT_TIMEOUT_MS) {
                aliceRepo.createOutpatientBooking(
                    clinic = clinic,
                    clinicDisplayName = clinic.nameEn,
                    doctorDisplayName = clinic.leadDoctorNameEn,
                    patientName = "Alice Care",
                    patientPhone = "+201001234567",
                    appointmentDate = targetDate,
                    appointmentTime = "10:30 AM",
                    bookingTier = OutpatientBooking.TIER_EMERGENCY,
                    reason = "Urgent emergency oncology evaluation #$e",
                    notes = "",
                ).getOrThrow()
            }
            if (e == 1) firstEmergencyId = emgOutcome.bookingId
            assertEquals(e.toLong(), emgOutcome.queueNumber)
            assertEquals(OutpatientBooking.APPROVAL_PENDING_SIGNATURE, emgOutcome.approvalStatus)
        }

        // 6th emergency booking must fail
        val overflowEmergency = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.createOutpatientBooking(
                clinic = clinic,
                clinicDisplayName = clinic.nameEn,
                doctorDisplayName = clinic.leadDoctorNameEn,
                patientName = "Alice Care",
                patientPhone = "+201001234567",
                appointmentDate = targetDate,
                appointmentTime = "10:30 AM",
                bookingTier = OutpatientBooking.TIER_EMERGENCY,
                reason = "6th emergency attempt",
                notes = "",
            )
        }
        assertTrue(overflowEmergency.isFailure)

        // Verify live schedule counts: 25 regular + 5 emergency
        val schedMap = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeClinicSchedulesForDate(targetDate).first { map ->
                map[clinic.id]?.regularBookedCount == 25L &&
                    map[clinic.id]?.emergencyBookedCount == 5L
            }
        }
        assertEquals(25L, schedMap[clinic.id]?.maxRegularCapacity)
        assertEquals(5L, schedMap[clinic.id]?.maxEmergencyCapacity)

        // Patient cannot self-sign their own emergency booking
        val selfSignAttempt = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.signAndApproveOutpatientBooking(
                bookingId = firstEmergencyId,
                approve = true,
                approvalChannel = OutpatientBooking.CHANNEL_APP,
                signatureBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==",
                signerName = "Patient Self",
                licenseId = "NONE",
                physicianNote = "Trying self-sign",
            )
        }
        assertTrue(selfSignAttempt.isFailure)

        // Authorized treating physician / reviewer signs electronically (simulating App or Web portal)
        signInVerifiedDeveloperReviewer()
        val doctorRepo = ClinicRepository(firestore, auth)
        val signCode = withTimeout(DEFAULT_TIMEOUT_MS) {
            doctorRepo.signAndApproveOutpatientBooking(
                bookingId = firstEmergencyId,
                approve = true,
                approvalChannel = OutpatientBooking.CHANNEL_WEB,
                signatureBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==",
                signerName = "Dr. Ahmed El-Shazly",
                licenseId = "EG-MED-44891",
                physicianNote = "Approved & signed via Web Portal.",
            ).getOrThrow()
        }
        assertTrue(signCode.startsWith("NCCC-ESIG-"))

        // Patient sees signed & approved booking in real time
        signInTestUser(ALICE_EMAIL)
        val updatedBookings = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeOwnOutpatientBookings().first { list ->
                list.any {
                    it.id == firstEmergencyId &&
                        it.approvalStatus == OutpatientBooking.APPROVAL_SIGNED
                }
            }
        }
        val approved = updatedBookings.first { it.id == firstEmergencyId }
        assertEquals(OutpatientBooking.CHANNEL_WEB, approved.approvalChannel)
        assertEquals("Dr. Ahmed El-Shazly", approved.physicianSignedBy)
        assertEquals("EG-MED-44891", approved.physicianLicenseId)
    }

    @Test
    fun medicalCommittee_10CasesPerDayAndSeverityPriority_enforced() = runBlocking {
        assertEquals(6, ClinicCatalog.medicalCommittees.size)
        assertTrue(
            ClinicCatalog.outpatientClinics.all {
                it.workingHoursEn == "9:00 AM – 3:00 PM" && it.workingHoursAr == "٩:٠٠ ص – ٣:٠٠ م"
            }
        )
        val committee = ClinicCatalog.medicalCommittees.first()
        val targetDate = "2027-01-10"

        signInTestUser(ALICE_EMAIL)
        val aliceRepo = ClinicRepository(firestore, auth)

        val mixedSeverities = listOf(
            CommitteeCaseBooking.SEVERITY_STABLE,
            CommitteeCaseBooking.SEVERITY_CRITICAL,
            CommitteeCaseBooking.SEVERITY_MODERATE,
            CommitteeCaseBooking.SEVERITY_HIGH,
            CommitteeCaseBooking.SEVERITY_STABLE,
            CommitteeCaseBooking.SEVERITY_CRITICAL,
            CommitteeCaseBooking.SEVERITY_HIGH,
            CommitteeCaseBooking.SEVERITY_MODERATE,
            CommitteeCaseBooking.SEVERITY_STABLE,
            CommitteeCaseBooking.SEVERITY_HIGH,
        )

        var lastCaseId = ""
        for ((idx, sev) in mixedSeverities.withIndex()) {
            val outcome = withTimeout(DEFAULT_TIMEOUT_MS) {
                aliceRepo.submitCommitteeCaseBooking(
                    committee = committee,
                    committeeDisplayName = committee.nameEn,
                    departmentDisplayName = committee.departmentNameEn,
                    selectedByCvDoctor = committee.members.first().nameEn,
                    patientName = "Alice Care",
                    patientPhone = "+201001234567",
                    committeeDate = targetDate,
                    committeeTime = committee.sessionSlots[idx % committee.sessionSlots.size],
                    severityLevel = sev,
                    diagnosisSummary = "Case #${idx + 1} ($sev) for multidisciplinary review",
                    clinicalStage = "Stage III",
                    pathologyNotes = "Biopsy verified",
                ).getOrThrow()
            }
            assertEquals((idx + 1).toLong(), outcome.caseNumber)
            assertEquals(CommitteeCaseBooking.rankForSeverity(sev), outcome.severityRank)
            if (idx == 9) lastCaseId = outcome.caseId
        }

        // 11th case on the same committee/date must fail (strictly 10 cases/day limit)
        val overflowAttempt = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.submitCommitteeCaseBooking(
                committee = committee,
                committeeDisplayName = committee.nameEn,
                departmentDisplayName = committee.departmentNameEn,
                selectedByCvDoctor = committee.chairNameEn,
                patientName = "Alice Care",
                patientPhone = "+201001234567",
                committeeDate = targetDate,
                committeeTime = committee.sessionSlots.first(),
                severityLevel = CommitteeCaseBooking.SEVERITY_CRITICAL,
                diagnosisSummary = "11th case overflow check",
                clinicalStage = "Stage IV",
                pathologyNotes = "",
            )
        }
        assertTrue(overflowAttempt.isFailure)

        // Verify live schedule shows 10/10 cases booked
        val schedMap = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeCommitteeSchedulesForDate(targetDate).first { map ->
                map[committee.id]?.bookedCasesCount == CommitteeDailySchedule.MAX_CASES_PER_DAY
            }
        }
        assertEquals(10L, schedMap[committee.id]?.maxCasesCapacity)

        // Verify observeOwnCommitteeCases sorts strictly by patient severityRank (critical=1 first -> stable=4 last)
        val orderedOwnCases = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeOwnCommitteeCases().first { list -> list.size >= 10 }
        }
        val ranks = orderedOwnCases.map { it.severityRank }
        assertEquals(ranks.sorted(), ranks)
        assertEquals(CommitteeCaseBooking.SEVERITY_CRITICAL, orderedOwnCases.first().severityLevel)
        assertEquals(CommitteeCaseBooking.SEVERITY_STABLE, orderedOwnCases.last().severityLevel)

        // Patient cannot self-review/change status via direct Firestore write
        var tamperFailure: Throwable? = null
        try {
            withTimeout(DEFAULT_TIMEOUT_MS) {
                firestore.collection("committeeCases").document(lastCaseId)
                    .update("status", CommitteeCaseBooking.STATUS_REVIEWED)
                    .await()
            }
        } catch (e: Throwable) {
            tamperFailure = e
        }
        assertEquals(
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            tamperFailure?.unwrapFirestoreException()?.code,
        )

        // Cancelling a scheduled case releases a committee slot (10 -> 9)
        val cancelRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.cancelCommitteeCase(lastCaseId)
        }
        assertTrue(cancelRes.isSuccess)
        val schedAfterCancel = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeCommitteeSchedulesForDate(targetDate).first { map ->
                map[committee.id]?.bookedCasesCount == 9L
            }
        }
        assertEquals(9L, schedAfterCancel[committee.id]?.bookedCasesCount)

        // Authorized consultant / developer reviewer can view sorted priority queue and submit decision
        signInVerifiedDeveloperReviewer()
        val devRepo = ClinicRepository(firestore, auth)
        val reviewerQueue = withTimeout(FLOW_TIMEOUT_MS) {
            devRepo.observeAllCommitteeCasesForReviewer().first { list -> list.isNotEmpty() }
        }
        val topCriticalCase = reviewerQueue.first()
        assertEquals(CommitteeCaseBooking.SEVERITY_CRITICAL, topCriticalCase.severityLevel)

        val reviewResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            devRepo.reviewCommitteeCase(
                caseId = topCriticalCase.id,
                committeeDate = targetDate,
                committeeTime = "10:00 AM",
                severityLevel = CommitteeCaseBooking.SEVERITY_CRITICAL,
                severityScore = 98L,
                newStatus = CommitteeCaseBooking.STATUS_URGENT_ESCALATED,
                decisionNote = "Escalated to immediate surgical & medical oncology tumor board.",
            )
        }
        assertTrue(reviewResult.isSuccess)
    }

    @Test
    fun appRelease_developerOnlyPublish_enforced() = runBlocking {
        signInTestUser(ALICE_EMAIL)
        val aliceRepo = ClinicRepository(firestore, auth)

        // Regular patient cannot publish an app release URL
        val patientPublish = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.publishAppRelease(
                versionName = "2.0.0",
                apkDownloadUrl = "https://releases.nccc.org/nccc-v2.apk",
                sha256Checksum = "abc123",
                releaseNotes = "Unauthorized attempt",
            )
        }
        assertTrue(patientPublish.isFailure)

        // Authorized developer cannot publish an insecure HTTP (non-HTTPS) link
        signInVerifiedDeveloperReviewer()
        val devRepo = ClinicRepository(firestore, auth)
        val insecurePublish = withTimeout(DEFAULT_TIMEOUT_MS) {
            devRepo.publishAppRelease(
                versionName = "2.0.0",
                apkDownloadUrl = "http://releases.nccc.org/insecure.apk",
                sha256Checksum = "abc123",
                releaseNotes = "Should fail HTTPS check",
            )
        }
        assertTrue(insecurePublish.isFailure)

        // Authorized developer publishes valid HTTPS verified APK release
        val validPublish = withTimeout(DEFAULT_TIMEOUT_MS) {
            devRepo.publishAppRelease(
                versionName = "2.1.0",
                apkDownloadUrl = "https://releases.nccc.org/NCCC-NasrCity-v2.1.0.apk",
                sha256Checksum = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
                releaseNotes = "Verified signed release APK for N.C.C.C patients",
            )
        }
        assertTrue(validPublish.isSuccess)

        // Signed-in patient can observe latest verified HTTPS release
        signInTestUser(ALICE_EMAIL)
        val observedRelease = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeLatestAppRelease().first { it != null }
        }
        assertNotNull(observedRelease)
        assertEquals("2.1.0", observedRelease?.versionName)
        assertEquals("https://releases.nccc.org/NCCC-NasrCity-v2.1.0.apk", observedRelease?.apkDownloadUrl)
    }

    private suspend fun signInVerifiedDeveloperReviewer() {
        signInTestUser(ClinicRepository.DEVELOPER_REVIEWER_EMAIL)
        val user = checkNotNull(auth.currentUser)
        if (!user.isEmailVerified) {
            user.sendEmailVerification().await()
            val oobCode = fetchLatestOobCodeForEmail(ClinicRepository.DEVELOPER_REVIEWER_EMAIL)
            auth.applyActionCode(oobCode).await()
            user.reload().await()
            user.getIdToken(true).await()
        }
    }

    private fun fetchLatestOobCodeForEmail(targetEmail: String): String {
        val url = java.net.URL("http://127.0.0.1:9099/emulator/v1/projects/demo-no-project/oobCodes")
        val conn = (url.openConnection() as java.net.HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 3000
            readTimeout = 3000
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        val root = org.json.JSONObject(body)
        val codes = root.getJSONArray("oobCodes")
        for (i in codes.length() - 1 downTo 0) {
            val item = codes.getJSONObject(i)
            if (item.optString("email").equals(targetEmail, ignoreCase = true)) {
                return item.getString("oobCode")
            }
        }
        error("No OOB verification code found in Auth Emulator for $targetEmail")
    }

    private companion object {
        const val ALICE_EMAIL = "alice_clinic@test.com"
        const val BOB_EMAIL = "bob_clinic@test.com"
        const val DEFAULT_TIMEOUT_MS = 10000L
        const val FLOW_TIMEOUT_MS = 3000L
    }
}
