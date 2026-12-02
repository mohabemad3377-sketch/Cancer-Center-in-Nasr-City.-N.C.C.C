const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTimestamp() {
  return new Date(Date.now() - 2000);
}

function validAppointment(uid, overrides = {}) {
  return {
    userId: uid,
    doctorId: "dr_sarah",
    doctorName: "Dr. Sarah Jenkins",
    specialty: "Cardiology",
    appointmentDate: "2026-11-16",
    appointmentTime: "10:30 AM",
    visitType: "in_clinic",
    status: "confirmed",
    reason: "Annual heart checkup",
    notes: "Bring lab report",
    feeUsd: 120,
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
    ...overrides,
  };
}

function validProfile(uid, overrides = {}) {
  return {
    userId: uid,
    fullName: "Alice Patient",
    phone: "+1 555 0199",
    age: 32,
    bloodType: "O+",
    allergies: "None",
    conditions: "None",
    emergencyContact: "Bob +1 555 0100",
    insuranceProvider: "BlueCare",
    email: "alice@example.com",
    nationalId: "29501011234567",
    personalPhoto: "thumb_personal_b64",
    idPhoto: "thumb_id_b64",
    idFrontPhoto: "thumb_id_front_b64",
    idBackPhoto: "thumb_id_back_b64",
    personalPhotoVerified: true,
    personalPhotoVerificationMethod: "camerax_mlkit_liveness",
    personalPhotoCapturedAt: 1731570000000,
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
    ...overrides,
  };
}

function validVital(uid, overrides = {}) {
  return {
    userId: uid,
    systolic: 120,
    diastolic: 80,
    heartRate: 72,
    weightKg: 68.5,
    bloodGlucose: 94,
    recordedDate: "2026-11-14",
    note: "Morning fasting",
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
    ...overrides,
  };
}

function validHealthRecord(uid, overrides = {}) {
  return {
    userId: uid,
    visitDate: "2026-10-18",
    doctorName: "Dr. Sarah Jenkins",
    specialty: "Cardiology",
    diagnosis: "Mild Hypertension",
    treatmentNotes: "Continue low-sodium diet, daily 30-minute walk, monitor BP twice weekly.",
    medications: "Lisinopril 10mg once daily",
    followUpDate: "2026-11-25",
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
    ...overrides,
  };
}

function validMedication(uid, overrides = {}) {
  return {
    userId: uid,
    name: "Tamoxifen",
    dosage: "20 mg",
    frequency: "once_daily",
    dosageTimes: ["08:00 AM"],
    instructions: "Take after breakfast",
    remindersEnabled: true,
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or list appointments", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/appointments`).get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/appointments/appt_1`).get());
});

test("Owner can create, list, reschedule, and cancel appointment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const apptRef = aliceDb.doc(`users/${ALICE_UID}/appointments/appt_1`);
  await assertSucceeds(apptRef.set(validAppointment(ALICE_UID)));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/appointments`).get());
  await assertSucceeds(
    apptRef.update({
      appointmentTime: "02:30 PM",
      updatedAt: pastTimestamp(),
    })
  );
  await assertSucceeds(
    apptRef.update({
      status: "cancelled",
      updatedAt: pastTimestamp(),
    })
  );
  // Terminal state locking: cannot update once cancelled
  await assertFails(
    apptRef.update({
      status: "confirmed",
      updatedAt: pastTimestamp(),
    })
  );
});

test("Cross-user access to appointments and profiles is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/appointments/appt_1`).set(validAppointment(ALICE_UID)));
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/profiles/patient`).set(validProfile(ALICE_UID)));

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection(`users/${ALICE_UID}/appointments`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/appointments/appt_1`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/profiles/patient`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/appointments/appt_2`).set(validAppointment(BOB_UID)));
});

