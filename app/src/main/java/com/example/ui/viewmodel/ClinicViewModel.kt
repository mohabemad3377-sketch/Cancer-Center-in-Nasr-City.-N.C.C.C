package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppReleaseConfig
import com.example.data.model.Appointment
import com.example.data.model.ClinicDailySchedule
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.CommitteeDailySchedule
import com.example.data.model.DoctorDailySchedule
import com.example.data.model.DocumentSignature
import com.example.data.model.HealthRecord
import com.example.data.model.MedicalCommittee
import com.example.data.model.OutpatientBooking
import com.example.data.model.OutpatientClinic
import com.example.data.model.PatientMedication
import com.example.data.model.PatientProfile
import com.example.data.model.RegistrationRequest
import com.example.data.model.VitalRecord
import com.example.data.repository.ClinicRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class ClinicViewModel(
    private val repository: ClinicRepository,
    val currentUserId: String,
) : ViewModel() {

    val appointmentsState: StateFlow<UiState<List<Appointment>>> =
        repository.observeAppointments()
            .map<List<Appointment>, UiState<List<Appointment>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing appointments", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load appointments"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val profileState: StateFlow<UiState<PatientProfile?>> =
        repository.observePatientProfile()
            .map<PatientProfile?, UiState<PatientProfile?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing patient profile", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load patient card"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val vitalsState: StateFlow<UiState<List<VitalRecord>>> =
        repository.observeVitals()
            .map<List<VitalRecord>, UiState<List<VitalRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing vitals", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load vitals"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val healthRecordsState: StateFlow<UiState<List<HealthRecord>>> =
        repository.observeHealthRecords()
            .map<List<HealthRecord>, UiState<List<HealthRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing health records", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load health records"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val medicationsState: StateFlow<UiState<List<PatientMedication>>> =
        repository.observeMedications()
            .map<List<PatientMedication>, UiState<List<PatientMedication>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing medications", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load medications"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val documentSignaturesState: StateFlow<UiState<List<DocumentSignature>>> =
        repository.observeDocumentSignatures()
            .map<List<DocumentSignature>, UiState<List<DocumentSignature>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing document signatures", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load signed documents"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val ownRegistrationRequestState: StateFlow<UiState<RegistrationRequest?>> =
        repository.observeOwnRegistrationRequest()
            .map<RegistrationRequest?, UiState<RegistrationRequest?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing own registration request", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load verification status"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val isDeveloperReviewer: StateFlow<Boolean> =
        repository.observeIsDeveloperReviewer()
            .catch { error ->
                if (error is CancellationException) throw error
                emit(false)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = false,
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allRegistrationRequestsState: StateFlow<UiState<List<RegistrationRequest>>> =
        isDeveloperReviewer
            .flatMapLatest { canReview ->
                if (!canReview) {
                    flow<UiState<List<RegistrationRequest>>> { emit(UiState.Success(emptyList())) }
                } else {
                    repository.observeAllRegistrationRequests()
                        .map<List<RegistrationRequest>, UiState<List<RegistrationRequest>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w(TAG, "Error observing registration requests", rootError)
                            emit(UiState.Error(rootError.message ?: "Unable to load registration queue"))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    private val watchedDoctorId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val doctorSchedules: StateFlow<Map<String, DoctorDailySchedule>> =
        watchedDoctorId
            .filterNotNull()
            .flatMapLatest { doctorId ->
                repository.observeDoctorSchedulesForDoctor(doctorId)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w(TAG, "Error observing schedules for $doctorId", error)
                        emit(emptyMap())
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyMap(),
            )

    fun watchDoctorSchedule(doctorId: String) {
        if (watchedDoctorId.value != doctorId) {
            watchedDoctorId.value = doctorId
        }
    }

    private val _oncologistSelectedDate = MutableStateFlow(
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Calendar.getInstance().time)
    )
    val oncologistSelectedDate: StateFlow<String> = _oncologistSelectedDate.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val oncologistSchedulesForDate: StateFlow<Map<String, DoctorDailySchedule>> =
        _oncologistSelectedDate
            .flatMapLatest { dateIso ->
                repository.observeDoctorSchedulesForDate(dateIso)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w(TAG, "Error observing schedules for $dateIso", error)
                        emit(emptyMap())
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyMap(),
            )

    fun setOncologistSelectedDate(dateIso: String) {
        if (dateIso.isNotBlank() && _oncologistSelectedDate.value != dateIso) {
            _oncologistSelectedDate.value = dateIso
        }
    }

    private val _clinicSelectedDate = MutableStateFlow(
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Calendar.getInstance().time)
    )
    val clinicSelectedDate: StateFlow<String> = _clinicSelectedDate.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val clinicSchedulesForDate: StateFlow<Map<String, ClinicDailySchedule>> =
        _clinicSelectedDate
            .flatMapLatest { dateIso ->
                repository.observeClinicSchedulesForDate(dateIso)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w(TAG, "Error observing clinic schedules for $dateIso", error)
                        emit(emptyMap())
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyMap(),
            )

    fun setClinicSelectedDate(dateIso: String) {
        if (dateIso.isNotBlank() && _clinicSelectedDate.value != dateIso) {
            _clinicSelectedDate.value = dateIso
        }
    }

    val ownOutpatientBookingsState: StateFlow<UiState<List<OutpatientBooking>>> =
        repository.observeOwnOutpatientBookings()
            .map<List<OutpatientBooking>, UiState<List<OutpatientBooking>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing outpatient bookings", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load outpatient bookings"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val isTreatingPhysician: StateFlow<Boolean> =
        repository.observeIsTreatingPhysicianReviewer()
            .catch { error ->
                if (error is CancellationException) throw error
                emit(false)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = false,
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allOutpatientBookingsState: StateFlow<UiState<List<OutpatientBooking>>> =
        isTreatingPhysician
            .flatMapLatest { canSign ->
                if (!canSign) {
                    flow<UiState<List<OutpatientBooking>>> { emit(UiState.Success(emptyList())) }
                } else {
                    repository.observeAllOutpatientBookingsForPhysician()
                        .map<List<OutpatientBooking>, UiState<List<OutpatientBooking>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w(TAG, "Error observing all outpatient bookings", rootError)
                            emit(UiState.Error(rootError.message ?: "Unable to load clinic signing queue"))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    private val _committeeSelectedDate = MutableStateFlow(
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Calendar.getInstance().time)
    )
    val committeeSelectedDate: StateFlow<String> = _committeeSelectedDate.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val committeeSchedulesForDate: StateFlow<Map<String, CommitteeDailySchedule>> =
        _committeeSelectedDate
            .flatMapLatest { dateIso ->
                repository.observeCommitteeSchedulesForDate(dateIso)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w(TAG, "Error observing committee schedules for $dateIso", error)
                        emit(emptyMap())
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyMap(),
            )

    fun setCommitteeSelectedDate(dateIso: String) {
        if (dateIso.isNotBlank() && _committeeSelectedDate.value != dateIso) {
            _committeeSelectedDate.value = dateIso
        }
    }

    val ownCommitteeCasesState: StateFlow<UiState<List<CommitteeCaseBooking>>> =
        repository.observeOwnCommitteeCases()
            .map<List<CommitteeCaseBooking>, UiState<List<CommitteeCaseBooking>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing own committee cases", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load committee cases"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allCommitteeCasesState: StateFlow<UiState<List<CommitteeCaseBooking>>> =
        isTreatingPhysician
            .flatMapLatest { canReview ->
                if (!canReview) {
                    flow<UiState<List<CommitteeCaseBooking>>> { emit(UiState.Success(emptyList())) }
                } else {
                    repository.observeAllCommitteeCasesForReviewer()
                        .map<List<CommitteeCaseBooking>, UiState<List<CommitteeCaseBooking>>> { UiState.Success(it) }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w(TAG, "Error observing committee board queue", rootError)
                            emit(UiState.Error(rootError.message ?: "Unable to load committee board queue"))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val latestAppReleaseState: StateFlow<AppReleaseConfig?> =
        repository.observeLatestAppRelease()
            .catch { error ->
                if (error is CancellationException) throw error
                emit(null)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = null,
            )

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _events = MutableSharedFlow<ClinicEvent>()
    val events: SharedFlow<ClinicEvent> = _events.asSharedFlow()

    fun bookAppointment(
        doctorId: String,
        doctorName: String,
        specialty: String,
        appointmentDate: String,
        appointmentTime: String,
        visitType: String,
        reason: String,
        notes: String,
        feeUsd: Int,
        successMessage: String,
        carryoverMessageFormatter: ((bookedDate: String, queueNumber: Long) -> String)? = null,
        queueMessageFormatter: ((bookedDate: String, queueNumber: Long) -> String)? = null,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.createAppointmentDetailed(
                doctorId = doctorId,
                doctorName = doctorName,
                specialty = specialty,
                appointmentDate = appointmentDate,
                appointmentTime = appointmentTime,
                visitType = visitType,
                reason = reason,
                notes = notes,
                feeUsd = feeUsd,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = { outcome ->
                    val message = when {
                        outcome.wasCarriedOver && carryoverMessageFormatter != null ->
                            carryoverMessageFormatter(outcome.bookedDate, outcome.dailyQueueNumber)
                        queueMessageFormatter != null ->
                            queueMessageFormatter(outcome.bookedDate, outcome.dailyQueueNumber)
                        else -> successMessage
                    }
                    _events.emit(ClinicEvent.ShowMessage(message))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Booking failed"))
                },
            )
        }
    }

    fun rescheduleAppointment(
        appointmentId: String,
        newDate: String,
        newTime: String,
        visitType: String,
        reason: String,
        notes: String,
        successMessage: String,
        carryoverMessageFormatter: ((bookedDate: String, queueNumber: Long) -> String)? = null,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.rescheduleAppointmentDetailed(
                appointmentId = appointmentId,
                newDate = newDate,
                newTime = newTime,
                visitType = visitType,
                reason = reason,
                notes = notes,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = { outcome ->
                    val message = if (outcome.wasCarriedOver && carryoverMessageFormatter != null) {
                        carryoverMessageFormatter(outcome.bookedDate, outcome.dailyQueueNumber)
                    } else {
                        successMessage
                    }
                    _events.emit(ClinicEvent.ShowMessage(message))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Update failed"))
                },
            )
        }
    }

    fun updateAppointmentStatus(appointmentId: String, status: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.updateAppointmentStatus(appointmentId, status)
            _isSubmitting.value = false
            result.onFailure { err ->
                _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Action failed"))
            }
        }
    }

    fun deleteAppointment(appointmentId: String) {
        viewModelScope.launch {
            val result = repository.deleteAppointment(appointmentId)
            result.onFailure { err ->
                _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Delete failed"))
            }
        }
    }

    fun savePatientProfile(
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
        successMessage: String,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.savePatientProfile(
                fullName = fullName,
                phone = phone,
                age = age,
                bloodType = bloodType,
                allergies = allergies,
                conditions = conditions,
                emergencyContact = emergencyContact,
                insuranceProvider = insuranceProvider,
                email = email,
                nationalId = nationalId,
                personalPhoto = personalPhoto,
                idPhoto = idPhoto,
                idFrontPhoto = idFrontPhoto,
                idBackPhoto = idBackPhoto,
                personalPhotoVerified = personalPhotoVerified,
                personalPhotoVerificationMethod = personalPhotoVerificationMethod,
                personalPhotoCapturedAt = personalPhotoCapturedAt,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Save failed"))
                },
            )
        }
    }

    fun logVitals(
        systolic: Int,
        diastolic: Int,
        heartRate: Int,
        weightKg: Double,
        bloodGlucose: Int,
        recordedDate: String,
        note: String,
        successMessage: String,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.addVitalRecord(
                systolic = systolic,
                diastolic = diastolic,
                heartRate = heartRate,
                weightKg = weightKg,
                bloodGlucose = bloodGlucose,
                recordedDate = recordedDate,
                note = note,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Log failed"))
                },
            )
        }
    }

    fun deleteVital(vitalId: String) {
        viewModelScope.launch {
            val result = repository.deleteVitalRecord(vitalId)
            result.onFailure { err ->
                _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Delete failed"))
            }
        }
    }

    fun addHealthRecord(
        visitDate: String,
        doctorName: String,
        specialty: String,
        diagnosis: String,
        treatmentNotes: String,
        medications: String,
        followUpDate: String,
        successMessage: String,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.addHealthRecord(
                visitDate = visitDate,
                doctorName = doctorName,
                specialty = specialty,
                diagnosis = diagnosis,
                treatmentNotes = treatmentNotes,
                medications = medications,
                followUpDate = followUpDate,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Save failed"))
                },
            )
        }
    }

    fun updateHealthRecord(
        recordId: String,
        visitDate: String,
        doctorName: String,
        specialty: String,
        diagnosis: String,
        treatmentNotes: String,
        medications: String,
        followUpDate: String,
        successMessage: String,
        onComplete: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.updateHealthRecord(
                recordId = recordId,
                visitDate = visitDate,
                doctorName = doctorName,
                specialty = specialty,
                diagnosis = diagnosis,
                treatmentNotes = treatmentNotes,
                medications = medications,
                followUpDate = followUpDate,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Update failed"))
                },
            )
        }
    }

    fun deleteHealthRecord(recordId: String, successMessage: String) {
        viewModelScope.launch {
            val result = repository.deleteHealthRecord(recordId)
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Delete failed"))
                },
            )
        }
    }

    fun submitRegistrationRequest(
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
        successMessage: String? = null,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.submitRegistrationRequest(
                fullName = fullName,
                phone = phone,
                email = email,
                nationalId = nationalId,
                age = age,
                bloodType = bloodType,
                insuranceProvider = insuranceProvider,
                personalPhoto = personalPhoto,
                idFrontPhoto = idFrontPhoto,
                idBackPhoto = idBackPhoto,
                personalPhotoVerified = personalPhotoVerified,
                personalPhotoVerificationMethod = personalPhotoVerificationMethod,
                personalPhotoCapturedAt = personalPhotoCapturedAt,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    if (!successMessage.isNullOrBlank()) {
                        _events.emit(ClinicEvent.ShowMessage(successMessage))
                    }
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Submission failed"))
                },
            )
        }
    }

    fun reviewRegistrationRequest(
        requestId: String,
        approve: Boolean,
        reviewNote: String,
        successMessage: String,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val targetStatus = if (approve) RegistrationRequest.STATUS_APPROVED else RegistrationRequest.STATUS_REJECTED
            val result = repository.reviewRegistrationRequest(
                requestId = requestId,
                newStatus = targetStatus,
                reviewNote = reviewNote,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Review update failed"))
                },
            )
        }
    }

    fun bookOutpatientClinic(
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
        regularSuccessMessage: String,
        emergencyMessageFormatter: (queueNumber: Long) -> String,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.createOutpatientBooking(
                clinic = clinic,
                clinicDisplayName = clinicDisplayName,
                doctorDisplayName = doctorDisplayName,
                patientName = patientName,
                patientPhone = patientPhone,
                appointmentDate = appointmentDate,
                appointmentTime = appointmentTime,
                bookingTier = bookingTier,
                reason = reason,
                notes = notes,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = { outcome ->
                    val message = if (outcome.bookingTier == OutpatientBooking.TIER_EMERGENCY) {
                        emergencyMessageFormatter(outcome.queueNumber)
                    } else {
                        regularSuccessMessage
                    }
                    _events.emit(ClinicEvent.ShowMessage(message))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Clinic booking failed"))
                },
            )
        }
    }

    fun cancelOutpatientBooking(bookingId: String) {
        viewModelScope.launch {
            val result = repository.cancelOutpatientBooking(bookingId)
            result.onFailure { err ->
                _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Unable to cancel booking"))
            }
        }
    }

    fun signOutpatientBooking(
        bookingId: String,
        approve: Boolean,
        approvalChannel: String,
        signatureBase64: String,
        signerName: String,
        licenseId: String,
        physicianNote: String,
        successMessage: String,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.signAndApproveOutpatientBooking(
                bookingId = bookingId,
                approve = approve,
                approvalChannel = approvalChannel,
                signatureBase64 = signatureBase64,
                signerName = signerName,
                licenseId = licenseId,
                physicianNote = physicianNote,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Signature save failed"))
                },
            )
        }
    }

    fun submitCommitteeCase(
        committee: MedicalCommittee,
        committeeDisplayName: String,
        departmentDisplayName: String,
        selectedByCvDoctor: String,
        patientName: String,
        patientPhone: String,
        committeeDate: String,
        committeeTime: String,
        severityLevel: String,
        severityScore: Long,
        diagnosisSummary: String,
        clinicalStage: String,
        pathologyNotes: String,
        messageFormatter: (caseNumber: Long, dateIso: String) -> String,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.submitCommitteeCaseBooking(
                committee = committee,
                committeeDisplayName = committeeDisplayName,
                departmentDisplayName = departmentDisplayName,
                selectedByCvDoctor = selectedByCvDoctor,
                patientName = patientName,
                patientPhone = patientPhone,
                committeeDate = committeeDate,
                committeeTime = committeeTime,
                severityLevel = severityLevel,
                severityScore = severityScore,
                diagnosisSummary = diagnosisSummary,
                clinicalStage = clinicalStage,
                pathologyNotes = pathologyNotes,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = { outcome ->
                    _events.emit(ClinicEvent.ShowMessage(messageFormatter(outcome.caseNumber, outcome.dateIso)))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Committee booking failed"))
                },
            )
        }
    }

    fun cancelCommitteeCase(caseId: String) {
        viewModelScope.launch {
            val result = repository.cancelCommitteeCase(caseId)
            result.onFailure { err ->
                _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Unable to cancel committee case"))
            }
        }
    }

    fun reviewCommitteeCase(
        caseId: String,
        committeeDate: String,
        committeeTime: String,
        severityLevel: String,
        severityScore: Long,
        newStatus: String,
        decisionNote: String,
        successMessage: String,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.reviewCommitteeCase(
                caseId = caseId,
                committeeDate = committeeDate,
                committeeTime = committeeTime,
                severityLevel = severityLevel,
                severityScore = severityScore,
                newStatus = newStatus,
                decisionNote = decisionNote,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Committee review failed"))
                },
            )
        }
    }

    fun publishAppRelease(
        versionName: String,
        apkDownloadUrl: String,
        sha256Checksum: String,
        releaseNotes: String,
        successMessage: String,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.publishAppRelease(
                versionName = versionName,
                apkDownloadUrl = apkDownloadUrl,
                sha256Checksum = sha256Checksum,
                releaseNotes = releaseNotes,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Failed to publish release"))
                },
            )
        }
    }

    fun addMedication(
        name: String,
        dosage: String,
        frequency: String,
        dosageTimes: List<String>,
        instructions: String,
        remindersEnabled: Boolean,
        successMessage: String,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.addMedication(
                name = name,
                dosage = dosage,
                frequency = frequency,
                dosageTimes = dosageTimes,
                instructions = instructions,
                remindersEnabled = remindersEnabled,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Unable to save medication"))
                },
            )
        }
    }

    fun toggleMedicationReminder(medicationId: String, enabled: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleMedicationReminder(medicationId, enabled)
            result.onFailure { err ->
                _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Unable to update reminder"))
            }
        }
    }

    fun deleteMedication(medicationId: String, successMessage: String) {
        viewModelScope.launch {
            val result = repository.deleteMedication(medicationId)
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Delete failed"))
                },
            )
        }
    }

    fun saveDocumentSignature(
        documentId: String,
        documentType: String,
        documentTitle: String,
        signerName: String,
        signerRole: String,
        signatureImageBase64: String,
        tamperDigest: String,
        signedAtLabel: String,
        successMessage: String,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.saveDocumentSignature(
                documentId = documentId,
                documentType = documentType,
                documentTitle = documentTitle,
                signerName = signerName,
                signerRole = signerRole,
                signatureImageBase64 = signatureImageBase64,
                tamperDigest = tamperDigest,
                signedAtLabel = signedAtLabel,
            )
            _isSubmitting.value = false
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                    onComplete()
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Unable to save signature"))
                },
            )
        }
    }

    fun deleteDocumentSignature(signatureId: String, successMessage: String) {
        viewModelScope.launch {
            val result = repository.deleteDocumentSignature(signatureId)
            result.fold(
                onSuccess = {
                    _events.emit(ClinicEvent.ShowMessage(successMessage))
                },
                onFailure = { err ->
                    _events.emit(ClinicEvent.ShowMessage(err.localizedMessage ?: "Delete failed"))
                },
            )
        }
    }

    private companion object {
        const val TAG = "ClinicViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

sealed interface ClinicEvent {
    data class ShowMessage(val message: String) : ClinicEvent
}
