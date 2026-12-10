package com.kempusbell.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.TUESDAY
import java.time.LocalTime

class ClassSessionTest {

    private fun session(day: java.time.DayOfWeek, start: String, end: String) = ClassSession(
        courseCode = "CSC101",
        title = "Intro",
        dayOfWeek = day,
        startTime = LocalTime.parse(start),
        endTime = LocalTime.parse(end),
    )

    @Test fun `overlapping sessions on same day are detected`() {
        assertTrue(session(MONDAY, "09:00", "11:00").overlaps(session(MONDAY, "10:30", "12:00")))
    }

    @Test fun `back to back sessions do not overlap`() {
        assertFalse(session(MONDAY, "09:00", "11:00").overlaps(session(MONDAY, "11:00", "12:00")))
    }

    @Test fun `sessions on different days do not overlap`() {
        assertFalse(session(MONDAY, "09:00", "11:00").overlaps(session(TUESDAY, "09:00", "11:00")))
    }

    @Test fun `live window is start inclusive and end exclusive`() {
        val s = session(MONDAY, "09:00", "11:00")
        assertTrue(s.isLiveAt(MONDAY, LocalTime.of(9, 0)))
        assertFalse(s.isLiveAt(MONDAY, LocalTime.of(11, 0)))
    }

    @Test fun `location joins room and building`() {
        assertEquals("B2 • DK1", session(MONDAY, "09:00", "10:00").copy(room = "B2", building = " DK1 ").location)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `end before start is rejected`() {
        session(MONDAY, "11:00", "09:00")
    }
}
