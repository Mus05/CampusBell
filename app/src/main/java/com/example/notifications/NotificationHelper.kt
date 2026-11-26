package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.CampusPreferences
import com.example.data.CourseSession
import com.example.data.ScheduleTimeUtils
import com.example.data.StudyTask
import com.example.ui.theme.swatchById

object NotificationHelper {

    private const val CHANNEL_CLASS_PREFIX = "campusbell_class_reminders_v"
    private const val CHANNEL_DEADLINE_PREFIX = "campusbell_deadlines_v"

    fun classChannelId(version: Int): String = "$CHANNEL_CLASS_PREFIX$version"
    fun deadlineChannelId(version: Int): String = "$CHANNEL_DEADLINE_PREFIX$version"

    fun createChannels(context: Context, prefs: CampusPreferences = CampusPreferences()) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val currentClassId = classChannelId(prefs.notificationChannelVersion)
            val currentDeadlineId = deadlineChannelId(prefs.notificationChannelVersion)

            manager.notificationChannels.forEach { existing ->
                val isOldClass = existing.id.startsWith(CHANNEL_CLASS_PREFIX) && existing.id != currentClassId
                val isOldDeadline = existing.id.startsWith(CHANNEL_DEADLINE_PREFIX) && existing.id != currentDeadlineId
                val isLegacy = existing.id == "campusbell_class_reminders" || existing.id == "campusbell_deadlines"
                if (isOldClass || isOldDeadline || isLegacy) {
                    manager.deleteNotificationChannel(existing.id)
                }
            }

