package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AppDatabase
import com.example.data.PreferencesRepository
import com.example.widget.CampusScheduleWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ClassReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(ClassAlarmScheduler.EXTRA_TYPE) ?: return
        val entityId = intent.getLongExtra(ClassAlarmScheduler.EXTRA_ENTITY_ID, -1L)
        if (entityId <= 0L) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val prefs = PreferencesRepository(appContext).getSnapshot()
                val dao = AppDatabase.getInstance(appContext).scheduleDao()

                when (type) {
                    ClassAlarmScheduler.TYPE_CLASS -> {
                        val session = dao.getSessionById(entityId)
                        if (session != null && prefs.notificationsEnabled && session.reminderEnabled) {
                            NotificationHelper.showClassReminder(
                                context = appContext,
                                session = session,
                                prefs = prefs
                            )
                            ClassAlarmScheduler.scheduleClassReminder(appContext, session)
                        }
                        CampusScheduleWidgetProvider.requestUpdate(appContext)
                    }

                    ClassAlarmScheduler.TYPE_TASK -> {
                        val task = dao.getTaskById(entityId)
                        if (task != null && prefs.notificationsEnabled && task.reminderEnabled && !task.isCompleted) {
                            NotificationHelper.showTaskReminder(
                                context = appContext,
                                task = task,
                                prefs = prefs
                            )
                        }
                        CampusScheduleWidgetProvider.requestUpdate(appContext)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