test("Shadow update with ghost field and invalid status on create are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/appointments/appt_bad1`).set(
      validAppointment(ALICE_UID, { isVerified: true })
    )
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/appointments/appt_bad2`).set(
      validAppointment(ALICE_UID, { status: "completed" })
    )
  );
});

test("Owner can create and update patient profile, and log vitals", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.doc(`users/${ALICE_UID}/profiles/patient`);
  await assertSucceeds(profileRef.set(validProfile(ALICE_UID)));
  await assertSucceeds(
    profileRef.update({
      bloodType: "A+",
      updatedAt: pastTimestamp(),
    })
  );

  const vitalRef = aliceDb.doc(`users/${ALICE_UID}/vitals/vital_1`);
  await assertSucceeds(vitalRef.set(validVital(ALICE_UID)));
  // Vitals are immutable once logged (only create/delete)
  await assertFails(
    vitalRef.update({
      systolic: 118,
      updatedAt: pastTimestamp(),
    })
  );
});

test("Owner can create, list, get, update, and delete health records while unauth and cross-user are denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const recordRef = aliceDb.doc(`users/${ALICE_UID}/healthRecords/rec_1`);
  await assertSucceeds(recordRef.set(validHealthRecord(ALICE_UID)));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/healthRecords`).get());
  await assertSucceeds(recordRef.get());
  await assertSucceeds(
    recordRef.update({
      treatmentNotes: "BP stabilized; continue current dosage.",
      updatedAt: pastTimestamp(),
    })
  );

  // Ghost field rejected
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/healthRecords/rec_bad`).set(
      validHealthRecord(ALICE_UID, { adminFlag: true })
    )
  );

  // Unauthenticated denied
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/healthRecords`).get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/healthRecords/rec_1`).get());

  // Cross-user denied
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection(`users/${ALICE_UID}/healthRecords`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/healthRecords/rec_1`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/healthRecords/rec_2`).set(validHealthRecord(BOB_UID)));

  // Owner can delete
  await assertSucceeds(recordRef.delete());
});

test("Doctor daily schedules enforce authentication and max 20 appointments per day", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.doc("doctorSchedules/dr_sarah_2026-11-20").get());

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const scheduleRef = aliceDb.doc("doctorSchedules/dr_sarah_2026-11-20");

  // Reject creating with capacity other than 20 or bookedCount > 1
  await assertFails(
    scheduleRef.set({
      doctorId: "dr_sarah",
      dateIso: "2026-11-20",
      bookedCount: 1,
      maxDailyCapacity: 25,
      updatedAt: pastTimestamp(),
    })
  );

  // Valid create with 1/20
  await assertSucceeds(
    scheduleRef.set({
      doctorId: "dr_sarah",
      dateIso: "2026-11-20",
      bookedCount: 1,
      maxDailyCapacity: 20,
      updatedAt: pastTimestamp(),
    })
  );

  // Valid incremental step 1 -> 2
  await assertSucceeds(
    scheduleRef.update({
      bookedCount: 2,
      updatedAt: pastTimestamp(),
    })
  );

  // Seed 20/20 via rules-disabled setup and confirm 21st increment is rejected
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().doc("doctorSchedules/dr_sarah_2026-11-21").set({
      doctorId: "dr_sarah",
      dateIso: "2026-11-21",
      bookedCount: 20,
      maxDailyCapacity: 20,
      updatedAt: pastTimestamp(),
    });
  });

  await assertFails(
    aliceDb.doc("doctorSchedules/dr_sarah_2026-11-21").update({
      bookedCount: 21,
      updatedAt: pastTimestamp(),
    })
  );
});

test("Registration requests enforce pending owner submission, anti-self-approval, and developer reviewer moderation", async () => {
  const validReq = (uid, overrides = {}) => ({
    userId: uid,
    fullName: "Alice Oncology",
    phone: "+201001234567",
    email: "alice@example.com",
    nationalId: "29501011234567",
    age: 34,
    bloodType: "A+",
    insuranceProvider: "HealthCare",
    personalPhoto: "live_selfie_b64",
    idFrontPhoto: "id_front_b64",
    idBackPhoto: "id_back_b64",
    personalPhotoVerified: true,
    personalPhotoVerificationMethod: "camerax_mlkit_liveness",
    personalPhotoCapturedAt: 1731570000000,
    status: "pending",
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
    ...overrides,
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  // Owner cannot create already-approved request
  await assertFails(
    aliceDb.doc(`registrationRequests/${ALICE_UID}`).set(validReq(ALICE_UID, { status: "approved" }))
  );

  // Owner creates pending request successfully
  await assertSucceeds(
    aliceDb.doc(`registrationRequests/${ALICE_UID}`).set(validReq(ALICE_UID))
  );
  await assertSucceeds(aliceDb.doc(`registrationRequests/${ALICE_UID}`).get());

  // Non-developer cannot list queue, read another user's request, or approve own request
  await assertFails(aliceDb.collection("registrationRequests").get());
  await assertFails(bobDb.doc(`registrationRequests/${ALICE_UID}`).get());
  await assertFails(unauthDb.doc(`registrationRequests/${ALICE_UID}`).get());
  await assertFails(
    aliceDb.doc(`registrationRequests/${ALICE_UID}`).update({
      status: "approved",
      updatedAt: pastTimestamp(),
    })
  );

  // Non-developer cannot write adminRoles
  await assertFails(bobDb.doc(`adminRoles/${BOB_UID}`).set({ role: "developer" }));

  // Authorized developer reviewer can list and approve/reject requests
  const devDb = testEnv.authenticatedContext("dev_uid_1", {
    email: "emad.abrahem3377@gmail.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(devDb.collection("registrationRequests").get());
  await assertSucceeds(
    devDb.doc(`registrationRequests/${ALICE_UID}`).update({
      status: "approved",
      reviewNote: "National ID front/back and live selfie verified.",
      reviewedBy: "emad.abrahem3377@gmail.com",
      reviewedAt: pastTimestamp(),
      updatedAt: pastTimestamp(),
    })
  );

  // Developer reviewer cannot tamper with applicant personal details (only status/review metadata)
  await assertFails(
    devDb.doc(`registrationRequests/${ALICE_UID}`).update({
      nationalId: "99999999999999",
      updatedAt: pastTimestamp(),
    })
  );
});

test("Outpatient clinic schedules enforce 25 regular + 5 emergency slots/day and treating physician e-signature approval", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const schedId = "clinic_1_medical_oncology_2026-12-20";
  await assertFails(unauthDb.doc(`clinicSchedules/${schedId}`).get());

  // Cannot create with wrong capacities (e.g. 30 instead of 25+5)
  await assertFails(
    aliceDb.doc(`clinicSchedules/${schedId}`).set({
      clinicId: "clinic_1_medical_oncology",
      dateIso: "2026-12-20",
      regularBookedCount: 1,
      maxRegularCapacity: 30,
      emergencyBookedCount: 0,
      maxEmergencyCapacity: 5,
      updatedAt: pastTimestamp(),
    })
  );

  // Seed 25 regular + 5 emergency and confirm 26th regular and 6th emergency are rejected
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().doc(`clinicSchedules/${schedId}`).set({
      clinicId: "clinic_1_medical_oncology",
      dateIso: "2026-12-20",
      regularBookedCount: 25,
      maxRegularCapacity: 25,
      emergencyBookedCount: 5,
      maxEmergencyCapacity: 5,
      updatedAt: pastTimestamp(),
    });
  });

  await assertFails(
    aliceDb.doc(`clinicSchedules/${schedId}`).update({
      regularBookedCount: 26,
      updatedAt: pastTimestamp(),
    })
  );
  await assertFails(
    aliceDb.doc(`clinicSchedules/${schedId}`).update({
      emergencyBookedCount: 6,
      updatedAt: pastTimestamp(),
    })
  );

  // Emergency outpatient booking: patient cannot create pre-approved or sign it themselves
  const validEmergencyBooking = (uid, overrides = {}) => ({
    userId: uid,
    patientName: "Alice Care",
    patientPhone: "+201001234567",
    clinicId: "clinic_1_medical_oncology",
    clinicName: "Clinic 1 • Medical Oncology",
    clinicNumber: 1,
    doctorId: "dr_ahmed_elshazly",
    doctorName: "Dr. Ahmed El-Shazly",
    appointmentDate: "2026-12-21",
    appointmentTime: "10:00 AM",
    bookingTier: "emergency",
    queueNumber: 1,
    reason: "Acute post-chemo fever requiring urgent clinic review",
    notes: "Oncologist advised immediate follow-up",
    approvalStatus: "pending_doctor_signature",
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
    ...overrides,
  });

  await assertFails(
    aliceDb.doc("outpatientBookings/op_bad_preapproved").set(
      validEmergencyBooking(ALICE_UID, { approvalStatus: "doctor_signed_approved" })
    )
  );

  await assertSucceeds(
    aliceDb.doc("outpatientBookings/op_emg_1").set(validEmergencyBooking(ALICE_UID))
  );

  // Cross-user read & self-signing denied
  await assertFails(bobDb.doc("outpatientBookings/op_emg_1").get());
  await assertFails(
    aliceDb.doc("outpatientBookings/op_emg_1").update({
      approvalStatus: "doctor_signed_approved",
      physicianSignatureBase64: "fake_signature_base64_data",
      physicianSignedBy: "Self",
      physicianSignatureCode: "NCCC-FAKE",
      physicianSignedAt: pastTimestamp(),
      updatedAt: pastTimestamp(),
    })
  );

  // Authorized treating physician (doctorRoles or doctor claim) can sign electronically via app or web
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().doc("doctorRoles/doctor_uid_1").set({
      role: "doctor",
      licenseId: "EG-MED-44891",
    });
  });

  const doctorDb = testEnv.authenticatedContext("doctor_uid_1").firestore();
  await assertSucceeds(doctorDb.collection("outpatientBookings").get());

  // Signature without actual electronic signature payload must fail
  await assertFails(
    doctorDb.doc("outpatientBookings/op_emg_1").update({
      approvalStatus: "doctor_signed_approved",
      approvalChannel: "web",
      physicianSignatureBase64: "",
      physicianSignedBy: "Dr. Ahmed El-Shazly",
      physicianSignatureCode: "NCCC-ESIG-01",
      physicianSignedAt: pastTimestamp(),
      updatedAt: pastTimestamp(),
    })
  );

  // Valid electronic signature approval (simulating Web portal or App signature)
  await assertSucceeds(
    doctorDb.doc("outpatientBookings/op_emg_1").update({
      approvalStatus: "doctor_signed_approved",
      approvalChannel: "web",
      physicianSignatureBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==",
      physicianSignedBy: "Dr. Ahmed El-Shazly",
      physicianLicenseId: "EG-MED-44891",
      physicianSignatureCode: "NCCC-ESIG-OPEMG1",
      physicianNote: "Emergency slot approved & signed electronically.",
      physicianSignedAt: pastTimestamp(),
      updatedAt: pastTimestamp(),
    })
  );
});

test("Consultant medical committee enforces 10 cases per day cap and severity-ordered board review", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const schedId = "comm_medical_oncology_2026-12-22";
  await assertFails(unauthDb.doc(`committeeSchedules/${schedId}`).get());

  // Capacity must equal 10 cases/day
  await assertFails(
    aliceDb.doc(`committeeSchedules/${schedId}`).set({
      committeeId: "comm_medical_oncology",
      dateIso: "2026-12-22",
      bookedCasesCount: 1,
      maxCasesCapacity: 15,
      updatedAt: pastTimestamp(),
    })
  );

  // Seed 10/10 cases and confirm 11th case increment is rejected
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().doc(`committeeSchedules/${schedId}`).set({
      committeeId: "comm_medical_oncology",
      dateIso: "2026-12-22",
      bookedCasesCount: 10,
      maxCasesCapacity: 10,
      updatedAt: pastTimestamp(),
    });
  });

  await assertFails(
    aliceDb.doc(`committeeSchedules/${schedId}`).update({
      bookedCasesCount: 11,
      updatedAt: pastTimestamp(),
    })
  );

  const validCase = (uid, overrides = {}) => ({
    userId: uid,
    patientName: "Alice Care",
    patientPhone: "+201001234567",
    committeeId: "comm_medical_oncology",
    committeeName: "Medical Oncology Consultant Board",
    departmentId: "oncology",
    departmentName: "Medical Oncology",
    selectedByCvDoctor: "Prof. Dr. Ahmed El-Shazly",
    committeeDate: "2026-12-23",
    committeeTime: "10:30 AM",
    severityLevel: "critical",
    severityRank: 1,
    severityScore: 95,
    caseNumber: 1,
    diagnosisSummary: "Stage IIIB NSCLC requiring urgent multidisciplinary tumor board protocol",
    clinicalStage: "Stage IIIB",
    pathologyNotes: "Biopsy confirmed adenocarcinoma, EGFR pending",
    status: "scheduled",
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
    ...overrides,
  });

  await assertSucceeds(aliceDb.doc("committeeCases/case_1").set(validCase(ALICE_UID)));

  // Cross-user read & patient review decision tampering denied
  await assertFails(bobDb.doc("committeeCases/case_1").get());
  await assertFails(
    aliceDb.doc("committeeCases/case_1").update({
      status: "reviewed",
      committeeDecisionNote: "Self-approved",
      updatedAt: pastTimestamp(),
    })
  );

  // Authorized consultant/developer reviewer can list queue & update committee schedule/decision
  const devDb = testEnv.authenticatedContext("dev_comm_1", {
    email: "emad.abrahem3377@gmail.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(devDb.collection("committeeCases").get());
  await assertSucceeds(
    devDb.doc("committeeCases/case_1").update({
      committeeTime: "09:30 AM",
      status: "reviewed",
      committeeDecisionNote: "Prioritized #1 (Critical): start induction chemo immediately.",
      reviewedBy: "Prof. Dr. Ahmed El-Shazly",
      reviewedAt: pastTimestamp(),
      updatedAt: pastTimestamp(),
    })
  );
});

test("Verified HTTPS APK releases are readable by signed-in users and writable only by developers", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const devDb = testEnv.authenticatedContext("dev_uid_apk", {
    email: "emad.abrahem3377@gmail.com",
    email_verified: true,
  }).firestore();

  const validRelease = (overrides = {}) => ({
    versionName: "1.2.0",
    apkDownloadUrl: "https://releases.nccc-oncology.org/NCCC-NasrCity-v1.2.0.apk",
    sha256Checksum: "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
    releaseNotes: "Verified signed build",
    updatedBy: "emad.abrahem3377@gmail.com",
    updatedAt: pastTimestamp(),
    ...overrides,
  });

  // Unauthenticated and non-developer writes denied
  await assertFails(unauthDb.doc("appReleases/latest").get());
  await assertFails(aliceDb.doc("appReleases/latest").set(validRelease()));

  // Non-HTTPS URL rejected even for developer
  await assertFails(
    devDb.doc("appReleases/latest").set(
      validRelease({ apkDownloadUrl: "http://insecure.example.com/app.apk" })
    )
  );

  // Authorized developer publishes verified HTTPS release
  await assertSucceeds(devDb.doc("appReleases/latest").set(validRelease()));
  await assertSucceeds(aliceDb.doc("appReleases/latest").get());
});

test("Owner can create, list, update, and delete daily medications while unauth and cross-user are denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const medRef = aliceDb.doc(`users/${ALICE_UID}/medications/med_1`);

  await assertSucceeds(medRef.set(validMedication(ALICE_UID)));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/medications`).get());
  await assertSucceeds(
    medRef.update({
      remindersEnabled: false,
      dosageTimes: ["08:00 AM", "08:00 PM"],
      updatedAt: pastTimestamp(),
    })
  );

  // Reject invalid frequency or empty dosageTimes
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/medications/med_bad_freq`).set(
      validMedication(ALICE_UID, { frequency: "hourly" })
    )
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/medications/med_bad_times`).set(
      validMedication(ALICE_UID, { dosageTimes: [] })
    )
  );

  // Unauthenticated and cross-user denied
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/medications`).get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/medications/med_1`).get());

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection(`users/${ALICE_UID}/medications`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/medications/med_1`).get());
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/medications/med_2`).set(validMedication(BOB_UID))
  );

  // Owner can delete
  await assertSucceeds(medRef.delete());
});

