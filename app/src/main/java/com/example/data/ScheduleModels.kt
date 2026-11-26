package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Entity(tableName = "course_sessions")
data class CourseSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseCode: String,
    val title: String,
    val sessionType: String = "Lecture",
    val dayOfWeek: Int, // 1 = Monday ... 7 = Sunday
    val startMinutes: Int, // Minutes since midnight (e.g., 540 = 09:00)
    val endMinutes: Int,   // Minutes since midnight (e.g., 630 = 10:30)
    val room: String = "",
    val building: String = "",
    val instructor: String = "",
    val notes: String = "",
    val colorIndex: Int = 0,
    val reminderEnabled: Boolean = true,
    val reminderMinutesBefore: Int = 15
)

@Entity(tableName = "study_tasks")
data class StudyTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val courseCode: String = "",
    val taskType: String = "Assignment",
    val dueEpochMillis: Long,
    val colorIndex: Int = 0,
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = true,
    val notes: String = ""
)

val SessionTypes = listOf("Lecture", "Lab", "Seminar", "Tutorial", "Studio")
val TaskTypes = listOf("Assignment", "Exam", "Lab Report", "Quiz", "Project")
val ReminderLeadOptions = listOf(5, 10, 15, 30, 60)

object ScheduleTimeUtils {

    fun currentIsoDayOfWeek(calendar: Calendar = Calendar.getInstance()): Int {
        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    fun isoToCalendarDayOfWeek(isoDay: Int): Int {
        return when (isoDay) {
            1 -> Calendar.MONDAY
            2 -> Calendar.TUESDAY
            3 -> Calendar.WEDNESDAY
            4 -> Calendar.THURSDAY
            5 -> Calendar.FRIDAY
            6 -> Calendar.SATURDAY
            7 -> Calendar.SUNDAY
            else -> Calendar.MONDAY
        }
    }

    fun currentMinutesOfDay(calendar: Calendar = Calendar.getInstance()): Int {
        return calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
    }

    fun dayShortName(isoDay: Int): String = when (isoDay) {
        1 -> "Mon"
        2 -> "Tue"
        3 -> "Wed"
        4 -> "Thu"
        5 -> "Fri"
        6 -> "Sat"
        7 -> "Sun"
        else -> "Mon"
    }

    fun daySingleLetter(isoDay: Int): String = when (isoDay) {
        1 -> "M"
        2 -> "T"
        3 -> "W"
        4 -> "T"
        5 -> "F"
        6 -> "S"
        7 -> "S"
        else -> "M"
    }

    fun dayFullName(isoDay: Int): String = when (isoDay) {
        1 -> "Monday"
        2 -> "Tuesday"
        3 -> "Wednesday"
        4 -> "Thursday"
        5 -> "Friday"
        6 -> "Saturday"
        7 -> "Sunday"
        else -> "Monday"
    }

    fun formatMinutes(minutes: Int, use24Hour: Boolean): String {
        val clamped = minutes.coerceIn(0, 23 * 60 + 59)
        val hour24 = clamped / 60
        val minute = clamped % 60
        return if (use24Hour) {
            String.format(Locale.US, "%02d:%02d", hour24, minute)
        } else {
            val amPm = if (hour24 < 12) "AM" else "PM"
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            String.format(Locale.US, "%d:%02d %s", hour12, minute, amPm)
        }
    }

    fun formatCompactTime(minutes: Int, use24Hour: Boolean): String {
        val clamped = minutes.coerceIn(0, 23 * 60 + 59)
        val hour24 = clamped / 60
        val minute = clamped % 60
        return if (use24Hour) {
            String.format(Locale.US, "%02d:%02d", hour24, minute)
        } else {
            val suffix = if (hour24 < 12) "a" else "p"
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            if (minute == 0) {
                String.format(Locale.US, "%d%s", hour12, suffix)
            } else {
                String.format(Locale.US, "%d:%02d%s", hour12, minute, suffix)
            }
        }
    }

    fun formatRange(startMinutes: Int, endMinutes: Int, use24Hour: Boolean): String {
        return "${formatMinutes(startMinutes, use24Hour)} – ${formatMinutes(endMinutes, use24Hour)}"
    }

    fun formatTodayHeaderDate(calendar: Calendar = Calendar.getInstance()): String {
        val formatter = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        return formatter.format(calendar.time)
    }

    fun formatWidgetDate(calendar: Calendar = Calendar.getInstance()): String {
        val formatter = SimpleDateFormat("EEE • MMM d", Locale.getDefault())
        return formatter.format(calendar.time)
    }

    fun formatEpochDate(epochMillis: Long, use24Hour: Boolean): String {
        val pattern = if (use24Hour) "EEE, MMM d • HH:mm" else "EEE, MMM d • h:mm a"
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(epochMillis))
    }

    fun formatCountdown(minutesDelta: Int): String {
        val positive = minutesDelta.coerceAtLeast(0)
        val hours = positive / 60
        val mins = positive % 60
        return when {
            hours > 0 && mins > 0 -> "${hours}h ${mins}m"
            hours > 0 -> "${hours}h"
            mins <= 1 -> "1 min"
            else -> "$mins min"
        }
    }

    /**
     * Computes the exact next trigger timestamp in epoch millis for a weekly recurring class,
     * offset earlier by [leadMinutes] before [startMinutes] on [isoDayOfWeek].
     */
    fun computeNextTriggerMillis(
        isoDayOfWeek: Int,
        startMinutes: Int,
        leadMinutes: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val todayIso = currentIsoDayOfWeek(now)
        val dayDiff = (isoDayOfWeek - todayIso + 7) % 7

        val candidate = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, dayDiff)
            set(Calendar.HOUR_OF_DAY, startMinutes / 60)
            set(Calendar.MINUTE, startMinutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, -leadMinutes)
        }

        // If the reminder time for this week has already passed (with a 10s buffer), schedule next week.
        if (candidate.timeInMillis <= nowMillis + 10_000L) {
            candidate.add(Calendar.DAY_OF_YEAR, 7)
        }
        return candidate.timeInMillis
    }

    fun formatLocation(room: String, building: String): String {
        return listOf(room.trim(), building.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" • ")
    }
}
