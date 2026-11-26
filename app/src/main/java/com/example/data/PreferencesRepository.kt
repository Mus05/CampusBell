package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.campusDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "campus_bell_prefs"
)

data class CampusPreferences(
    val semesterName: String = "Fall 2026",
    val use24HourClock: Boolean = false,
    val showWeekends: Boolean = false,
    val defaultReminderMinutes: Int = 15,
    val defaultClassDurationMinutes: Int = 90,
    val notificationsEnabled: Boolean = true,
    val vibrateEnabled: Boolean = true,
    val ringtoneUri: String = "",
    val ringtoneTitle: String = "System Default",
    val notificationChannelVersion: Int = 1,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val dynamicIslandEnabled: Boolean = false,
    val dynamicIslandScale: Float = 1.0f,
    val dynamicIslandOffsetX: Float = 0.0f,
    val dynamicIslandOffsetYDp: Int = 8
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SEMESTER_NAME = stringPreferencesKey("semester_name")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val SHOW_WEEKENDS = booleanPreferencesKey("show_weekends")
        val DEFAULT_REMINDER_MINUTES = intPreferencesKey("default_reminder_minutes")
        val DEFAULT_CLASS_DURATION = intPreferencesKey("default_class_duration")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val VIBRATE_ENABLED = booleanPreferencesKey("vibrate_enabled")
        val RINGTONE_URI = stringPreferencesKey("ringtone_uri")
        val RINGTONE_TITLE = stringPreferencesKey("ringtone_title")
        val CHANNEL_VERSION = intPreferencesKey("notification_channel_version")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_ISLAND_ENABLED = booleanPreferencesKey("dynamic_island_enabled")
        val DYNAMIC_ISLAND_SCALE = floatPreferencesKey("dynamic_island_scale")
        val DYNAMIC_ISLAND_OFFSET_X = floatPreferencesKey("dynamic_island_offset_x")
        val DYNAMIC_ISLAND_OFFSET_Y_DP = intPreferencesKey("dynamic_island_offset_y_dp")
    }

    val preferencesFlow: Flow<CampusPreferences> = context.campusDataStore.data.map { prefs ->
        CampusPreferences(
            semesterName = prefs[Keys.SEMESTER_NAME] ?: "Fall 2026",
            use24HourClock = prefs[Keys.USE_24_HOUR] ?: false,
            showWeekends = prefs[Keys.SHOW_WEEKENDS] ?: false,
            defaultReminderMinutes = prefs[Keys.DEFAULT_REMINDER_MINUTES] ?: 15,
            defaultClassDurationMinutes = prefs[Keys.DEFAULT_CLASS_DURATION] ?: 90,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            vibrateEnabled = prefs[Keys.VIBRATE_ENABLED] ?: true,
            ringtoneUri = prefs[Keys.RINGTONE_URI] ?: "",
            ringtoneTitle = prefs[Keys.RINGTONE_TITLE] ?: "System Default",
            notificationChannelVersion = prefs[Keys.CHANNEL_VERSION] ?: 1,
            themeMode = prefs[Keys.THEME_MODE]?.let { raw ->
                runCatching { AppThemeMode.valueOf(raw) }.getOrDefault(AppThemeMode.SYSTEM)
            } ?: AppThemeMode.SYSTEM,
            dynamicIslandEnabled = prefs[Keys.DYNAMIC_ISLAND_ENABLED] ?: false,
            dynamicIslandScale = prefs[Keys.DYNAMIC_ISLAND_SCALE] ?: 1.0f,
            dynamicIslandOffsetX = prefs[Keys.DYNAMIC_ISLAND_OFFSET_X] ?: 0.0f,
            dynamicIslandOffsetYDp = prefs[Keys.DYNAMIC_ISLAND_OFFSET_Y_DP] ?: 8
        )
    }

    suspend fun getSnapshot(): CampusPreferences = preferencesFlow.first()

    suspend fun setSemesterName(name: String) {
        context.campusDataStore.edit { it[Keys.SEMESTER_NAME] = name.trim().ifEmpty { "Fall 2026" } }
    }

    suspend fun setUse24HourClock(use24Hour: Boolean) {
        context.campusDataStore.edit { it[Keys.USE_24_HOUR] = use24Hour }
    }

    suspend fun setShowWeekends(show: Boolean) {
        context.campusDataStore.edit { it[Keys.SHOW_WEEKENDS] = show }
    }

    suspend fun setDefaultReminderMinutes(minutes: Int) {
        context.campusDataStore.edit { it[Keys.DEFAULT_REMINDER_MINUTES] = minutes }
    }

    suspend fun setDefaultClassDurationMinutes(minutes: Int) {
        context.campusDataStore.edit { it[Keys.DEFAULT_CLASS_DURATION] = minutes }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.campusDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setVibrateEnabled(enabled: Boolean): CampusPreferences {
        context.campusDataStore.edit { prefs ->
            prefs[Keys.VIBRATE_ENABLED] = enabled
            val nextVersion = (prefs[Keys.CHANNEL_VERSION] ?: 1) + 1
            prefs[Keys.CHANNEL_VERSION] = nextVersion
        }
        return getSnapshot()
    }

    suspend fun setRingtone(uri: String, title: String): CampusPreferences {
        context.campusDataStore.edit { prefs ->
            prefs[Keys.RINGTONE_URI] = uri
            prefs[Keys.RINGTONE_TITLE] = title.ifBlank { "System Default" }
            val nextVersion = (prefs[Keys.CHANNEL_VERSION] ?: 1) + 1
            prefs[Keys.CHANNEL_VERSION] = nextVersion
        }
        return getSnapshot()
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.campusDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicIslandEnabled(enabled: Boolean) {
        context.campusDataStore.edit { it[Keys.DYNAMIC_ISLAND_ENABLED] = enabled }
    }

    suspend fun setDynamicIslandScale(scale: Float) {
        context.campusDataStore.edit {
            it[Keys.DYNAMIC_ISLAND_SCALE] = scale.coerceIn(0.75f, 1.30f)
        }
    }

    suspend fun setDynamicIslandOffsetX(offsetX: Float) {
        context.campusDataStore.edit {
            it[Keys.DYNAMIC_ISLAND_OFFSET_X] = offsetX.coerceIn(-1.0f, 1.0f)
        }
    }

    suspend fun setDynamicIslandOffsetYDp(offsetYDp: Int) {
        context.campusDataStore.edit {
            it[Keys.DYNAMIC_ISLAND_OFFSET_Y_DP] = offsetYDp.coerceIn(0, 72)
        }
    }

    suspend fun resetDynamicIslandLayout() {
        context.campusDataStore.edit {
            it[Keys.DYNAMIC_ISLAND_SCALE] = 1.0f
            it[Keys.DYNAMIC_ISLAND_OFFSET_X] = 0.0f
            it[Keys.DYNAMIC_ISLAND_OFFSET_Y_DP] = 8
        }
    }
}
