package com.kempusbell.core.model

import java.time.Instant

/** A one-off deadline: assignment, exam, quiz, lab report or project. */
data class StudyTask(
    val id: Long = 0L,
    val title: String,
    val courseCode: String = "",
    val category: TaskCategory = TaskCategory.ASSIGNMENT,
    val due: Instant,
    val notes: String = "",
    val color: CourseColor = CourseColor.Orange,
    val isCompleted: Boolean = false,
    val reminder: Reminder = Reminder(minutesBefore = 60),
    val updatedAt: Instant = Instant.EPOCH,
) {
    fun isOverdue(now: Instant): Boolean = !isCompleted && due.isBefore(now)
}

enum class TaskCategory { ASSIGNMENT, EXAM, QUIZ, LAB_REPORT, PROJECT }
