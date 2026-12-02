package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.model.Appointment
import com.example.data.model.CommitteeCaseBooking
import com.example.data.model.OutpatientBooking
import com.example.data.model.PatientMedication
import com.google.firebase.Firebase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.firebase.messaging.messaging
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object NotificationHelper {
    const val CHANNEL_ID = "nccc_appointment_reminders"
    private const val PREFS_NAME = "nccc_notification_prefs"
    private const val KEY_FCM_TOKEN = "fcm_token"
    private const val KEY_REMINDERS_ENABLED = "reminders_enabled"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Appointment Reminders",
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = "N.C.C.C reminders delivered 1 hour before scheduled doctor, clinic, and committee visits."
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showAppointmentNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
    ) {
        ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (se: SecurityException) {
            Log.w(TAG, "Notification permission rejected by system: ${se.message}")
        }
    }

    fun saveFcmToken(context: Context, token: String) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FCM_TOKEN, token)
            .apply()
    }

    fun getCachedFcmToken(context: Context): String {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_FCM_TOKEN, "")
            .orEmpty()
    }

    fun isRemindersEnabled(context: Context): Boolean {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_REMINDERS_ENABLED, true)
    }

    fun setRemindersEnabled(context: Context, enabled: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_REMINDERS_ENABLED, enabled)
            .apply()
    }

    suspend fun syncFcmRegistration(context: Context, patientUid: String): String {
        return runCatching {
            val token = Firebase.messaging.token.await()
            if (token.isNotBlank()) {
                saveFcmToken(context, token)
            }
            if (patientUid.isNotBlank()) {
                val safeTopic = "patient_${patientUid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")}"
                Firebase.messaging.subscribeToTopic(safeTopic).await()
                Firebase.messaging.subscribeToTopic("nccc_appointment_reminders").await()
            }
            token
        }.onFailure { err ->
            Log.w(TAG, "FCM token/topic sync deferred: ${err.message}")
        }.getOrElse {
            getCachedFcmToken(context)
        }
    }

    private const val TAG = "NcccNotifications"
}

class NcccFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        NotificationHelper.saveFcmToken(applicationContext, token)
        Log.i(TAG, "Refreshed FCM device token received.")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val notifTitle = message.notification?.title
            ?: data["title"]
            ?: "N.C.C.C Appointment Reminder"
        val doctorName = data["doctorName"].orEmpty()
        val dateIso = data["appointmentDate"].orEmpty()
        val timeLabel = data["appointmentTime"].orEmpty()
        val fallbackBody = if (doctorName.isNotBlank() || timeLabel.isNotBlank()) {
            "Reminder: Upcoming visit with $doctorName ($dateIso $timeLabel) in 1 hour."
        } else {
            "You have an upcoming appointment at Oncology Center in Nasr City (N.C.C.C)."
        }
        val notifBody = message.notification?.body ?: data["body"] ?: fallbackBody
        val stableId = (data["appointmentId"] ?: message.messageId ?: notifBody).hashCode()
        NotificationHelper.showAppointmentNotification(
            context = applicationContext,
            notificationId = stableId,
            title = notifTitle,
            body = notifBody,
        )
    }

    companion object {
        private const val TAG = "NcccFcmService"
    }
}

class AppointmentReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "Appointment in 1 Hour"
        val body = inputData.getString(KEY_BODY) ?: "Your N.C.C.C visit starts in 60 minutes."
        val notifId = inputData.getInt(KEY_NOTIFICATION_ID, 1001)
        NotificationHelper.showAppointmentNotification(
            context = applicationContext,
            notificationId = notifId,
            title = title,
            body = body,
        )
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "reminder_title"
        const val KEY_BODY = "reminder_body"
        const val KEY_NOTIFICATION_ID = "reminder_notification_id"
    }
}

object AppointmentReminderScheduler {
    private const val ONE_HOUR_MILLIS = 60L * 60L * 1000L
    private const val WORK_TAG = "nccc_1h_reminder"

