package com.example.ui.localization

import androidx.compose.runtime.staticCompositionLocalOf

enum class ClinicLanguage(val code: String, val label: String) {
    EN("en", "English"),
    AR("ar", "العربية"),
}

interface AppStrings {
    val clinicName: String
    val clinicTagline: String
    val openTodayBadge: String
    val clinicHoursDetail: String
    val clinicAddress: String
    val navHome: String
    val navDoctors: String
    val navAppointments: String
    val navRecords: String
    val navProfile: String
    val signInTitle: String
    val signInSubtitle: String
    val signInWithGoogle: String
    val loginTab: String
    val registerTab: String
    val registerTitle: String
    val registerSubtitle: String
    val registerWithGoogle: String
    val registerNameRequired: String
    val registrationSecurityNote: String
    val signInBenefit1: String
    val signInBenefit2: String
    val signInBenefit3: String
    val signOut: String
    val welcomeGreeting: String
    val quickBookVisit: String
    val quickFindDoctor: String
    val quickMyVisits: String
    val quickHealthCard: String
    val upcomingAppointment: String
    val noUpcomingTitle: String
    val noUpcomingBody: String
    val bookNow: String
    val departmentsTitle: String
    val seeAll: String
    val featuredDoctorsTitle: String
    val clinicInfoTitle: String
    val searchDoctorsHint: String
    val allSpecialties: String
    val yearsExp: String
    val nextAvailable: String
    val consultationFee: String
    val bookVisitAction: String
    val languagesLabel: String
    val aboutDoctor: String
    val bookAppointmentTitle: String
    val rescheduleAppointmentTitle: String
    val visitModeLabel: String
    val inClinicLabel: String
    val videoConsultLabel: String
    val selectDateLabel: String
    val selectTimeLabel: String
    val pickDateAction: String
    val pickTimeAction: String
    val selectDoctorLabel: String
    val selectedDateTimeSummary: String
    val confirmText: String
    val reasonLabel: String
    val reasonPlaceholder: String
    val notesLabel: String
    val notesPlaceholder: String
    val confirmBooking: String
    val saveChanges: String
    val cancel: String
    val upcomingTab: String
    val completedTab: String
    val cancelledTab: String
    val statusConfirmed: String
    val statusCompleted: String
    val statusCancelled: String
    val rescheduleAction: String
    val markCompletedAction: String
    val cancelVisitAction: String
    val deleteRecordAction: String
    val cancelConfirmTitle: String
    val cancelConfirmBody: String
    val emptyAppointmentsTitle: String
    val emptyAppointmentsBody: String
    val patientHealthCardTitle: String
    val editHealthCard: String
    val fullNameLabel: String
    val phoneLabel: String
    val ageLabel: String
    val bloodTypeLabel: String
    val allergiesLabel: String
    val conditionsLabel: String
    val emergencyContactLabel: String
    val insuranceLabel: String
    val vitalsTrackerTitle: String
    val logVitalsAction: String
    val bloodPressureLabel: String
    val systolicLabel: String
    val diastolicLabel: String
    val heartRateLabel: String
    val weightLabel: String
    val glucoseLabel: String
    val noVitalsYet: String
    val languageSettingTitle: String
    val loadingText: String
    val retryText: String
    val bookingSuccessMsg: String
    val rescheduleSuccessMsg: String
    val profileSavedMsg: String
    val vitalsSavedMsg: String
    val quickReasons: List<String>
    val healthRecordsTitle: String
    val healthRecordsSubtitle: String
    val searchRecordsHint: String
    val addHealthRecordAction: String
    val newHealthRecordTitle: String
    val editHealthRecordTitle: String
    val visitDateLabel: String
    val doctorNameLabel: String
    val specialtyLabel: String
    val diagnosisLabel: String
    val diagnosisPlaceholder: String
    val treatmentNotesLabel: String
    val treatmentNotesPlaceholder: String
    val medicationsLabel: String
    val medicationsPlaceholder: String
    val followUpDateLabel: String
    val emptyRecordsTitle: String
    val emptyRecordsBody: String
    val recordSavedMsg: String
    val recordUpdatedMsg: String
    val recordDeletedMsg: String
    val totalRecordsLabel: String
    val latestVisitLabel: String
    val viewDetailsHint: String
    val editAction: String
    val saveRecordAction: String
    val recordValidationMsg: String
    val emailLabel: String
    val nationalIdLabel: String
    val personalPhotoLabel: String
    val idPhotoLabel: String
    val pickPhotoAction: String
    val changePhotoAction: String
    val photoAttachedBadge: String
    val mandatoryLoginTitle: String
    val mandatoryLoginSubtitle: String
    val mandatoryFieldsValidationMsg: String
    val quickExistingSignInAction: String
    val bookAppointmentScreenTitle: String
    val stepDepartmentTitle: String
    val stepDoctorTitle: String
    val stepDateTimeTitle: String
    val stepDetailsConfirmTitle: String
    val bookingSummaryTitle: String
    val confirmAndSaveBooking: String
    val healthProfileTitle: String
    val healthProfileSubtitle: String
    val updateHealthProfileAction: String
    val openHealthProfileAction: String
    val medicalSummaryTitle: String
    val personalIdentityTitle: String
    val emergencyInsuranceTitle: String
    val noAllergiesRecorded: String
    val noConditionsRecorded: String
    val commonAllergiesSuggestions: List<String>
    val commonConditionsSuggestions: List<String>
    val quickSuggestionsHint: String
    val saveHealthProfileAction: String
    val healthProfileUpdatedMsg: String
    val healthProfileValidationMsg: String
    val lastSyncedLabel: String
    val idFrontPhotoLabel: String
    val idBackPhotoLabel: String
    val liveCameraAction: String
    val retakeLivePhotoAction: String
    val liveVerifiedBadge: String
    val liveCameraTitle: String
    val liveCameraSubtitle: String
    val cameraPermissionRequired: String
    val grantCameraPermission: String
    val livenessScanningPrompt: String
    val livenessActionPrompt: String
    val livenessPassedPrompt: String
    val livenessAntiBotNote: String
    val captureLivePhotoAction: String
    val mandatoryFieldsUpdatedValidationMsg: String
    val browseDepartmentsTitle: String
    val calendarBookingSectionTitle: String
    val specialistsCountLabel: String
    val selectedDoctorLabel: String
    val dayOfWeekHeaders: List<String>
    val doctorsEmptyTitle: String
    val doctorsEmptyBody: String
    val clearFiltersAction: String
    val matchingDoctorsLabel: String
    val clearSearchContentDesc: String
    val clinicAbbreviation: String
    val dailyLimitBadge: String
    val dailyQuotaInfoFormat: String
    val dailyQuotaFullWarningFormat: String
    val carryoverBookingMsgFormat: String
    val confirmedWithQueueMsgFormat: String
    val carriedOverFromFormat: String
    val queueSlotFormat: String
    val myAppointmentsTitle: String
    val firestoreSyncBadge: String
    val pastTab: String
    val allPastFilter: String
    val pastDueBadge: String
    val bookFollowUpAction: String
    val emptyUpcomingAppointmentsTitle: String
    val emptyUpcomingAppointmentsBody: String
    val emptyPastAppointmentsTitle: String
    val emptyPastAppointmentsBody: String
    val oncologyServicesTitle: String
    val oncologyServicesSubtitle: String
    val viewAllServicesAction: String
    val bookServiceConsultAction: String
    val serviceProtocolsLabel: String
    val developerDashboardTitle: String
    val developerDashboardSubtitle: String
    val membershipStatusTitle: String
    val statusPending: String
    val statusApproved: String
    val statusRejected: String
    val pendingApprovalCountFormat: String
    val approveRequestAction: String
    val rejectRequestAction: String
    val reviewNoteLabel: String
    val reviewNotePlaceholder: String
    val requestApprovedMsg: String
    val requestRejectedMsg: String
    val requestSubmittedMsg: String
    val submitVerificationAction: String
    val resubmitVerificationAction: String
    val reviewerAccessRestrictedTitle: String
    val reviewerAccessRestrictedBody: String
    val tapPhotoToInspectHint: String
    val idVerificationPhotosTitle: String
    val reviewedByLabel: String
    val emptyQueueTitle: String
    val emptyQueueBody: String
    val authProviderNotice: String
    val availableOncologistsTitle: String
    val availableOncologistsSubtitle: String
    val oncologistsDailyLimitBannerTitle: String
    val oncologistsDailyLimitBannerBody: String
    val slotsRemainingFormat: String
    val dailyFullCarryoverChip: String
    val openOncologistsAction: String
    val outpatientClinicsTitle: String
    val outpatientClinicsSubtitle: String
    val outpatientPolicyTitle: String
    val outpatientPolicyBody: String
    val openOutpatientClinicsAction: String
    val regularTierLabel: String
    val emergencyTierLabel: String
    val regularSlotsFormat: String
    val emergencySlotsFormat: String
    val bookRegularClinicAction: String
    val bookEmergencyClinicAction: String
    val outpatientClinicsTab: String
    val myOutpatientBookingsTab: String
    val doctorSignaturePortalTab: String
    val pendingDoctorSignatureBadge: String
    val doctorSignedApprovedBadge: String
    val rejectedBadge: String
    val emergencyJustificationLabel: String
    val emergencyJustificationPlaceholder: String
    val signaturePadTitle: String
    val signaturePadHint: String
    val clearSignatureAction: String
    val signAndApproveAction: String
    val rejectEmergencyAction: String
    val signerNameLabel: String
    val licenseIdLabel: String
    val approvalChannelLabel: String
    val channelAppLabel: String
    val channelWebLabel: String
    val webPortalLinkTitle: String
    val copyWebLinkAction: String
    val webLinkCopiedMsg: String
    val signatureRequiredMsg: String
    val clinicSignedSuccessMsg: String
    val clinicBookingSuccessMsg: String
    val clinicEmergencySubmittedMsg: String
    val emptyOutpatientBookingsTitle: String
    val emptyOutpatientBookingsBody: String
    val physicianPortalRestrictedTitle: String
    val physicianPortalRestrictedBody: String
    val medicalCommitteeTitle: String
    val medicalCommitteeSubtitle: String
    val openMedicalCommitteeAction: String
    val committeePolicyTitle: String
    val committeePolicyBody: String
    val committeesCvTab: String
    val myCommitteeCasesTab: String
    val committeePriorityQueueTab: String
    val viewCommitteeCvAction: String
    val selectFromCvAndScheduleAction: String
    val committeeCvSheetTitle: String
    val committeeMembersCvTitle: String
    val publicationsCountFormat: String
    val casesReviewedFormat: String
    val meetingDaysLabel: String
    val sessionHoursLabel: String
    val committeeCasesMeterFormat: String
    val severityLevelLabel: String
    val severityCriticalLabel: String
    val severityHighLabel: String
    val severityModerateLabel: String
    val severityStableLabel: String
    val priorityRankFormat: String
    val diagnosisSummaryLabel: String
    val diagnosisSummaryPlaceholder: String
    val clinicalStageLabel: String
    val clinicalStagePlaceholder: String
    val pathologyNotesLabel: String
    val pathologyNotesPlaceholder: String
    val submitCommitteeCaseAction: String
    val committeeBookedMsgFormat: String
    val emptyCommitteeCasesTitle: String
    val emptyCommitteeCasesBody: String
    val statusScheduled: String
    val statusReviewed: String
    val statusEscalated: String
    val reviewCommitteeCaseAction: String
    val committeeDecisionLabel: String
    val committeeReviewedMsg: String
    val committeeReviewerRestrictedTitle: String
    val committeeReviewerRestrictedBody: String
    val apkShareCardTitle: String
    val apkShareCardSubtitle: String
    val apkFileSizeLabel: String
    val apkVersionLabel: String
    val apkSha256Label: String
    val apkShareNowAction: String
    val apkSaveToDownloadsAction: String
    val apkStartWifiLinkAction: String
    val apkStopWifiLinkAction: String
    val apkWifiLinkActiveLabel: String
    val apkCopyLinkAction: String
    val apkLinkCopiedMsg: String
    val apkSavedSuccessMsg: String
    val apkExportErrorMsg: String
    val apkCloudReleaseTitle: String
    val apkCloudDownloadAction: String
    val apkPublishReleaseTitle: String
    val apkReleaseUrlLabel: String
    val apkReleaseUrlPlaceholder: String
    val apkReleaseNotesLabel: String
    val apkPublishReleaseAction: String
    val apkReleasePublishedMsg: String
    val apkHttpsValidationMsg: String
    val allDepartmentsOption: String
    val preBookAction: String
    val preBookAllDoctorsTitle: String
    val preBookAllDoctorsSubtitle: String
    val outpatientSectionHomeTitle: String
    val outpatientSectionHomeSubtitle: String
    val viewAll8ClinicsAction: String
    val clinicNumberShortFormat: String
    val advanceBookingWindowHint: String
    val bookingCategoryAll: String
    val bookingCategoryDoctors: String
    val bookingCategoryOutpatient: String
    val bookingCategoryCommittee: String
    val outpatientVisitBadge: String
    val committeeVisitBadge: String
    val doctorVisitBadge: String
    val viewInOutpatientPortalAction: String
    val viewInCommitteePortalAction: String
    val totalCoordinatedVisitsFormat: String
    val selectTimeSlotHint: String
    val myProfileTitle: String
    val profileUpcomingSummaryTitle: String
    val profileUpcomingCountFormat: String
    val profileMedicalHistoryTitle: String
    val profileMedicalHistoryCountFormat: String
    val profileContactDetailsTitle: String
    val viewAllVisitsAction: String
    val manageRecordsAction: String
    val exportPdfTitle: String
    val exportPdfSubtitle: String
    val savePdfLocallyAction: String
    val sharePdfAction: String
    val pdfSavedSuccessMsg: String
    val pdfExportErrorMsg: String
    val fcmRemindersTitle: String
    val fcmRemindersSubtitle: String
    val fcmScheduledCountFormat: String
    val grantNotificationsAction: String
    val sendTestReminderAction: String
    val remindersEnabledMsg: String
    val remindersPausedMsg: String
    val notificationPermissionDeniedMsg: String
    val fcmTokenCopiedMsg: String
    val testReminderNotifTitle: String
    val testReminderNotifBody: String
    val testReminderSentMsg: String
    val analyticsCardTitle: String
    val analyticsCardSubtitle: String
    val analyticsPeakHoursTab: String
    val analyticsAvailabilityTab: String
    val analyticsOutpatientWindowTag: String
    val analyticsExtendedConsultTag: String
    val analyticsSlotDensityFormat: String
    val analyticsAvailabilityRatioFormat: String
    val themeSettingTitle: String
    val themeSystemLabel: String
    val themeLightLabel: String
    val themeDarkLabel: String
    val officialSignatureSealTitle: String
    val officialSignerName: String
    val tamperProofStampLabel: String
    val officialSignatureNotice: String
    val patientEsignSectionTitle: String
    val patientEsignOptionalHint: String
    val patientEsignEmergencyRequiredHint: String
    val patientEsignToggleLabel: String
    val patientEsignMissingError: String
    val patientEsignSignedBadge: String
    val printColorPreviewAction: String
    val printAppointmentAction: String
    val printClinicPassAction: String
    val printCommitteeCaseAction: String
    val printServicesGuideAction: String
    val printStartedMsg: String
    val printUnavailableMsg: String
    val myVisitsSubtitle: String
    val dailyQuotaEnforcedBadge: String
    val addMedicalRecordAction: String
    val allVisitsFilter: String
    val upcomingStatusFilter: String
    val completedStatusFilter: String
    val cancelledStatusFilter: String
    val qrBarcodeServiceTitle: String
    val qrBarcodeServiceSubtitle: String
    val viewQrPassAction: String
    val allVisitsMasterQrAction: String
    val patientDigitalQrCardTitle: String
    val qrTamperProofVerifiedBadge: String
    val qrScanToVerifyHint: String
    val publishAndShareQrAction: String
    val copyVerificationTextAction: String
    val verificationTextCopiedMsg: String
    val qrCertificateSharedMsg: String
    val qrTamperProofNotice: String
    val qrVerificationDigestLabel: String
    val qrActualTimestampLabel: String
    val qrReferenceIdLabel: String
    val receptionCheckInTitle: String
    val receptionCheckInSubtitle: String
    val receptionCheckInAction: String
    val receptionMasterPassChip: String
    val receptionBarcodeLabel: String
    val receptionVerifyPassButton: String
    val receptionCheckInReadyBadge: String
    val refreshCheckInCodeAction: String
    val receptionUpcomingApptsLabel: String
    val receptionCheckInInstructions: String
    val visitHistoryTitle: String
    val visitHistorySubtitle: String
    val openVisitHistoryAction: String
    val physicianNotesSectionLabel: String
    val noPhysicianNotesRecorded: String
    val searchVisitHistoryHint: String
    val emptyVisitHistoryTitle: String
    val emptyVisitHistoryBody: String
    val patientProfileScreenTitle: String
    val patientProfileScreenSubtitle: String
    val openBasicMedicalProfileAction: String
    val editBasicMedicalInfoAction: String
    val medicalAlertSummaryTitle: String
    val myMedicationsTitle: String
    val myMedicationsSubtitle: String
    val addMedicationAction: String
    val medicationNameLabel: String
    val medicationNamePlaceholder: String
    val medicationDosageLabel: String
    val medicationDosagePlaceholder: String
    val medicationFrequencyLabel: String
    val freqOnceDaily: String
    val freqTwiceDaily: String
    val freqThreeTimesDaily: String
    val freqAsNeeded: String
    val dosageTimesLabel: String
    val addCustomDosageTimeAction: String
    val medicationInstructionsLabel: String
    val medicationInstructionsPlaceholder: String
    val dosageRemindersToggleLabel: String
    val emptyMedicationsTitle: String
    val emptyMedicationsBody: String
    val medicationSavedMsg: String
    val medicationDeletedMsg: String
    val medicationValidationMsg: String
    val medicationReminderScheduledFormat: String
    val medicationReminderPausedLabel: String
    val testDosageAlertAction: String
    val dosageAlertSentMsg: String
    val rolePatientUserLabel: String
    val roleAdminLabel: String
    val roleStaffEmployeeLabel: String
    val roleDoctorLabel: String
    val roleConsultantLabel: String
    val signerRoleSelectorTitle: String
    val colorPrintPreviewDialogTitle: String
    val colorPrintPreviewSubtitle: String
    val privacyShieldTitle: String
    val privacyShieldBody: String
    val universalEsignConfirmationLabel: String
    val signerFullNameInputLabel: String
    val addHandwrittenEsignToggle: String
    val confirmAndPrintColorAction: String
    val confirmEsignBeforePrintError: String
    val colorPrintConfirmedMsg: String
    val actualDateTimeLiveLabel: String
    val globalTopBarBadge: String
    val appearanceToggleHint: String
    val roleEsignAttestationLabel: String
    val settingsTitle: String
    val settingsSubtitle: String
    val openSettingsAction: String
    val settingsAppearanceSectionTitle: String
    val settingsAppearanceSectionSubtitle: String
    val settingsLanguageSectionTitle: String
    val settingsLanguageSectionSubtitle: String
    val settingsSecuritySectionTitle: String
    val settingsSecuritySectionSubtitle: String
    val biometricToggleTitle: String
    val biometricToggleSubtitle: String
    val biometricRelockNowAction: String
    val biometricRelockedMsg: String
    val biometricStatusReady: String
    val biometricStatusNotEnrolled: String
    val biometricStatusUnavailable: String
    val settingsSessionTitle: String
    val biometricGateTitle: String
    val biometricGateSubtitle: String
    val biometricPromptTitle: String
    val biometricPromptSubtitle: String
    val biometricPromptDescription: String
    val biometricPromptNegativeButton: String
    val biometricUnlockButton: String
    val biometricLockNowBadge: String
    val biometricUnlockedBadge: String
    val biometricCancelledMsg: String
    val biometricFallbackContinueAction: String
    val biometricSetupHint: String
    val signMedicalDocumentTitle: String
    val signMedicalDocumentAction: String
    val signHealthProfileAction: String
    val signedDocumentsGalleryTitle: String
    val signedDocumentsGallerySubtitle: String
    val documentTitleLabel: String
    val documentTitlePlaceholder: String
    val documentTypeLabel: String
    val docTypeMedicalRecord: String
    val docTypePatientProfile: String
    val docTypeVisitConsent: String
    val saveSignatureToFirestoreAction: String
    val signatureSavedFirestoreMsg: String
    val signatureDeletedFirestoreMsg: String
    val signaturePadDocumentHint: String
    val signaturePenColorLabel: String
    val signedBySessionFormat: String
    val noSignedDocumentsTitle: String
    val noSignedDocumentsBody: String
    val documentSignedBadge: String
    val signatureDrawRequiredMsg: String
    val printHealthRecordAction: String
    val treatmentTimelineSectionTitle: String
    val crossDeviceTrialTitle: String
    val crossDeviceTrialSubtitle: String
    val openLiveTrialAction: String
    val showQrCodeAction: String
    val qrScanTitle: String
    val crossDeviceCompatibilityNote: String
    val verifyDownloadLinkAction: String
    val downloadLinkVerifiedFormat: String
    val downloadLinkFailedFormat: String
    val cloudReleasePendingTitle: String
    val cloudReleasePendingBody: String
}