test("Owner can create, list, read, and delete digital document signatures while unauth, cross-user, updates, and invalid images are denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const sigRef = aliceDb.doc(`users/${ALICE_UID}/documentSignatures/sig_1`);

  const validSignature = (uid, overrides = {}) => ({
    userId: uid,
    documentId: "rec_101",
    documentType: "medical_record",
    documentTitle: "Oncology Follow-Up Visit Record",
    signerName: "Alice Patient",
    signerRole: "patient_user",
    sessionEmail: "alice@example.com",
    signatureImageBase64: "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk",
    tamperDigest: "9F86D081884C7D659A2FEAA0C55AD015",
    signedAtLabel: "2026-11-30 14:20",
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
    ...overrides,
  });

  await assertSucceeds(sigRef.set(validSignature(ALICE_UID)));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/documentSignatures`).get());
  await assertSucceeds(sigRef.get());

  // Signatures are immutable audit artifacts (update denied)
  await assertFails(
    sigRef.update({
      signerName: "Tampered Name",
      updatedAt: pastTimestamp(),
    })
  );

  // Reject invalid documentType or tiny/invalid signature image
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/documentSignatures/sig_bad_type`).set(
      validSignature(ALICE_UID, { documentType: "unknown_doc" })
    )
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/documentSignatures/sig_bad_img`).set(
      validSignature(ALICE_UID, { signatureImageBase64: "short" })
    )
  );

  // Unauthenticated and cross-user access denied
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/documentSignatures`).get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/documentSignatures/sig_1`).get());

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection(`users/${ALICE_UID}/documentSignatures`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/documentSignatures/sig_1`).get());
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/documentSignatures/sig_2`).set(validSignature(BOB_UID))
  );

  // Owner can delete
  await assertSucceeds(sigRef.delete());
});


