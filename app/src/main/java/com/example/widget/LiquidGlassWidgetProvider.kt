package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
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

class LiquidGlassWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateAsync(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == CampusScheduleWidgetProvider.ACTION_REFRESH_WIDGET) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, LiquidGlassWidgetProvider::class.java)
            )
            if (ids.isNotEmpty()) updateAsync(context, manager, ids)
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

                val views = buildViews(
                    context = appContext,
                    semesterName = prefs.semesterName,
                    use24h = prefs.use24HourClock,
                    todayIso = todayIso,
                    nowMinutes = nowMinutes,
                    todaySessions = todaySessions,
                    allSessions = allSessions
                )
                appWidgetIds.forEach { id -> appWidgetManager.updateAppWidget(id, views) }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun buildViews(
        context: Context,
        semesterName: String,
        use24h: Boolean,
        todayIso: Int,
        nowMinutes: Int,
        todaySessions: List<CourseSession>,
        allSessions: List<CourseSession>
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_liquid_glass)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            301,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.glass_widget_root, openPending)

        views.setTextViewText(R.id.glass_header_title, "CampusBell • $semesterName")
        views.setTextViewText(R.id.glass_date, ScheduleTimeUtils.formatWidgetDate().uppercase())

        val (spotlightPair, following) = WidgetDataHelper.resolveSpotlightAndFollowing(
            todayIso, nowMinutes, todaySessions, allSessions
        )

        if (spotlightPair == null) {
            views.setTextViewText(R.id.glass_badge, "OPEN DAY")
            views.setTextViewText(R.id.glass_time, "OFFLINE")
            views.setTextViewText(R.id.glass_course, "No classes scheduled")
            views.setTextViewText(R.id.glass_room, "Tap to open your timetable")
            views.setViewVisibility(R.id.glass_next_row, View.GONE)
            return views
        }

        val (session, badge) = spotlightPair
        views.setTextViewText(R.id.glass_badge, badge)
        views.setTextViewText(
            R.id.glass_time,
            ScheduleTimeUtils.formatRange(session.startMinutes, session.endMinutes, use24h)
        )
        views.setTextViewText(
            R.id.glass_course,
            if (session.courseCode.isNotBlank()) "${session.courseCode} • ${session.title}" else session.title
        )
        val loc = ScheduleTimeUtils.formatLocation(session.room, session.building)
        views.setTextViewText(
            R.id.glass_room,
            listOf(loc, session.instructor).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { session.sessionType }
        )

        val second = following.firstOrNull()
        if (second != null) {
            val swatch = swatchById(second.colorIndex)
            views.setViewVisibility(R.id.glass_next_row, View.VISIBLE)
            views.setInt(R.id.glass_next_bar, "setBackgroundColor", swatch.accentHexInt)
            views.setTextViewText(
                R.id.glass_next_text,
                if (second.courseCode.isNotBlank()) "${second.courseCode} • ${second.title}" else second.title
            )
            views.setTextViewText(
                R.id.glass_next_time,
                ScheduleTimeUtils.formatCompactTime(second.startMinutes, use24h)
            )
        } else {
            views.setViewVisibility(R.id.glass_next_row, View.GONE)
        }
        return views
    }
}