val EnglishStrings: AppStrings = object : AppStrings {
    override val clinicName = "Oncology Center in Nasr City (N.C.C.C)"
    override val clinicTagline = "Specialized Oncology & Consultant Care • Nasr City"
    override val openTodayBadge = "Clinics 9:00 AM – 3:00 PM • 24/7 Pre-Booking"
    override val clinicHoursDetail = "Outpatient Clinics & Boards: 9:00 AM – 3:00 PM  •  Online Pre-Booking: 24/7"
    override val clinicAddress = "Nasr City Cancer Center (N.C.C.C), Nasr City, Cairo"
    override val navHome = "Home"
    override val navDoctors = "Doctors"
    override val navAppointments = "Visits"
    override val navRecords = "Records"
    override val navProfile = "Health Card"
    override val signInTitle = "Welcome to N.C.C.C Oncology Center"
    override val signInSubtitle = "Book specialist appointments, manage your medical card, and track vital signs securely in one place."
    override val signInWithGoogle = "Sign in with Google"
    override val loginTab = "Sign In"
    override val registerTab = "Register"
    override val registerTitle = "New Patient Registration"
    override val registerSubtitle = "Set up your patient health card and link it securely with your Google account."
    override val registerWithGoogle = "Register with Google"
    override val registerNameRequired = "Please enter your full name to register your patient profile."
    override val registrationSecurityNote = "Your profile is protected by Firebase Authentication & user-isolated Firestore rules."
    override val signInBenefit1 = "Instant booking with board-certified doctors"
    override val signInBenefit2 = "In-clinic & video consultations"
    override val signInBenefit3 = "Synced patient health card & vitals log"
    override val signOut = "Sign Out"
    override val welcomeGreeting = "How are you feeling today?"
    override val quickBookVisit = "Book Visit"
    override val quickFindDoctor = "Specialists"
    override val quickMyVisits = "My Visits"
    override val quickHealthCard = "Health Card"
    override val upcomingAppointment = "Next Appointment"
    override val noUpcomingTitle = "No upcoming visits scheduled"
    override val noUpcomingBody = "Choose a department or specialist below to book your clinic or video visit."
    override val bookNow = "Book Now"
    override val departmentsTitle = "Medical Departments"
    override val seeAll = "See All"
    override val featuredDoctorsTitle = "Featured Specialists"
    override val clinicInfoTitle = "Clinic Hours & Location"
    override val searchDoctorsHint = "Search doctors by name or specialty..."
    override val allSpecialties = "All"
    override val yearsExp = "yrs exp"
    override val nextAvailable = "Next slot"
    override val consultationFee = "Fee"
    override val bookVisitAction = "Book Appointment"
    override val languagesLabel = "Languages"
    override val aboutDoctor = "About Specialist"
    override val bookAppointmentTitle = "Schedule Appointment"
    override val rescheduleAppointmentTitle = "Reschedule Visit"
    override val visitModeLabel = "Consultation Type"
    override val inClinicLabel = "In-Clinic Visit"
    override val videoConsultLabel = "Video Consult"
    override val selectDateLabel = "Select Date"
    override val selectTimeLabel = "Available Time Slots"
    override val pickDateAction = "Calendar Date"
    override val pickTimeAction = "Custom Time"
    override val selectDoctorLabel = "Specialist Doctor"
    override val selectedDateTimeSummary = "Selected Date & Time"
    override val confirmText = "Confirm"
    override val reasonLabel = "Reason for Visit"
    override val reasonPlaceholder = "e.g., Annual checkup, consultation..."
    override val notesLabel = "Additional Notes (Optional)"
    override val notesPlaceholder = "Symptoms, medications, or preferences..."
    override val confirmBooking = "Confirm Booking"
    override val saveChanges = "Save Changes"
    override val cancel = "Cancel"
    override val upcomingTab = "Upcoming"
    override val completedTab = "Completed"
    override val cancelledTab = "Cancelled"
    override val statusConfirmed = "Confirmed"
    override val statusCompleted = "Completed"
    override val statusCancelled = "Cancelled"
    override val rescheduleAction = "Reschedule"
    override val markCompletedAction = "Complete"
    override val cancelVisitAction = "Cancel Visit"
    override val deleteRecordAction = "Remove"
    override val cancelConfirmTitle = "Cancel Appointment?"
    override val cancelConfirmBody = "This will mark your appointment as cancelled. You can book a new slot anytime."
    override val emptyAppointmentsTitle = "No appointments here yet"
    override val emptyAppointmentsBody = "Your scheduled, completed, and cancelled clinic visits appear here."
    override val patientHealthCardTitle = "Patient Health Card"
    override val editHealthCard = "Edit Card"
    override val fullNameLabel = "Full Name"
    override val phoneLabel = "Phone Number"
    override val ageLabel = "Age"
    override val bloodTypeLabel = "Blood Type"
    override val allergiesLabel = "Known Allergies"
    override val conditionsLabel = "Chronic Conditions"
    override val emergencyContactLabel = "Emergency Contact"
    override val insuranceLabel = "Insurance Provider"
    override val vitalsTrackerTitle = "Vitals & Wellness Log"
    override val logVitalsAction = "Log Vitals"
    override val bloodPressureLabel = "Blood Pressure"
    override val systolicLabel = "Systolic (mmHg)"
    override val diastolicLabel = "Diastolic (mmHg)"
    override val heartRateLabel = "Heart Rate (bpm)"
    override val weightLabel = "Weight (kg)"
    override val glucoseLabel = "Glucose (mg/dL)"
    override val noVitalsYet = "No vital readings recorded yet. Tap Log Vitals to add your latest check."
    override val languageSettingTitle = "App Language"
    override val loadingText = "Syncing clinic records..."
    override val retryText = "Retry"
    override val bookingSuccessMsg = "Appointment confirmed!"
    override val rescheduleSuccessMsg = "Appointment updated!"
    override val profileSavedMsg = "Health card saved!"
    override val vitalsSavedMsg = "Vital reading logged!"
    override val quickReasons = listOf("Routine Checkup", "Follow-up", "New Symptoms", "Prescription Review")
    override val healthRecordsTitle = "Past Health Records"
    override val healthRecordsSubtitle = "Visit dates, diagnoses & treatment notes"
    override val searchRecordsHint = "Search diagnosis, doctor, or notes..."
    override val addHealthRecordAction = "Add Record"
    override val newHealthRecordTitle = "Add Health Record"
    override val editHealthRecordTitle = "Edit Health Record"
    override val visitDateLabel = "Visit Date"
    override val doctorNameLabel = "Attending Doctor"
    override val specialtyLabel = "Department / Specialty"
    override val diagnosisLabel = "Diagnosis"
    override val diagnosisPlaceholder = "e.g., Mild Hypertension, Seasonal Allergy..."
    override val treatmentNotesLabel = "Treatment Notes"
    override val treatmentNotesPlaceholder = "Prescribed care plan, procedures, dosage advice..."
    override val medicationsLabel = "Medications (Optional)"
    override val medicationsPlaceholder = "e.g., Lisinopril 10mg once daily..."
    override val followUpDateLabel = "Follow-Up Date (Optional)"
    override val emptyRecordsTitle = "No past health records yet"
    override val emptyRecordsBody = "Your recorded visit dates, diagnoses, and treatment notes stored in Firestore appear here."
    override val recordSavedMsg = "Health record saved!"
    override val recordUpdatedMsg = "Health record updated!"
    override val recordDeletedMsg = "Health record removed"
    override val totalRecordsLabel = "Total Records"
    override val latestVisitLabel = "Latest Visit"
    override val viewDetailsHint = "Tap to view full treatment notes"
    override val editAction = "Edit"
    override val saveRecordAction = "Save Record"
    override val recordValidationMsg = "Please enter visit date, doctor, diagnosis, and treatment notes."
    override val emailLabel = "Email Address"
    override val nationalIdLabel = "National ID Number"
    override val personalPhotoLabel = "Personal Photo"
    override val idPhotoLabel = "National ID Photo"
    override val pickPhotoAction = "Upload Photo"
    override val changePhotoAction = "Change"
    override val photoAttachedBadge = "Photo Ready"
    override val mandatoryLoginTitle = "Mandatory Patient Login"
    override val mandatoryLoginSubtitle = "Complete your verified identity details and sign in with Google to access appointments & records."
    override val mandatoryFieldsValidationMsg = "Please enter Full Name, Phone, valid Email, National ID, Live-Verified Personal Photo, and ID Front & Back Photos."
    override val quickExistingSignInAction = "Already verified? Quick Sign in with Google"
    override val bookAppointmentScreenTitle = "Book Appointment"
    override val stepDepartmentTitle = "1. Select Medical Department"
    override val stepDoctorTitle = "2. Choose Specialist Doctor"
    override val stepDateTimeTitle = "3. Pick Date & Time"
    override val stepDetailsConfirmTitle = "4. Visit Details & Confirm"
    override val bookingSummaryTitle = "Appointment Summary"
    override val confirmAndSaveBooking = "Confirm & Save to Firestore"
    override val healthProfileTitle = "Patient Health Profile"
    override val healthProfileSubtitle = "Blood type, allergies, chronic conditions & emergency details"
    override val updateHealthProfileAction = "Update Profile"
    override val openHealthProfileAction = "View & Update Health Profile"
    override val medicalSummaryTitle = "Clinical & Medical Profile"
    override val personalIdentityTitle = "Personal & Contact Details"
    override val emergencyInsuranceTitle = "Emergency & Insurance"
    override val noAllergiesRecorded = "No known allergies recorded"
    override val noConditionsRecorded = "No chronic conditions recorded"
    override val commonAllergiesSuggestions = listOf("Penicillin", "Sulfa Drugs", "Peanuts", "Latex", "Aspirin", "Pollen")
    override val commonConditionsSuggestions = listOf("Hypertension", "Type 2 Diabetes", "Asthma", "Thyroid Disorder", "High Cholesterol", "Migraine")
    override val quickSuggestionsHint = "Tap to add or remove common tags"
    override val saveHealthProfileAction = "Save Health Profile"
    override val healthProfileUpdatedMsg = "Patient health profile saved to Firestore!"
    override val healthProfileValidationMsg = "Please enter your full name and a valid age (0–130)."
    override val lastSyncedLabel = "Synced with Firestore"
    override val idFrontPhotoLabel = "National ID (Front)"
    override val idBackPhotoLabel = "National ID (Back)"
    override val liveCameraAction = "Take Live Selfie"
    override val retakeLivePhotoAction = "Retake Live"
    override val liveVerifiedBadge = "Live Camera Verified"
    override val liveCameraTitle = "Live Anti-Bot Verification"
    override val liveCameraSubtitle = "Gallery uploads are disabled for your personal photo. Verify you are a real person using the live camera."
    override val cameraPermissionRequired = "Camera access is required to capture and verify a live human photo."
    override val grantCameraPermission = "Allow Camera Access"
    override val livenessScanningPrompt = "Position your face inside the oval frame..."
    override val livenessActionPrompt = "Face detected! Blink, smile, or turn slightly to prove you are human."
    override val livenessPassedPrompt = "Human liveness verified! Ready to capture live photo."
    override val livenessAntiBotNote = "Real-time ML Kit face & motion liveness verification active"
    override val captureLivePhotoAction = "Capture Verified Photo"
    override val mandatoryFieldsUpdatedValidationMsg = "Please complete Full Name, Phone, valid Email, National ID, Live Camera Personal Photo, and both Front & Back ID photos."
    override val browseDepartmentsTitle = "Medical Departments & Doctors"
    override val calendarBookingSectionTitle = "Calendar Appointment Booking"
    override val specialistsCountLabel = "Specialists"
    override val selectedDoctorLabel = "Selected Doctor"
    override val dayOfWeekHeaders = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
    override val doctorsEmptyTitle = "No matching doctors found"
    override val doctorsEmptyBody = "Try another doctor name or specialty, or clear active department filters."
    override val clearFiltersAction = "Clear Search & Filters"
    override val matchingDoctorsLabel = "doctors"
    override val clearSearchContentDesc = "Clear search"
    override val clinicAbbreviation = "N.C.C.C"
    override val dailyLimitBadge = "Max 20/day • Auto-carryover"
    override val dailyQuotaInfoFormat = "Daily doctor capacity on %1\$s: %2\$d / 20 booked"
    override val dailyQuotaFullWarningFormat = "20/20 daily limit reached on %1\$s. Booking carries over to next available date (%2\$s)."
    override val carryoverBookingMsgFormat = "Daily 20/doctor limit reached. Carried over to %1\$s (Queue #%2\$d/20)."
    override val confirmedWithQueueMsgFormat = "Appointment confirmed for %1\$s (Queue #%2\$d/20)."
    override val carriedOverFromFormat = "Carried over from %1\$s"
    override val queueSlotFormat = "Queue #%1\$d / 20"
    override val myAppointmentsTitle = "My Visits"
    override val firestoreSyncBadge = "Firestore Synced"
    override val pastTab = "Past"
    override val allPastFilter = "All Past"
    override val pastDueBadge = "Past Date"
    override val bookFollowUpAction = "Book Again"
    override val emptyUpcomingAppointmentsTitle = "No upcoming appointments"
    override val emptyUpcomingAppointmentsBody = "Schedule a consultation at Oncology Center in Nasr City (N.C.C.C) — up to 20 visits/day per consultant."
    override val emptyPastAppointmentsTitle = "No past appointments yet"
    override val emptyPastAppointmentsBody = "Your completed, cancelled, and past-date appointments from Firestore will appear here."
    override val oncologyServicesTitle = "N.C.C.C Oncology Services"
    override val oncologyServicesSubtitle = "Specialized Chemotherapy, Radiation & Targeted Tumor Care"
    override val viewAllServicesAction = "All 6 Services"
    override val bookServiceConsultAction = "Book Consult"
    override val serviceProtocolsLabel = "Core Clinical Protocols"
    override val developerDashboardTitle = "Developer Review Dashboard"
    override val developerDashboardSubtitle = "Review new member profiles & National ID photos"
    override val membershipStatusTitle = "Membership Verification Status"
    override val statusPending = "Pending Review"
    override val statusApproved = "Approved Member"
    override val statusRejected = "Action Needed"
    override val pendingApprovalCountFormat = "%1\$d pending review"
    override val approveRequestAction = "Approve Member"
    override val rejectRequestAction = "Reject"
    override val reviewNoteLabel = "Reviewer Note (Optional)"
    override val reviewNotePlaceholder = "e.g., National ID and live selfie verified..."
    override val requestApprovedMsg = "Member registration approved!"
    override val requestRejectedMsg = "Member request marked as rejected."
    override val requestSubmittedMsg = "Registration & ID photos submitted for developer review!"
    override val submitVerificationAction = "Submit ID for Review"
    override val resubmitVerificationAction = "Update & Resubmit ID"
    override val reviewerAccessRestrictedTitle = "Developer Reviewer Access"
    override val reviewerAccessRestrictedBody = "Full member queue moderation is restricted by Firestore security rules to authorized N.C.C.C developer reviewers (emad.abrahem3377@gmail.com or assigned /adminRoles)."
    override val tapPhotoToInspectHint = "Tap any photo to zoom & inspect"
    override val idVerificationPhotosTitle = "Identity & National ID Photos"
    override val reviewedByLabel = "Reviewed by"
    override val emptyQueueTitle = "No registration requests in this filter"
    override val emptyQueueBody = "New patient registrations submitted with National ID photos will appear here in real time."
    override val authProviderNotice = "Secured by Firebase Authentication (Google Sign-In via Credential Manager). For Email/Password login, enable Email/Password in Firebase Console > Authentication."
    override val availableOncologistsTitle = "Available Oncologists"
    override val availableOncologistsSubtitle = "N.C.C.C Consultants • 20-appointment daily limit"
    override val oncologistsDailyLimitBannerTitle = "20 Appointments / Day Limit Per Oncologist"
    override val oncologistsDailyLimitBannerBody = "Live Firestore capacity is shown per consultant below. Bookings beyond 20/day automatically carry over to the next available day."
    override val slotsRemainingFormat = "%1\$d / 20 slots left"
    override val dailyFullCarryoverChip = "20/20 Full • Auto-Carryover"
    override val openOncologistsAction = "View Oncologists"
    override val outpatientClinicsTitle = "Outpatient Clinics (8 Clinics)"
    override val outpatientClinicsSubtitle = "9:00 AM – 3:00 PM • 25 Basic + 5 Emergency / day"
    override val outpatientPolicyTitle = "8 Outpatient Clinics • 9:00 AM – 3:00 PM • 25 Basic + 5 Emergency"
    override val outpatientPolicyBody = "All 8 outpatient clinics operate daily from 9:00 AM to 3:00 PM, accepting 25 standard visits plus 5 emergency slots approved via the treating physician's electronic signature on App or Web."
    override val openOutpatientClinicsAction = "Outpatient Clinics"
    override val regularTierLabel = "Standard Slot (25/day)"
    override val emergencyTierLabel = "Emergency Slot (5/day • E-Sign)"
    override val regularSlotsFormat = "Basic: %1\$d / 25 booked"
    override val emergencySlotsFormat = "Emergency: %1\$d / 5 booked"
    override val bookRegularClinicAction = "Book Standard"
    override val bookEmergencyClinicAction = "Emergency + E-Sign"
    override val outpatientClinicsTab = "8 Clinics"
    override val myOutpatientBookingsTab = "My Bookings"
    override val doctorSignaturePortalTab = "Doctor E-Sign"
    override val pendingDoctorSignatureBadge = "Awaiting Doctor E-Signature"
    override val doctorSignedApprovedBadge = "Signed & Approved by Doctor"
    override val rejectedBadge = "Declined by Doctor"
    override val emergencyJustificationLabel = "Clinical Reason / Urgency"
    override val emergencyJustificationPlaceholder = "Describe symptoms or treating physician referral..."
    override val signaturePadTitle = "Treating Physician Electronic Signature"
    override val signaturePadHint = "Draw electronic signature below to approve booking"
    override val clearSignatureAction = "Clear Signature"
    override val signAndApproveAction = "Sign & Approve"
    override val rejectEmergencyAction = "Decline"
    override val signerNameLabel = "Treating Physician Name"
    override val licenseIdLabel = "Medical Syndicate License ID"
    override val approvalChannelLabel = "Signing Portal Channel"
    override val channelAppLabel = "Mobile App"
    override val channelWebLabel = "Web Portal Sync"
    override val webPortalLinkTitle = "Web Portal E-Signature Link"
    override val copyWebLinkAction = "Copy Web Portal Link"
    override val webLinkCopiedMsg = "Web signing link copied! Syncs in real time with Firestore."
    override val signatureRequiredMsg = "Please enter physician name and draw the electronic signature first."
    override val clinicSignedSuccessMsg = "Electronic signature recorded & booking approved!"
    override val clinicBookingSuccessMsg = "Outpatient clinic slot confirmed!"
    override val clinicEmergencySubmittedMsg = "Emergency slot reserved (#%1\$d/5) and sent for Doctor E-Signature!"
    override val emptyOutpatientBookingsTitle = "No outpatient clinic bookings yet"
    override val emptyOutpatientBookingsBody = "Select one of the 8 outpatient clinics to book a standard (25/day) or emergency (5/day) slot."
    override val physicianPortalRestrictedTitle = "Treating Physician E-Signature Access"
    override val physicianPortalRestrictedBody = "Electronic signature signing is restricted by Firestore security rules to authorized treating physicians (/doctorRoles or /adminRoles) via Mobile App or Web Portal."
    override val medicalCommitteeTitle = "Consultant Medical Committees"
    override val medicalCommitteeSubtitle = "Choose Board via Consultant CV • Max 10 Cases/Day by Severity"
    override val openMedicalCommitteeAction = "Medical Committees"
    override val committeePolicyTitle = "Specialized Consultant Tumor Boards • 10 Cases / Day"
    override val committeePolicyBody = "Review each department committee's Consultant Curriculum Vitae (CV), select the board, schedule your committee date, and prioritize cases (10/day max) according to patient health severity & risk."
    override val committeesCvTab = "Committees & CV"
    override val myCommitteeCasesTab = "My Cases"
    override val committeePriorityQueueTab = "Priority Queue"
    override val viewCommitteeCvAction = "View Consultant CV"
    override val selectFromCvAndScheduleAction = "Select Board & Schedule"
    override val committeeCvSheetTitle = "Consultant Committee Curriculum Vitae"
    override val committeeMembersCvTitle = "Board Consultant Members & CVs"
    override val publicationsCountFormat = "%1\$d publications"
    override val casesReviewedFormat = "%1\$d+ cases reviewed"
    override val meetingDaysLabel = "Board Days"
    override val sessionHoursLabel = "Hours"
    override val committeeCasesMeterFormat = "Cases: %1\$d / 10 booked"
    override val severityLevelLabel = "Health Condition Severity & Risk Priority"
    override val severityCriticalLabel = "Critical (Priority #1)"
    override val severityHighLabel = "High Risk (Priority #2)"
    override val severityModerateLabel = "Moderate (Priority #3)"
    override val severityStableLabel = "Stable / Follow-Up (#4)"
    override val priorityRankFormat = "Priority #%1\$d"
    override val diagnosisSummaryLabel = "Medical Case & Diagnosis Summary"
    override val diagnosisSummaryPlaceholder = "Describe pathology, symptoms, and reason for committee review..."
    override val clinicalStageLabel = "Clinical Stage / TNM (Optional)"
    override val clinicalStagePlaceholder = "e.g., Stage IIIA, Urgent Post-Op..."
    override val pathologyNotesLabel = "Pathology & Imaging Findings (Optional)"
    override val pathologyNotesPlaceholder = "Biopsy, CT/PET findings, current labs..."
    override val submitCommitteeCaseAction = "Submit Case to Committee"
    override val committeeBookedMsgFormat = "Case #%1\$d/10 scheduled for Medical Committee on %2\$s!"
    override val emptyCommitteeCasesTitle = "No committee cases submitted yet"
    override val emptyCommitteeCasesBody = "Inspect any department committee's Consultant CV to schedule your medical case (10/day prioritized by severity)."
    override val statusScheduled = "Scheduled"
    override val statusReviewed = "Board Reviewed"
    override val statusEscalated = "Urgent Escalated"
    override val reviewCommitteeCaseAction = "Update Board Decision"
    override val committeeDecisionLabel = "Committee Decision & Treatment Plan"
    override val committeeReviewedMsg = "Medical committee decision saved!"
    override val committeeReviewerRestrictedTitle = "Consultant Committee Triage Queue"
    override val committeeReviewerRestrictedBody = "Full cross-patient severity triage & committee decision updates are restricted by Firestore rules to authorized consultants (/doctorRoles or /adminRoles)."
    override val apkShareCardTitle = "Real N.C.C.C APK Download & Share"
    override val apkShareCardSubtitle = "Verified signed Android package • Direct share, Save, or Wi-Fi link"
    override val apkFileSizeLabel = "APK Size"
    override val apkVersionLabel = "Version"
    override val apkSha256Label = "SHA-256"
    override val apkShareNowAction = "Share Real APK"
    override val apkSaveToDownloadsAction = "Save .APK"
    override val apkStartWifiLinkAction = "Create Wi-Fi Link"
    override val apkStopWifiLinkAction = "Stop Link"
    override val apkWifiLinkActiveLabel = "Direct Local Wi-Fi Download Link"
    override val apkCopyLinkAction = "Copy Link"
    override val apkLinkCopiedMsg = "Real APK download link copied!"
    override val apkSavedSuccessMsg = "NCCC-NasrCity.apk saved to your device storage!"
    override val apkExportErrorMsg = "Unable to export APK file from device package."
    override val apkCloudReleaseTitle = "Verified HTTPS Cloud Release"
    override val apkCloudDownloadAction = "Download Official APK"
    override val apkPublishReleaseTitle = "Developer: Publish Verified HTTPS APK Link"
    override val apkReleaseUrlLabel = "Verified HTTPS APK URL"
    override val apkReleaseUrlPlaceholder = "https://your-verified-domain.com/NCCC-NasrCity.apk"
    override val apkReleaseNotesLabel = "Release Notes (Optional)"
    override val apkPublishReleaseAction = "Publish HTTPS Release"
    override val apkReleasePublishedMsg = "Verified HTTPS APK release link published to all users!"
    override val apkHttpsValidationMsg = "Please enter a valid https:// APK download URL."
    override val allDepartmentsOption = "All Departments (11 Doctors)"
    override val preBookAction = "Pre-Book"
    override val preBookAllDoctorsTitle = "Pre-Book Any Doctor (11 Specialists)"
    override val preBookAllDoctorsSubtitle = "Advance pre-booking for all N.C.C.C doctors • 20 visits/day with auto-carryover"
    override val outpatientSectionHomeTitle = "Outpatient Clinics Department (8 Clinics)"
    override val outpatientSectionHomeSubtitle = "9:00 AM – 3:00 PM • 25 Basic + 5 Emergency w/ Doctor E-Sign"
    override val viewAll8ClinicsAction = "All 8 Clinics"
    override val clinicNumberShortFormat = "Clinic #%1\$d"
    override val advanceBookingWindowHint = "Advance pre-booking open up to 60 days ahead • All doctors & clinics synced"
    override val bookingCategoryAll = "All Visits"
    override val bookingCategoryDoctors = "Doctors"
    override val bookingCategoryOutpatient = "Outpatient"
    override val bookingCategoryCommittee = "Committees"
    override val outpatientVisitBadge = "Outpatient Clinic"
    override val committeeVisitBadge = "Medical Committee"
    override val doctorVisitBadge = "Doctor Visit"
    override val viewInOutpatientPortalAction = "Open Outpatient Portal"
    override val viewInCommitteePortalAction = "Open Committee Portal"
    override val totalCoordinatedVisitsFormat = "%1\$d coordinated visits synced"
    override val selectTimeSlotHint = "Calendar"
    override val myProfileTitle = "My Profile"
    override val profileUpcomingSummaryTitle = "Upcoming Appointment Summaries"
    override val profileUpcomingCountFormat = "%1\$d upcoming visits scheduled"
    override val profileMedicalHistoryTitle = "Medical History Summary"
    override val profileMedicalHistoryCountFormat = "%1\$d documented clinic records"
    override val profileContactDetailsTitle = "Contact & Identity Details"
    override val viewAllVisitsAction = "View All Visits"
    override val manageRecordsAction = "Open Full Records"
    override val exportPdfTitle = "Export Medical & Visit PDF"
    override val exportPdfSubtitle = "Generate a local offline PDF summary of your medical records, profile & visit history"
    override val savePdfLocallyAction = "Save PDF"
    override val sharePdfAction = "Share PDF"
    override val pdfSavedSuccessMsg = "Medical records & visit summary PDF saved locally!"
    override val pdfExportErrorMsg = "Unable to generate medical summary PDF."
    override val fcmRemindersTitle = "Appointment Reminders (FCM • 1h Before)"
    override val fcmRemindersSubtitle = "Firebase Cloud Messaging push + on-device WorkManager alerts 60 min before each scheduled visit"
    override val fcmScheduledCountFormat = "%1\$d active 1-hour-before reminders scheduled"
    override val grantNotificationsAction = "Allow Alerts"
    override val sendTestReminderAction = "Test Reminder"
    override val remindersEnabledMsg = "1-hour appointment reminders enabled!"
    override val remindersPausedMsg = "Appointment reminders paused."
    override val notificationPermissionDeniedMsg = "Notification permission denied. Enable notifications in Settings to receive 1-hour alerts."
    override val fcmTokenCopiedMsg = "FCM device token copied!"
    override val testReminderNotifTitle = "Appointment in 1 Hour • N.C.C.C"
    override val testReminderNotifBody = "Sample 1-hour reminder from Oncology Center in Nasr City."
    override val testReminderSentMsg = "Sample 1-hour reminder notification sent!"
    override val analyticsCardTitle = "Peak Hours & Department Availability"
    override val analyticsCardSubtitle = "Native Jetpack Compose chart • Peak appointment hours & doctor availability trends"
    override val analyticsPeakHoursTab = "Peak Hours"
    override val analyticsAvailabilityTab = "Dept Availability"
    override val analyticsOutpatientWindowTag = "Outpatient Hours (9 AM–3 PM)"
    override val analyticsExtendedConsultTag = "Afternoon Consult Slot"
    override val analyticsSlotDensityFormat = "Activity index: %1\$d"
    override val analyticsAvailabilityRatioFormat = "%1\$d%% open (%2\$d/%3\$d)"
    override val themeSettingTitle = "Appearance & Night Mode"
    override val themeSystemLabel = "Auto"
    override val themeLightLabel = "Light"
    override val themeDarkLabel = "Dark"
    override val officialSignatureSealTitle = "Official Electronic Signature & Anti-Tamper Seal"
    override val officialSignerName = "AboYoussefJokerEgypt 7.7 • Alpha DataPulse Egypt"
    override val tamperProofStampLabel = "Tamper-Protected Timestamp & SHA-256 Digest"
    override val officialSignatureNotice = "Every document, reservation, screen, and color printout carries the official developer & founder electronic signature with actual date & time."
    override val patientEsignSectionTitle = "Patient Electronic Signature"
    override val patientEsignOptionalHint = "Optional for standard bookings — draw your e-signature if you wish to seal this reservation."
    override val patientEsignEmergencyRequiredHint = "Mandatory for extreme emergency / urgent bookings alongside the Official Electronic Signature."
    override val patientEsignToggleLabel = "Sign this document / reservation"
    override val patientEsignMissingError = "Patient electronic signature is required for extreme emergency / urgent reservations."
    override val patientEsignSignedBadge = "Patient E-Signed"
    override val printColorPreviewAction = "Color Print & Preview"
    override val printAppointmentAction = "Print"
    override val printClinicPassAction = "Print Pass"
    override val printCommitteeCaseAction = "Print Case"
    override val printServicesGuideAction = "Color Print Guide"
    override val printStartedMsg = "Opening digital color print preview..."
    override val printUnavailableMsg = "System print service is unavailable on this device."
    override val myVisitsSubtitle = "Real-time coordinated clinic visits, outpatient & tumor board schedules"
    override val dailyQuotaEnforcedBadge = "20 Daily Slots Enforced via Firestore"
    override val addMedicalRecordAction = "+ Add Medical Record"
    override val allVisitsFilter = "All Statuses"
    override val upcomingStatusFilter = "Upcoming / Confirmed"
    override val completedStatusFilter = "Completed"
    override val cancelledStatusFilter = "Cancelled"
    override val qrBarcodeServiceTitle = "Tamper-Proof QR & Barcode Pass"
    override val qrBarcodeServiceSubtitle = "Cryptographically sealed with real-time verification and anti-tamper digest"
    override val viewQrPassAction = "QR Pass"
    override val allVisitsMasterQrAction = "All Visits Master QR Pass"
    override val patientDigitalQrCardTitle = "Verified Digital Health QR Card"
    override val qrTamperProofVerifiedBadge = "Digitally Verified & Tamper-Proof"
    override val qrScanToVerifyHint = "Scan with any smartphone camera or QR reader to verify authenticity"
    override val publishAndShareQrAction = "Publish & Share Certificate"
    override val copyVerificationTextAction = "Copy Verification Data"
    override val verificationTextCopiedMsg = "Verification certificate copied to clipboard"
    override val qrCertificateSharedMsg = "Opening sharing channels..."
    override val qrTamperProofNotice = "Official electronic seal issued under the developer & founder name AboYoussefJokerEgypt 7.7 • Alpha DataPulse Egypt to prevent any document or reservation tampering."
    override val qrVerificationDigestLabel = "Tamper-Evident SHA-256 Digest"
    override val qrActualTimestampLabel = "Actual Timestamp"
    override val qrReferenceIdLabel = "Document Reference"
    override val receptionCheckInTitle = "Reception Check-In QR"
    override val receptionCheckInSubtitle = "Scan at the N.C.C.C clinic reception desk for rapid appointment check-in"
    override val receptionCheckInAction = "Reception Check-In QR"
    override val receptionMasterPassChip = "All Patient Data & Upcoming Visits"
    override val receptionBarcodeLabel = "Reception Code-128 Barcode"
    override val receptionVerifyPassButton = "Run Anti-Tamper Check"
    override val receptionCheckInReadyBadge = "Ready for Reception Scanner"
    override val refreshCheckInCodeAction = "Refresh Live Timestamp"
    override val receptionUpcomingApptsLabel = "Select Check-In Target"
    override val receptionCheckInInstructions = "Present this QR or Code-128 barcode at the reception desk upon arrival (Clinics open 9:00 AM – 3:00 PM) for instant verification."
    override val visitHistoryTitle = "Visit History & Physician Notes"
    override val visitHistorySubtitle = "Past medical appointments & clinical notes synced from Firestore"
    override val openVisitHistoryAction = "Visit History"
    override val physicianNotesSectionLabel = "Associated Physician Notes"
    override val noPhysicianNotesRecorded = "No physician notes attached to this visit."
    override val searchVisitHistoryHint = "Search past doctors, dates, or physician notes..."
    override val emptyVisitHistoryTitle = "No Past Medical Visits Yet"
    override val emptyVisitHistoryBody = "Completed or past appointments and their physician clinical notes will appear here automatically."
    override val patientProfileScreenTitle = "Patient Medical Profile"
    override val patientProfileScreenSubtitle = "View & edit allergies, blood type, and chronic conditions in Firestore"
    override val openBasicMedicalProfileAction = "Basic Medical Info"
    override val editBasicMedicalInfoAction = "Edit Medical Info"
    override val medicalAlertSummaryTitle = "Core Medical Alert Summary"
    override val myMedicationsTitle = "My Medications"
    override val myMedicationsSubtitle = "Daily prescribed medicines & automated dosage time reminders"
    override val addMedicationAction = "+ Add Medication"
    override val medicationNameLabel = "Medication Name"
    override val medicationNamePlaceholder = "e.g., Tamoxifen, Ondansetron, Lisinopril..."
    override val medicationDosageLabel = "Dosage"
    override val medicationDosagePlaceholder = "e.g., 20 mg, 1 tablet..."
    override val medicationFrequencyLabel = "Daily Frequency"
    override val freqOnceDaily = "Once Daily"
    override val freqTwiceDaily = "Twice Daily"
    override val freqThreeTimesDaily = "3x Daily"
    override val freqAsNeeded = "As Needed"
    override val dosageTimesLabel = "Dosage Reminder Times"
    override val addCustomDosageTimeAction = "+ Custom Time"
    override val medicationInstructionsLabel = "Instructions / Prescribing Doctor (Optional)"
    override val medicationInstructionsPlaceholder = "e.g., Take after breakfast with water..."
    override val dosageRemindersToggleLabel = "Daily Dosage Time Alerts"
    override val emptyMedicationsTitle = "No Daily Medications Added"
    override val emptyMedicationsBody = "Add your prescribed daily medications and dosage times to receive timely notifications."
    override val medicationSavedMsg = "Medication & dosage reminders saved to Firestore!"
    override val medicationDeletedMsg = "Medication removed"
    override val medicationValidationMsg = "Please enter medication name, dosage, and at least one dosage time."
    override val medicationReminderScheduledFormat = "%1\$d daily dosage alert(s) active"
    override val medicationReminderPausedLabel = "Reminders paused"
    override val testDosageAlertAction = "Test Alert"
    override val dosageAlertSentMsg = "Dosage reminder notification sent!"
    override val rolePatientUserLabel = "User / Patient"
    override val roleAdminLabel = "Admin"
    override val roleStaffEmployeeLabel = "Employee / Staff"
    override val roleDoctorLabel = "Doctor"
    override val roleConsultantLabel = "Consultant"
    override val signerRoleSelectorTitle = "Official Signer Capacity & Role"
    override val colorPrintPreviewDialogTitle = "Color Digital Print Preview"
    override val colorPrintPreviewSubtitle = "Full-color anti-tamper preview with actual date, time & privacy lock"
    override val privacyShieldTitle = "Privacy & Anti-Tampering Shield"
    override val privacyShieldBody = "Confidential medical document protected against alteration by actual timestamp, SHA-256 digest, and verified official e-signature."
    override val universalEsignConfirmationLabel = "Full Confirmation: Official Electronic Signature (User, Admin, Staff, Doctor & Consultant), Privacy & Actual Date/Time"
    override val signerFullNameInputLabel = "Signer Full Name"
    override val addHandwrittenEsignToggle = "Affix Drawn E-Signature (Optional / Emergency)"
    override val confirmAndPrintColorAction = "Confirm Signature & Print in Color"
    override val confirmEsignBeforePrintError = "Please enter signer name and confirm official electronic signature & privacy lock before printing."
    override val colorPrintConfirmedMsg = "Official e-signature confirmed! Launching color digital print..."
    override val actualDateTimeLiveLabel = "Actual Live Date & Time"
    override val globalTopBarBadge = "N.C.C.C • 2030"
    override val appearanceToggleHint = "Switch Light / Dark"
    override val roleEsignAttestationLabel = "Official Role E-Signature & Privacy Attestation Verified"
    override val settingsTitle = "App Settings"
    override val settingsSubtitle = "Appearance, language, biometric privacy vault & preferences"
    override val openSettingsAction = "Settings"
    override val settingsAppearanceSectionTitle = "Theme & Night Mode"
    override val settingsAppearanceSectionSubtitle = "Saved locally in DataStore for comfortable day & late-night clinic visits"
    override val settingsLanguageSectionTitle = "Application Language"
    override val settingsLanguageSectionSubtitle = "Switch cleanly between English and Arabic with automatic RTL support"
    override val settingsSecuritySectionTitle = "Biometric Privacy Security"
    override val settingsSecuritySectionSubtitle = "Protect Patient Profile & Medical Records using Fingerprint or Face Unlock"
    override val biometricToggleTitle = "Require Biometric / Device Unlock"
    override val biometricToggleSubtitle = "Gates Patient Profile, Visit History & Medical Records behind BiometricPrompt"
    override val biometricRelockNowAction = "Lock Medical Vault Now"
    override val biometricRelockedMsg = "Medical vault locked. Biometric authentication will be requested on access."
    override val biometricStatusReady = "Biometric / Device Credential Hardware Ready"
    override val biometricStatusNotEnrolled = "No fingerprint, face, or screen lock enrolled on this device"
    override val biometricStatusUnavailable = "Biometric hardware unavailable on this device"
    override val settingsSessionTitle = "Active Session & Signature Seal"
    override val biometricGateTitle = "Protected Medical Privacy Vault"
    override val biometricGateSubtitle = "Authenticate with Fingerprint, Face Unlock, or Device Lock to view your Patient Profile and Medical Records."
    override val biometricPromptTitle = "Unlock Medical Privacy Vault"
    override val biometricPromptSubtitle = "N.C.C.C Oncology Center Privacy Protection"
    override val biometricPromptDescription = "Verify your identity to access Patient Profile and Medical Records."
    override val biometricPromptNegativeButton = "Cancel"
    override val biometricUnlockButton = "Unlock with Biometrics"
    override val biometricLockNowBadge = "Biometric Protected"
    override val biometricUnlockedBadge = "Vault Unlocked"
    override val biometricCancelledMsg = "Authentication was not completed. Tap Unlock with Biometrics to try again."
    override val biometricFallbackContinueAction = "Continue (No Biometric Enrolled)"
    override val biometricSetupHint = "Configure a fingerprint, face unlock, or screen PIN in Android Security Settings for stronger protection."
    override val signMedicalDocumentTitle = "Digital Medical Document Signature"
    override val signMedicalDocumentAction = "Sign Document"
    override val signHealthProfileAction = "Sign Medical Profile"
    override val signedDocumentsGalleryTitle = "Signed Medical Documents (Firestore)"
    override val signedDocumentsGallerySubtitle = "Canvas-drawn PNG signatures linked to your current Firebase session"
    override val documentTitleLabel = "Document Title"
    override val documentTitlePlaceholder = "e.g., Oncology Follow-Up Consent / Treatment Plan"
    override val documentTypeLabel = "Document Category"
    override val docTypeMedicalRecord = "Medical Record"
    override val docTypePatientProfile = "Patient Profile"
    override val docTypeVisitConsent = "Visit Consent"
    override val saveSignatureToFirestoreAction = "Save Signature to Firestore"
    override val signatureSavedFirestoreMsg = "Digital signature PNG saved to Firestore for this session!"
    override val signatureDeletedFirestoreMsg = "Signed document removed from Firestore"
    override val signaturePadDocumentHint = "Draw your handwritten signature directly on the canvas below"
    override val signaturePenColorLabel = "Ink Color"
    override val signedBySessionFormat = "Signed by %1\$s • Session: %2\$s"
    override val noSignedDocumentsTitle = "No Signed Medical Documents Yet"
    override val noSignedDocumentsBody = "Tap Sign Document on any medical record or your profile to draw and save your PNG signature to Firestore."
    override val documentSignedBadge = "Signed PNG Stored"
    override val signatureDrawRequiredMsg = "Please draw your signature on the canvas before saving."
    override val printHealthRecordAction = "Color Print Record"
    override val treatmentTimelineSectionTitle = "Chronological Treatment Timeline"
    override val crossDeviceTrialTitle = "Live Cross-Device Trial & QR Access"
    override val crossDeviceTrialSubtitle = "Interactive live trial for iPhone, iPad, Mac (Safari) & Desktop; native .APK installer for Android."
    override val openLiveTrialAction = "Open Live Trial"
    override val showQrCodeAction = "QR Code"
    override val qrScanTitle = "Scan QR to Open or Download"
    override val crossDeviceCompatibilityNote = "Real NCCC-NasrCity.apk files install natively on Android. Use the local Wi-Fi HTTP link, Save to Downloads, or a verified HTTPS release URL."
    override val verifyDownloadLinkAction = "Verify Link Live"
    override val downloadLinkVerifiedFormat = "Live link verified (HTTP %1\$d • %2\$s)"
    override val downloadLinkFailedFormat = "Link unavailable (HTTP %1\$d: %2\$s)"
    override val cloudReleasePendingTitle = "Direct Real APK Download Ready (No Fake Links)"
    override val cloudReleasePendingBody = "No external cloud release URL is published yet. Use Save, Share, or the Live Wi-Fi Download Link below to download the real NCCC-NasrCity.apk binary immediately, or publish a verified HTTPS URL in the Developer Dashboard."
}

