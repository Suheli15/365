package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "taka_challenge_prefs")

class PreferencesStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("app_language")
        val BACKUP_ENABLED = booleanPreferencesKey("backup_enabled")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    }

    val preferencesFlow: Flow<LocalPreferences> = context.dataStore.data.map { prefs ->
        LocalPreferences(
            themeMode = ThemeMode.fromRaw(prefs[Keys.THEME_MODE]),
            language = AppLanguage.fromRaw(prefs[Keys.LANGUAGE]),
            backupEnabled = prefs[Keys.BACKUP_ENABLED] ?: true,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = (prefs[Keys.REMINDER_HOUR] ?: 21).coerceIn(0, 23),
            reminderMinute = (prefs[Keys.REMINDER_MINUTE] ?: 0).coerceIn(0, 59)
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.value }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setBackupEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BACKUP_ENABLED] = enabled }
    }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun applyRemoteSettings(settings: UserSettings) {
        context.dataStore.edit {
            it[Keys.THEME_MODE] = ThemeMode.fromRaw(settings.themeMode).value
            it[Keys.BACKUP_ENABLED] = settings.backupEnabled
            it[Keys.REMINDER_ENABLED] = settings.reminderEnabled
            it[Keys.REMINDER_HOUR] = settings.reminderHour.toInt().coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = settings.reminderMinute.toInt().coerceIn(0, 59)
        }
    }
}
