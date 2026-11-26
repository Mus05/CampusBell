package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.AppDatabase
import com.example.data.CourseSession
import com.example.data.PreferencesRepository
import com.example.data.ScheduleTimeUtils
import com.example.ui.theme.swatchById
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

enum class CampusWidgetKind(
    val title: String,
    val sizeLabel: String,
    val description: String,
    val providerClass: Class<out AppWidgetProvider>
) {
    CLASSIC_SCHEDULE(
        title = "Classic Daily Schedule",
        sizeLabel = "4 × 3",
        description = "Oxford Navy header with live spotlight, next 3 classes, and quick-add button.",
        providerClass = CampusScheduleWidgetProvider::class.java
    ),
    COMPACT_PILL(
        title = "Next Class Countdown Pill",
        sizeLabel = "4 × 1",
        description = "Sleek dark capsule showing your live countdown, course title, and room number.",
        providerClass = NextClassCompactWidgetProvider::class.java
    ),
    LIQUID_GLASS(
        title = "Liquid Glass Frosted Card",
        sizeLabel = "4 × 2",
        description = "Translucent frosted glass surface with bright mirror edges for modern wallpapers.",
        providerClass = LiquidGlassWidgetProvider::class.java
    ),
    DEADLINES_BOARD(
        title = "Exams & Deadlines Board",
        sizeLabel = "4 × 2",
        description = "Dedicated tracker for your upcoming exams, quizzes, lab reports, and coursework.",
        providerClass = DeadlinesWidgetProvider::class.java
    )
}

internal object WidgetDataHelper {
    fun resolveSpotlight(
        todayIso: Int,
        nowMinutes: Int,
        todaySessions: List<CourseSession>,
        allSessions: List<CourseSession>
    ): Pair<CourseSession, String>? =
        resolveSpotlightAndFollowing(todayIso, nowMinutes, todaySessions, allSessions).first

    fun resolveSpotlightAndFollowing(
        todayIso: Int,
        nowMinutes: Int,
        todaySessions: List<CourseSession>,
        allSessions: List<CourseSession>
    ): Pair<Pair<CourseSession, String>?, List<CourseSession>> {
        val remainingToday = todaySessions.filter { it.endMinutes > nowMinutes }
        if (remainingToday.isNotEmpty()) {
            val first = remainingToday.first()
            val isLive = nowMinutes in first.startMinutes until first.endMinutes
            val badge = if (isLive) {
                "IN CLASS"
            } else {
                "IN ${ScheduleTimeUtils.formatCountdown(first.startMinutes - nowMinutes).uppercase()}"
            }
            return (first to badge) to remainingToday.drop(1)
        }
        if (allSessions.isNotEmpty()) {
            val nextDayOffset = (1..7).firstOrNull { offset ->
                val targetDay = ((todayIso - 1 + offset) % 7) + 1
                allSessions.any { it.dayOfWeek == targetDay }
            }
            if (nextDayOffset != null) {
                val targetDay = ((todayIso - 1 + nextDayOffset) % 7) + 1
                val nextDaySessions = allSessions.filter { it.dayOfWeek == targetDay }
                val first = nextDaySessions.firstOrNull()
                if (first != null) {
                    val badge = if (nextDayOffset == 1) {
                        "TOMORROW"
                    } else {
                        ScheduleTimeUtils.dayShortName(targetDay).uppercase()
                    }
                    return (first to badge) to nextDaySessions.drop(1)
                }
            }
        }
        return null to emptyList()
    }
}

class CampusScheduleWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateAsync(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, CampusScheduleWidgetProvider::class.java)
            )
            if (ids.isNotEmpty()) {
                updateAsync(context, manager, ids)
            }
        }
    }

    private fun updateAsync(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getInstance(appContext).scheduleDao()
                val prefs = PreferencesRepository(appContext).getSnapshot()
                val todayIso = ScheduleTimeUtils.currentIsoDayOfWeek()
                val nowMinutes = ScheduleTimeUtils.currentMinutesOfDay()
                val todaySessions = dao.getSessionsForDaySnapshot(todayIso)
                val allSessions = dao.getAllSessionsSnapshot()

                val views = buildRemoteViews(
                    context = appContext,
                    semesterName = prefs.semesterName,
                    use24Hour = prefs.use24HourClock,
                    todayIso = todayIso,
                    nowMinutes = nowMinutes,
                    todaySessions = todaySessions,
                    allSessions = allSessions
                )

                appWidgetIds.forEach { widgetId ->
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun buildRemoteViews(
        context: Context,
        semesterName: String,
        use24Hour: Boolean,
        todayIso: Int,
        nowMinutes: Int,
        todaySessions: List<CourseSession>,
        allSessions: List<CourseSession>
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_campus_schedule)

        views.setTextViewText(R.id.widget_title, "CampusBell • $semesterName")
        views.setTextViewText(R.id.widget_date_subtitle, ScheduleTimeUtils.formatWidgetDate())

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            101,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent)

        val addClassIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_ADD_CLASS, true)
        }
        val addPendingIntent = PendingIntent.getActivity(
            context,
            102,
            addClassIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_btn_add, addPendingIntent)

        val refreshIntent = Intent(context, CampusScheduleWidgetProvider::class.java).apply {
            action = ACTION_REFRESH_WIDGET
        }
        val refreshPendingIntent = PendingIntent.getBroadcast(
            context,
            103,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_btn_refresh, refreshPendingIntent)

        val (spotlightPair, following) = WidgetDataHelper.resolveSpotlightAndFollowing(
            todayIso, nowMinutes, todaySessions, allSessions
        )

        if (spotlightPair == null) {
            views.setViewVisibility(R.id.widget_spotlight_card, View.GONE)
            views.setViewVisibility(R.id.widget_row_1, View.GONE)
            views.setViewVisibility(R.id.widget_row_2, View.GONE)
            views.setViewVisibility(R.id.widget_row_3, View.GONE)
            views.setViewVisibility(R.id.widget_empty_container, View.VISIBLE)
            views.setTextViewText(R.id.widget_empty_title, "No classes scheduled")
            views.setTextViewText(
                R.id.widget_empty_subtitle,
                "Tap + to add your university timetable"
            )
            return views
        }

        val (spotlight, spotlightBadge) = spotlightPair
        val secondaryList = following.take(3)

        views.setViewVisibility(R.id.widget_empty_container, View.GONE)
        views.setViewVisibility(R.id.widget_spotlight_card, View.VISIBLE)
        views.setTextViewText(R.id.widget_spotlight_badge, spotlightBadge)
        views.setTextViewText(
            R.id.widget_spotlight_time,
            ScheduleTimeUtils.formatRange(spotlight.startMinutes, spotlight.endMinutes, use24Hour)
        )
        val spotlightTitle = if (spotlight.courseCode.isNotBlank()) {
            "${spotlight.courseCode} • ${spotlight.title}"
        } else {
            spotlight.title
        }
        views.setTextViewText(R.id.widget_spotlight_course, spotlightTitle)

        val loc = ScheduleTimeUtils.formatLocation(spotlight.room, spotlight.building)
        if (loc.isNotBlank()) {
            views.setViewVisibility(R.id.widget_spotlight_room, View.VISIBLE)
            views.setTextViewText(R.id.widget_spotlight_room, loc)
        } else {
            views.setViewVisibility(R.id.widget_spotlight_room, View.GONE)
        }
        views.setTextViewText(
            R.id.widget_spotlight_instructor,
            spotlight.instructor.ifBlank { spotlight.sessionType }
        )

        val rowSlots = listOf(
            Triple(R.id.widget_row_1, R.id.widget_row_1_bar, R.id.widget_row_1_title to R.id.widget_row_1_meta),
            Triple(R.id.widget_row_2, R.id.widget_row_2_bar, R.id.widget_row_2_title to R.id.widget_row_2_meta),
            Triple(R.id.widget_row_3, R.id.widget_row_3_bar, R.id.widget_row_3_title to R.id.widget_row_3_meta)
        )

        rowSlots.forEachIndexed { index, (rowId, barId, textIds) ->
            val session = secondaryList.getOrNull(index)
            if (session == null) {
                views.setViewVisibility(rowId, View.GONE)
            } else {
                views.setViewVisibility(rowId, View.VISIBLE)
                val swatch = swatchById(session.colorIndex)
                views.setInt(barId, "setBackgroundColor", swatch.accentHexInt)
                val label = if (session.courseCode.isNotBlank()) {
                    "${session.courseCode} • ${session.title}"
                } else {
                    session.title
                }
                val timeStr = ScheduleTimeUtils.formatRange(
                    session.startMinutes,
                    session.endMinutes,
                    use24Hour
                )
                val roomPart = session.room.trim().takeIf { it.isNotEmpty() }?.let { " • $it" }.orEmpty()
                views.setTextViewText(textIds.first, label)
                views.setTextViewText(textIds.second, "$timeStr$roomPart")
            }
        }

        return views
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.example.ACTION_REFRESH_WIDGET"

        /**
         * Updates all active instances across all 4 CampusBell home screen widget styles.
         */
        fun requestUpdate(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            CampusWidgetKind.entries.forEach { kind ->
                val component = ComponentName(appContext, kind.providerClass)
                val ids = manager.getAppWidgetIds(component)
                if (ids.isNotEmpty()) {
                    val intent = Intent(appContext, kind.providerClass).apply {
                        action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                    }
                    appContext.sendBroadcast(intent)
                }
            }
        }

        fun getInstalledWidgetCount(context: Context, kind: CampusWidgetKind? = null): Int {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            return if (kind != null) {
                manager.getAppWidgetIds(ComponentName(appContext, kind.providerClass)).size
            } else {
                CampusWidgetKind.entries.sumOf { k ->
                    manager.getAppWidgetIds(ComponentName(appContext, k.providerClass)).size
                }
            }
        }

        fun requestPinWidget(context: Context, kind: CampusWidgetKind = CampusWidgetKind.CLASSIC_SCHEDULE): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, kind.providerClass)
            return manager.requestPinAppWidget(provider, null, null)
        }
    }
}
