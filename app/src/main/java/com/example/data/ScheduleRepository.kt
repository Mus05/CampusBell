package com.example.data

import android.content.Context
import com.example.notifications.ClassAlarmScheduler
import com.example.widget.CampusScheduleWidgetProvider
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class ScheduleRepository(
    private val context: Context,
    private val dao: ScheduleDao,
    private val preferencesRepository: PreferencesRepository
) {
    val allSessions: Flow<List<CourseSession>> = dao.observeAllSessions()
    val allTasks: Flow<List<StudyTask>> = dao.observeAllTasks()
    val preferences: Flow<CampusPreferences> = preferencesRepository.preferencesFlow

    suspend fun upsertSession(session: CourseSession): Long {
        val savedId = if (session.id == 0L) {
            dao.insertSession(session)
        } else {
            dao.updateSession(session)
            session.id
        }
        val persisted = session.copy(id = savedId)
        val prefs = preferencesRepository.getSnapshot()
        if (prefs.notificationsEnabled && persisted.reminderEnabled) {
            ClassAlarmScheduler.scheduleClassReminder(context, persisted)
        } else {
            ClassAlarmScheduler.cancelClassReminder(context, persisted.id)
        }
        CampusScheduleWidgetProvider.requestUpdate(context)
        return savedId
    }

    suspend fun upsertSessionsForDays(
        baseSession: CourseSession,
        daysOfWeek: List<Int>
    ) {
        val prefs = preferencesRepository.getSnapshot()
        if (baseSession.id != 0L) {
            dao.updateSession(baseSession)
            if (prefs.notificationsEnabled && baseSession.reminderEnabled) {
                ClassAlarmScheduler.scheduleClassReminder(context, baseSession)
            } else {
                ClassAlarmScheduler.cancelClassReminder(context, baseSession.id)
            }
        } else {
            val targets = daysOfWeek.distinct().sorted().ifEmpty { listOf(baseSession.dayOfWeek) }
            targets.forEach { day ->
                val item = baseSession.copy(id = 0L, dayOfWeek = day)
                val newId = dao.insertSession(item)
                val saved = item.copy(id = newId)
                if (prefs.notificationsEnabled && saved.reminderEnabled) {
                    ClassAlarmScheduler.scheduleClassReminder(context, saved)
                }
            }
        }
        CampusScheduleWidgetProvider.requestUpdate(context)
    }

    suspend fun deleteSession(session: CourseSession) {
        ClassAlarmScheduler.cancelClassReminder(context, session.id)
        dao.deleteSession(session)
        CampusScheduleWidgetProvider.requestUpdate(context)
    }

    suspend fun toggleSessionReminder(session: CourseSession) {
        val updated = session.copy(reminderEnabled = !session.reminderEnabled)
        upsertSession(updated)
    }

    suspend fun upsertTask(task: StudyTask): Long {
        val savedId = if (task.id == 0L) {
            dao.insertTask(task)
        } else {
            dao.updateTask(task)
            task.id
        }
        val persisted = task.copy(id = savedId)
        val prefs = preferencesRepository.getSnapshot()
        if (prefs.notificationsEnabled && persisted.reminderEnabled && !persisted.isCompleted) {
            ClassAlarmScheduler.scheduleTaskReminder(context, persisted)
        } else {
            ClassAlarmScheduler.cancelTaskReminder(context, persisted.id)
        }
        CampusScheduleWidgetProvider.requestUpdate(context)
        return savedId
    }

    suspend fun toggleTaskCompleted(task: StudyTask) {
        val updated = task.copy(isCompleted = !task.isCompleted)
        upsertTask(updated)
    }

    suspend fun deleteTask(task: StudyTask) {
        ClassAlarmScheduler.cancelTaskReminder(context, task.id)
        dao.deleteTask(task)
        CampusScheduleWidgetProvider.requestUpdate(context)
    }

    suspend fun updateNotificationsEnabled(enabled: Boolean) {
        preferencesRepository.setNotificationsEnabled(enabled)
        if (enabled) {
            ClassAlarmScheduler.rescheduleAll(context)
        } else {
            ClassAlarmScheduler.cancelAll(context)
        }
    }

    suspend fun updateVibrateEnabled(enabled: Boolean) {
        val updated = preferencesRepository.setVibrateEnabled(enabled)
        com.example.notifications.NotificationHelper.createChannels(context, updated)
    }

    suspend fun updateRingtone(uri: String, title: String) {
        val updated = preferencesRepository.setRingtone(uri, title)
        com.example.notifications.NotificationHelper.createChannels(context, updated)
    }

    suspend fun updateUse24HourClock(use24Hour: Boolean) {
        preferencesRepository.setUse24HourClock(use24Hour)
        CampusScheduleWidgetProvider.requestUpdate(context)
    }

    suspend fun updateShowWeekends(show: Boolean) {
        preferencesRepository.setShowWeekends(show)
    }

    suspend fun updateSemesterName(name: String) {
        preferencesRepository.setSemesterName(name)
        CampusScheduleWidgetProvider.requestUpdate(context)
    }

    suspend fun updateDefaultReminderMinutes(minutes: Int) {
        preferencesRepository.setDefaultReminderMinutes(minutes)
    }

    suspend fun applyDefaultReminderToAllSessions(minutes: Int) {
        preferencesRepository.setDefaultReminderMinutes(minutes)
        val all = dao.getAllSessionsSnapshot()
        all.forEach { session ->
            val updated = session.copy(reminderMinutesBefore = minutes)
            dao.updateSession(updated)
        }
        ClassAlarmScheduler.rescheduleAll(context)
    }

    suspend fun updateDefaultClassDurationMinutes(minutes: Int) {
        preferencesRepository.setDefaultClassDurationMinutes(minutes)
    }

    suspend fun updateThemeMode(mode: com.example.ui.theme.AppThemeMode) {
        preferencesRepository.setThemeMode(mode)
    }

    suspend fun updateDynamicIslandEnabled(enabled: Boolean) {
        preferencesRepository.setDynamicIslandEnabled(enabled)
    }

    suspend fun updateDynamicIslandScale(scale: Float) {
        preferencesRepository.setDynamicIslandScale(scale)
    }

    suspend fun updateDynamicIslandOffsetX(offsetX: Float) {
        preferencesRepository.setDynamicIslandOffsetX(offsetX)
    }

    suspend fun updateDynamicIslandOffsetYDp(offsetYDp: Int) {
        preferencesRepository.setDynamicIslandOffsetYDp(offsetYDp)
    }

    suspend fun resetDynamicIslandLayout() {
        preferencesRepository.resetDynamicIslandLayout()
    }

    /**
     * Explicitly user-triggered demo timetable loader so students can preview a full week
     * with one tap if they want an example template.
     */
    suspend fun loadSampleSemester() {
        val prefs = preferencesRepository.getSnapshot()
        val lead = prefs.defaultReminderMinutes
        val samples = listOf(
            CourseSession(
                courseCode = "CS 204",
                title = "Data Structures & Algorithms",
                sessionType = "Lecture",
                dayOfWeek = 1,
                startMinutes = 9 * 60,
                endMinutes = 10 * 60 + 30,
                room = "ENG-204",
                building = "Engineering Hall",
                instructor = "Dr. Maya Lin",
                notes = "Bring laptop for live graph traversal walkthroughs.",
                colorIndex = 0,
                reminderEnabled = true,
                reminderMinutesBefore = lead
            ),
            CourseSession(
                courseCode = "MATH 215",
                title = "Linear Algebra & Matrices",
                sessionType = "Lecture",
                dayOfWeek = 1,
                startMinutes = 11 * 60,
                endMinutes = 12 * 60 + 15,
                room = "SCI-112",
                building = "Newton Center",
                instructor = "Prof. David Alvarez",
                notes = "Weekly problem set due Fridays.",
                colorIndex = 2,
                reminderEnabled = true,
                reminderMinutesBefore = lead
            ),
            CourseSession(
                courseCode = "PHYS 180",
                title = "Electromagnetism Lab",
                sessionType = "Lab",
                dayOfWeek = 1,
                startMinutes = 14 * 60,
                endMinutes = 16 * 60,
                room = "LAB-3B",
                building = "Maxwell Wing",
                instructor = "Dr. Hannah Okafor",
                notes = "Lab notebook & safety goggles required.",
                colorIndex = 1,
                reminderEnabled = true,
                reminderMinutesBefore = lead
            ),
            CourseSession(
                courseCode = "DES 140",
                title = "Human-Centered Interaction",
                sessionType = "Studio",
                dayOfWeek = 2,
                startMinutes = 10 * 60,
                endMinutes = 11 * 60 + 45,
                room = "ART-305",
                building = "Design Studio",
                instructor = "Prof. Claire Bennett",
                notes = "Pin-up critique every Tuesday.",
                colorIndex = 4,
                reminderEnabled = true,
                reminderMinutesBefore = lead
            ),
            CourseSession(
                courseCode = "ECON 102",
                title = "Macroeconomic Policy",
                sessionType = "Seminar",
                dayOfWeek = 2,
                startMinutes = 13 * 60 + 30,
                endMinutes = 15 * 60,
                room = "HUM-210",
                building = "Founders Hall",
                instructor = "Dr. Samuel Park",
                notes = "Reading packet Chapters 4-6.",
                colorIndex = 3,
                reminderEnabled = true,
                reminderMinutesBefore = lead
            ),
            CourseSession(
                courseCode = "CS 204",
                title = "Data Structures & Algorithms",
                sessionType = "Lecture",
                dayOfWeek = 3,
                startMinutes = 9 * 60,
                endMinutes = 10 * 60 + 30,
                room = "ENG-204",
                building = "Engineering Hall",
                instructor = "Dr. Maya Lin",
                colorIndex = 0,
                reminderEnabled = true,
                reminderMinutesBefore = lead
            ),
            CourseSession(
                courseCode = "MATH 215",
                title = "Linear Algebra Tutorial",
                sessionType = "Tutorial",
                dayOfWeek = 3,
                startMinutes = 13 * 60,
                endMinutes = 14 * 60,
                room = "SCI-108",
                building = "Newton Center",
                instructor = "TA Kevin Cho",
                colorIndex = 2,
                reminderEnabled = true,
                reminderMinutesBefore = lead
            ),
            CourseSession(
                courseCode = "DES 140",
                title = "Human-Centered Interaction",
                sessionType = "Studio",
                dayOfWeek = 4,
                startMinutes = 10 * 60,
                endMinutes = 11 * 60 + 45,
                room = "ART-305",
                building = "Design Studio",
                instructor = "Prof. Claire Bennett",
                colorIndex = 4,
                reminderEnabled = true,
                reminderMinutesBefore = lead
            ),
            CourseSession(
                courseCode = "CS 204",
                title = "Algorithms Coding Lab",
                sessionType = "Lab",
                dayOfWeek = 4,
                startMinutes = 14 * 60 + 30,
                endMinutes = 16 * 60 + 30,
                room = "COMP-101",
                building = "Engineering Hall",
                instructor = "TA Priya Nair",
                colorIndex = 5,
                reminderEnabled = true,
                reminderMinutesBefore = lead
            ),
            CourseSession(
                courseCode = "ECON 102",
                title = "Macroeconomic Policy",
                sessionType = "Lecture",
                dayOfWeek = 5,
                startMinutes = 9 * 60 + 30,
                endMinutes = 11 * 60,
                room = "HUM-210",
                building = "Founders Hall",
                instructor = "Dr. Samuel Park",
                colorIndex = 3,
                reminderEnabled = true,
                reminderMinutesBefore = lead
            ),
            CourseSession(
                courseCode = "MATH 215",
                title = "Linear Algebra & Matrices",
                sessionType = "Lecture",
                dayOfWeek = 5,
                startMinutes = 11 * 60 + 30,
                endMinutes = 12 * 60 + 45,
                room = "SCI-112",
                building = "Newton Center",
                instructor = "Prof. David Alvarez",
                colorIndex = 2,
                reminderEnabled = true,
                reminderMinutesBefore = lead
            )
        )
        dao.insertSessions(samples)

        val cal = Calendar.getInstance()
        val task1Due = (cal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 2)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 0)
        }.timeInMillis
        val task2Due = (cal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 5)
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis

        dao.insertTasks(
            listOf(
                StudyTask(
                    title = "Graph Shortest Path Problem Set",
                    courseCode = "CS 204",
                    taskType = "Assignment",
                    dueEpochMillis = task1Due,
                    colorIndex = 0,
                    reminderEnabled = true,
                    notes = "Submit Kotlin/Java implementation & complexity proof."
                ),
                StudyTask(
                    title = "Eigenvalues & Orthogonality Midterm",
                    courseCode = "MATH 215",
                    taskType = "Exam",
                    dueEpochMillis = task2Due,
                    colorIndex = 2,
                    reminderEnabled = true,
                    notes = "Chapters 4 through 6. Bring scientific calculator."
                )
            )
        )

        if (prefs.notificationsEnabled) {
            ClassAlarmScheduler.rescheduleAll(context)
        }
        CampusScheduleWidgetProvider.requestUpdate(context)
    }

    suspend fun clearAllData() {
        ClassAlarmScheduler.cancelAll(context)
        dao.deleteAllSessions()
        dao.deleteAllTasks()
        CampusScheduleWidgetProvider.requestUpdate(context)
    }
}
