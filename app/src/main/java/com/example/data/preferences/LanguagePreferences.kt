package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.localization.ClinicLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.clinicDataStore: DataStore<Preferences> by preferencesDataStore(name = "clinic_prefs")

enum class ClinicThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
}

class LanguagePreferences(private val context: Context) {

    private val languageKey = stringPreferencesKey("app_language")
    private val themeModeKey = stringPreferencesKey("app_theme_mode")
    private val biometricLockKey = booleanPreferencesKey("biometric_lock_enabled")

    val languageFlow: Flow<ClinicLanguage> = context.clinicDataStore.data.map { prefs ->
        when (prefs[languageKey]) {
            ClinicLanguage.AR.code -> ClinicLanguage.AR
            ClinicLanguage.EN.code -> ClinicLanguage.EN
            else -> if (Locale.getDefault().language == "ar") ClinicLanguage.AR else ClinicLanguage.EN
        }
    }

    val themeModeFlow: Flow<ClinicThemeMode> = context.clinicDataStore.data.map { prefs ->
        when (prefs[themeModeKey]) {
            ClinicThemeMode.LIGHT.code -> ClinicThemeMode.LIGHT
            ClinicThemeMode.DARK.code -> ClinicThemeMode.DARK
            else -> ClinicThemeMode.SYSTEM
        }
    }

    val biometricLockEnabledFlow: Flow<Boolean> = context.clinicDataStore.data.map { prefs ->
        prefs[biometricLockKey] ?: true
    }

    suspend fun setLanguage(language: ClinicLanguage) {
        context.clinicDataStore.edit { prefs ->
            prefs[languageKey] = language.code
        }
    }

    suspend fun setThemeMode(mode: ClinicThemeMode) {
        context.clinicDataStore.edit { prefs ->
            prefs[themeModeKey] = mode.code
        }
    }

    suspend fun setBiometricLockEnabled(enabled: Boolean) {
        context.clinicDataStore.edit { prefs ->
            prefs[biometricLockKey] = enabled
        }
    }
}
