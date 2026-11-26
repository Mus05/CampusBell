package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.campusDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "campusbell_preferences"
)

data class CampusPreferences(
    val semesterName: String = "Fall Semester",
    val defaultReminderMinutes: Int = 15,
    val use24HourFormat: Boolean = false,
    val showWeekend: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = true
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val SEMESTER_NAME = stringPreferencesKey("semester_name")
        val DEFAULT_REMINDER_MINUTES = intPreferencesKey("default_reminder_minutes")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val SHOW_WEEKEND = booleanPreferencesKey("show_weekend")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    val preferencesFlow: Flow<CampusPreferences> = context.campusDataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.name
        val parsedTheme = runCatching { AppThemeMode.valueOf(themeStr) }
            .getOrDefault(AppThemeMode.SYSTEM)
        CampusPreferences(
            semesterName = prefs[Keys.SEMESTER_NAME] ?: "Fall Semester",
            defaultReminderMinutes = prefs[Keys.DEFAULT_REMINDER_MINUTES] ?: 15,
            use24HourFormat = prefs[Keys.USE_24_HOUR] ?: false,
            showWeekend = prefs[Keys.SHOW_WEEKEND] ?: false,
            themeMode = parsedTheme,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
        )
    }

    suspend fun getPreferencesOnce(): CampusPreferences = preferencesFlow.first()

    suspend fun setSemesterName(name: String) {
        context.campusDataStore.edit { it[Keys.SEMESTER_NAME] = name.trim().ifEmpty { "Fall Semester" } }
    }

    suspend fun setDefaultReminderMinutes(minutes: Int) {
        context.campusDataStore.edit { it[Keys.DEFAULT_REMINDER_MINUTES] = minutes }
    }

    suspend fun setUse24HourFormat(use24Hour: Boolean) {
        context.campusDataStore.edit { it[Keys.USE_24_HOUR] = use24Hour }
    }

    suspend fun setShowWeekend(showWeekend: Boolean) {
        context.campusDataStore.edit { it[Keys.SHOW_WEEKEND] = showWeekend }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.campusDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.campusDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }
}