    fun syncUpcomingOneHourReminders(
        context: Context,
        enabled: Boolean,
        appointments: List<Appointment>,
        outpatientBookings: List<OutpatientBooking>,
        committeeCases: List<CommitteeCaseBooking>,
    ): Int {
        val appContext = context.applicationContext
        val workManager = WorkManager.getInstance(appContext)
        if (!enabled) {
            workManager.cancelAllWorkByTag(WORK_TAG)
            return 0
        }

        val nowMillis = System.currentTimeMillis()
        var scheduledCount = 0

        appointments.forEach { appt ->
            val workName = "reminder_appt_${appt.id}"
            if (appt.status == Appointment.STATUS_CONFIRMED) {
                val scheduled = scheduleIfFuture(
                    workManager = workManager,
                    workName = workName,
                    dateIso = appt.appointmentDate,
                    timeLabel = appt.appointmentTime,
                    nowMillis = nowMillis,
                    title = "Appointment in 1 Hour • N.C.C.C",
                    body = "${appt.doctorName} (${appt.specialty}) at ${appt.appointmentTime} on ${appt.appointmentDate}.",
                )
                if (scheduled) scheduledCount++
            } else {
                workManager.cancelUniqueWork(workName)
            }
        }

        outpatientBookings.forEach { booking ->
            val workName = "reminder_clinic_${booking.id}"
            val isActive = booking.approvalStatus != OutpatientBooking.APPROVAL_CANCELLED &&
                booking.approvalStatus != OutpatientBooking.APPROVAL_REJECTED
            if (isActive) {
                val scheduled = scheduleIfFuture(
                    workManager = workManager,
                    workName = workName,
                    dateIso = booking.appointmentDate,
                    timeLabel = booking.appointmentTime,
                    nowMillis = nowMillis,
                    title = "Outpatient Clinic in 1 Hour • N.C.C.C",
                    body = "${booking.clinicName} with ${booking.doctorName} at ${booking.appointmentTime}.",
                )
                if (scheduled) scheduledCount++
            } else {
                workManager.cancelUniqueWork(workName)
            }
        }

        committeeCases.forEach { board ->
            val workName = "reminder_board_${board.id}"
            val isActive = board.status != CommitteeCaseBooking.STATUS_CANCELLED &&
                board.status != CommitteeCaseBooking.STATUS_REVIEWED
            if (isActive) {
                val scheduled = scheduleIfFuture(
                    workManager = workManager,
                    workName = workName,
                    dateIso = board.committeeDate,
                    timeLabel = board.committeeTime,
                    nowMillis = nowMillis,
                    title = "Medical Committee in 1 Hour • N.C.C.C",
                    body = "${board.committeeName} (${board.departmentName}) at ${board.committeeTime}.",
                )
                if (scheduled) scheduledCount++
            } else {
                workManager.cancelUniqueWork(workName)
            }
        }

        return scheduledCount
    }

    private fun scheduleIfFuture(
        workManager: WorkManager,
        workName: String,
        dateIso: String,
        timeLabel: String,
        nowMillis: Long,
        title: String,
        body: String,
    ): Boolean {
        val apptMillis = parseAppointmentDateTimeMillis(dateIso, timeLabel) ?: return false
        if (apptMillis <= nowMillis) {
            workManager.cancelUniqueWork(workName)
            return false
        }
        val triggerAtMillis = apptMillis - ONE_HOUR_MILLIS
        val delayMillis = (triggerAtMillis - nowMillis).coerceAtLeast(5_000L)

        val inputData = Data.Builder()
            .putString(AppointmentReminderWorker.KEY_TITLE, title)
            .putString(AppointmentReminderWorker.KEY_BODY, body)
            .putInt(AppointmentReminderWorker.KEY_NOTIFICATION_ID, workName.hashCode())
            .build()

        val request = OneTimeWorkRequestBuilder<AppointmentReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .addTag(WORK_TAG)
            .build()

        workManager.enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, request)
        return true
    }

    internal fun parseAppointmentDateTimeMillis(dateIso: String, timeLabel: String): Long? {
        val cleanDate = dateIso.trim()
        val cleanTime = timeLabel.trim().uppercase(Locale.ENGLISH)
        val patterns = listOf("yyyy-MM-dd hh:mm a", "yyyy-MM-dd h:mm a", "yyyy-MM-dd HH:mm")
        for (pattern in patterns) {
            val parsed = runCatching {
                val fmt = SimpleDateFormat(pattern, Locale.ENGLISH)
                fmt.isLenient = false
                fmt.parse("$cleanDate $cleanTime")?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }
}

class MedicationReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "Medication Dosage Reminder • N.C.C.C"
        val body = inputData.getString(KEY_BODY) ?: "It is time to take your prescribed daily medication."
        val notifId = inputData.getInt(KEY_NOTIFICATION_ID, 2001)
        NotificationHelper.showAppointmentNotification(
            context = applicationContext,
            notificationId = notifId,
            title = title,
            body = body,
        )
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "med_reminder_title"
        const val KEY_BODY = "med_reminder_body"
        const val KEY_NOTIFICATION_ID = "med_reminder_notification_id"
    }
}