val ArabicStrings: AppStrings = object : AppStrings {
    override val clinicName = "مركز أورام مدينة نصر (N.C.C.C)"
    override val clinicTagline = "مركز أورام مدينة نصر • رعاية استشارية متخصصة"
    override val openTodayBadge = "العيادات ٩:٠٠ ص – ٣:٠٠ م • حجز مسبق ٢٤/٧"
    override val clinicHoursDetail = "العيادات الخارجية واللجان: ٩:٠٠ ص – ٣:٠٠ م  •  الحجز المسبق الإلكتروني: ٢٤ ساعة"
    override val clinicAddress = "مركز أورام مدينة نصر (N.C.C.C)، مدينة نصر، القاهرة"
    override val navHome = "الرئيسية"
    override val navDoctors = "الأطباء"
    override val navAppointments = "المواعيد"
    override val navRecords = "السجلات"
    override val navProfile = "ملفي الطبي"
    override val signInTitle = "مرحباً بك في مركز أورام مدينة نصر (N.C.C.C)"
    override val signInSubtitle = "احجز مواعيدك مع أفضل الأطباء، وأدر بطاقتك الصحية ومؤشراتك الحيوية بأمان في مكان واحد."
    override val signInWithGoogle = "تسجيل الدخول بحساب Google"
    override val loginTab = "تسجيل الدخول"
    override val registerTab = "حساب جديد"
    override val registerTitle = "تسجيل مريض جديد"
    override val registerSubtitle = "أنشئ بطاقتك الصحية واربطها بأمان مع حساب Google الخاص بك."
    override val registerWithGoogle = "إنشاء حساب عبر Google"
    override val registerNameRequired = "يرجى إدخال الاسم الكامل لإتمام تسجيل الملف الطبي."
    override val registrationSecurityNote = "ملفك محمي عبر مصادقة Firebase وقواعد أمان مخصصة لحسابك فقط."
    override val signInBenefit1 = "حجز فوري مع نخبة من الأطباء الاستشاريين"
    override val signInBenefit2 = "زيارات حضورية داخل العيادة أو استشارة مرئية"
    override val signInBenefit3 = "ملف طبي ومؤشرات حيوية متزامنة سحابياً"
    override val signOut = "تسجيل الخروج"
    override val welcomeGreeting = "كيف تشعر اليوم؟"
    override val quickBookVisit = "حجز موعد"
    override val quickFindDoctor = "الأطباء"
    override val quickMyVisits = "مواعيدي"
    override val quickHealthCard = "البطاقة الصحية"
    override val upcomingAppointment = "موعدك القادم"
    override val noUpcomingTitle = "لا توجد مواعيد قادمة حالياً"
    override val noUpcomingBody = "اختر القسم الطبي أو الطبيب المناسب لحجز استشارتك بسهولة."
    override val bookNow = "احجز الآن"
    override val departmentsTitle = "الأقسام الطبية"
    override val seeAll = "عرض الكل"
    override val featuredDoctorsTitle = "نخبة الأطباء"
    override val clinicInfoTitle = "ساعات العمل والعنوان"
    override val searchDoctorsHint = "ابحث عن طبيب بالاسم أو التخصص..."
    override val allSpecialties = "الكل"
    override val yearsExp = "سنة خبرة"
    override val nextAvailable = "أقرب موعد"
    override val consultationFee = "الكشف"
    override val bookVisitAction = "حجز موعد"
    override val languagesLabel = "اللغات"
    override val aboutDoctor = "نبذة عن الطبيب"
    override val bookAppointmentTitle = "حجز موعد جديد"
    override val rescheduleAppointmentTitle = "تعديل الموعد"
    override val visitModeLabel = "نوع الاستشارة"
    override val inClinicLabel = "زيارة في العيادة"
    override val videoConsultLabel = "استشارة مرئية"
    override val selectDateLabel = "اختر التاريخ"
    override val selectTimeLabel = "المواعيد المتاحة"
    override val pickDateAction = "اختر من التقويم"
    override val pickTimeAction = "توقيت مخصص"
    override val selectDoctorLabel = "الطبيب المختص"
    override val selectedDateTimeSummary = "التاريخ والوقت المحددان"
    override val confirmText = "تأكيد"
    override val reasonLabel = "سبب الزيارة"
    override val reasonPlaceholder = "مثال: فحص دوري، متابعة، أعراض جديدة..."
    override val notesLabel = "ملاحظات إضافية (اختياري)"
    override val notesPlaceholder = "أعراض أو أدوية حالية..."
    override val confirmBooking = "تأكيد الحجز"
    override val saveChanges = "حفظ التعديلات"
    override val cancel = "إلغاء"
    override val upcomingTab = "القادمة"
    override val completedTab = "المكتملة"
    override val cancelledTab = "الملغاة"
    override val statusConfirmed = "مؤكد"
    override val statusCompleted = "مكتمل"
    override val statusCancelled = "ملغي"
    override val rescheduleAction = "تعديل الموعد"
    override val markCompletedAction = "إتمام"
    override val cancelVisitAction = "إلغاء الموعد"
    override val deleteRecordAction = "حذف"
    override val cancelConfirmTitle = "إلغاء الموعد؟"
    override val cancelConfirmBody = "سيتم تغيير حالة الموعد إلى ملغي، ويمكنك حجز موعد جديد في أي وقت."
    override val emptyAppointmentsTitle = "لا توجد مواعيد في هذا القسم"
    override val emptyAppointmentsBody = "ستظهر هنا مواعيدك القادمة والمكتملة والملغاة فور حجزها."
    override val patientHealthCardTitle = "البطاقة الصحية للمريض"
    override val editHealthCard = "تعديل البطاقة"
    override val fullNameLabel = "الاسم الكامل"
    override val phoneLabel = "رقم الهاتف"
    override val ageLabel = "العمر"
    override val bloodTypeLabel = "فصيلة الدم"
    override val allergiesLabel = "الحساسية المعروفة"
    override val conditionsLabel = "الأمراض المزمنة"
    override val emergencyContactLabel = "جهة اتصال الطوارئ"
    override val insuranceLabel = "شركة التأمين الصحي"
    override val vitalsTrackerTitle = "سجل المؤشرات الحيوية"
    override val logVitalsAction = "تسجيل قياس"
    override val bloodPressureLabel = "ضغط الدم"
    override val systolicLabel = "الانقباضي (mmHg)"
    override val diastolicLabel = "الانبساطي (mmHg)"
    override val heartRateLabel = "نبض القلب (bpm)"
    override val weightLabel = "الوزن (كجم)"
    override val glucoseLabel = "سكر الدم (mg/dL)"
    override val noVitalsYet = "لم يتم تسجيل قراءات بعد. اضغط تسجيل قياس لإضافة أحدث فحص."
    override val languageSettingTitle = "لغة التطبيق"
    override val loadingText = "جاري مزامنة بيانات العيادة..."
    override val retryText = "إعادة المحاولة"
    override val bookingSuccessMsg = "تم تأكيد حجز الموعد بنجاح!"
    override val rescheduleSuccessMsg = "تم تحديث الموعد بنجاح!"
    override val profileSavedMsg = "تم حفظ البطاقة الصحية!"
    override val vitalsSavedMsg = "تم تسجيل المؤشرات الحيوية!"
    override val quickReasons = listOf("فحص دوري", "متابعة طبية", "أعراض جديدة", "تجديد وصفة")
    override val healthRecordsTitle = "السجلات الطبية السابقة"
    override val healthRecordsSubtitle = "تواريخ الزيارات والتشخيص وملاحظات العلاج"
    override val searchRecordsHint = "ابحث بالتشخيص أو الطبيب أو العلاج..."
    override val addHealthRecordAction = "إضافة سجل"
    override val newHealthRecordTitle = "إضافة سجل طبي جديد"
    override val editHealthRecordTitle = "تعديل السجل الطبي"
    override val visitDateLabel = "تاريخ الزيارة"
    override val doctorNameLabel = "الطبيب المعالج"
    override val specialtyLabel = "التخصص الطبي"
    override val diagnosisLabel = "التشخيص الطبي"
    override val diagnosisPlaceholder = "مثال: ارتفاع ضغط دم بسيط، حساسية موسمية..."
    override val treatmentNotesLabel = "ملاحظات وخطة العلاج"
    override val treatmentNotesPlaceholder = "خطة العلاج والإجراءات الطبية والنصائح..."
    override val medicationsLabel = "الأدوية الموصوفة (اختياري)"
    override val medicationsPlaceholder = "مثال: أموكسيسيلين 500 مجم مرتين يومياً..."
    override val followUpDateLabel = "موعد المتابعة (اختياري)"
    override val emptyRecordsTitle = "لا توجد سجلات طبية سابقة بعد"
    override val emptyRecordsBody = "ستظهر هنا تواريخ الزيارات والتشخيصات وملاحظات العلاج المحفوظة بأمان في حسابك."
    override val recordSavedMsg = "تم حفظ السجل الطبي بنجاح!"
    override val recordUpdatedMsg = "تم تحديث السجل الطبي بنجاح!"
    override val recordDeletedMsg = "تم حذف السجل الطبي"
    override val totalRecordsLabel = "إجمالي السجلات"
    override val latestVisitLabel = "أحدث زيارة"
    override val viewDetailsHint = "اضغط لعرض كامل تفاصيل العلاج"
    override val editAction = "تعديل"
    override val saveRecordAction = "حفظ السجل"
    override val recordValidationMsg = "يرجى إدخال تاريخ الزيارة والطبيب والتشخيص وملاحظات العلاج."
    override val emailLabel = "البريد الإلكتروني"
    override val nationalIdLabel = "رقم البطاقة الشخصية"
    override val personalPhotoLabel = "الصورة الشخصية"
    override val idPhotoLabel = "صورة البطاقة الشخصية"
    override val pickPhotoAction = "رفع صورة"
    override val changePhotoAction = "تغيير"
    override val photoAttachedBadge = "تم الرفع"
    override val mandatoryLoginTitle = "تسجيل الدخول الإلزامي للمريض"
    override val mandatoryLoginSubtitle = "أكمل بيانات الهوية المطلوبة وسجّل الدخول بحساب Google للوصول إلى الحجوزات والسجلات الطبية."
    override val mandatoryFieldsValidationMsg = "يرجى إدخال الاسم الكامل ورقم الهاتف والبريد الإلكتروني والرقم القومي والصورة الشخصية الحية وصورتي البطاقة (الوجه والخلف)."
    override val quickExistingSignInAction = "مسجّل مسبقاً؟ دخول سريع بحساب Google"
    override val bookAppointmentScreenTitle = "حجز موعد جديد"
    override val stepDepartmentTitle = "١. اختر القسم الطبي"
    override val stepDoctorTitle = "٢. اختر الطبيب المختص"
    override val stepDateTimeTitle = "٣. حدد التاريخ والوقت"
    override val stepDetailsConfirmTitle = "٤. تفاصيل الزيارة والتأكيد"
    override val bookingSummaryTitle = "ملخص الموعد"
    override val confirmAndSaveBooking = "تأكيد وحفظ الموعد"
    override val healthProfileTitle = "الملف الصحي للمريض"
    override val healthProfileSubtitle = "فصيلة الدم والحساسية والأمراض المزمنة وبيانات الطوارئ"
    override val updateHealthProfileAction = "تحديث البيانات"
    override val openHealthProfileAction = "عرض وتحديث الملف الصحي"
    override val medicalSummaryTitle = "الملخص الطبي والسريري"
    override val personalIdentityTitle = "البيانات الشخصية والتواصل"
    override val emergencyInsuranceTitle = "الطوارئ والتأمين الصحي"
    override val noAllergiesRecorded = "لا توجد حساسية مسجلة"
    override val noConditionsRecorded = "لا توجد أمراض مزمنة مسجلة"
    override val commonAllergiesSuggestions = listOf("البنسلين", "السلفا", "الفول السوداني", "اللاتكس", "الأسبرين", "حبوب اللقاح")
    override val commonConditionsSuggestions = listOf("ارتفاع ضغط الدم", "السكري النوع الثاني", "الربو", "الغدة الدرقية", "ارتفاع الكوليسترول", "الصداع النصفي")
    override val quickSuggestionsHint = "اضغط لإضافة أو إزالة الحالات الشائعة"
    override val saveHealthProfileAction = "حفظ الملف الصحي"
    override val healthProfileUpdatedMsg = "تم حفظ الملف الصحي للمريض بنجاح!"
    override val healthProfileValidationMsg = "يرجى إدخال الاسم الكامل وعمر صحيح بين 0 و 130."
    override val lastSyncedLabel = "متزامن مع السحابة"
    override val idFrontPhotoLabel = "البطاقة (الوجه الأمامي)"
    override val idBackPhotoLabel = "البطاقة (الوجه الخلفي)"
    override val liveCameraAction = "التقاط صورة حية"
    override val retakeLivePhotoAction = "إعادة الالتقاط"
    override val liveVerifiedBadge = "تم التحقق بالكاميرا الحية"
    override val liveCameraTitle = "التحقق الحي ضد البوتات"
    override val liveCameraSubtitle = "لا يُسمح برفع صور من المعرض. التقط صورة حية بالكاميرا مع التحقق من وجود شخص حقيقي."
    override val cameraPermissionRequired = "يلزم منح إذن الكاميرا لالتقاط صورة شخصية حية والتحقق من الهوية."
    override val grantCameraPermission = "السماح باستخدام الكاميرا"
    override val livenessScanningPrompt = "وجّه وجهك داخل الإطار البيضاوي..."
    override val livenessActionPrompt = "تم رصد الوجه! ارمش أو ابتسم أو حرّك رأسك قليلاً للتحقق."
    override val livenessPassedPrompt = "تم التحقق البشري بنجاح! يمكنك الآن التقاط الصورة."
    override val livenessAntiBotNote = "التحقق الفوري من الوجه والحركة بالذكاء الاصطناعي مفعل"
    override val captureLivePhotoAction = "التقاط الصورة الموثّقة"
    override val mandatoryFieldsUpdatedValidationMsg = "يرجى استكمال الاسم والهاتف والبريد الإلكتروني والرقم القومي والصورة الشخصية الحية وصورتي البطاقة (الأمام والخلف)."
    override val browseDepartmentsTitle = "الأقسام الطبية والأطباء"
    override val calendarBookingSectionTitle = "تقويم حجز المواعيد"
    override val specialistsCountLabel = "أطباء"
    override val selectedDoctorLabel = "الطبيب المختار"
    override val dayOfWeekHeaders = listOf("أح", "إث", "ثل", "أر", "خم", "جم", "سب")
    override val doctorsEmptyTitle = "لم يتم العثور على أطباء مطابقين"
    override val doctorsEmptyBody = "جرّب البحث باسم طبيب أو تخصص آخر، أو قم بإعادة ضبط الفلاتر."
    override val clearFiltersAction = "مسح البحث والفلاتر"
    override val matchingDoctorsLabel = "أطباء"
    override val clearSearchContentDesc = "مسح البحث"
    override val clinicAbbreviation = "N.C.C.C"
    override val dailyLimitBadge = "حد 20 يومياً • ترحيل تلقائي"
    override val dailyQuotaInfoFormat = "السعة اليومية للطبيب في %1\$s: %2\$d / 20 محجوز"
    override val dailyQuotaFullWarningFormat = "اكتمل الحد اليومي (20/20) في %1\$s. سيتم ترحيل الحجز تلقائياً إلى أقرب موعد متاح (%2\$s)."
    override val carryoverBookingMsgFormat = "تم بلوغ حد 20 كشفاً يومياً. تم ترحيل الموعد تلقائياً إلى %1\$s (دور #%2\$d/20)."
    override val confirmedWithQueueMsgFormat = "تم تأكيد الموعد في %1\$s (الدور #%2\$d/20)."
    override val carriedOverFromFormat = "تم الترحيل من %1\$s"
    override val queueSlotFormat = "الدور #%1\$d / 20"
    override val myAppointmentsTitle = "زياراتي ومواعيدي"
    override val firestoreSyncBadge = "متزامن مع Firestore"
    override val pastTab = "السابقة"
    override val allPastFilter = "كل السابقة"
    override val pastDueBadge = "موعد فائت"
    override val bookFollowUpAction = "حجز جديد"
    override val emptyUpcomingAppointmentsTitle = "لا توجد مواعيد قادمة"
    override val emptyUpcomingAppointmentsBody = "احجز موعدك في مركز أورام مدينة نصر (N.C.C.C) — بحد أقصى 20 كشفاً يومياً لكل طبيب."
    override val emptyPastAppointmentsTitle = "لا توجد مواعيد سابقة بعد"
    override val emptyPastAppointmentsBody = "ستظهر هنا المواعيد المكتملة والملغاة وذات التواريخ السابقة من Firestore."
    override val oncologyServicesTitle = "خدمات مركز الأورام التخصصي"
    override val oncologyServicesSubtitle = "العلاج الكيماوي والإشعاعي والمناعي وجراحة الأورام"
    override val viewAllServicesAction = "عرض الـ ٦ خدمات"
    override val bookServiceConsultAction = "احجز استشارة"
    override val serviceProtocolsLabel = "البروتوكولات والخدمات المشمولة"
    override val developerDashboardTitle = "لوحة تحكم المطورين"
    override val developerDashboardSubtitle = "مراجعة طلبات الأعضاء الجدد وصور الهوية الوطنية"
    override val membershipStatusTitle = "حالة اعتماد العضوية"
    override val statusPending = "قيد المراجعة"
    override val statusApproved = "عضو معتمد"
    override val statusRejected = "يرجى التحديث"
    override val pendingApprovalCountFormat = "%1\$d طلبات قيد المراجعة"
    override val approveRequestAction = "قبول العضو"
    override val rejectRequestAction = "رفض الطلب"
    override val reviewNoteLabel = "ملاحظات المراجع (اختياري)"
    override val reviewNotePlaceholder = "مثال: تم التحقق من الهوية الوطنية والصورة الحية..."
    override val requestApprovedMsg = "تم قبول طلب العضو وتوثيقه بنجاح!"
    override val requestRejectedMsg = "تم رفض الطلب وإشعار العضو بالتحديث."
    override val requestSubmittedMsg = "تم إرسال بياناتك وصور الهوية للمراجعة في لوحة المطورين!"
    override val submitVerificationAction = "إرسال الهوية للمراجعة"
    override val resubmitVerificationAction = "تحديث وإعادة الإرسال"
    override val reviewerAccessRestrictedTitle = "صلاحيات مراجعة المطورين"
    override val reviewerAccessRestrictedBody = "عرض ومراجعة جميع طلبات الأعضاء الجدد مقيد بقواعد أمان Firestore لحسابات المطورين المعتمدة (emad.abrahem3377@gmail.com أو صلاحيات adminRoles)."
    override val tapPhotoToInspectHint = "اضغط على أي صورة للتكبير والفحص"
    override val idVerificationPhotosTitle = "الصورة الحية وصور البطاقة الشخصية"
    override val reviewedByLabel = "تمت المراجعة بواسطة"
    override val emptyQueueTitle = "لا توجد طلبات في هذا التصنيف"
    override val emptyQueueBody = "ستظهر هنا طلبات تسجيل الأعضاء الجدد مع صور الهوية الوطنية فور إرسالها."
    override val authProviderNotice = "تسجيل دخول مؤمّن عبر Firebase Authentication (حساب Google). لتفعيل الدخول بالبريد وكلمة المرور يرجى تفعيل مزوّد Email/Password من لوحة تحكم Firebase."
    override val availableOncologistsTitle = "أطباء الأورام المتاحون"
    override val availableOncologistsSubtitle = "استشاريو مركز أورام مدينة نصر • حد 20 كشفاً يومياً"
    override val oncologistsDailyLimitBannerTitle = "الحد اليومي: 20 موعداً لكل طبيب أورام"
    override val oncologistsDailyLimitBannerBody = "تظهر السعة الفورية من Firestore لكل استشاري أدناه، وعند اكتمال 20 كشفاً يتم الترحيل تلقائياً لأقرب يوم متاح."
    override val slotsRemainingFormat = "متبقي %1\$d من 20"
    override val dailyFullCarryoverChip = "مكتمل 20/20 • ترحيل تلقائي"
    override val openOncologistsAction = "أطباء الأورام"
    override val outpatientClinicsTitle = "العيادات الخارجية (٨ عيادات)"
    override val outpatientClinicsSubtitle = "٩:٠٠ ص – ٣:٠٠ م • ٢٥ أساسي + ٥ طوارئ يومياً"
    override val outpatientPolicyTitle = "٨ عيادات خارجية • من ٩:٠٠ ص إلى ٣:٠٠ م • ٢٥ أساسي + ٥ طوارئ"
    override val outpatientPolicyBody = "تعمل جميع العيادات الخارجية الـ ٨ يومياً من الساعة ٩:٠٠ صباحاً حتى ٣:٠٠ مساءً، وتستوعب ٢٥ حجزاً أساسياً و٥ طوارئ بعد التوقيع الإلكتروني للطبيب عبر التطبيق أو الويب سايت."
    override val openOutpatientClinicsAction = "العيادات الخارجية"
    override val regularTierLabel = "حجز أساسي (٢٥/يوم)"
    override val emergencyTierLabel = "حجز طوارئ (٥/يوم • توقيع طبيب)"
    override val regularSlotsFormat = "الأساسي: %1\$d / 25 محجوز"
    override val emergencySlotsFormat = "الطوارئ: %1\$d / 5 محجوز"
    override val bookRegularClinicAction = "حجز أساسي"
    override val bookEmergencyClinicAction = "حجز طوارئ + توقيع"
    override val outpatientClinicsTab = "الـ ٨ عيادات"
    override val myOutpatientBookingsTab = "حجوزاتي"
    override val doctorSignaturePortalTab = "توقيع الطبيب"
    override val pendingDoctorSignatureBadge = "بانتظار التوقيع الإلكتروني للطبيب"
    override val doctorSignedApprovedBadge = "معتمد بتوقيع الطبيب المعالج"
    override val rejectedBadge = "مرفوض من الطبيب"
    override val emergencyJustificationLabel = "سبب الزيارة / حالة الطوارئ"
    override val emergencyJustificationPlaceholder = "اكتب الأعراض أو توصية الطبيب المعالج..."
    override val signaturePadTitle = "التوقيع الإلكتروني للدكتور المعالج"
    override val signaturePadHint = "ارسم التوقيع الإلكتروني في اللوحة أدناه لاعتماد الحجز"
    override val clearSignatureAction = "مسح التوقيع"
    override val signAndApproveAction = "توقيع واعتماد الحجز"
    override val rejectEmergencyAction = "رفض"
    override val signerNameLabel = "اسم الدكتور المعالج"
    override val licenseIdLabel = "رقم قيد النقابة / الترخيص"
    override val approvalChannelLabel = "قناة الاعتماد الإلكتروني"
    override val channelAppLabel = "عبر التطبيق"
    override val channelWebLabel = "بوابة الويب سايت"
    override val webPortalLinkTitle = "رابط التوقيع عبر الويب سايت"
    override val copyWebLinkAction = "نسخ رابط الويب سايت"
    override val webLinkCopiedMsg = "تم نسخ رابط التوقيع عبر الويب سايت والمتزامن مع Firestore!"
    override val signatureRequiredMsg = "يرجى إدخال اسم الدكتور ورسم التوقيع الإلكتروني أولاً."
    override val clinicSignedSuccessMsg = "تم اعتماد الحجز بالتوقيع الإلكتروني للدكتور بنجاح!"
    override val clinicBookingSuccessMsg = "تم تأكيد حجز العيادة الخارجية بنجاح!"
    override val clinicEmergencySubmittedMsg = "تم حجز دور الطوارئ (#%1\$d/5) وإرساله لتوقيع الدكتور الإلكتروني!"
    override val emptyOutpatientBookingsTitle = "لا توجد حجوزات عيادات خارجية بعد"
    override val emptyOutpatientBookingsBody = "اختر إحدى العيادات الخارجية الـ ٨ لحجز موعد أساسي (٢٥/يوم) أو حجز طوارئ (٥/يوم)."
    override val physicianPortalRestrictedTitle = "صلاحية التوقيع الإلكتروني للأطباء"
    override val physicianPortalRestrictedBody = "توقيع واعتماد حجوزات الطوارئ مقيد بقواعد أمان Firestore للأطباء المعالجين المعتمدين (/doctorRoles أو /adminRoles) عبر التطبيق أو الويب سايت."
    override val medicalCommitteeTitle = "لجان الأطباء الاستشاريين"
    override val medicalCommitteeSubtitle = "اختيار اللجنة من السيرة الذاتية • ١٠ حالات يومياً حسب الخطورة"
    override val openMedicalCommitteeAction = "اللجان الطبية"
    override val committeePolicyTitle = "قسم الحالات المرضية ولجان الاستشاريين • ١٠ حالات يومياً"
    override val committeePolicyBody = "تُعرض الحالات على لجنة أطباء استشاريين متخصصة في كل قسم مع الاطلاع على السيرة الذاتية لكل استشاري لاختيار اللجنة، بحد أقصى ١٠ حالات يومياً مرتبة حسب درجة وخطورة الحالة الصحية للمريض."
    override val committeesCvTab = "اللجان والسيرة الذاتية"
    override val myCommitteeCasesTab = "حالاتي"
    override val committeePriorityQueueTab = "ترتيب الخطورة"
    override val viewCommitteeCvAction = "السيرة الذاتية للجنة"
    override val selectFromCvAndScheduleAction = "اختيار اللجنة وتحديد الموعد"
    override val committeeCvSheetTitle = "السيرة الذاتية للجنة الأطباء الاستشاريين"
    override val committeeMembersCvTitle = "أعضاء اللجنة الاستشارية والسيرة الذاتية"
    override val publicationsCountFormat = "%1\$d بحث منشور"
    override val casesReviewedFormat = "+%1\$d حالة تمت مناقشتها"
    override val meetingDaysLabel = "أيام انعقاد اللجنة"
    override val sessionHoursLabel = "مواعيد اللجنة"
    override val committeeCasesMeterFormat = "الحالات: %1\$d / 10 محجوزة"
    override val severityLevelLabel = "درجة وخطورة الحالة الصحية للمريض (ترتيب الأولوية)"
    override val severityCriticalLabel = "حرجة وعاجلة (أولوية #١)"
    override val severityHighLabel = "خطورة عالية (أولوية #٢)"
    override val severityModerateLabel = "متوسطة الخطورة (أولوية #٣)"
    override val severityStableLabel = "مستقرة / متابعة (#٤)"
    override val priorityRankFormat = "أولوية #%1\$d"
    override val diagnosisSummaryLabel = "ملخص الحالة المرضية والتشخيص"
    override val diagnosisSummaryPlaceholder = "اكتب تفاصيل التشخيص والأعراض المطلوب عرضها على اللجنة..."
    override val clinicalStageLabel = "المرحلة السريرية (اختياري)"
    override val clinicalStagePlaceholder = "مثال: المرحلة الثالثة، ما بعد الجراحة..."
    override val pathologyNotesLabel = "نتائج الباثولوجي والأشعة (اختياري)"
    override val pathologyNotesPlaceholder = "نتائج الخزعة أو الأشعة المقطعية والتحاليل..."
    override val submitCommitteeCaseAction = "حجز وعرض الحالة على اللجنة"
    override val committeeBookedMsgFormat = "تم حجز الحالة #%1\$d من ١٠ للعرض على اللجنة بتاريخ %2\$s!"
    override val emptyCommitteeCasesTitle = "لا توجد حالات محجوزة للجان بعد"
    override val emptyCommitteeCasesBody = "اطّلع على السيرة الذاتية لأي لجنة استشارية واختر اللجنة لتحديد الموعد (١٠ حالات يومياً مرتبة حسب الخطورة)."
    override val statusScheduled = "مجدولة للجنة"
    override val statusReviewed = "تمت التوصية"
    override val statusEscalated = "تصعيد عاجل"
    override val reviewCommitteeCaseAction = "قرار اللجنة والأولوية"
    override val committeeDecisionLabel = "قرار اللجنة الاستشارية وخطة العلاج"
    override val committeeReviewedMsg = "تم حفظ قرار اللجنة الاستشارية بنجاح!"
    override val committeeReviewerRestrictedTitle = "جدول فرز الحالات للجنة الاستشارية"
    override val committeeReviewerRestrictedBody = "عرض وترتيب حالات جميع المرضى وتحديث قرارات اللجنة مقيد بقواعد أمان Firestore للاستشاريين المعتمدين (/doctorRoles أو /adminRoles)."
    override val apkShareCardTitle = "تحميل ومشاركة APK حقيقي وآمن"
    override val apkShareCardSubtitle = "ملف APK موثّق وموقّع رقمياً • مشاركة فورية أو حفظ أو رابط Wi-Fi مباشر"
    override val apkFileSizeLabel = "حجم الملف"
    override val apkVersionLabel = "الإصدار"
    override val apkSha256Label = "بصمة SHA-256"
    override val apkShareNowAction = "مشاركة APK حقيقي"
    override val apkSaveToDownloadsAction = "حفظ ملف .APK"
    override val apkStartWifiLinkAction = "إنشاء رابط تحميل مباشر"
    override val apkStopWifiLinkAction = "إيقاف الرابط"
    override val apkWifiLinkActiveLabel = "رابط تحميل APK المباشر عبر Wi-Fi"
    override val apkCopyLinkAction = "نسخ الرابط"
    override val apkLinkCopiedMsg = "تم نسخ رابط تحميل APK الحقيقي بنجاح!"
    override val apkSavedSuccessMsg = "تم حفظ ملف NCCC-NasrCity.apk الحقيقي على جهازك!"
    override val apkExportErrorMsg = "تعذر تصدير ملف APK من الحزمة المثبتة."
    override val apkCloudReleaseTitle = "رابط التحميل السحابي الموثّق (HTTPS)"
    override val apkCloudDownloadAction = "تنزيل APK الرسمي"
    override val apkPublishReleaseTitle = "للمطورين: نشر رابط APK سحابي موثّق (HTTPS)"
    override val apkReleaseUrlLabel = "رابط تحميل APK المباشر (https://)"
    override val apkReleaseUrlPlaceholder = "https://your-verified-domain.com/NCCC-NasrCity.apk"
    override val apkReleaseNotesLabel = "ملاحظات الإصدار (اختياري)"
    override val apkPublishReleaseAction = "نشر رابط APK الموثّق"
    override val apkReleasePublishedMsg = "تم نشر رابط تحميل APK الموثّق لجميع المستخدمين!"
    override val apkHttpsValidationMsg = "يرجى إدخال رابط يبدأ بـ https:// صحيح."
    override val allDepartmentsOption = "كل الأقسام (١١ طبيب)"
    override val preBookAction = "حجز مسبق"
    override val preBookAllDoctorsTitle = "الحجز المسبق لكافة الأطباء (١١ طبيباً)"
    override val preBookAllDoctorsSubtitle = "إمكانية الحجز المسبق لجميع أطباء المركز • ٢٠ كشفاً يومياً مع الترحيل التلقائي"
    override val outpatientSectionHomeTitle = "قسم العيادات الخارجية للمركز الطبي (٨ عيادات)"
    override val outpatientSectionHomeSubtitle = "٩:٠٠ ص – ٣:٠٠ م • ٢٥ حجز أساسي + ٥ طوارئ بتوقيع الدكتور"
    override val viewAll8ClinicsAction = "عرض الـ ٨ عيادات"
    override val clinicNumberShortFormat = "عيادة #%1\$d"
    override val advanceBookingWindowHint = "الحجز المسبق متاح مقدماً حتى ٦٠ يوماً • تزامن فوري مع كافة الأطباء"
    override val bookingCategoryAll = "كل الحجوزات"
    override val bookingCategoryDoctors = "الأطباء"
    override val bookingCategoryOutpatient = "العيادات الخارجية"
    override val bookingCategoryCommittee = "اللجان الطبية"
    override val outpatientVisitBadge = "عيادة خارجية"
    override val committeeVisitBadge = "لجنة طبية"
    override val doctorVisitBadge = "كشف طبيب"
    override val viewInOutpatientPortalAction = "إدارة في بوابة العيادات"
    override val viewInCommitteePortalAction = "إدارة في بوابة اللجان"
    override val totalCoordinatedVisitsFormat = "%1\$d حجوزات منسقة ومتزامنة"
    override val selectTimeSlotHint = "التقويم"
    override val myProfileTitle = "ملفي الشخصي"
    override val profileUpcomingSummaryTitle = "ملخص المواعيد القادمة"
    override val profileUpcomingCountFormat = "%1\$d مواعيد قادمة مجدولة"
    override val profileMedicalHistoryTitle = "ملخص التاريخ الطبي"
    override val profileMedicalHistoryCountFormat = "%1\$d سجل طبي موثق"
    override val profileContactDetailsTitle = "بيانات التواصل والهوية"
    override val viewAllVisitsAction = "عرض كل المواعيد"
    override val manageRecordsAction = "فتح السجل الكامل"
    override val exportPdfTitle = "تصدير السجل الطبي والمواعيد PDF"
    override val exportPdfSubtitle = "إنشاء ملف PDF محلي يتضمن بياناتك الصحية وسجلات التشخيص وتاريخ الزيارات"
    override val savePdfLocallyAction = "حفظ PDF"
    override val sharePdfAction = "مشاركة PDF"
    override val pdfSavedSuccessMsg = "تم حفظ ملف PDF للتقرير الطبي وسجل الزيارات بنجاح!"
    override val pdfExportErrorMsg = "تعذر إنشاء ملف التقرير الطبي PDF."
    override val fcmRemindersTitle = "تنبيهات المواعيد قبل ساعة (FCM)"
    override val fcmRemindersSubtitle = "استقبال إشعارات Firebase Cloud Messaging مع جدولة تلقائية على الجهاز قبل كل موعد بـ ٦٠ دقيقة"
    override val fcmScheduledCountFormat = "%1\$d تنبيهات مجدولة قبل الموعد بساعة"
    override val grantNotificationsAction = "تفعيل الإشعارات"
    override val sendTestReminderAction = "تجربة الإشعار"
    override val remindersEnabledMsg = "تم تفعيل تنبيهات المواعيد قبل ساعة بنجاح!"
    override val remindersPausedMsg = "تم إيقاف تنبيهات المواعيد مؤقتاً."
    override val notificationPermissionDeniedMsg = "تم رفض إذن الإشعارات؛ يرجى تفعيله من الإعدادات لاستلام التنبيهات."
    override val fcmTokenCopiedMsg = "تم نسخ رمز جهاز FCM بنجاح!"
    override val testReminderNotifTitle = "تذكير: موعدك خلال ساعة • N.C.C.C"
    override val testReminderNotifBody = "إشعار تجريبي للتذكير قبل الموعد بساعة من مركز أورام مدينة نصر."
    override val testReminderSentMsg = "تم إرسال إشعار تذكيري تجريبي!"
    override val analyticsCardTitle = "ساعات الذروة وتوافر الأطباء بالأقسام"
    override val analyticsCardSubtitle = "رسم بياني تفاعلي • ذروة ساعات الحجز واتجاهات توافر الأطباء عبر الأقسام"
    override val analyticsPeakHoursTab = "ساعات الذروة"
    override val analyticsAvailabilityTab = "توافر الأقسام"
    override val analyticsOutpatientWindowTag = "ساعات العيادات (٩ ص – ٣ م)"
    override val analyticsExtendedConsultTag = "فترة الاستشارات المسائية"
    override val analyticsSlotDensityFormat = "مؤشر الكثافة: %1\$d"
    override val analyticsAvailabilityRatioFormat = "%1\$d%% متاح (%2\$d/%3\$d)"
    override val themeSettingTitle = "المظهر والوضع الليلي"
    override val themeSystemLabel = "تلقائي"
    override val themeLightLabel = "نهاري"
    override val themeDarkLabel = "ليلي"
    override val officialSignatureSealTitle = "التوقيع الإلكتروني الرسمي وختم منع التلاعب"
    override val officialSignerName = "AboYoussefJokerEgypt 7.7 • Alpha DataPulse Egypt"
    override val tamperProofStampLabel = "طابع التاريخ والوقت الفعلي + بصمة SHA-256"
    override val officialSignatureNotice = "جميع المستندات والحجوزات والشاشات والمطبوعات الرقمية الملونة موثّقة بالتوقيع الإلكتروني الرسمي باسم المطور والمؤسس مع الوقت والتاريخ الفعلي لمنع أي تلاعب."
    override val patientEsignSectionTitle = "التوقيع الإلكتروني للمريض / للحجز"
    override val patientEsignOptionalHint = "اختياري لمن يرغب في التوقيع الإلكتروني على المستند أو الحجز."
    override val patientEsignEmergencyRequiredHint = "إلزامي في حالات الطوارئ القصوى والحالات الحرجة مع التوقيع الإلكتروني الرسمي."
    override val patientEsignToggleLabel = "أرغب في التوقيع الإلكتروني على الحجز"
    override val patientEsignMissingError = "التوقيع الإلكتروني مطلوب في حالات الطوارئ القصوى مع التوقيع الإلكتروني الرسمي."
    override val patientEsignSignedBadge = "موقّع إلكترونياً"
    override val printColorPreviewAction = "معاينة وطباعة رقمية ملونة"
    override val printAppointmentAction = "طباعة"
    override val printClinicPassAction = "طباعة التصريح"
    override val printCommitteeCaseAction = "طباعة الحالة"
    override val printServicesGuideAction = "طباعة دليل الخدمات ملون"
    override val printStartedMsg = "جارٍ فتح المعاينة قبل الطباعة الرقمية الملونة..."
    override val printUnavailableMsg = "خدمة الطباعة غير متاحة على هذا الجهاز."
    override val myVisitsSubtitle = "مواعيد الزيارات المنسقة والعيادات الخارجية ولجان الأورام المحدثة لحظياً"
    override val dailyQuotaEnforcedBadge = "سعة ٢٠ حجزاً يومياً محددة عبر Firestore"
    override val addMedicalRecordAction = "+ إضافة سجل طبي"
    override val allVisitsFilter = "جميع الحالات"
    override val upcomingStatusFilter = "قادمة ومؤكدة"
    override val completedStatusFilter = "مكتملة"
    override val cancelledStatusFilter = "ملغاة"
    override val qrBarcodeServiceTitle = "تصريح الباركود والـ QR المشفر لعدم التلاعب"
    override val qrBarcodeServiceSubtitle = "مختوم تشفيرياً بالوقت والتاريخ الفعلي وبصمة رقمية مانعة لأي تلاعب بالمستندات"
    override val viewQrPassAction = "باركود QR"
    override val allVisitsMasterQrAction = "باركود الحجوزات الشامل (QR)"
    override val patientDigitalQrCardTitle = "بطاقة الهوية الطبية المشفرة (QR)"
    override val qrTamperProofVerifiedBadge = "معتمد رقمياً ومحمي ضد التلاعب"
    override val qrScanToVerifyHint = "امسح الباركود بكاميرا أي هاتف أو قارئ باركود للتحقق الفوري من صحة المستند"
    override val publishAndShareQrAction = "نشر ومشاركة الشهادة المعتمدة"
    override val copyVerificationTextAction = "نسخ بيانات التحقق"
    override val verificationTextCopiedMsg = "تم نسخ شهادة التحقق الرسمية للحافظة بنجاح"
    override val qrCertificateSharedMsg = "جارٍ فتح قنوات النشر والمشاركة..."
    override val qrTamperProofNotice = "ختم إلكتروني رسمي صادر باسم المطور والمؤسس حصرياً AboYoussefJokerEgypt 7.7 • Alpha DataPulse Egypt لضمان عدم التلاعب بأي مستند أو حجز نهائياً."
    override val qrVerificationDigestLabel = "بصمة التحقق المشفرة SHA-256"
    override val qrActualTimestampLabel = "الوقت والتاريخ الفعلي"
    override val qrReferenceIdLabel = "رقم المستند المرجعي"
    override val receptionCheckInTitle = "باركود الاستقبال والتسجيل السريع"
    override val receptionCheckInSubtitle = "امسح الرمز عند مكتب استقبال المركز لإتمام تسجيل الدخول للموعد فوراً"
    override val receptionCheckInAction = "باركود الاستقبال السريع (QR)"
    override val receptionMasterPassChip = "كافة بيانات المريض والحجوزات القادمة"
    override val receptionBarcodeLabel = "باركود الاستقبال القياسي (Code-128)"
    override val receptionVerifyPassButton = "فحص سلامة المستند ومنع التلاعب"
    override val receptionCheckInReadyBadge = "جاهز للمسح في الاستقبال"
    override val refreshCheckInCodeAction = "تحديث الختم الزمني"
    override val receptionUpcomingApptsLabel = "اختر الموعد أو التصريح المراد مسحه"
    override val receptionCheckInInstructions = "يرجى إبراز رمز الاستجابة السريعة (QR) أو الباركود لموظف الاستقبال فور الوصول (مواعيد العيادات ٩:٠٠ ص – ٣:٠٠ م) لتأكيد الحضور فوراً."
    override val visitHistoryTitle = "سجل الزيارات وملاحظات الأطباء"
    override val visitHistorySubtitle = "المواعيد الطبية السابقة والتقارير السريرية المحدثة من Firestore"
    override val openVisitHistoryAction = "سجل الزيارات"
    override val physicianNotesSectionLabel = "ملاحظات الطبيب والتشخيص المرتبط"
    override val noPhysicianNotesRecorded = "لا توجد ملاحظات طبيب مسجلة لهذه الزيارة."
    override val searchVisitHistoryHint = "ابحث باسم الطبيب أو التاريخ أو ملاحظات الطبيب..."
    override val emptyVisitHistoryTitle = "لا توجد زيارات طبية سابقة"
    override val emptyVisitHistoryBody = "ستظهر المواعيد المكتملة والسابقة مع ملاحظات الأطباء المرتبطة بها هنا تلقائياً."
    override val patientProfileScreenTitle = "الملف الطبي الأساسي للمريض"
    override val patientProfileScreenSubtitle = "عرض وتعديل الحساسية وفصيلة الدم والأمراض المزمنة في Firestore"
    override val openBasicMedicalProfileAction = "البيانات الطبية الأساسية"
    override val editBasicMedicalInfoAction = "تعديل البيانات الطبية"
    override val medicalAlertSummaryTitle = "ملخص التنبيهات الطبية الأساسية"
    override val myMedicationsTitle = "أدويتي اليومية"
    override val myMedicationsSubtitle = "الأدوية اليومية الموصوفة وتنبيهات مواعيد الجرعات اليومية"
    override val addMedicationAction = "+ إضافة دواء"
    override val medicationNameLabel = "اسم الدواء"
    override val medicationNamePlaceholder = "مثال: تاموكسيفين، أوندانسيترون، لييزينوبريل..."
    override val medicationDosageLabel = "الجرعة"
    override val medicationDosagePlaceholder = "مثال: ٢٠ مجم، قرص واحد..."
    override val medicationFrequencyLabel = "التكرار اليومي"
    override val freqOnceDaily = "مرة يومياً"
    override val freqTwiceDaily = "مرتين يومياً"
    override val freqThreeTimesDaily = "٣ مرات يومياً"
    override val freqAsNeeded = "عند اللزوم"
    override val dosageTimesLabel = "مواعيد تذكير الجرعات"
    override val addCustomDosageTimeAction = "+ وقت مخصص"
    override val medicationInstructionsLabel = "تعليمات / الطبيب المعالج (اختياري)"
    override val medicationInstructionsPlaceholder = "مثال: يؤخذ بعد الإفطار مع كوب ماء..."
    override val dosageRemindersToggleLabel = "تفعيل تنبيهات مواعيد الجرعة"
    override val emptyMedicationsTitle = "لا توجد أدوية يومية مسجلة"
    override val emptyMedicationsBody = "أضف أدويتك اليومية الموصوفة ومواعيد الجرعات لتصلك تنبيهات منتظمة في الموعد."
    override val medicationSavedMsg = "تم حفظ الدواء وتنبيهات الجرعات في Firestore!"
    override val medicationDeletedMsg = "تم حذف الدواء"
    override val medicationValidationMsg = "يرجى إدخال اسم الدواء والجرعة واختيار موعد واحد على الأقل."
    override val medicationReminderScheduledFormat = "%1\$d تنبيه جرعة يومي مفعّل"
    override val medicationReminderPausedLabel = "التنبيهات متوقفة"
    override val testDosageAlertAction = "تجربة التنبيه"
    override val dosageAlertSentMsg = "تم إرسال إشعار تذكير الجرعة بنجاح!"
    override val rolePatientUserLabel = "مستخدم / مريض"
    override val roleAdminLabel = "إداري"
    override val roleStaffEmployeeLabel = "موظف"
    override val roleDoctorLabel = "دكتور"
    override val roleConsultantLabel = "استشاري"
    override val signerRoleSelectorTitle = "صفة الموقّع والدور الوظيفي الرسمي"
    override val colorPrintPreviewDialogTitle = "المعاينة قبل الطباعة الرقمية الملونة"
    override val colorPrintPreviewSubtitle = "معاينة ملونة بالوقت والتاريخ الفعلي لمنع التلاعب وحماية الخصوصية"
    override val privacyShieldTitle = "درع الخصوصية ومنع التلاعب بالمستند"
    override val privacyShieldBody = "وثيقة طبية سرية محمية ضد أي تلاعب أو تعديل باستخدام الوقت والتاريخ الفعلي وبصمة SHA-256 والتوقيع الإلكتروني الرسمي."
    override val universalEsignConfirmationLabel = "التأكيد التام على التوقيع الإلكتروني الرسمي (مستخدم / إداري / موظف / دكتور / استشاري) والخصوصية والوقت والتاريخ الفعلي"
    override val signerFullNameInputLabel = "اسم الموقّع الرسمي"
    override val addHandwrittenEsignToggle = "إرفاق توقيع إلكتروني مرسوم (اختياري / طوارئ)"
    override val confirmAndPrintColorAction = "تأكيد التوقيع والطباعة الرقمية الملونة"
    override val confirmEsignBeforePrintError = "يرجى إدخال اسم الموقّع وتفعيل التأكيد التام للتوقيع الإلكتروني الرسمي والخصوصية قبل الطباعة."
    override val colorPrintConfirmedMsg = "تم التأكيد التام للتوقيع الإلكتروني الرسمي وجارٍ الطباعة الرقمية الملونة!"
    override val actualDateTimeLiveLabel = "الوقت والتاريخ الفعلي المباشر"
    override val globalTopBarBadge = "مركز الأورام ٢٠٣٠"
    override val appearanceToggleHint = "تبديل الوضع النهاري / الليلي"
    override val roleEsignAttestationLabel = "تم توثيق التوقيع الإلكتروني الرسمي وحماية الخصوصية ومنع التلاعب"
    override val settingsTitle = "إعدادات التطبيق"
    override val settingsSubtitle = "تغيير الوضع الداكن والفاتح واللغة وحماية القفل الحيوي"
    override val openSettingsAction = "الإعدادات"
    override val settingsAppearanceSectionTitle = "المظهر والوضع الليلي والنهاري"
    override val settingsAppearanceSectionSubtitle = "تُحفظ التفضيلات محلياً عبر DataStore لراحة العين ليلاً ونهاراً"
    override val settingsLanguageSectionTitle = "لغة التطبيق"
    override val settingsLanguageSectionSubtitle = "التبديل الفوري بين العربية والإنجليزية مع دعم الاتجاه الصحيح"
    override val settingsSecuritySectionTitle = "أمان الخصوصية بالبصمة والوجه"
    override val settingsSecuritySectionSubtitle = "حماية الملف الطبي والسجلات الطبية ببصمة الإصبع أو التعرف على الوجه"
    override val biometricToggleTitle = "تفعيل القفل الحيوي (BiometricPrompt)"
    override val biometricToggleSubtitle = "حماية الملف الطبي للمريض وسجل الزيارات والسجلات الطبية عند الفتح"
    override val biometricRelockNowAction = "قفل الخزنة الطبية الآن"
    override val biometricRelockedMsg = "تم قفل الخزنة الطبية. سيُطلب التحقق الحيوي عند فتح السجلات أو الملف الطبي."
    override val biometricStatusReady = "جهازك يدعم البصمة أو قفل الشاشة الآمن وجاهز للاستخدام"
    override val biometricStatusNotEnrolled = "لم يتم تسجيل بصمة أو وجه أو رمز قفل على هذا الجهاز بعد"
    override val biometricStatusUnavailable = "عتاد التحقق الحيوي غير متاح على هذا الجهاز"
    override val settingsSessionTitle = "الجلسة النشطة وختم التوقيع الرسمي"
    override val biometricGateTitle = "خزنة السجلات والملف الطبي المحمية"
    override val biometricGateSubtitle = "يرجى التحقق ببصمة الإصبع أو الوجه أو رمز الجهاز لعرض الملف الطبي والسجلات الطبية."
    override val biometricPromptTitle = "فتح الخزنة الطبية الآمنة"
    override val biometricPromptSubtitle = "حماية خصوصية مركز أورام مدينة نصر (N.C.C.C)"
    override val biometricPromptDescription = "أكّد هويتك للوصول إلى الملف الطبي للمريض والسجلات الطبية."
    override val biometricPromptNegativeButton = "إلغاء"
    override val biometricUnlockButton = "فتح بالبصمة / الوجه"
    override val biometricLockNowBadge = "محمي بالبصمة"
    override val biometricUnlockedBadge = "تم فتح القفل"
    override val biometricCancelledMsg = "لم يكتمل التحقق الحيوي. اضغط فتح بالبصمة للمحاولة مجدداً."
    override val biometricFallbackContinueAction = "المتابعة (لا توجد بصمة مسجلة)"
    override val biometricSetupHint = "فعّل بصمة الإصبع أو الوجه أو رمز قفل في إعدادات أمان أندرويد لرفع الحماية."
    override val signMedicalDocumentTitle = "التوقيع الإلكتروني على المستند الطبي"
    override val signMedicalDocumentAction = "توقيع المستند"
    override val signHealthProfileAction = "توقيع الملف الطبي"
    override val signedDocumentsGalleryTitle = "المستندات الموقّعة رقمياً (Firestore)"
    override val signedDocumentsGallerySubtitle = "صور توقيعات PNG مرسومة باليد ومرتبطة بجلسة حسابك الحالية"
    override val documentTitleLabel = "عنوان المستند الطبي"
    override val documentTitlePlaceholder = "مثال: إقرار خطة العلاج / موافقة متابعة الأورام"
    override val documentTypeLabel = "تصنيف المستند"
    override val docTypeMedicalRecord = "سجل طبي"
    override val docTypePatientProfile = "ملف مريض"
    override val docTypeVisitConsent = "موافقة زيارة"
    override val saveSignatureToFirestoreAction = "حفظ التوقيع كصورة في Firestore"
    override val signatureSavedFirestoreMsg = "تم حفظ صورة التوقيع الرقمي (PNG) في Firestore بنجاح!"
    override val signatureDeletedFirestoreMsg = "تم حذف التوقيع الموثق من Firestore"
    override val signaturePadDocumentHint = "ارسم توقيعك بيدك مباشرة داخل اللوحة أدناه"
    override val signaturePenColorLabel = "لون الحبر"
    override val signedBySessionFormat = "موقّع بواسطة %1\$s • الجلسة: %2\$s"
    override val noSignedDocumentsTitle = "لا توجد مستندات موقّعة رقمياً بعد"
    override val noSignedDocumentsBody = "اضغط توقيع المستند في أي سجل طبي أو في ملفك لرسم التوقيع وحفظه كصورة في Firestore."
    override val documentSignedBadge = "توقيع PNG محفوظ"
    override val signatureDrawRequiredMsg = "يرجى رسم التوقيع داخل اللوحة أولاً قبل الحفظ."
    override val printHealthRecordAction = "معاينة وطباعة السجل ملون"
    override val treatmentTimelineSectionTitle = "الخط الزمني للتاريخ المرضي والعلاجي"
    override val crossDeviceTrialTitle = "التجربة المباشرة ورمز QR لجميع الأجهزة"
    override val crossDeviceTrialSubtitle = "تشغيل تجريبي فوري على آيفون وآيباد وماك (Safari) والكمبيوتر؛ وملف APK حقيقي لأجهزة أندرويد."
    override val openLiveTrialAction = "تشغيل التجربة المباشرة"
    override val showQrCodeAction = "رمز QR"
    override val qrScanTitle = "امسح رمز QR للفتح أو التحميل"
    override val crossDeviceCompatibilityNote = "ملف NCCC-NasrCity.apk يُثبّت مباشرة على أجهزة أندرويد. استخدم رابط التنزيل المباشر عبر Wi-Fi أو الحفظ بالجهاز أو رابط HTTPS موثق."
    override val verifyDownloadLinkAction = "فحص الرابط فعلياً"
    override val downloadLinkVerifiedFormat = "تم التحقق من الرابط الفعلي (HTTP %1\$d • %2\$s)"
    override val downloadLinkFailedFormat = "الرابط لا يعمل (HTTP %1\$d: %2\$s)"
    override val cloudReleasePendingTitle = "تحميل ملف APK حقيقي فوري (بدون روابط وهمية)"
    override val cloudReleasePendingBody = "لم يُنشر رابط سحابي خارجي بعد. استخدم الحفظ بالجهاز أو المشاركة أو زر إنشاء رابط تحميل Wi-Fi المباشر أدناه لتنزيل ملف NCCC-NasrCity.apk الفعلي فوراً، أو انشر رابط HTTPS موثقاً من لوحة المطور."
}

val LocalClinicStrings = staticCompositionLocalOf<AppStrings> { EnglishStrings }
val LocalClinicLanguage = staticCompositionLocalOf { ClinicLanguage.EN }