            val soundUri: Uri? = if (prefs.ringtoneUri.isNotBlank()) {
                runCatching { Uri.parse(prefs.ringtoneUri) }.getOrNull()
            } else {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val classChannel = NotificationChannel(
                currentClassId,
                context.getString(R.string.notification_channel_classes_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_classes_desc)
                enableVibration(prefs.vibrateEnabled)
                setSound(soundUri, audioAttributes)
            }

            val deadlineChannel = NotificationChannel(
                currentDeadlineId,
                context.getString(R.string.notification_channel_deadlines_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_deadlines_desc)
                enableVibration(prefs.vibrateEnabled)
                setSound(soundUri, audioAttributes)
            }

            manager.createNotificationChannel(classChannel)
            manager.createNotificationChannel(deadlineChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun showClassReminder(
        context: Context,
        session: CourseSession,
        prefs: CampusPreferences
    ): Boolean {
        val timeText = ScheduleTimeUtils.formatRange(
            session.startMinutes,
            session.endMinutes,
            prefs.use24HourClock
        )
        val location = ScheduleTimeUtils.formatLocation(session.room, session.building)
        val leadText = if (session.reminderMinutesBefore > 0) {
            "Starts in ${session.reminderMinutesBefore} min"
        } else {
            "Starting now"
        }
        val title = if (session.courseCode.isNotBlank()) {
            "${session.courseCode} • ${session.title}"
        } else {
            session.title
        }
        val bodyParts = buildList {
            add("$leadText ($timeText)")
            if (location.isNotBlank()) add("Room: $location")
            if (session.instructor.isNotBlank()) add(session.instructor)
        }
        val body = bodyParts.joinToString(" • ")
        val badge = if (session.reminderMinutesBefore > 0) "IN ${session.reminderMinutesBefore}M" else "LIVE"
        val accentHex = swatchById(session.colorIndex).accentHexInt

        // Pop system-wide iOS-style Dynamic Island notification overlay if enabled & permitted
        if (prefs.dynamicIslandEnabled) {
            DynamicIslandWindowController.showNotificationPopup(
                context = context,
                title = title,
                subtitle = body,
                badge = badge,
                accentColorInt = accentHex,
                prefs = prefs,
                startExpanded = true
            )
        }

        if (!hasNotificationPermission(context)) return false
        createChannels(context, prefs)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            session.id.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, classChannelId(prefs.notificationChannelVersion))
            .setSmallIcon(R.drawable.ic_notification_bell)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        // When Dynamic Island is enabled without overlay permission, style the Heads-Up notification itself as a Dynamic Island pill
        if (prefs.dynamicIslandEnabled && !DynamicIslandWindowController.canDrawOverlays(context)) {
            builder.setCustomHeadsUpContentView(buildIslandHeadsUpViews(context, title, body, badge))
        }

        applyLegacySoundAndVibrate(builder, prefs)

        return try {
            NotificationManagerCompat.from(context).notify(
                (10_000 + (session.id % 50_000)).toInt(),
                builder.build()
            )
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showTaskReminder(
        context: Context,
        task: StudyTask,
        prefs: CampusPreferences
    ): Boolean {
        val dueFormatted = ScheduleTimeUtils.formatEpochDate(task.dueEpochMillis, prefs.use24HourClock)
        val titlePrefix = if (task.courseCode.isNotBlank()) "${task.courseCode} ${task.taskType}" else task.taskType
        val title = "$titlePrefix: ${task.title}"
        val body = buildString {
            append("Due $dueFormatted")
            if (task.notes.isNotBlank()) {
                append(" — ")
                append(task.notes)
            }
        }
        val badge = task.taskType.uppercase()
        val accentHex = swatchById(task.colorIndex).accentHexInt

        if (prefs.dynamicIslandEnabled) {
            DynamicIslandWindowController.showNotificationPopup(
                context = context,
                title = title,
                subtitle = body,
                badge = badge,
                accentColorInt = accentHex,
                prefs = prefs,
                startExpanded = true,
                openDeadlinesOnTap = true
            )
        }

        if (!hasNotificationPermission(context)) return false
        createChannels(context, prefs)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_DEADLINES, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            (600_000 + (task.id % 50_000)).toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, deadlineChannelId(prefs.notificationChannelVersion))
            .setSmallIcon(R.drawable.ic_notification_bell)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (prefs.dynamicIslandEnabled && !DynamicIslandWindowController.canDrawOverlays(context)) {
            builder.setCustomHeadsUpContentView(buildIslandHeadsUpViews(context, title, body, badge))
        }

        applyLegacySoundAndVibrate(builder, prefs)

        return try {
            NotificationManagerCompat.from(context).notify(
                (60_000 + (task.id % 50_000)).toInt(),
                builder.build()
            )
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showTestNotification(context: Context, prefs: CampusPreferences): Boolean {
        val title = "CS 204 • Algorithms Lecture"
        val body = "Starts in ${prefs.defaultReminderMinutes} min • Room ENG-204 • Sound: ${prefs.ringtoneTitle}"

        if (prefs.dynamicIslandEnabled) {
            DynamicIslandWindowController.showNotificationPopup(
                context = context,
                title = title,
                subtitle = body,
                badge = "TEST",
                accentColorInt = 0xFFFF7A59.toInt(),
                prefs = prefs,
                startExpanded = true
            )
        }

        if (!hasNotificationPermission(context)) return false
        createChannels(context, prefs)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            999_991,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, classChannelId(prefs.notificationChannelVersion))
            .setSmallIcon(R.drawable.ic_notification_bell)
            .setContentTitle("CampusBell • ${prefs.ringtoneTitle}")
            .setContentText("Automatic offline reminders are armed with your chosen ringtone.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (prefs.dynamicIslandEnabled && !DynamicIslandWindowController.canDrawOverlays(context)) {
            builder.setCustomHeadsUpContentView(buildIslandHeadsUpViews(context, title, body, "TEST"))
        }

        applyLegacySoundAndVibrate(builder, prefs)

        return try {
            NotificationManagerCompat.from(context).notify(999_991, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun buildIslandHeadsUpViews(
        context: Context,
        title: String,
        subtitle: String,
        badge: String
    ): RemoteViews {
        return RemoteViews(context.packageName, R.layout.overlay_dynamic_island).apply {
            setTextViewText(R.id.island_title, title)
            setTextViewText(R.id.island_subtitle, subtitle)
            setTextViewText(R.id.island_badge, badge)
            setViewVisibility(R.id.island_actions_row, View.GONE)
        }
    }

    private fun applyLegacySoundAndVibrate(
        builder: NotificationCompat.Builder,
        prefs: CampusPreferences
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            val soundUri = prefs.ringtoneUri.takeIf { it.isNotBlank() }?.let { Uri.parse(it) }
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            builder.setSound(soundUri)
            if (prefs.vibrateEnabled) {
                builder.setDefaults(NotificationCompat.DEFAULT_VIBRATE)
            }
        }
    }
}
