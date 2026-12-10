package com.kempusbell.app.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.kempusbell.app.R
import com.kempusbell.feature.settings.navigation.SettingsRoute
import com.kempusbell.feature.tasks.navigation.TasksRoute
import com.kempusbell.feature.timetable.navigation.TimetableRoute
import com.kempusbell.feature.today.navigation.TodayRoute
import kotlin.reflect.KClass

/** The four bottom tabs. Icons are placeholders until the Lucide set lands in Phase B. */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val label: Int,
    val icon: ImageVector,
) {
    TODAY(TodayRoute, TodayRoute::class, R.string.tab_today, Icons.Outlined.Home),
    TIMETABLE(TimetableRoute, TimetableRoute::class, R.string.tab_timetable, Icons.Outlined.CalendarMonth),
    TASKS(TasksRoute, TasksRoute::class, R.string.tab_tasks, Icons.Outlined.Checklist),
    SETTINGS(SettingsRoute, SettingsRoute::class, R.string.tab_settings, Icons.Outlined.Settings),
}
