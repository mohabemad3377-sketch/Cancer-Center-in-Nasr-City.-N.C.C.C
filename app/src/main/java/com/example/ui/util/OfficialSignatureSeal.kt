package com.example.ui.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OfficialSignatureSeal {
    const val DEVELOPER_SIGNATURE_NAME = "AboYoussefJokerEgypt 7.7"
    const val FOUNDER_ORG_NAME = "Alpha DataPulse Egypt"
    const val OFFICIAL_SIGNER_DISPLAY = "$DEVELOPER_SIGNATURE_NAME • $FOUNDER_ORG_NAME"

    private const val PREFS_NAME = "nccc_patient_signatures"
    private const val KEY_LATEST = "sig_latest"

    fun currentTimestampFormatted(date: Date = Date()): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH).format(date)
    }

    fun currentDateFormatted(date: Date = Date()): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(date)
    }

    fun computeTamperDigest(
        documentType: String,
        referenceId: String,
        timestamp: String,
        extraPayload: String = "",
    ): String {
        val raw = "$DEVELOPER_SIGNATURE_NAME|$FOUNDER_ORG_NAME|$documentType|$referenceId|$timestamp|$extraPayload"
        val digestBytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        val hex = digestBytes.take(8).joinToString("") { byte -> "%02X".format(byte) }
        return hex.chunked(4).joinToString("-")
    }

    fun isEmergencyOrUrgentReason(text: String): Boolean {
        val normalized = text.trim().lowercase(Locale.ENGLISH)
        if (normalized.isEmpty()) return false
        val keywords = listOf(
            "emergency",
            "urgent",
            "critical",
            "severe",
            "stat",
            "طوارئ",
            "طارئ",
            "طارئة",
            "عاجل",
            "عاجلة",
            "حرج",
            "حرجة",
            "قصوى",
        )
        return keywords.any { normalized.contains(it) }
    }

    fun appendSignatureMetadataNote(
        baseNotes: String,
        documentType: String,
        referenceKey: String,
        timestamp: String,
        hasPatientEsign: Boolean,
        isEmergency: Boolean,
        maxLen: Int = 490,
    ): String {
        val digest = computeTamperDigest(
            documentType = documentType,
            referenceId = referenceKey,
            timestamp = timestamp,
            extraPayload = "patient=$hasPatientEsign|emergency=$isEmergency",
        )
        val eSignTag = buildString {
            append("[Official E-Sign: ")
            append(DEVELOPER_SIGNATURE_NAME)
            append(" | ")
            append(FOUNDER_ORG_NAME)
            append(" | ")
            append(timestamp)
            append(" | SHA256:")
            append(digest)
            if (hasPatientEsign) {
                append(if (isEmergency) " | Emergency Patient-Signed" else " | Patient-Signed")
            }
            append("]")
        }
        val cleanBase = baseNotes.trim()
        if (cleanBase.isEmpty()) {
            return eSignTag.take(maxLen)
        }
        val availableForBase = (maxLen - eSignTag.length - 1).coerceAtLeast(0)
        val clippedBase = if (cleanBase.length > availableForBase) {
            cleanBase.take(availableForBase).trimEnd()
        } else {
            cleanBase
        }
        return if (clippedBase.isEmpty()) eSignTag.take(maxLen) else "$clippedBase\n$eSignTag"
    }

    fun savePatientSignature(
        context: Context,
        key: String,
        signatureBase64: String,
    ) {
        if (signatureBase64.isBlank()) return
        runCatching {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putString("sig_$key", signatureBase64)
                .putString(KEY_LATEST, signatureBase64)
                .apply()
        }
    }

    fun loadPatientSignatureBitmap(
        context: Context,
        vararg candidateKeys: String,
    ): Bitmap? {
        return runCatching {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val b64 = candidateKeys
                .asSequence()
                .filter { it.isNotBlank() }
                .mapNotNull { prefs.getString("sig_$it", null) }
                .firstOrNull { it.isNotBlank() }
                ?: prefs.getString(KEY_LATEST, null)
                ?: return null
            decodeBase64Bitmap(b64)
        }.getOrNull()
    }

    fun decodeBase64Bitmap(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return runCatching {
            val raw = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(raw, 0, raw.size)
        }.getOrNull()
    }
}
