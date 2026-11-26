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
import com.example.data.PreferencesRepository
import com.example.data.ScheduleTimeUtils
import com.example.data.StudyTask
import com.example.ui.theme.swatchById
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DeadlinesWidgetProvider : AppWidgetProvider() {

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
                ComponentName(context, DeadlinesWidgetProvider::class.java)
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
                val tasks = dao.getActiveTasksSnapshot()

                val views = buildViews(appContext, tasks, prefs.use24HourClock)
                appWidgetIds.forEach { id -> appWidgetManager.updateAppWidget(id, views) }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun buildViews(
        context: Context,
        tasks: List<StudyTask>,
        use24h: Boolean
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_deadlines_board)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_DEADLINES, true)
        }
        val openPending = PendingIntent.getActivity(
            context,
            401,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.deadlines_widget_root, openPending)

        views.setTextViewText(R.id.deadlines_widget_count, "${tasks.size} DUE")

        val rows = listOf(
            Triple(R.id.dl_row_1, R.id.dl_row_1_bar, R.id.dl_row_1_title to R.id.dl_row_1_meta),
            Triple(R.id.dl_row_2, R.id.dl_row_2_bar, R.id.dl_row_2_title to R.id.dl_row_2_meta),
            Triple(R.id.dl_row_3, R.id.dl_row_3_bar, R.id.dl_row_3_title to R.id.dl_row_3_meta)
        )

        if (tasks.isEmpty()) {
            rows.forEach { (rowId, _, _) -> views.setViewVisibility(rowId, View.GONE) }
            views.setViewVisibility(R.id.dl_empty_text, View.VISIBLE)
            return views
        }

        views.setViewVisibility(R.id.dl_empty_text, View.GONE)
        rows.forEachIndexed { idx, (rowId, barId, texts) ->
            val task = tasks.getOrNull(idx)
            if (task == null) {
                views.setViewVisibility(rowId, View.GONE)
            } else {
                views.setViewVisibility(rowId, View.VISIBLE)
                val swatch = swatchById(task.colorIndex)
                views.setInt(barId, "setBackgroundColor", swatch.accentHexInt)
                val title = if (task.courseCode.isNotBlank()) "${task.courseCode} • ${task.title}" else task.title
                val dueStr = ScheduleTimeUtils.formatEpochDate(task.dueEpochMillis, use24h)
                views.setTextViewText(texts.first, title)
                views.setTextViewText(texts.second, "${task.taskType.uppercase()} • $dueStr")
            }
        }
        return views
    }
}
