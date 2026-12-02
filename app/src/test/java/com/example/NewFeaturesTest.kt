package com.example

import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.util.Base64
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.ClinicCatalog
import com.example.data.model.Appointment
import com.example.data.model.DocumentSignature
import com.example.data.model.HealthRecord
import com.example.data.model.PatientMedication
import com.example.data.model.PatientProfile
import com.example.data.preferences.ClinicThemeMode
import com.example.data.preferences.LanguagePreferences
import com.example.notifications.AppointmentReminderScheduler
import com.example.notifications.MedicationReminderScheduler
import com.example.notifications.NotificationHelper
import com.example.data.model.AppReleaseConfig
import com.example.ui.components.ApkDownloadCard
import com.example.ui.components.ClinicGlobalTopBar
import com.example.ui.components.ColorPrintPreviewDialog
import com.example.ui.components.DocumentSignatureSheet
import com.example.ui.components.MyMedicationsSection
import com.example.ui.components.SignedDocumentsGalleryCard
import com.example.ui.components.decodeBase64PngBitmap
import com.example.ui.localization.ArabicStrings
import com.example.ui.localization.ClinicLanguage
import com.example.ui.localization.EnglishStrings
import com.example.ui.localization.LocalClinicLanguage
import com.example.ui.localization.LocalClinicStrings
import com.example.ui.screens.HealthRecordsScreen
import com.example.ui.screens.PatientProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VisitHistoryScreen
import com.example.ui.security.BiometricCapability
import com.example.ui.security.BiometricProtectedGate
import com.example.ui.theme.CareClinicTheme
import com.example.ui.util.ApkShareManager
import com.example.ui.util.ColorPrintDocumentSpec
import com.example.ui.util.ColorPrintSection
import com.example.ui.util.DigitalColorPrintManager
import com.example.ui.util.LocalApkHttpServer
import com.example.ui.util.MedicalSummaryPdfExporter
import com.example.ui.util.OfficialSignatureConfirmation
import com.example.ui.util.OfficialSignatureSeal
import com.example.ui.util.OfficialSignerRole
import com.example.ui.util.QrBarcodeSecurityService
import com.example.ui.viewmodel.UiState
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NewFeaturesTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun reminderDateTimeParser_parsesAmPmAnd24HourFormats() {
        val amMillis = AppointmentReminderScheduler.parseAppointmentDateTimeMillis("2026-12-25", "10:30 AM")
        assertNotNull(amMillis)
        val amCal = Calendar.getInstance().apply { timeInMillis = amMillis!! }
        assertEquals(2026, amCal.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, amCal.get(Calendar.MONTH))
        assertEquals(25, amCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(10, amCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, amCal.get(Calendar.MINUTE))

        val pmMillis = AppointmentReminderScheduler.parseAppointmentDateTimeMillis("2026-12-25", "02:15 PM")
        assertNotNull(pmMillis)
        val pmCal = Calendar.getInstance().apply { timeInMillis = pmMillis!! }
        assertEquals(14, pmCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(15, pmCal.get(Calendar.MINUTE))

        assertNull(AppointmentReminderScheduler.parseAppointmentDateTimeMillis("", "10:00 AM"))
        assertNull(AppointmentReminderScheduler.parseAppointmentDateTimeMillis("invalid-date", "10:00 AM"))
    }

    @Test
    fun notificationChannelAndPreferences_persistCorrectly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        NotificationHelper.ensureChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = manager.getNotificationChannel(NotificationHelper.CHANNEL_ID)
        assertNotNull(channel)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, channel.importance)

        NotificationHelper.saveFcmToken(context, "test_fcm_token_abc123")
        assertEquals("test_fcm_token_abc123", NotificationHelper.getCachedFcmToken(context))

        NotificationHelper.setRemindersEnabled(context, false)
        assertFalse(NotificationHelper.isRemindersEnabled(context))
        NotificationHelper.setRemindersEnabled(context, true)
        assertTrue(NotificationHelper.isRemindersEnabled(context))
    }

    @Test
    fun pdfFileName_followsNcccConvention() {
        val name = MedicalSummaryPdfExporter.defaultPdfFileName()
        assertTrue(name.startsWith("NCCC-Medical-Summary-"))
        assertTrue(name.endsWith(".pdf"))
    }

    @Test
    fun bilingualStrings_containNonBlankPdfFcmAnalyticsThemeSignatureAndPrintLabels() {
        listOf(EnglishStrings, ArabicStrings).forEach { strings ->
            assertTrue(strings.exportPdfTitle.isNotBlank())
            assertTrue(strings.savePdfLocallyAction.isNotBlank())
            assertTrue(strings.sharePdfAction.isNotBlank())
            assertTrue(strings.fcmRemindersTitle.isNotBlank())
            assertTrue(strings.analyticsCardTitle.isNotBlank())
            assertTrue(strings.analyticsPeakHoursTab.isNotBlank())
            assertTrue(strings.analyticsAvailabilityTab.isNotBlank())
            assertTrue(strings.themeSettingTitle.isNotBlank())
            assertTrue(strings.themeSystemLabel.isNotBlank())
            assertTrue(strings.themeLightLabel.isNotBlank())
            assertTrue(strings.themeDarkLabel.isNotBlank())
            assertEquals("AboYoussefJokerEgypt 7.7 • Alpha DataPulse Egypt", strings.officialSignerName)
            assertTrue(strings.officialSignatureSealTitle.isNotBlank())
            assertTrue(strings.tamperProofStampLabel.isNotBlank())
            assertTrue(strings.officialSignatureNotice.isNotBlank())
            assertTrue(strings.patientEsignSectionTitle.isNotBlank())
            assertTrue(strings.patientEsignOptionalHint.isNotBlank())
            assertTrue(strings.patientEsignEmergencyRequiredHint.isNotBlank())
            assertTrue(strings.patientEsignMissingError.isNotBlank())
            assertTrue(strings.printColorPreviewAction.isNotBlank())
            assertTrue(strings.printAppointmentAction.isNotBlank())
            assertTrue(strings.printClinicPassAction.isNotBlank())
            assertTrue(strings.printCommitteeCaseAction.isNotBlank())
            assertTrue(strings.printServicesGuideAction.isNotBlank())
        }
    }

    @Test
    fun officialSignatureSeal_tamperDigestAndEmergencyRulesWork() {
        assertEquals("AboYoussefJokerEgypt 7.7 • Alpha DataPulse Egypt", OfficialSignatureSeal.OFFICIAL_SIGNER_DISPLAY)

        val d1 = OfficialSignatureSeal.computeTamperDigest("MedicalSummary", "REC-01", "2026-11-19 15:00:00", "v1")
        val d2 = OfficialSignatureSeal.computeTamperDigest("MedicalSummary", "REC-01", "2026-11-19 15:00:00", "v1")
        val dTampered = OfficialSignatureSeal.computeTamperDigest("MedicalSummary", "REC-02", "2026-11-19 15:00:00", "v1")
        assertEquals(d1, d2)
        assertNotEquals(d1, dTampered)

        assertTrue(OfficialSignatureSeal.isEmergencyOrUrgentReason("Urgent severe pain"))
        assertTrue(OfficialSignatureSeal.isEmergencyOrUrgentReason("حالة طوارئ قصوى"))
        assertFalse(OfficialSignatureSeal.isEmergencyOrUrgentReason("Routine follow up checkup"))

        val longNote = "Patient clinical follow up note ".repeat(30)
        val stamped = OfficialSignatureSeal.appendSignatureMetadataNote(
            baseNotes = longNote,
            documentType = "DoctorAppointment",
            referenceKey = "doc_1|2026-11-20|10:00 AM",
            timestamp = "2026-11-19 15:00:00",
            hasPatientEsign = true,
            isEmergency = true,
            maxLen = 490,
        )
        assertTrue(stamped.length <= 490)
        assertTrue(stamped.contains("AboYoussefJokerEgypt 7.7"))
        assertTrue(stamped.contains("Alpha DataPulse Egypt"))
        assertTrue(stamped.contains("Emergency Patient-Signed"))
    }

    @Test
    fun oncologyServices_includeAllEightCenterServicesWithBilingualCopy() {
        assertEquals(8, ClinicCatalog.oncologyServices.size)
        val ids = ClinicCatalog.oncologyServices.map { it.id }.toSet()
        assertTrue(ids.contains("svc_nuclear_petct"))
        assertTrue(ids.contains("svc_genetics_marrow"))
        ClinicCatalog.oncologyServices.forEach { svc ->
            assertTrue(svc.titleEn.isNotBlank())
            assertTrue(svc.titleAr.isNotBlank())
            assertTrue(svc.descriptionEn.isNotBlank())
            assertTrue(svc.descriptionAr.isNotBlank())
        }
    }

    @Test
    fun receptionCheckInQrAndBarcode_generateRealBitmapsAndVerifyTamperIntegrity() {
        val profile = PatientProfile(
            userId = "uid-patient-777",
            fullName = "Ahmed Hassan",
            email = "ahmed@example.com",
            phone = "+201001234567",
            bloodType = "A+",
            nationalId = "29501011234567",
        )
        val appt = Appointment(
            id = "appt-1234",
            doctorId = "doc_1",
            doctorName = "Dr. Karim Mansour",
            specialty = "Medical Oncology",
            appointmentDate = "2026-12-01",
            appointmentTime = "10:00 AM",
            status = Appointment.STATUS_CONFIRMED,
            feeUsd = 150L,
        )

        val qrDoc = QrBarcodeSecurityService.buildPatientReceptionCheckInQr(
            patientUid = "uid-patient-777",
            profile = profile,
            userDisplayName = "Ahmed Hassan",
            userEmail = "ahmed@example.com",
            upcomingAppointments = listOf(appt),
            upcomingOutpatient = emptyList(),
            upcomingCommittee = emptyList(),
            issueTimestamp = "2026-11-20 09:40:00",
        )

        assertTrue(qrDoc.referenceId.startsWith("NCCC-CHK-"))
        assertTrue(qrDoc.qrPayloadText.contains("Ahmed Hassan"))
        assertTrue(qrDoc.qrPayloadText.contains("AboYoussefJokerEgypt 7.7"))
        assertTrue(qrDoc.qrPayloadText.contains(qrDoc.tamperDigest))

        val qrBmp = QrBarcodeSecurityService.generateQrCodeBitmap(qrDoc.qrPayloadText, sizePx = 256)
        assertNotNull(qrBmp)
        assertEquals(256, qrBmp!!.width)
        assertEquals(256, qrBmp.height)

        val barcodeBmp = QrBarcodeSecurityService.generateCode128BarcodeBitmap(qrDoc.referenceId, widthPx = 400, heightPx = 100)
        assertNotNull(barcodeBmp)
        assertEquals(100, barcodeBmp!!.height)

        val validResult = QrBarcodeSecurityService.verifyQrPayloadIntegrity(qrDoc.qrPayloadText)
        assertTrue(validResult.isValid)
        assertEquals(qrDoc.tamperDigest, validResult.computedDigest)

        val tamperedPayload = qrDoc.qrPayloadText.replace("AboYoussefJokerEgypt 7.7", "Unauthorized Signer")
        val tamperedResult = QrBarcodeSecurityService.verifyQrPayloadIntegrity(tamperedPayload)
        assertFalse(tamperedResult.isValid)
    }

    @Test
    fun bilingualStrings_containReceptionQrStrings() {
        listOf(EnglishStrings, ArabicStrings).forEach { strings ->
            assertTrue(strings.receptionCheckInTitle.isNotBlank())
            assertTrue(strings.receptionCheckInSubtitle.isNotBlank())
            assertTrue(strings.receptionCheckInAction.isNotBlank())
            assertTrue(strings.receptionBarcodeLabel.isNotBlank())
            assertTrue(strings.receptionVerifyPassButton.isNotBlank())
            assertTrue(strings.qrBarcodeServiceTitle.isNotBlank())
            assertTrue(strings.publishAndShareQrAction.isNotBlank())
            assertTrue(strings.visitHistoryTitle.isNotBlank())
            assertTrue(strings.physicianNotesSectionLabel.isNotBlank())
            assertTrue(strings.patientProfileScreenTitle.isNotBlank())
            assertTrue(strings.editBasicMedicalInfoAction.isNotBlank())
        }
    }

    @Test
    fun visitHistoryScreen_displaysPastAppointmentsAndAssociatedPhysicianNotes() {
        val pastAppt = Appointment(
            id = "appt_past_1",
            doctorId = "doc_1",
            doctorName = "Dr. Karim Mansour",
            specialty = "Medical Oncology",
            appointmentDate = "2025-10-15",
            appointmentTime = "10:00 AM",
            status = Appointment.STATUS_COMPLETED,
            reason = "Follow-up evaluation",
            notes = "Continue current protocol and repeat CBC in 2 weeks.",
            feeUsd = 150L,
        )
        val linkedRecord = HealthRecord(
            id = "rec_1",
            visitDate = "2025-10-15",
            doctorName = "Dr. Karim Mansour",
            specialty = "Medical Oncology",
            diagnosis = "Stable remission check",
            treatmentNotes = "Respond well to therapy, hydration advised.",
            medications = "Ondansetron 8mg PRN",
        )

        composeRule.setContent {
            CareClinicTheme {
                CompositionLocalProvider(
                    LocalClinicStrings provides EnglishStrings,
                    LocalClinicLanguage provides ClinicLanguage.EN,
                ) {
                    VisitHistoryScreen(
                        appointmentsState = UiState.Success(listOf(pastAppt)),
                        healthRecordsState = UiState.Success(listOf(linkedRecord)),
                        patientName = "Nadia Adel",
                        patientEmail = "nadia@example.com",
                        onBack = {},
                    )
                }
            }
        }

        composeRule.onNodeWithTag("visit_history_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Dr. Karim Mansour").assertIsDisplayed()
        composeRule.onNodeWithText("Continue current protocol and repeat CBC in 2 weeks.", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText("Stable remission check", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun patientProfileScreen_viewsAndEditsAllergiesBloodTypeAndConditions() {
        val profile = PatientProfile(
            userId = "uid-1",
            fullName = "Tarek Nabil",
            phone = "+201009998877",
            age = 42L,
            bloodType = "A+",
            allergies = "Penicillin",
            conditions = "Hypertension",
            emergencyContact = "Mona Nabil (+201001112233)",
            insuranceProvider = "N.C.C.C Care",
        )
        var savedBloodType = ""
        var savedAllergies = ""
        var savedConditions = ""

        composeRule.setContent {
            CareClinicTheme {
                CompositionLocalProvider(
                    LocalClinicStrings provides EnglishStrings,
                    LocalClinicLanguage provides ClinicLanguage.EN,
                ) {
                    PatientProfileScreen(
                        userDisplayName = "Tarek Nabil",
                        userEmail = "tarek@example.com",
                        profileState = UiState.Success(profile),
                        isSubmitting = false,
                        onBack = {},
                        onSaveBasicMedicalInfo = { _, _, _, blood, allergies, conditions, _, _, onDone ->
                            savedBloodType = blood
                            savedAllergies = allergies
                            savedConditions = conditions
                            onDone()
                        },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("patient_profile_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Penicillin").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Hypertension").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("patient_profile_edit_cta").performScrollTo().performClick()
        composeRule.onNodeWithTag("blood_type_chip_O-").performScrollTo().performClick()
        composeRule.onNodeWithTag("patient_profile_allergies_input").performScrollTo().performTextReplacement("Penicillin, Latex")
        composeRule.onNodeWithTag("patient_profile_conditions_input").performScrollTo().performTextReplacement("Hypertension, Asthma")
        composeRule.onNodeWithTag("save_patient_profile_button").performScrollTo().performClick()

        assertEquals("O-", savedBloodType)
        assertEquals("Penicillin, Latex", savedAllergies)
        assertEquals("Hypertension, Asthma", savedConditions)
    }

    @Test
    fun medicationReminderScheduler_parsesDosageTimesAndComputesNextDailyOccurrence() {
        assertEquals(8 to 0, MedicationReminderScheduler.parseHourMinute("08:00 AM"))
        assertEquals(20 to 30, MedicationReminderScheduler.parseHourMinute("08:30 PM"))
        assertEquals(14 to 15, MedicationReminderScheduler.parseHourMinute("14:15"))
        assertNull(MedicationReminderScheduler.parseHourMinute("invalid"))

        val calNow = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 20, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nextEvening = MedicationReminderScheduler.computeNextDailyOccurrenceMillis("08:00 PM", calNow.timeInMillis)
        assertNotNull(nextEvening)
        val eveningCal = Calendar.getInstance().apply { timeInMillis = nextEvening!! }
        assertEquals(20, eveningCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(20, eveningCal.get(Calendar.HOUR_OF_DAY))

        val nextMorning = MedicationReminderScheduler.computeNextDailyOccurrenceMillis("08:00 AM", calNow.timeInMillis)
        assertNotNull(nextMorning)
        val morningCal = Calendar.getInstance().apply { timeInMillis = nextMorning!! }
        assertEquals(21, morningCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, morningCal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun bilingualStrings_containMyMedicationsLabels() {
        listOf(EnglishStrings, ArabicStrings).forEach { strings ->
            assertTrue(strings.myMedicationsTitle.isNotBlank())
            assertTrue(strings.myMedicationsSubtitle.isNotBlank())
            assertTrue(strings.addMedicationAction.isNotBlank())
            assertTrue(strings.medicationNameLabel.isNotBlank())
            assertTrue(strings.medicationDosageLabel.isNotBlank())
            assertTrue(strings.medicationFrequencyLabel.isNotBlank())
            assertTrue(strings.freqOnceDaily.isNotBlank())
            assertTrue(strings.freqTwiceDaily.isNotBlank())
            assertTrue(strings.freqThreeTimesDaily.isNotBlank())
            assertTrue(strings.freqAsNeeded.isNotBlank())
            assertTrue(strings.dosageTimesLabel.isNotBlank())
            assertTrue(strings.addCustomDosageTimeAction.isNotBlank())
            assertTrue(strings.medicationInstructionsLabel.isNotBlank())
            assertTrue(strings.dosageRemindersToggleLabel.isNotBlank())
            assertTrue(strings.medicationSavedMsg.isNotBlank())
            assertTrue(strings.medicationDeletedMsg.isNotBlank())
            assertTrue(strings.testDosageAlertAction.isNotBlank())
        }
    }

    @Test
    fun myMedicationsSection_displaysPrescribedMedsAndAddsTwiceDailyWithReminders() {
        val existingMed = PatientMedication(
            id = "med_1",
            userId = "uid-1",
            name = "Ondansetron",
            dosage = "8 mg",
            frequency = PatientMedication.FREQ_ONCE_DAILY,
            dosageTimes = listOf("08:00 AM"),
            instructions = "Take 30 mins before breakfast",
            remindersEnabled = true,
        )
        var addedName = ""
        var addedDosage = ""
        var addedFrequency = ""
        var addedTimes: List<String> = emptyList()
        var addedInstructions = ""
        var addedReminder = false
        var toggledPair: Pair<String, Boolean>? = null
        var deletedId = ""

        composeRule.setContent {
            CareClinicTheme {
                CompositionLocalProvider(
                    LocalClinicStrings provides EnglishStrings,
                    LocalClinicLanguage provides ClinicLanguage.EN,
                ) {
                    MyMedicationsSection(
                        medicationsState = UiState.Success(listOf(existingMed)),
                        isSubmitting = false,
                        onAddMedication = { name, dosage, freq, times, instr, rem, onDone ->
                            addedName = name
                            addedDosage = dosage
                            addedFrequency = freq
                            addedTimes = times
                            addedInstructions = instr
                            addedReminder = rem
                            onDone()
                        },
                        onToggleReminder = { id, enabled -> toggledPair = id to enabled },
                        onDeleteMedication = { id -> deletedId = id },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("my_medications_section").assertIsDisplayed()
        composeRule.onNodeWithText("Ondansetron").assertIsDisplayed()
        composeRule.onNodeWithText("8 mg").assertIsDisplayed()
        composeRule.onNodeWithText("08:00 AM").assertIsDisplayed()

        composeRule.onNodeWithTag("medication_reminder_switch_med_1").performClick()
        assertEquals("med_1" to false, toggledPair)

        composeRule.onNodeWithTag("add_medication_button").performClick()
        composeRule.onNodeWithTag("med_name_input").performScrollTo().performTextReplacement("Tamoxifen")
        composeRule.onNodeWithTag("med_dosage_input").performScrollTo().performTextReplacement("20 mg")
        composeRule.onNodeWithTag("med_freq_chip_twice_daily").performScrollTo().performClick()
        composeRule.onNodeWithTag("med_instructions_input").performScrollTo().performTextReplacement("After meals")
        composeRule.onNodeWithTag("save_medication_button").performScrollTo().performClick()

        assertEquals("Tamoxifen", addedName)
        assertEquals("20 mg", addedDosage)
        assertEquals(PatientMedication.FREQ_TWICE_DAILY, addedFrequency)
        assertEquals(listOf("08:00 AM", "08:00 PM"), addedTimes)
        assertEquals("After meals", addedInstructions)
        assertTrue(addedReminder)

        composeRule.onNodeWithTag("delete_medication_button_med_1").performClick()
        assertEquals("med_1", deletedId)
    }

    @Test
    fun bilingualStrings_containUniversalRolesPrivacyAndColorPreviewLabels() {
        listOf(EnglishStrings, ArabicStrings).forEach { strings ->
            assertTrue(strings.rolePatientUserLabel.isNotBlank())
            assertTrue(strings.roleAdminLabel.isNotBlank())
            assertTrue(strings.roleStaffEmployeeLabel.isNotBlank())
            assertTrue(strings.roleDoctorLabel.isNotBlank())
            assertTrue(strings.roleConsultantLabel.isNotBlank())
            assertTrue(strings.colorPrintPreviewDialogTitle.isNotBlank())
            assertTrue(strings.privacyShieldTitle.isNotBlank())
            assertTrue(strings.privacyShieldBody.isNotBlank())
            assertTrue(strings.universalEsignConfirmationLabel.isNotBlank())
            assertTrue(strings.confirmAndPrintColorAction.isNotBlank())
            assertTrue(strings.globalTopBarBadge.isNotBlank())
        }
    }

    @Test
    fun clinicGlobalTopBar_togglesThemeAndLanguageCleanly() {
        var toggledTheme: ClinicThemeMode? = null
        var toggledLanguage: ClinicLanguage? = null

        composeRule.setContent {
            CareClinicTheme(themeMode = ClinicThemeMode.LIGHT) {
                CompositionLocalProvider(
                    LocalClinicStrings provides EnglishStrings,
                    LocalClinicLanguage provides ClinicLanguage.EN,
                ) {
                    ClinicGlobalTopBar(
                        themeMode = ClinicThemeMode.LIGHT,
                        activeRole = OfficialSignerRole.CONSULTANT,
                        onToggleThemeMode = { toggledTheme = it },
                        onToggleLanguage = { toggledLanguage = it },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("clinic_global_top_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("global_theme_toggle_button").performClick()
        assertEquals(ClinicThemeMode.DARK, toggledTheme)

        composeRule.onNodeWithTag("global_language_toggle_button").performClick()
        assertEquals(ClinicLanguage.AR, toggledLanguage)
    }

    @Test
    fun colorPrintPreviewDialog_requiresUniversalRoleEsignConfirmationBeforePrinting() {
        val sampleSpec = ColorPrintDocumentSpec(
            jobName = "NCCC-Test-Preview",
            headerTitle = "Oncology Center in Nasr City (N.C.C.C)",
            headerSubtitle = "Color Print Preview Test",
            documentType = "TestDocument",
            referenceId = "REF-2030-01",
            sections = listOf(
                ColorPrintSection(
                    title = "Clinical Verification",
                    badgeText = "CONFIRMED",
                    lines = listOf("Patient: Ahmed Hassan", "Date: 2030-01-15 10:00 AM"),
                ),
            ),
        )
        var capturedConfirmation: OfficialSignatureConfirmation? = null

        composeRule.setContent {
            CareClinicTheme {
                CompositionLocalProvider(
                    LocalClinicStrings provides EnglishStrings,
                    LocalClinicLanguage provides ClinicLanguage.EN,
                ) {
                    ColorPrintPreviewDialog(
                        spec = sampleSpec,
                        initialRole = OfficialSignerRole.PATIENT_USER,
                        initialSignerName = "Ahmed Hassan",
                        onDismiss = {},
                        onConfirmAndPrint = { capturedConfirmation = it },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("color_print_preview_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("privacy_shield_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("color_print_preview_sheet").assertIsDisplayed()

        // Verify all 5 official signer roles are selectable
        OfficialSignerRole.entries.forEach { role ->
            composeRule.onNodeWithTag("print_role_chip_${role.id}").performScrollTo().assertIsDisplayed()
        }

        // Attempt print without toggling confirmation switch -> must be blocked
        composeRule.onNodeWithTag("confirm_and_print_color_button").performClick()
        assertNull(capturedConfirmation)
        composeRule.onNodeWithTag("print_preview_error_text").performScrollTo().assertIsDisplayed()

        // Select Consultant role, confirm switch, and trigger print
        composeRule.onNodeWithTag("print_role_chip_consultant").performScrollTo().performClick()
        composeRule.onNodeWithTag("print_signer_name_input").performScrollTo().performTextReplacement("Dr. Khaled Mansour")
        composeRule.onNodeWithTag("print_preview_confirm_esign_switch").performScrollTo().performClick()
        composeRule.onNodeWithTag("confirm_and_print_color_button").performClick()

        assertNotNull(capturedConfirmation)
        assertEquals(OfficialSignerRole.CONSULTANT, capturedConfirmation?.role)
        assertEquals("Dr. Khaled Mansour", capturedConfirmation?.signerName)
        assertTrue(capturedConfirmation?.privacyConfirmed == true)
        assertTrue(capturedConfirmation?.electronicSignatureConfirmed == true)
        assertTrue(!capturedConfirmation?.actualTimestamp.isNullOrBlank())
        assertTrue(!capturedConfirmation?.tamperDigest.isNullOrBlank())
    }

    @Test
    fun bilingualStrings_containSettingsBiometricAndDocumentSignatureLabels() {
        listOf(EnglishStrings, ArabicStrings).forEach { strings ->
            assertTrue(strings.settingsTitle.isNotBlank())
            assertTrue(strings.settingsSubtitle.isNotBlank())
            assertTrue(strings.openSettingsAction.isNotBlank())
            assertTrue(strings.biometricToggleTitle.isNotBlank())
            assertTrue(strings.biometricGateTitle.isNotBlank())
            assertTrue(strings.biometricUnlockButton.isNotBlank())
            assertTrue(strings.biometricRelockNowAction.isNotBlank())
            assertTrue(strings.signMedicalDocumentTitle.isNotBlank())
            assertTrue(strings.signMedicalDocumentAction.isNotBlank())
            assertTrue(strings.signedDocumentsGalleryTitle.isNotBlank())
            assertTrue(strings.saveSignatureToFirestoreAction.isNotBlank())
            assertTrue(strings.signatureDrawRequiredMsg.isNotBlank())
            assertTrue(strings.docTypeMedicalRecord.isNotBlank())
            assertTrue(strings.docTypePatientProfile.isNotBlank())
            assertTrue(strings.docTypeVisitConsent.isNotBlank())
        }
    }

    @Test
    fun languagePreferences_persistsThemeLanguageAndBiometricLockInDataStore() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = LanguagePreferences(context)

        prefs.setThemeMode(ClinicThemeMode.DARK)
        prefs.setLanguage(ClinicLanguage.AR)
        prefs.setBiometricLockEnabled(false)

        assertEquals(ClinicThemeMode.DARK, prefs.themeModeFlow.first())
        assertEquals(ClinicLanguage.AR, prefs.languageFlow.first())
        assertFalse(prefs.biometricLockEnabledFlow.first())

        prefs.setThemeMode(ClinicThemeMode.LIGHT)
        prefs.setLanguage(ClinicLanguage.EN)
        prefs.setBiometricLockEnabled(true)

        assertEquals(ClinicThemeMode.LIGHT, prefs.themeModeFlow.first())
        assertEquals(ClinicLanguage.EN, prefs.languageFlow.first())
        assertTrue(prefs.biometricLockEnabledFlow.first())
    }

    @Test
    fun settingsScreen_switchesThemeLanguageBiometricAndRelocksVault() {
        var selectedTheme: ClinicThemeMode? = null
        var selectedLang: ClinicLanguage? = null
        var toggledBiometric: Boolean? = null
        var relocked = false

        composeRule.setContent {
            CareClinicTheme(themeMode = ClinicThemeMode.LIGHT) {
                CompositionLocalProvider(
                    LocalClinicStrings provides EnglishStrings,
                    LocalClinicLanguage provides ClinicLanguage.EN,
                ) {
                    SettingsScreen(
                        userDisplayName = "Nadia Adel",
                        userEmail = "nadia@example.com",
                        activeRole = OfficialSignerRole.PATIENT_USER,
                        themeMode = ClinicThemeMode.LIGHT,
                        biometricLockEnabled = true,
                        isMedicalVaultUnlocked = true,
                        onSelectThemeMode = { selectedTheme = it },
                        onSelectLanguage = { selectedLang = it },
                        onToggleBiometricLock = { toggledBiometric = it },
                        onRelockVault = { relocked = true },
                        onSignOut = {},
                        onBack = {},
                        onNotifyMessage = {},
                        capabilityOverride = BiometricCapability.READY,
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("theme_mode_chip_dark").performClick()
        assertEquals(ClinicThemeMode.DARK, selectedTheme)

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("settings_lang_ar"))
        composeRule.onNodeWithTag("settings_lang_ar").performClick()
        assertEquals(ClinicLanguage.AR, selectedLang)

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("settings_biometric_switch"))
        composeRule.onNodeWithTag("settings_biometric_switch").performClick()
        assertEquals(false, toggledBiometric)

        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("settings_relock_button"))
        composeRule.onNodeWithTag("settings_relock_button").performClick()
        assertTrue(relocked)
    }

    @Test
    fun biometricProtectedGate_protectsVaultWhenLockedAndRevealsWhenUnlockedOrFallback() {
        var unlockedCallbackCount = 0
        composeRule.setContent {
            CareClinicTheme {
                CompositionLocalProvider(
                    LocalClinicStrings provides EnglishStrings,
                    LocalClinicLanguage provides ClinicLanguage.EN,
                ) {
                    BiometricProtectedGate(
                        biometricLockEnabled = true,
                        isUnlocked = false,
                        onUnlocked = { unlockedCallbackCount++ },
                        capabilityOverride = BiometricCapability.NONE_ENROLLED,
                    ) {
                        androidx.compose.material3.Text(
                            text = "Sensitive Medical Vault Content",
                            modifier = androidx.compose.ui.Modifier.testTag("protected_vault_content"),
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("biometric_lock_gate").assertIsDisplayed()
        composeRule.onNodeWithTag("biometric_unlock_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("biometric_fallback_notice").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("protected_vault_content").assertDoesNotExist()

        composeRule.onNodeWithTag("biometric_fallback_continue_button").performScrollTo().performClick()
        assertEquals(1, unlockedCallbackCount)
    }

    @Test
    fun biometricProtectedGate_revealsProtectedContentImmediatelyWhenUnlocked() {
        composeRule.setContent {
            CareClinicTheme {
                CompositionLocalProvider(
                    LocalClinicStrings provides EnglishStrings,
                    LocalClinicLanguage provides ClinicLanguage.EN,
                ) {
                    BiometricProtectedGate(
                        biometricLockEnabled = true,
                        isUnlocked = true,
                        onUnlocked = {},
                        capabilityOverride = BiometricCapability.READY,
                    ) {
                        androidx.compose.material3.Text(
                            text = "Sensitive Medical Vault Content",
                            modifier = androidx.compose.ui.Modifier.testTag("protected_vault_content"),
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("protected_vault_content").assertIsDisplayed()
        composeRule.onNodeWithTag("biometric_lock_gate").assertDoesNotExist()
    }

    @Test
    fun documentSignatureGalleryAndSheet_validateEmptyPadAndRenderBase64Signature() {
        val bmp = Bitmap.createBitmap(64, 32, Bitmap.Config.ARGB_8888)
        Canvas(bmp).drawColor(AndroidColor.BLUE)
        val baos = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.PNG, 90, baos)
        val validPngBase64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        bmp.recycle()

        assertNotNull(decodeBase64PngBitmap(validPngBase64))
        assertNull(decodeBase64PngBitmap(""))

        val savedDoc = DocumentSignature(
            id = "sig_1",
            userId = "uid-1",
            documentId = "rec_1",
            documentType = DocumentSignature.TYPE_MEDICAL_RECORD,
            documentTitle = "Chemotherapy Cycle Consent",
            signerName = "Nadia Adel",
            signerRole = "patient_user",
            sessionEmail = "nadia@example.com",
            signatureImageBase64 = validPngBase64,
            tamperDigest = "A1B2-C3D4-E5F6-7788",
            signedAtLabel = "2026-11-30 14:30:00",
        )
        var deletedSigId = ""
        var savedAttempted = false

        val showSheet = androidx.compose.runtime.mutableStateOf(false)

        composeRule.setContent {
            CareClinicTheme {
                CompositionLocalProvider(
                    LocalClinicStrings provides EnglishStrings,
                    LocalClinicLanguage provides ClinicLanguage.EN,
                ) {
                    SignedDocumentsGalleryCard(
                        signaturesState = UiState.Success(listOf(savedDoc)),
                        onSignNewClick = { showSheet.value = true },
                        onDeleteSignature = { deletedSigId = it },
                    )
                    if (showSheet.value) {
                        DocumentSignatureSheet(
                            initialDocumentId = "rec_2",
                            initialDocumentType = DocumentSignature.TYPE_VISIT_CONSENT,
                            initialDocumentTitle = "Visit Consent Form",
                            signerName = "Nadia Adel",
                            signerRole = OfficialSignerRole.PATIENT_USER,
                            sessionEmail = "nadia@example.com",
                            isSubmitting = false,
                            onDismiss = { showSheet.value = false },
                            onSaveSignature = { _, _, _, _, _, _, _, _, _ -> savedAttempted = true },
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("signed_documents_gallery_card").assertIsDisplayed()
        composeRule.onNodeWithTag("signed_document_card_sig_1").assertIsDisplayed()
        composeRule.onNodeWithText("Chemotherapy Cycle Consent").assertIsDisplayed()
        composeRule.onNodeWithTag("delete_signed_document_sig_1").performClick()
        assertEquals("sig_1", deletedSigId)

        composeRule.onNodeWithTag("open_new_document_signature_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("document_signature_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("save_document_signature_button").performScrollTo().performClick()
        assertFalse(savedAttempted)
        composeRule.onNodeWithTag("document_signature_error").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun qrVerify_supportsColorPrintVerifiedPayloadAndRejectsTamperedSeal() {
        val digest = OfficialSignatureSeal.computeTamperDigest(
            documentType = "HealthRecord",
            referenceId = "REC-2030-99",
            timestamp = "2030-05-01 11:20:00",
            extraPayload = "COLOR_PRINT_PREVIEW|consultant|Dr. Khaled Mansour",
        )
        val printQr = "NCCC-VERIFIED|HealthRecord|REC-2030-99|2030-05-01 11:20:00|$digest|role=consultant|signer=Dr. Khaled Mansour|${OfficialSignatureSeal.DEVELOPER_SIGNATURE_NAME}"
        val valid = QrBarcodeSecurityService.verifyQrPayloadIntegrity(printQr)
        assertTrue(valid.isValid)
        assertEquals("HealthRecord", valid.documentType)
        assertEquals("REC-2030-99", valid.referenceId)
        assertEquals(digest, valid.computedDigest)

        val tampered = printQr.replace(OfficialSignatureSeal.DEVELOPER_SIGNATURE_NAME, "TamperedUser")
        val invalid = QrBarcodeSecurityService.verifyQrPayloadIntegrity(tampered)
        assertFalse(invalid.isValid)
    }

    @Test
    fun healthRecordsScreen_rendersTimelineAndPrintRecordAction() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val rec1 = HealthRecord(
            id = "rec_t1",
            visitDate = "2026-11-28",
            doctorName = "Dr. Karim Mansour",
            specialty = "Medical Oncology",
            diagnosis = "Targeted Therapy Cycle 3",
            treatmentNotes = "Excellent tolerance, labs normal.",
            medications = "Tamoxifen 20 mg",
            followUpDate = "2026-12-12",
        )
        val rec2 = HealthRecord(
            id = "rec_t2",
            visitDate = "2026-10-15",
            doctorName = "Dr. Salma El-Sayed",
            specialty = "Radiation Oncology",
            diagnosis = "Radiation Planning Scan",
            treatmentNotes = "CT simulation completed.",
        )

        val spec = DigitalColorPrintManager.buildHealthRecordSpec(
            context = context,
            record = rec1,
            patientName = "Nadia Adel",
            patientEmail = "nadia@example.com",
        )
        assertEquals("HealthRecord", spec.documentType)
        assertEquals("rec_t1", spec.referenceId)
        assertEquals(OfficialSignerRole.DOCTOR, spec.defaultRole)

        composeRule.setContent {
            CareClinicTheme {
                CompositionLocalProvider(
                    LocalClinicStrings provides EnglishStrings,
                    LocalClinicLanguage provides ClinicLanguage.EN,
                ) {
                    HealthRecordsScreen(
                        recordsState = UiState.Success(listOf(rec1, rec2)),
                        isSubmitting = false,
                        onAddRecord = { _, _, _, _, _, _, _, onDone -> onDone() },
                        onUpdateRecord = { _, _, _, _, _, _, _, _, onDone -> onDone() },
                        onDeleteRecord = {},
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("treatment_timeline_header"))
        composeRule.onNodeWithTag("treatment_timeline_header").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("health_record_card_rec_t1"))
        composeRule.onNodeWithTag("health_record_card_rec_t1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("print_health_record_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("sign_health_record_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun apkDownloadCard_displaysRealExportAndVerifiedCloudReleaseWithQrDialog() {
        val cloudRelease = AppReleaseConfig(
            id = "latest",
            versionName = "2.5.0",
            apkDownloadUrl = "https://github.com/nccc-clinic/app/releases/download/v2.5.0/NCCC-NasrCity.apk",
            sha256Checksum = "abcdef1234567890",
            releaseNotes = "Verified production release",
        )
        composeRule.setContent {
            CareClinicTheme {
                CompositionLocalProvider(
                    LocalClinicStrings provides EnglishStrings,
                    LocalClinicLanguage provides ClinicLanguage.EN,
                ) {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                    ) {
                        ApkDownloadCard(
                            latestCloudRelease = cloudRelease,
                            onNotifyMessage = {},
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("apk_download_share_card").assertIsDisplayed()
        composeRule.onNodeWithTag("apk_verified_cloud_release_box").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("apk_verify_cloud_link_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("apk_cloud_download_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("apk_share_real_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("apk_save_real_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("apk_wifi_link_toggle_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("apk_real_compatibility_note").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("apk_cloud_qr_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("apk_trial_qr_dialog").assertIsDisplayed()
    }

    @Test
    fun apkDownloadCard_whenNoCloudReleaseShowsHonestZeroFakeLinkGuidance() {
        composeRule.setContent {
            CareClinicTheme {
                CompositionLocalProvider(
                    LocalClinicStrings provides EnglishStrings,
                    LocalClinicLanguage provides ClinicLanguage.EN,
                ) {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                    ) {
                        ApkDownloadCard(
                            latestCloudRelease = null,
                            onNotifyMessage = {},
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("apk_cloud_release_pending_box").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun localApkHttpServer_servesHtmlPortalAndRealApkBytesAndVerifierProbesLive() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempApk = File(context.cacheDir, "test_sample.apk")
        val payloadBytes = "PK\u0003\u0004NCCC_TEST_APK_PAYLOAD".toByteArray(Charsets.UTF_8)
        tempApk.writeBytes(payloadBytes)
        val originalSourceDir = context.applicationInfo.sourceDir
        context.applicationInfo.sourceDir = tempApk.absolutePath

        val server = LocalApkHttpServer()
        try {
            var startedUrl: String? = null
            var errorMsg: String? = null
            val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO)

            server.start(
                context = context,
                scope = scope,
                onStarted = { url -> startedUrl = url },
                onError = { err -> errorMsg = err },
            )
            val deadlineMs = System.currentTimeMillis() + 5000L
            while (startedUrl == null && errorMsg == null && System.currentTimeMillis() < deadlineMs) {
                org.robolectric.shadows.ShadowLooper.idleMainLooper()
                Thread.sleep(25)
            }
            assertNull("Server failed to start: $errorMsg", errorMsg)
            assertNotNull("Timed out waiting for LocalApkHttpServer to start", startedUrl)

            val loopbackApkUrl = startedUrl!!.replace(Regex("http://[^:]+:"), "http://127.0.0.1:")
            val conn = (URL(loopbackApkUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 3000
                readTimeout = 3000
            }
            assertEquals(200, conn.responseCode)
            assertEquals("application/vnd.android.package-archive", conn.contentType)
            val downloaded = conn.inputStream.use { it.readBytes() }
            assertEquals(payloadBytes.toList(), downloaded.toList())
            conn.disconnect()

            val loopbackPortalUrl = loopbackApkUrl.substringBeforeLast('/') + "/"
            val portalConn = (URL(loopbackPortalUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 3000
                readTimeout = 3000
            }
            assertEquals(200, portalConn.responseCode)
            assertTrue(portalConn.contentType.contains("text/html"))
            val portalHtml = portalConn.inputStream.bufferedReader().use { it.readText() }
            assertTrue(portalHtml.contains("/NCCC-NasrCity.apk"))
            portalConn.disconnect()

            val liveLocalProbe = ApkShareManager.verifyRemoteDownloadUrl(loopbackApkUrl, requireHttps = false)
            assertTrue(liveLocalProbe.isReachable)
            assertEquals(200, liveLocalProbe.httpCode)

            val nonHttpsRejected = ApkShareManager.verifyRemoteDownloadUrl(loopbackApkUrl, requireHttps = true)
            assertFalse(nonHttpsRejected.isReachable)
        } finally {
            server.stop()
            context.applicationInfo.sourceDir = originalSourceDir
            tempApk.delete()
        }
    }
}



