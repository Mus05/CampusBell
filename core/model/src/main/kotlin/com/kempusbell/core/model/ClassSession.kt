package com.kempusbell.core.model

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime

/** A weekly recurring class (lecture, lab, tutorial, ...). */
data class ClassSession(
    val id: Long = 0L,
    val courseCode: String,
    val title: String,
    val type: SessionType = SessionType.LECTURE,
    val dayOfWeek: DayOfWeek,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val room: String = "",
    val building: String = "",
    val instructor: String = "",
    val notes: String = "",
    val color: CourseColor = CourseColor.Blue,
    val reminder: Reminder = Reminder(),
    val updatedAt: Instant = Instant.EPOCH,
) {
    init {
        require(endTime.isAfter(startTime)) { "endTime must be after startTime" }
    }

    val durationMinutes: Long
        get() = java.time.Duration.between(startTime, endTime).toMinutes()

    /** "B2 • DK1", or empty when no location is set. */
    val location: String
        get() = listOf(room.trim(), building.trim()).filter { it.isNotEmpty() }.joinToString(" • ")

    fun isLiveAt(day: DayOfWeek, time: LocalTime): Boolean =
        day == dayOfWeek && !time.isBefore(startTime) && time.isBefore(endTime)

    fun overlaps(other: ClassSession): Boolean =
        dayOfWeek == other.dayOfWeek &&
            startTime.isBefore(other.endTime) &&
            other.startTime.isBefore(endTime)
}

enum class SessionType { LECTURE, LAB, TUTORIAL, SEMINAR, STUDIO }

data class Reminder(
    val enabled: Boolean = true,
    val minutesBefore: Int = 15,
) {
    companion object {
        val LeadOptions = listOf(5, 10, 15, 30, 60)
    }
}
