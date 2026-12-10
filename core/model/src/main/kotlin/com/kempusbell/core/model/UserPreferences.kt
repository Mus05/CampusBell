package com.kempusbell.core.model

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val semesterName: String = "",
    val use24HourClock: Boolean = false,
    val showWeekends: Boolean = false,
    val defaultClassMinutes: Int = 120,
    val defaultReminderMinutes: Int = 15,
    val notificationsEnabled: Boolean = true,
    val vibrate: Boolean = true,
    val ringtoneUri: String? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val glassStyle: GlassStyle = GlassStyle.LIQUID,
    val dynamicIsland: DynamicIslandConfig = DynamicIslandConfig(),
    val calendarSync: CalendarSyncState = CalendarSyncState(),
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * LIQUID = full refraction/blur glass (Kyant0 backdrop). FROSTED = blur only, cheaper.
 * SOLID = no transparency, for low-end phones or users who prefer higher contrast.
 */
enum class GlassStyle { LIQUID, FROSTED, SOLID }

data class DynamicIslandConfig(
    val enabled: Boolean = false,
    val scale: Float = 1f,
    val offsetX: Float = 0f,
    val offsetYDp: Int = 8,
)

data class CalendarSyncState(
    val enabled: Boolean = false,
    val accountEmail: String? = null,
    val calendarId: String? = null,
    val lastSyncedAt: java.time.Instant? = null,
)
