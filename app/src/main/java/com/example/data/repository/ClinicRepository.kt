package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.AppReleaseConfig
import com.example.data.model.Appointment
import com.example.data.model.BookingOutcome
import com.example.data.model.ClinicDailySchedule
import com.example.data.model.CommitteeBookingOutcome
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.CommitteeDailySchedule
import com.example.data.model.DoctorDailySchedule
import com.example.data.model.DocumentSignature
import com.example.data.model.HealthRecord
import com.example.data.model.MedicalCommittee
import com.example.data.model.OutpatientBooking
import com.example.data.model.OutpatientBookingOutcome
import com.example.data.model.OutpatientClinic
import com.example.data.model.PatientMedication
import com.example.data.model.PatientProfile
import com.example.data.model.RegistrationRequest
import com.example.data.model.VitalRecord
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ClinicRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        Firebase.auth,
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun scheduleDocId(doctorId: String, dateIso: String): String {
        val safeDoc = doctorId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val safeDate = dateIso.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return "${safeDoc}_${safeDate}".take(128)
    }

    private fun addDaysIso(baseDateIso: String, days: Int): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        val cal = Calendar.getInstance()
        val parsed = runCatching { formatter.parse(baseDateIso.trim()) }.getOrNull()
        if (parsed != null) {
            cal.time = parsed
        }
        cal.add(Calendar.DAY_OF_YEAR, days)
        return formatter.format(cal.time)
    }

    fun observeDoctorSchedulesForDoctor(doctorId: String): Flow<Map<String, DoctorDailySchedule>> = flow {
        requireUserId()
        val path = "doctorSchedules"
        emitAll(
            db.collection("doctorSchedules")
                .whereEqualTo("doctorId", doctorId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DoctorDailySchedule::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).associateBy { it.dateIso }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    fun observeDoctorSchedulesForDate(dateIso: String): Flow<Map<String, DoctorDailySchedule>> = flow {
        requireUserId()
        val path = "doctorSchedules"
        emitAll(
            db.collection("doctorSchedules")
                .whereEqualTo("dateIso", dateIso)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DoctorDailySchedule::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).associateBy { it.doctorId }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    fun observeAppointments(): Flow<List<Appointment>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/appointments"
        emitAll(
            db.collection("users").document(uid).collection("appointments")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Appointment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun getAppointmentById(appointmentId: String): Result<Appointment?> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("appointments").document(appointmentId)
            val snapshot = docRef.get().await()
            val appointment = snapshot.toObject(
                Appointment::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            Result.success(appointment)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/${auth.currentUser?.uid}/appointments/$appointmentId", auth)
            Result.failure(e)
        }
    }

    suspend fun createAppointment(
        doctorId: String,
        doctorName: String,
        specialty: String,
        appointmentDate: String,
        appointmentTime: String,
        visitType: String,
        reason: String,
        notes: String,
        feeUsd: Int,
    ): Result<String> {
        return createAppointmentDetailed(
            doctorId = doctorId,
            doctorName = doctorName,
            specialty = specialty,
            appointmentDate = appointmentDate,
            appointmentTime = appointmentTime,
            visitType = visitType,
            reason = reason,
            notes = notes,
            feeUsd = feeUsd,
        ).map { it.appointmentId }
    }

    suspend fun createAppointmentDetailed(
        doctorId: String,
        doctorName: String,
        specialty: String,
        appointmentDate: String,
        appointmentTime: String,
        visitType: String,
        reason: String,
        notes: String,
        feeUsd: Int,
    ): Result<BookingOutcome> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("appointments").document()
            val doctorSlots = ClinicCatalog.doctors.find { it.id == doctorId }?.availableSlots.orEmpty()

            val outcome = db.runTransaction { transaction ->
                var chosenDate: String? = null
                var chosenScheduleRef: com.google.firebase.firestore.DocumentReference? = null
                var chosenScheduleExists = false
                var currentBookedCount = 0L

                // Scan consecutive days starting from requested date until an open slot (< 20/day) is found.
                for (dayOffset in 0..30) {
                    val candidateDate = addDaysIso(appointmentDate, dayOffset)
                    val scheduleRef = db.collection("doctorSchedules")
                        .document(scheduleDocId(doctorId, candidateDate))
                    val scheduleSnap = transaction.get(scheduleRef)
                    val count = if (scheduleSnap.exists()) {
                        scheduleSnap.getLong("bookedCount") ?: 0L
                    } else {
                        0L
                    }
                    if (count < Appointment.MAX_DAILY_APPOINTMENTS_PER_DOCTOR) {
                        chosenDate = candidateDate
                        chosenScheduleRef = scheduleRef
                        chosenScheduleExists = scheduleSnap.exists()
                        currentBookedCount = count
                        break
                    }
                }

                val resolvedDate = chosenDate
                    ?: throw IllegalStateException("No available slots in the next 30 days for $doctorName.")
                val targetScheduleRef = checkNotNull(chosenScheduleRef)
                val newQueueNumber = currentBookedCount + 1L
                val carriedOver = resolvedDate != appointmentDate
                val resolvedTime = if (carriedOver && doctorSlots.isNotEmpty()) {
                    doctorSlots[((newQueueNumber - 1L).toInt()) % doctorSlots.size]
                } else {
                    appointmentTime
                }

                // Perform all writes after reads
                if (!chosenScheduleExists) {
                    transaction.set(
                        targetScheduleRef,
                        hashMapOf(
                            "doctorId" to doctorId,
                            "dateIso" to resolvedDate,
                            "bookedCount" to 1L,
                            "maxDailyCapacity" to Appointment.MAX_DAILY_APPOINTMENTS_PER_DOCTOR,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else {
                    transaction.update(
                        targetScheduleRef,
                        mapOf(
                            "bookedCount" to newQueueNumber,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }

                val payload = hashMapOf<String, Any>(
                    "userId" to uid,
                    "doctorId" to doctorId,
                    "doctorName" to doctorName,
                    "specialty" to specialty,
                    "appointmentDate" to resolvedDate,
                    "appointmentTime" to resolvedTime,
                    "visitType" to visitType,
                    "status" to Appointment.STATUS_CONFIRMED,
                    "reason" to reason.trim(),
                    "feeUsd" to feeUsd.toLong(),
                    "requestedDate" to appointmentDate,
                    "wasCarriedOver" to carriedOver,
                    "dailyQueueNumber" to newQueueNumber,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (notes.isNotBlank()) {
                    payload["notes"] = notes.trim()
                }
                transaction.set(docRef, payload)

                BookingOutcome(
                    appointmentId = docRef.id,
                    bookedDate = resolvedDate,
                    bookedTime = resolvedTime,
                    requestedDate = appointmentDate,
                    wasCarriedOver = carriedOver,
                    dailyQueueNumber = newQueueNumber,
                )
            }.await()

            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/appointments", auth)
            Result.failure(e)
        }
    }

    suspend fun rescheduleAppointment(
        appointmentId: String,
        newDate: String,
        newTime: String,
        visitType: String,
        reason: String,
        notes: String,
    ): Result<Unit> {
        return rescheduleAppointmentDetailed(
            appointmentId = appointmentId,
            newDate = newDate,
            newTime = newTime,
            visitType = visitType,
            reason = reason,
            notes = notes,
        ).map { }
    }

    suspend fun rescheduleAppointmentDetailed(
        appointmentId: String,
        newDate: String,
        newTime: String,
        visitType: String,
        reason: String,
        notes: String,
    ): Result<BookingOutcome> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("appointments").document(appointmentId)

            val outcome = db.runTransaction { transaction ->
                val existingSnap = transaction.get(docRef)
                val existingDoctorId = existingSnap.getString("doctorId").orEmpty()
                val existingDate = existingSnap.getString("appointmentDate").orEmpty()
                val existingQueue = existingSnap.getLong("dailyQueueNumber") ?: 1L
                val doctorSlots = ClinicCatalog.doctors.find { it.id == existingDoctorId }?.availableSlots.orEmpty()

                if (existingDoctorId.isBlank() || newDate == existingDate) {
                    val updates = mapOf<String, Any>(
                        "appointmentDate" to newDate,
                        "appointmentTime" to newTime,
                        "visitType" to visitType,
                        "reason" to reason.trim(),
                        "notes" to notes.trim(),
                        "requestedDate" to newDate,
                        "wasCarriedOver" to false,
                        "dailyQueueNumber" to existingQueue.coerceIn(0L, Appointment.MAX_DAILY_APPOINTMENTS_PER_DOCTOR),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    transaction.update(docRef, updates)
                    BookingOutcome(
                        appointmentId = appointmentId,
                        bookedDate = newDate,
                        bookedTime = newTime,
                        requestedDate = newDate,
                        wasCarriedOver = false,
                        dailyQueueNumber = existingQueue,
                    )
                } else {
                    val oldScheduleRef = db.collection("doctorSchedules")
                        .document(scheduleDocId(existingDoctorId, existingDate))
                    val oldScheduleSnap = transaction.get(oldScheduleRef)
                    val oldCount = if (oldScheduleSnap.exists()) (oldScheduleSnap.getLong("bookedCount") ?: 0L) else 0L

                    var chosenDate: String? = null
                    var chosenScheduleRef: com.google.firebase.firestore.DocumentReference? = null
                    var chosenScheduleExists = false
                    var currentBookedCount = 0L

                    for (dayOffset in 0..30) {
                        val candidateDate = addDaysIso(newDate, dayOffset)
                        if (candidateDate == existingDate) {
                            // Keep existing date if all later scanned dates weren't picked first
                            chosenDate = candidateDate
                            chosenScheduleRef = oldScheduleRef
                            chosenScheduleExists = oldScheduleSnap.exists()
                            currentBookedCount = oldCount
                            break
                        }
                        val scheduleRef = db.collection("doctorSchedules")
                            .document(scheduleDocId(existingDoctorId, candidateDate))
                        val scheduleSnap = transaction.get(scheduleRef)
                        val count = if (scheduleSnap.exists()) (scheduleSnap.getLong("bookedCount") ?: 0L) else 0L
                        if (count < Appointment.MAX_DAILY_APPOINTMENTS_PER_DOCTOR) {
                            chosenDate = candidateDate
                            chosenScheduleRef = scheduleRef
                            chosenScheduleExists = scheduleSnap.exists()
                            currentBookedCount = count
                            break
                        }
                    }

                    val resolvedDate = chosenDate
                        ?: throw IllegalStateException("No available slots in the next 30 days.")
                    val targetScheduleRef = checkNotNull(chosenScheduleRef)

                    if (resolvedDate == existingDate) {
                        val updates = mapOf<String, Any>(
                            "appointmentDate" to existingDate,
                            "appointmentTime" to newTime,
                            "visitType" to visitType,
                            "reason" to reason.trim(),
                            "notes" to notes.trim(),
                            "requestedDate" to newDate,
                            "wasCarriedOver" to (existingDate != newDate),
                            "dailyQueueNumber" to existingQueue,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                        transaction.update(docRef, updates)
                        BookingOutcome(
                            appointmentId = appointmentId,
                            bookedDate = existingDate,
                            bookedTime = newTime,
                            requestedDate = newDate,
                            wasCarriedOver = existingDate != newDate,
                            dailyQueueNumber = existingQueue,
                        )
                    } else {
                        val newQueueNumber = currentBookedCount + 1L
                        val carriedOver = resolvedDate != newDate
                        val resolvedTime = if (carriedOver && doctorSlots.isNotEmpty()) {
                            doctorSlots[((newQueueNumber - 1L).toInt()) % doctorSlots.size]
                        } else {
                            newTime
                        }

                        if (oldScheduleSnap.exists() && oldCount > 0L) {
                            transaction.update(
                                oldScheduleRef,
                                mapOf(
                                    "bookedCount" to (oldCount - 1L).coerceAtLeast(0L),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        }

                        if (!chosenScheduleExists) {
                            transaction.set(
                                targetScheduleRef,
                                hashMapOf(
                                    "doctorId" to existingDoctorId,
                                    "dateIso" to resolvedDate,
                                    "bookedCount" to 1L,
                                    "maxDailyCapacity" to Appointment.MAX_DAILY_APPOINTMENTS_PER_DOCTOR,
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        } else {
                            transaction.update(
                                targetScheduleRef,
                                mapOf(
                                    "bookedCount" to newQueueNumber,
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        }

                        val updates = mapOf<String, Any>(
                            "appointmentDate" to resolvedDate,
                            "appointmentTime" to resolvedTime,
                            "visitType" to visitType,
                            "reason" to reason.trim(),
                            "notes" to notes.trim(),
                            "requestedDate" to newDate,
                            "wasCarriedOver" to carriedOver,
                            "dailyQueueNumber" to newQueueNumber,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                        transaction.update(docRef, updates)

                        BookingOutcome(
                            appointmentId = appointmentId,
                            bookedDate = resolvedDate,
                            bookedTime = resolvedTime,
                            requestedDate = newDate,
                            wasCarriedOver = carriedOver,
                            dailyQueueNumber = newQueueNumber,
                        )
                    }
                }
            }.await()

            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}/appointments/$appointmentId", auth)
            Result.failure(e)
        }
    }

    suspend fun updateAppointmentStatus(appointmentId: String, status: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("appointments").document(appointmentId)

            if (status == Appointment.STATUS_CANCELLED) {
                db.runTransaction { transaction ->
                    val apptSnap = transaction.get(docRef)
                    val prevStatus = apptSnap.getString("status")
                    val doctorId = apptSnap.getString("doctorId").orEmpty()
                    val dateIso = apptSnap.getString("appointmentDate").orEmpty()
                    val scheduleSnap = if (prevStatus == Appointment.STATUS_CONFIRMED && doctorId.isNotBlank() && dateIso.isNotBlank()) {
                        val sRef = db.collection("doctorSchedules").document(scheduleDocId(doctorId, dateIso))
                        sRef to transaction.get(sRef)
                    } else {
                        null
                    }

                    transaction.update(
                        docRef,
                        mapOf(
                            "status" to status,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                    if (scheduleSnap != null) {
                        val (sRef, sDoc) = scheduleSnap
                        if (sDoc.exists()) {
                            val currentCount = sDoc.getLong("bookedCount") ?: 0L
                            if (currentCount > 0L) {
                                transaction.update(
                                    sRef,
                                    mapOf(
                                        "bookedCount" to (currentCount - 1L).coerceAtLeast(0L),
                                        "updatedAt" to FieldValue.serverTimestamp(),
                                    ),
                                )
                            }
                        }
                    }
                }.await()
            } else {
                val updates = mapOf<String, Any>(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}/appointments/$appointmentId", auth)
            Result.failure(e)
        }
    }

    suspend fun deleteAppointment(appointmentId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("appointments").document(appointmentId)
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/appointments/$appointmentId", auth)
            Result.failure(e)
        }
    }

    fun observePatientProfile(): Flow<PatientProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid/profiles/patient"
        emitAll(
            db.collection("users").document(uid)
                .collection("profiles").document("patient")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            PatientProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun savePatientProfile(
        fullName: String,
        phone: String,
        age: Int,
        bloodType: String,
        allergies: String,
        conditions: String,
        emergencyContact: String,
        insuranceProvider: String,
        email: String = "",
        nationalId: String = "",
        personalPhoto: String = "",
        idPhoto: String = "",
        idFrontPhoto: String = "",
        idBackPhoto: String = "",
        personalPhotoVerified: Boolean = false,
        personalPhotoVerificationMethod: String = "",
        personalPhotoCapturedAt: Long = 0L,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("profiles").document("patient")
            val resolvedFront = idFrontPhoto.ifBlank { idPhoto }
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = hashMapOf<String, Any>(
                    "userId" to uid,
                    "fullName" to fullName.trim().ifBlank { "Patient" },
                    "phone" to phone.trim(),
                    "age" to age.coerceIn(0, 130).toLong(),
                    "bloodType" to bloodType.trim(),
                    "allergies" to allergies.trim(),
                    "conditions" to conditions.trim(),
                    "emergencyContact" to emergencyContact.trim(),
                    "insuranceProvider" to insuranceProvider.trim(),
                    "email" to email.trim(),
                    "nationalId" to nationalId.trim(),
                    "personalPhotoVerified" to personalPhotoVerified,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (personalPhoto.isNotBlank()) payload["personalPhoto"] = personalPhoto
                if (resolvedFront.isNotBlank()) {
                    payload["idPhoto"] = resolvedFront
                    payload["idFrontPhoto"] = resolvedFront
                }
                if (idBackPhoto.isNotBlank()) payload["idBackPhoto"] = idBackPhoto
                if (personalPhotoVerificationMethod.isNotBlank()) {
                    payload["personalPhotoVerificationMethod"] = personalPhotoVerificationMethod.trim()
                }
                if (personalPhotoCapturedAt > 0L) {
                    payload["personalPhotoCapturedAt"] = personalPhotoCapturedAt
                }
                docRef.set(payload).await()
            } else {
                val updates = hashMapOf<String, Any>(
                    "fullName" to fullName.trim().ifBlank { "Patient" },
                    "phone" to phone.trim(),
                    "age" to age.coerceIn(0, 130).toLong(),
                    "bloodType" to bloodType.trim(),
                    "allergies" to allergies.trim(),
                    "conditions" to conditions.trim(),
                    "emergencyContact" to emergencyContact.trim(),
                    "insuranceProvider" to insuranceProvider.trim(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (email.isNotBlank()) updates["email"] = email.trim()
                if (nationalId.isNotBlank()) updates["nationalId"] = nationalId.trim()
                if (personalPhoto.isNotBlank()) {
                    updates["personalPhoto"] = personalPhoto
                    updates["personalPhotoVerified"] = personalPhotoVerified
                }
                if (resolvedFront.isNotBlank()) {
                    updates["idPhoto"] = resolvedFront
                    updates["idFrontPhoto"] = resolvedFront
                }
                if (idBackPhoto.isNotBlank()) updates["idBackPhoto"] = idBackPhoto
                if (personalPhotoVerificationMethod.isNotBlank()) {
                    updates["personalPhotoVerificationMethod"] = personalPhotoVerificationMethod.trim()
                }
                if (personalPhotoCapturedAt > 0L) {
                    updates["personalPhotoCapturedAt"] = personalPhotoCapturedAt
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/profiles/patient", auth)
            Result.failure(e)
        }
    }

    fun observeVitals(): Flow<List<VitalRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/vitals"
        emitAll(
            db.collection("users").document(uid).collection("vitals")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VitalRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun addVitalRecord(
        systolic: Int,
        diastolic: Int,
        heartRate: Int,
        weightKg: Double,
        bloodGlucose: Int,
        recordedDate: String,
        note: String,
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("vitals").document()
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "systolic" to systolic.toLong(),
                "diastolic" to diastolic.toLong(),
                "heartRate" to heartRate.toLong(),
                "weightKg" to weightKg,
                "bloodGlucose" to bloodGlucose.toLong(),
                "recordedDate" to recordedDate,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (note.isNotBlank()) {
                payload["note"] = note.trim()
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/vitals", auth)
            Result.failure(e)
        }
    }

    suspend fun deleteVitalRecord(vitalId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("vitals").document(vitalId)
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/vitals/$vitalId", auth)
            Result.failure(e)
        }
    }

    fun observeHealthRecords(): Flow<List<HealthRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/healthRecords"
        emitAll(
            db.collection("users").document(uid).collection("healthRecords")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HealthRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedWith(
                        compareByDescending<HealthRecord> { it.visitDate }
                            .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun getHealthRecordById(recordId: String): Result<HealthRecord?> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("healthRecords").document(recordId)
            val snapshot = docRef.get().await()
            val record = snapshot.toObject(
                HealthRecord::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            Result.success(record)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/${auth.currentUser?.uid}/healthRecords/$recordId", auth)
            Result.failure(e)
        }
    }

    suspend fun addHealthRecord(
        visitDate: String,
        doctorName: String,
        specialty: String,
        diagnosis: String,
        treatmentNotes: String,
        medications: String = "",
        followUpDate: String = "",
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("healthRecords").document()
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "visitDate" to visitDate.trim(),
                "doctorName" to doctorName.trim(),
                "specialty" to specialty.trim(),
                "diagnosis" to diagnosis.trim(),
                "treatmentNotes" to treatmentNotes.trim(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (medications.isNotBlank()) {
                payload["medications"] = medications.trim()
            }
            if (followUpDate.isNotBlank()) {
                payload["followUpDate"] = followUpDate.trim()
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/healthRecords", auth)
            Result.failure(e)
        }
    }

    suspend fun updateHealthRecord(
        recordId: String,
        visitDate: String,
        doctorName: String,
        specialty: String,
        diagnosis: String,
        treatmentNotes: String,
        medications: String = "",
        followUpDate: String = "",
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("healthRecords").document(recordId)
            val updates = mapOf<String, Any>(
                "visitDate" to visitDate.trim(),
                "doctorName" to doctorName.trim(),
                "specialty" to specialty.trim(),
                "diagnosis" to diagnosis.trim(),
                "treatmentNotes" to treatmentNotes.trim(),
                "medications" to medications.trim(),
                "followUpDate" to followUpDate.trim(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}/healthRecords/$recordId", auth)
            Result.failure(e)
        }
    }

    suspend fun deleteHealthRecord(recordId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("healthRecords").document(recordId)
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/healthRecords/$recordId", auth)
            Result.failure(e)
        }
    }

    fun observeMedications(): Flow<List<PatientMedication>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/medications"
        emitAll(
            db.collection("users").document(uid).collection("medications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PatientMedication::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun addMedication(
        name: String,
        dosage: String,
        frequency: String,
        dosageTimes: List<String>,
        instructions: String = "",
        remindersEnabled: Boolean = true,
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(120)
            val cleanDosage = dosage.trim().take(60)
            val cleanTimes = dosageTimes.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(8)
                .ifEmpty { listOf("08:00 AM") }
            val cleanFreq = if (frequency in listOf(
                    PatientMedication.FREQ_ONCE_DAILY,
                    PatientMedication.FREQ_TWICE_DAILY,
                    PatientMedication.FREQ_THREE_TIMES,
                    PatientMedication.FREQ_AS_NEEDED,
                )
            ) {
                frequency
            } else {
                PatientMedication.FREQ_ONCE_DAILY
            }
            val docRef = db.collection("users").document(uid)
                .collection("medications").document()
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "name" to cleanName,
                "dosage" to cleanDosage,
                "frequency" to cleanFreq,
                "dosageTimes" to cleanTimes,
                "remindersEnabled" to remindersEnabled,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (instructions.isNotBlank()) {
                payload["instructions"] = instructions.trim().take(300)
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/medications", auth)
            Result.failure(e)
        }
    }

    suspend fun toggleMedicationReminder(medicationId: String, enabled: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("medications").document(medicationId)
            docRef.update(
                mapOf(
                    "remindersEnabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}/medications/$medicationId", auth)
            Result.failure(e)
        }
    }

    suspend fun deleteMedication(medicationId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("medications").document(medicationId)
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/medications/$medicationId", auth)
            Result.failure(e)
        }
    }

    suspend fun submitRegistrationRequest(
        fullName: String,
        phone: String,
        email: String,
        nationalId: String,
        age: Int,
        bloodType: String,
        insuranceProvider: String,
        personalPhoto: String,
        idFrontPhoto: String,
        idBackPhoto: String,
        personalPhotoVerified: Boolean,
        personalPhotoVerificationMethod: String,
        personalPhotoCapturedAt: Long,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docRef = db.collection("registrationRequests").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = hashMapOf<String, Any>(
                    "userId" to uid,
                    "fullName" to fullName.trim().ifBlank { "Patient" },
                    "phone" to phone.trim(),
                    "email" to email.trim(),
                    "nationalId" to nationalId.trim(),
                    "age" to age.coerceIn(0, 130).toLong(),
                    "bloodType" to bloodType.trim().ifBlank { "O+" },
                    "insuranceProvider" to insuranceProvider.trim(),
                    "personalPhotoVerified" to personalPhotoVerified,
                    "status" to RegistrationRequest.STATUS_PENDING,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (personalPhoto.isNotBlank()) payload["personalPhoto"] = personalPhoto
                if (idFrontPhoto.isNotBlank()) payload["idFrontPhoto"] = idFrontPhoto
                if (idBackPhoto.isNotBlank()) payload["idBackPhoto"] = idBackPhoto
                if (personalPhotoVerificationMethod.isNotBlank()) {
                    payload["personalPhotoVerificationMethod"] = personalPhotoVerificationMethod.trim()
                }
                if (personalPhotoCapturedAt > 0L) {
                    payload["personalPhotoCapturedAt"] = personalPhotoCapturedAt
                }
                docRef.set(payload).await()
            } else {
                val currentStatus = existing.getString("status").orEmpty()
                if (currentStatus == RegistrationRequest.STATUS_PENDING || currentStatus == RegistrationRequest.STATUS_REJECTED) {
                    val updates = hashMapOf<String, Any>(
                        "fullName" to fullName.trim().ifBlank { "Patient" },
                        "phone" to phone.trim(),
                        "email" to email.trim(),
                        "nationalId" to nationalId.trim(),
                        "age" to age.coerceIn(0, 130).toLong(),
                        "bloodType" to bloodType.trim().ifBlank { "O+" },
                        "insuranceProvider" to insuranceProvider.trim(),
                        "personalPhotoVerified" to personalPhotoVerified,
                        "status" to RegistrationRequest.STATUS_PENDING,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    if (personalPhoto.isNotBlank()) updates["personalPhoto"] = personalPhoto
                    if (idFrontPhoto.isNotBlank()) updates["idFrontPhoto"] = idFrontPhoto
                    if (idBackPhoto.isNotBlank()) updates["idBackPhoto"] = idBackPhoto
                    if (personalPhotoVerificationMethod.isNotBlank()) {
                        updates["personalPhotoVerificationMethod"] = personalPhotoVerificationMethod.trim()
                    }
                    if (personalPhotoCapturedAt > 0L) {
                        updates["personalPhotoCapturedAt"] = personalPhotoCapturedAt
                    }
                    docRef.update(updates).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "registrationRequests/${auth.currentUser?.uid}", auth)
            Result.failure(e)
        }
    }

    fun observeOwnRegistrationRequest(): Flow<RegistrationRequest?> = flow {
        val uid = requireUserId()
        val path = "registrationRequests/$uid"
        emitAll(
            db.collection("registrationRequests").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            RegistrationRequest::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path, auth)
                    }
                    throw error
                }
        )
    }

    fun observeIsDeveloperReviewer(): Flow<Boolean> = flow {
        val uid = requireUserId()
        val email = auth.currentUser?.email.orEmpty().trim().lowercase()
        val isVerifiedOwnerEmail = email == DEVELOPER_REVIEWER_EMAIL
        if (isVerifiedOwnerEmail) {
            emit(true)
            return@flow
        }
        val path = "adminRoles/$uid"
        emitAll(
            db.collection("adminRoles").document(uid)
                .snapshots()
                .map { it.exists() }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path, auth)
                    }
                    emit(false)
                }
        )
    }

    fun observeAllRegistrationRequests(): Flow<List<RegistrationRequest>> = flow {
        requireUserId()
        val path = "registrationRequests"
        emitAll(
            db.collection("registrationRequests")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RegistrationRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedWith(
                        compareBy<RegistrationRequest> {
                            when (it.status) {
                                RegistrationRequest.STATUS_PENDING -> 0
                                RegistrationRequest.STATUS_REJECTED -> 1
                                else -> 2
                            }
                        }.thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun reviewRegistrationRequest(
        requestId: String,
        newStatus: String,
        reviewNote: String,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val reviewerEmail = auth.currentUser?.email.orEmpty().ifBlank { uid }
            val docRef = db.collection("registrationRequests").document(requestId)
            val updates = mapOf<String, Any>(
                "status" to newStatus,
                "reviewNote" to reviewNote.trim(),
                "reviewedBy" to reviewerEmail,
                "reviewedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "registrationRequests/$requestId", auth)
            Result.failure(e)
        }
    }

    private fun clinicScheduleDocId(clinicId: String, dateIso: String): String {
        val safeClinic = clinicId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val safeDate = dateIso.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return "${safeClinic}_${safeDate}".take(128)
    }

    fun observeClinicSchedulesForDate(dateIso: String): Flow<Map<String, ClinicDailySchedule>> = flow {
        requireUserId()
        val path = "clinicSchedules"
        emitAll(
            db.collection("clinicSchedules")
                .whereEqualTo("dateIso", dateIso)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ClinicDailySchedule::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).associateBy { it.clinicId }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    fun observeOwnOutpatientBookings(): Flow<List<OutpatientBooking>> = flow {
        val uid = requireUserId()
        val path = "outpatientBookings"
        emitAll(
            db.collection("outpatientBookings")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        OutpatientBooking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    fun observeIsTreatingPhysicianReviewer(): Flow<Boolean> = flow {
        val uid = requireUserId()
        val email = auth.currentUser?.email.orEmpty().trim().lowercase()
        if (email == DEVELOPER_REVIEWER_EMAIL) {
            emit(true)
            return@flow
        }
        val path = "doctorRoles/$uid"
        emitAll(
            db.collection("doctorRoles").document(uid)
                .snapshots()
                .map { it.exists() }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path, auth)
                    }
                    emit(false)
                }
        )
    }

    fun observeAllOutpatientBookingsForPhysician(): Flow<List<OutpatientBooking>> = flow {
        requireUserId()
        val path = "outpatientBookings"
        emitAll(
            db.collection("outpatientBookings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        OutpatientBooking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedWith(
                        compareBy<OutpatientBooking> {
                            when (it.approvalStatus) {
                                OutpatientBooking.APPROVAL_PENDING_SIGNATURE -> 0
                                OutpatientBooking.APPROVAL_SIGNED -> 1
                                OutpatientBooking.APPROVAL_CONFIRMED -> 2
                                else -> 3
                            }
                        }.thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun createOutpatientBooking(
        clinic: OutpatientClinic,
        clinicDisplayName: String,
        doctorDisplayName: String,
        patientName: String,
        patientPhone: String,
        appointmentDate: String,
        appointmentTime: String,
        bookingTier: String,
        reason: String,
        notes: String,
    ): Result<OutpatientBookingOutcome> {
        return try {
            val uid = requireUserId()
            val bookingRef = db.collection("outpatientBookings").document()
            val scheduleRef = db.collection("clinicSchedules")
                .document(clinicScheduleDocId(clinic.id, appointmentDate))

            val outcome = db.runTransaction { transaction ->
                val schedSnap = transaction.get(scheduleRef)
                val currentRegular = if (schedSnap.exists()) (schedSnap.getLong("regularBookedCount") ?: 0L) else 0L
                val currentEmergency = if (schedSnap.exists()) (schedSnap.getLong("emergencyBookedCount") ?: 0L) else 0L

                val isEmergency = bookingTier == OutpatientBooking.TIER_EMERGENCY
                val assignedQueue: Long
                val nextRegular: Long
                val nextEmergency: Long

                if (isEmergency) {
                    if (currentEmergency >= ClinicDailySchedule.MAX_EMERGENCY_PER_DAY) {
                        throw IllegalStateException("Emergency capacity reached (5/5) for ${clinic.nameEn} on $appointmentDate.")
                    }
                    assignedQueue = currentEmergency + 1L
                    nextRegular = currentRegular
                    nextEmergency = assignedQueue
                } else {
                    if (currentRegular >= ClinicDailySchedule.MAX_REGULAR_PER_DAY) {
                        throw IllegalStateException("Regular clinic capacity reached (25/25) for ${clinic.nameEn} on $appointmentDate. Choose Emergency booking (5/day) with doctor e-signature.")
                    }
                    assignedQueue = currentRegular + 1L
                    nextRegular = assignedQueue
                    nextEmergency = currentEmergency
                }

                if (!schedSnap.exists()) {
                    transaction.set(
                        scheduleRef,
                        hashMapOf(
                            "clinicId" to clinic.id,
                            "dateIso" to appointmentDate,
                            "regularBookedCount" to nextRegular,
                            "maxRegularCapacity" to ClinicDailySchedule.MAX_REGULAR_PER_DAY,
                            "emergencyBookedCount" to nextEmergency,
                            "maxEmergencyCapacity" to ClinicDailySchedule.MAX_EMERGENCY_PER_DAY,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else {
                    transaction.update(
                        scheduleRef,
                        mapOf(
                            "regularBookedCount" to nextRegular,
                            "emergencyBookedCount" to nextEmergency,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }

                val initialStatus = if (isEmergency) {
                    OutpatientBooking.APPROVAL_PENDING_SIGNATURE
                } else {
                    OutpatientBooking.APPROVAL_CONFIRMED
                }

                val payload = hashMapOf<String, Any>(
                    "userId" to uid,
                    "patientName" to patientName.trim().ifBlank { "Patient" },
                    "patientPhone" to patientPhone.trim(),
                    "clinicId" to clinic.id,
                    "clinicName" to clinicDisplayName.trim(),
                    "clinicNumber" to clinic.clinicNumber.toLong(),
                    "doctorId" to clinic.leadDoctorId,
                    "doctorName" to doctorDisplayName.trim(),
                    "appointmentDate" to appointmentDate,
                    "appointmentTime" to appointmentTime,
                    "bookingTier" to bookingTier,
                    "queueNumber" to assignedQueue,
                    "reason" to reason.trim(),
                    "approvalStatus" to initialStatus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (notes.isNotBlank()) {
                    payload["notes"] = notes.trim()
                }
                transaction.set(bookingRef, payload)

                OutpatientBookingOutcome(
                    bookingId = bookingRef.id,
                    clinicId = clinic.id,
                    dateIso = appointmentDate,
                    bookingTier = bookingTier,
                    queueNumber = assignedQueue,
                    approvalStatus = initialStatus,
                )
            }.await()

            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "outpatientBookings", auth)
            Result.failure(e)
        }
    }

    suspend fun cancelOutpatientBooking(bookingId: String): Result<Unit> {
        return try {
            requireUserId()
            val bookingRef = db.collection("outpatientBookings").document(bookingId)
            db.runTransaction { transaction ->
                val bookingSnap = transaction.get(bookingRef)
                val status = bookingSnap.getString("approvalStatus").orEmpty()
                val clinicId = bookingSnap.getString("clinicId").orEmpty()
                val dateIso = bookingSnap.getString("appointmentDate").orEmpty()
                val tier = bookingSnap.getString("bookingTier").orEmpty()

                val schedRef = if (clinicId.isNotBlank() && dateIso.isNotBlank()) {
                    db.collection("clinicSchedules").document(clinicScheduleDocId(clinicId, dateIso))
                } else {
                    null
                }
                val schedSnap = schedRef?.let { transaction.get(it) }

                transaction.update(
                    bookingRef,
                    mapOf(
                        "approvalStatus" to OutpatientBooking.APPROVAL_CANCELLED,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )

                val shouldReleaseSlot = status in listOf(
                    OutpatientBooking.APPROVAL_CONFIRMED,
                    OutpatientBooking.APPROVAL_PENDING_SIGNATURE,
                )
                if (shouldReleaseSlot && schedRef != null && schedSnap != null && schedSnap.exists()) {
                    if (tier == OutpatientBooking.TIER_EMERGENCY) {
                        val curr = schedSnap.getLong("emergencyBookedCount") ?: 0L
                        if (curr > 0L) {
                            transaction.update(
                                schedRef,
                                mapOf(
                                    "emergencyBookedCount" to (curr - 1L).coerceAtLeast(0L),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        }
                    } else {
                        val curr = schedSnap.getLong("regularBookedCount") ?: 0L
                        if (curr > 0L) {
                            transaction.update(
                                schedRef,
                                mapOf(
                                    "regularBookedCount" to (curr - 1L).coerceAtLeast(0L),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        }
                    }
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "outpatientBookings/$bookingId", auth)
            Result.failure(e)
        }
    }

    suspend fun signAndApproveOutpatientBooking(
        bookingId: String,
        approve: Boolean,
        approvalChannel: String,
        signatureBase64: String,
        signerName: String,
        licenseId: String,
        physicianNote: String,
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val resolvedSigner = signerName.trim().ifBlank {
                auth.currentUser?.displayName?.takeIf { it.isNotBlank() }
                    ?: auth.currentUser?.email
                    ?: uid
            }
            val bookingRef = db.collection("outpatientBookings").document(bookingId)
            val verificationCode = "NCCC-ESIG-${bookingId.take(6).uppercase(Locale.ENGLISH)}-${
                (System.currentTimeMillis() % 100000L).toString().padStart(5, '0')
            }"

            db.runTransaction { transaction ->
                val bookingSnap = transaction.get(bookingRef)
                val clinicId = bookingSnap.getString("clinicId").orEmpty()
                val dateIso = bookingSnap.getString("appointmentDate").orEmpty()
                val tier = bookingSnap.getString("bookingTier").orEmpty()

                val schedRef = if (!approve && clinicId.isNotBlank() && dateIso.isNotBlank()) {
                    db.collection("clinicSchedules").document(clinicScheduleDocId(clinicId, dateIso))
                } else {
                    null
                }
                val schedSnap = schedRef?.let { transaction.get(it) }

                val updates = hashMapOf<String, Any>(
                    "approvalStatus" to if (approve) {
                        OutpatientBooking.APPROVAL_SIGNED
                    } else {
                        OutpatientBooking.APPROVAL_REJECTED
                    },
                    "approvalChannel" to approvalChannel.ifBlank { OutpatientBooking.CHANNEL_APP },
                    "physicianSignedBy" to resolvedSigner,
                    "physicianLicenseId" to licenseId.trim(),
                    "physicianSignatureCode" to verificationCode,
                    "physicianNote" to physicianNote.trim(),
                    "physicianSignedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (approve || signatureBase64.isNotBlank()) {
                    updates["physicianSignatureBase64"] = signatureBase64
                }
                transaction.update(bookingRef, updates)

                // If emergency request is rejected, free up its emergency slot for another patient
                if (!approve && schedRef != null && schedSnap != null && schedSnap.exists()) {
                    if (tier == OutpatientBooking.TIER_EMERGENCY) {
                        val curr = schedSnap.getLong("emergencyBookedCount") ?: 0L
                        if (curr > 0L) {
                            transaction.update(
                                schedRef,
                                mapOf(
                                    "emergencyBookedCount" to (curr - 1L).coerceAtLeast(0L),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        }
                    } else {
                        val curr = schedSnap.getLong("regularBookedCount") ?: 0L
                        if (curr > 0L) {
                            transaction.update(
                                schedRef,
                                mapOf(
                                    "regularBookedCount" to (curr - 1L).coerceAtLeast(0L),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        }
                    }
                }
            }.await()

            Result.success(verificationCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "outpatientBookings/$bookingId", auth)
            Result.failure(e)
        }
    }

    private fun committeeScheduleDocId(committeeId: String, dateIso: String): String {
        val safeComm = committeeId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val safeDate = dateIso.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return "${safeComm}_${safeDate}".take(128)
    }

    fun observeCommitteeSchedulesForDate(dateIso: String): Flow<Map<String, CommitteeDailySchedule>> = flow {
        requireUserId()
        val path = "committeeSchedules"
        emitAll(
            db.collection("committeeSchedules")
                .whereEqualTo("dateIso", dateIso)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommitteeDailySchedule::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).associateBy { it.committeeId }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    fun observeOwnCommitteeCases(): Flow<List<CommitteeCaseBooking>> = flow {
        val uid = requireUserId()
        val path = "committeeCases"
        emitAll(
            db.collection("committeeCases")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommitteeCaseBooking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedWith(
                        compareBy<CommitteeCaseBooking> { it.severityRank }
                            .thenByDescending { it.severityScore }
                            .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    fun observeAllCommitteeCasesForReviewer(): Flow<List<CommitteeCaseBooking>> = flow {
        requireUserId()
        val path = "committeeCases"
        emitAll(
            db.collection("committeeCases")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommitteeCaseBooking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedWith(
                        compareBy<CommitteeCaseBooking> {
                            if (it.status == CommitteeCaseBooking.STATUS_CANCELLED) 1 else 0
                        }.thenBy { it.severityRank }
                            .thenByDescending { it.severityScore }
                            .thenBy { it.committeeDate }
                            .thenBy { it.caseNumber }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun submitCommitteeCaseBooking(
        committee: MedicalCommittee,
        committeeDisplayName: String,
        departmentDisplayName: String,
        selectedByCvDoctor: String,
        patientName: String,
        patientPhone: String,
        committeeDate: String,
        committeeTime: String,
        severityLevel: String,
        severityScore: Long = CommitteeCaseBooking.defaultScoreForSeverity(severityLevel),
        diagnosisSummary: String,
        clinicalStage: String,
        pathologyNotes: String,
    ): Result<CommitteeBookingOutcome> {
        return try {
            val uid = requireUserId()
            val caseRef = db.collection("committeeCases").document()
            val scheduleRef = db.collection("committeeSchedules")
                .document(committeeScheduleDocId(committee.id, committeeDate))
            val resolvedRank = CommitteeCaseBooking.rankForSeverity(severityLevel)
            val resolvedScore = severityScore.coerceIn(1L, 100L)

            val outcome = db.runTransaction { transaction ->
                val schedSnap = transaction.get(scheduleRef)
                val currentBooked = if (schedSnap.exists()) {
                    schedSnap.getLong("bookedCasesCount") ?: 0L
                } else {
                    0L
                }
                if (currentBooked >= CommitteeDailySchedule.MAX_CASES_PER_DAY) {
                    throw IllegalStateException(
                        "Daily committee limit reached (10/10 cases) for ${committee.nameEn} on $committeeDate."
                    )
                }
                val newCaseNumber = currentBooked + 1L

                if (!schedSnap.exists()) {
                    transaction.set(
                        scheduleRef,
                        hashMapOf(
                            "committeeId" to committee.id,
                            "dateIso" to committeeDate,
                            "bookedCasesCount" to 1L,
                            "maxCasesCapacity" to CommitteeDailySchedule.MAX_CASES_PER_DAY,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else {
                    transaction.update(
                        scheduleRef,
                        mapOf(
                            "bookedCasesCount" to newCaseNumber,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }

                val payload = hashMapOf<String, Any>(
                    "userId" to uid,
                    "patientName" to patientName.trim().ifBlank { "Patient" },
                    "patientPhone" to patientPhone.trim(),
                    "committeeId" to committee.id,
                    "committeeName" to committeeDisplayName.trim(),
                    "departmentId" to committee.departmentId,
                    "departmentName" to departmentDisplayName.trim(),
                    "selectedByCvDoctor" to selectedByCvDoctor.trim().ifBlank { committee.chairNameEn },
                    "committeeDate" to committeeDate,
                    "committeeTime" to committeeTime,
                    "severityLevel" to severityLevel,
                    "severityRank" to resolvedRank,
                    "severityScore" to resolvedScore,
                    "caseNumber" to newCaseNumber,
                    "diagnosisSummary" to diagnosisSummary.trim(),
                    "status" to CommitteeCaseBooking.STATUS_SCHEDULED,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (clinicalStage.isNotBlank()) payload["clinicalStage"] = clinicalStage.trim()
                if (pathologyNotes.isNotBlank()) payload["pathologyNotes"] = pathologyNotes.trim()

                transaction.set(caseRef, payload)

                CommitteeBookingOutcome(
                    caseId = caseRef.id,
                    committeeId = committee.id,
                    dateIso = committeeDate,
                    committeeTime = committeeTime,
                    caseNumber = newCaseNumber,
                    severityLevel = severityLevel,
                    severityRank = resolvedRank,
                )
            }.await()

            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "committeeCases", auth)
            Result.failure(e)
        }
    }

    suspend fun cancelCommitteeCase(caseId: String): Result<Unit> {
        return try {
            requireUserId()
            val caseRef = db.collection("committeeCases").document(caseId)
            db.runTransaction { transaction ->
                val snap = transaction.get(caseRef)
                val status = snap.getString("status").orEmpty()
                val committeeId = snap.getString("committeeId").orEmpty()
                val dateIso = snap.getString("committeeDate").orEmpty()

                val schedRef = if (committeeId.isNotBlank() && dateIso.isNotBlank()) {
                    db.collection("committeeSchedules").document(committeeScheduleDocId(committeeId, dateIso))
                } else {
                    null
                }
                val schedSnap = schedRef?.let { transaction.get(it) }

                transaction.update(
                    caseRef,
                    mapOf(
                        "status" to CommitteeCaseBooking.STATUS_CANCELLED,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )

                if (status == CommitteeCaseBooking.STATUS_SCHEDULED &&
                    schedRef != null && schedSnap != null && schedSnap.exists()
                ) {
                    val curr = schedSnap.getLong("bookedCasesCount") ?: 0L
                    if (curr > 0L) {
                        transaction.update(
                            schedRef,
                            mapOf(
                                "bookedCasesCount" to (curr - 1L).coerceAtLeast(0L),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "committeeCases/$caseId", auth)
            Result.failure(e)
        }
    }

    suspend fun reviewCommitteeCase(
        caseId: String,
        committeeDate: String,
        committeeTime: String,
        severityLevel: String,
        severityScore: Long,
        newStatus: String,
        decisionNote: String,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val reviewer = auth.currentUser?.displayName?.takeIf { it.isNotBlank() }
                ?: auth.currentUser?.email
                ?: uid
            val docRef = db.collection("committeeCases").document(caseId)
            val updates = mapOf<String, Any>(
                "committeeDate" to committeeDate.trim(),
                "committeeTime" to committeeTime.trim(),
                "severityLevel" to severityLevel,
                "severityRank" to CommitteeCaseBooking.rankForSeverity(severityLevel),
                "severityScore" to severityScore.coerceIn(1L, 100L),
                "status" to newStatus,
                "committeeDecisionNote" to decisionNote.trim(),
                "reviewedBy" to reviewer,
                "reviewedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "committeeCases/$caseId", auth)
            Result.failure(e)
        }
    }

    fun observeLatestAppRelease(): Flow<AppReleaseConfig?> = flow {
        requireUserId()
        val path = "appReleases/latest"
        emitAll(
            db.collection("appReleases").document("latest")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            AppReleaseConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path, auth)
                    }
                    emit(null)
                }
        )
    }

    suspend fun publishAppRelease(
        versionName: String,
        apkDownloadUrl: String,
        sha256Checksum: String,
        releaseNotes: String,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val publisher = auth.currentUser?.email?.takeIf { it.isNotBlank() } ?: uid
            val docRef = db.collection("appReleases").document("latest")
            val payload = hashMapOf<String, Any>(
                "versionName" to versionName.trim().ifBlank { "1.0" },
                "apkDownloadUrl" to apkDownloadUrl.trim(),
                "sha256Checksum" to sha256Checksum.trim(),
                "releaseNotes" to releaseNotes.trim(),
                "updatedBy" to publisher,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "appReleases/latest", auth)
            Result.failure(e)
        }
    }

    fun observeDocumentSignatures(): Flow<List<DocumentSignature>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/documentSignatures"
        emitAll(
            db.collection("users").document(uid).collection("documentSignatures")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DocumentSignature::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path, auth)
                    }
                    throw error
                }
        )
    }

    suspend fun saveDocumentSignature(
        documentId: String,
        documentType: String,
        documentTitle: String,
        signerName: String,
        signerRole: String,
        signatureImageBase64: String,
        tamperDigest: String,
        signedAtLabel: String,
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val cleanDocId = documentId.trim().ifBlank { "doc_${System.currentTimeMillis()}" }.take(128)
            val cleanType = if (documentType in listOf(
                    DocumentSignature.TYPE_MEDICAL_RECORD,
                    DocumentSignature.TYPE_PATIENT_PROFILE,
                    DocumentSignature.TYPE_VISIT_CONSENT,
                )
            ) {
                documentType
            } else {
                DocumentSignature.TYPE_MEDICAL_RECORD
            }
            val cleanTitle = documentTitle.trim().ifBlank { "Medical Document" }.take(160)
            val cleanSigner = signerName.trim().ifBlank {
                auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Patient"
            }.take(120)
            val cleanRole = signerRole.trim().ifBlank { "patient_user" }.take(40)
            val sessionEmail = auth.currentUser?.email.orEmpty().trim().take(160)
            val cleanBase64 = signatureImageBase64.trim()
            if (cleanBase64.length < 20 || cleanBase64.length > 200_000) {
                return Result.failure(IllegalArgumentException("Invalid signature PNG payload"))
            }
            val docRef = db.collection("users").document(uid)
                .collection("documentSignatures").document()
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "documentId" to cleanDocId,
                "documentType" to cleanType,
                "documentTitle" to cleanTitle,
                "signerName" to cleanSigner,
                "signerRole" to cleanRole,
                "sessionEmail" to sessionEmail,
                "signatureImageBase64" to cleanBase64,
                "tamperDigest" to tamperDigest.trim().ifBlank { "NCCC-SHA256" }.take(128),
                "signedAtLabel" to signedAtLabel.trim().ifBlank { "2026-11-30" }.take(64),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/documentSignatures", auth)
            Result.failure(e)
        }
    }

    suspend fun deleteDocumentSignature(signatureId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid)
                .collection("documentSignatures").document(signatureId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/documentSignatures/$signatureId", auth)
            Result.failure(e)
        }
    }

    companion object {
        const val DEVELOPER_REVIEWER_EMAIL = "emad.abrahem3377@gmail.com"
    }
}