object MedicationReminderScheduler {
    private const val MED_WORK_TAG = "nccc_medication_reminder"

    fun syncMedicationReminders(
        context: Context,
        medications: List<PatientMedication>,
        globalEnabled: Boolean = true,
    ): Int {
        val appContext = context.applicationContext
        val workManager = WorkManager.getInstance(appContext)
        workManager.cancelAllWorkByTag(MED_WORK_TAG)
        if (!globalEnabled) return 0

        val nowMillis = System.currentTimeMillis()
        var activeCount = 0

        medications
            .filter { it.remindersEnabled }
            .forEach { med ->
                med.dosageTimes.forEachIndexed { idx, timeLabel ->
                    val nextMillis = computeNextDailyOccurrenceMillis(timeLabel, nowMillis)
                    if (nextMillis != null) {
                        val delayMillis = (nextMillis - nowMillis).coerceAtLeast(5_000L)
                        val workName = "med_daily_${med.id}_$idx"
                        val bodyParts = buildString {
                            append("Take ${med.name} (${med.dosage}) at $timeLabel.")
                            if (med.instructions.isNotBlank()) {
                                append(" ${med.instructions}")
                            }
                        }
                        val inputData = Data.Builder()
                            .putString(MedicationReminderWorker.KEY_TITLE, "Dosage Time: ${med.name} • N.C.C.C")
                            .putString(MedicationReminderWorker.KEY_BODY, bodyParts)
                            .putInt(MedicationReminderWorker.KEY_NOTIFICATION_ID, workName.hashCode())
                            .build()

                        val request = PeriodicWorkRequestBuilder<MedicationReminderWorker>(24L, TimeUnit.HOURS)
                            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                            .setInputData(inputData)
                            .addTag(MED_WORK_TAG)
                            .build()

                        workManager.enqueueUniquePeriodicWork(
                            workName,
                            ExistingPeriodicWorkPolicy.UPDATE,
                            request,
                        )
                        activeCount++
                    }
                }
            }
        return activeCount
    }

    fun sendMedicationTestAlert(
        context: Context,
        medicationName: String,
        dosage: String,
        timeLabel: String,
    ) {
        NotificationHelper.showAppointmentNotification(
            context = context,
            notificationId = ("med_test_${medicationName}_$timeLabel").hashCode(),
            title = "Dosage Reminder: $medicationName • N.C.C.C",
            body = "Scheduled dose: $dosage at $timeLabel. Tap to open My Medications.",
        )
    }

    internal fun parseHourMinute(timeLabel: String): Pair<Int, Int>? {
        val clean = timeLabel.trim().uppercase(Locale.ENGLISH)
        val patterns = listOf("hh:mm a", "h:mm a", "HH:mm", "H:mm")
        for (pattern in patterns) {
            val parsed = runCatching {
                val fmt = SimpleDateFormat(pattern, Locale.ENGLISH)
                fmt.isLenient = false
                fmt.parse(clean)
            }.getOrNull()
            if (parsed != null) {
                val cal = Calendar.getInstance().apply { time = parsed }
                return cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
            }
        }
        return null
    }

    internal fun computeNextDailyOccurrenceMillis(
        timeLabel: String,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long? {
        val (hour, minute) = parseHourMinute(timeLabel) ?: return null
        val target = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return target.timeInMillis
    }
}
