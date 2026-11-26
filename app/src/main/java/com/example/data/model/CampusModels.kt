package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "course_sessions")
data class CourseSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val courseCode: String,
    val courseTitle: String,
    val instructor: String = "",
    val building: String = "",
    val room: String = "",
    val sessionType: String = "Lecture",
    /** 1 = Monday, 2 = Tuesday, ..., 7 = Sunday */
    val dayOfWeek: Int = 1,
    /** Minutes since 00:00 (e.g., 540 = 09:00) */
    val startMinutes: Int = 540,
    /** Minutes since 00:00 (e.g., 630 = 10:30) */
    val endMinutes: Int = 630,
    val colorIndex: Int = 0,
    val reminderEnabled: Boolean = true,
    val reminderMinutesBefore: Int = 15,
    val notes: String = "",
    val credits: Int = 3
) {
    val locationDisplay: String
        get() = listOf(building.trim(), room.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" • ")
            .ifEmpty { "TBA" }
}

@Entity(tableName = "study_tasks")
data class StudyTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val courseCode: String = "",
    val category: String = "Assignment",
    val dueEpochMillis: Long,
    val colorIndex: Int = 0,
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = true,
    val notes: String = ""
)

val SessionTypes = listOf("Lecture", "Lab", "Seminar", "Tutorial", "Studio")
val TaskCategories = listOf("Assignment", "Exam", "Lab Report", "Quiz", "Project")
val ReminderLeadOptions = listOf(5, 10, 15, 30, 60)
