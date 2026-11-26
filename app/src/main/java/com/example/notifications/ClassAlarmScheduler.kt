package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.AppDatabase
import com.example.data.CourseSession
import com.example.data.PreferencesRepository
import com.example.data.ScheduleTimeUtils
import com.example.data.StudyTask

object ClassAlarmScheduler {

    const val EXTRA_TYPE = "extra_reminder_type"
    const val EXTRA_ENTITY_ID = "extra_entity_id"
    const val TYPE_CLASS = "class"
    const val TYPE_TASK = "task"

    private const val TASK_REQUEST_CODE_OFFSET = 500_000
    private const val TASK_LEAD_MILLIS = 60L * 60L * 1000L // 1 hour before deadline

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleClassReminder(context: Context, session: CourseSession) {
        if (!session.reminderEnabled || session.id <= 0L) {
            cancelClassReminder(context, session.id)
            return
        }

        val triggerAtMillis = ScheduleTimeUtils.computeNextTriggerMillis(
            isoDayOfWeek = session.dayOfWeek,
            startMinutes = session.startMinutes,
            leadMinutes = session.reminderMinutesBefore
        )

        val pendingIntent = buildPendingIntent(
            context = context,
            type = TYPE_CLASS,
            entityId = session.id,
            requestCode = classRequestCode(session.id)
        )
        scheduleInternal(context, triggerAtMillis, pendingIntent)
    }

    fun cancelClassReminder(context: Context, sessionId: Long) {
        if (sessionId <= 0L) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(
            context = context,
            type = TYPE_CLASS,
            entityId = sessionId,
            requestCode = classRequestCode(sessionId)
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun scheduleTaskReminder(context: Context, task: StudyTask) {
        if (!task.reminderEnabled || task.isCompleted || task.id <= 0L) {
            cancelTaskReminder(context, task.id)
            return
        }

        val now = System.currentTimeMillis()
        val triggerAtMillis = (task.dueEpochMillis - TASK_LEAD_MILLIS).let { candidate ->
            if (candidate > now + 10_000L) candidate else task.dueEpochMillis
        }
        if (triggerAtMillis <= now + 5_000L) {
            cancelTaskReminder(context, task.id)
            return
        }

        val pendingIntent = buildPendingIntent(
            context = context,
            type = TYPE_TASK,
            entityId = task.id,
            requestCode = taskRequestCode(task.id)
        )
        scheduleInternal(context, triggerAtMillis, pendingIntent)
    }

    fun cancelTaskReminder(context: Context, taskId: Long) {
        if (taskId <= 0L) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(
            context = context,
            type = TYPE_TASK,
            entityId = taskId,
            requestCode = taskRequestCode(taskId)
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    suspend fun rescheduleAll(context: Context) {
        val prefs = PreferencesRepository(context).getSnapshot()
        val dao = AppDatabase.getInstance(context).scheduleDao()
        val sessions = dao.getAllSessionsSnapshot()
        val tasks = dao.getActiveTasksSnapshot()

        if (!prefs.notificationsEnabled) {
            sessions.forEach { cancelClassReminder(context, it.id) }
            tasks.forEach { cancelTaskReminder(context, it.id) }
            return
        }

        sessions.forEach { session ->
            if (session.reminderEnabled) {
                scheduleClassReminder(context, session)
            } else {
                cancelClassReminder(context, session.id)
            }
        }
        tasks.forEach { task ->
            if (task.reminderEnabled && !task.isCompleted) {
                scheduleTaskReminder(context, task)
            } else {
                cancelTaskReminder(context, task.id)
            }
        }
    }

    suspend fun cancelAll(context: Context) {
        val dao = AppDatabase.getInstance(context).scheduleDao()
        dao.getAllSessionsSnapshot().forEach { cancelClassReminder(context, it.id) }
        dao.getActiveTasksSnapshot().forEach { cancelTaskReminder(context, it.id) }
    }

    private fun scheduleInternal(
        context: Context,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun buildPendingIntent(
        context: Context,
        type: String,
        entityId: Long,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, ClassReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
            putExtra(EXTRA_ENTITY_ID, entityId)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun classRequestCode(sessionId: Long): Int = (sessionId % 400_000L).toInt()
    private fun taskRequestCode(taskId: Long): Int =
        TASK_REQUEST_CODE_OFFSET + (taskId % 400_000L).toInt()
}
