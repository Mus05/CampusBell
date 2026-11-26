package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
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

class NextClassCompactWidgetProvider : AppWidgetProvider() {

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
                ComponentName(context, NextClassCompactWidgetProvider::class.java)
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
        use24h: Boolean,
        todayIso: Int,
        nowMinutes: Int,
        todaySessions: List<CourseSession>,
        allSessions: List<CourseSession>
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_next_class_compact)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            201,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.compact_widget_root, openPending)

        val refreshIntent = Intent(context, NextClassCompactWidgetProvider::class.java).apply {
            action = CampusScheduleWidgetProvider.ACTION_REFRESH_WIDGET
        }
        val refreshPending = PendingIntent.getBroadcast(
            context,
            202,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.compact_btn_refresh, refreshPending)

        val resolved = WidgetDataHelper.resolveSpotlight(todayIso, nowMinutes, todaySessions, allSessions)
        if (resolved == null) {
            views.setTextViewText(R.id.compact_badge, "FREE")
            views.setTextViewText(R.id.compact_time, ScheduleTimeUtils.formatWidgetDate())
            views.setTextViewText(R.id.compact_course, "No upcoming classes")
            views.setTextViewText(R.id.compact_meta, "Tap to add your timetable in CampusBell")
            return views
        }

        val (session, badge) = resolved
        val swatch = swatchById(session.colorIndex)
        views.setInt(R.id.compact_color_bar, "setBackgroundColor", swatch.accentHexInt)
        views.setTextViewText(R.id.compact_badge, badge)
        views.setTextViewText(
            R.id.compact_time,
            ScheduleTimeUtils.formatRange(session.startMinutes, session.endMinutes, use24h)
        )
        views.setTextViewText(
            R.id.compact_course,
            if (session.courseCode.isNotBlank()) "${session.courseCode} • ${session.title}" else session.title
        )
        val loc = ScheduleTimeUtils.formatLocation(session.room, session.building)
        val meta = listOf(loc, session.instructor.ifBlank { session.sessionType })
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        views.setTextViewText(R.id.compact_meta, meta.ifBlank { session.sessionType })
        return views
    }
}
