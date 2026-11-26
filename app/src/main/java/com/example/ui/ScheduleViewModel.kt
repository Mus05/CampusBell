package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CampusPreferences
import com.example.data.CourseSession
import com.example.data.ScheduleRepository
import com.example.data.ScheduleTimeUtils
import com.example.data.StudyTask
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class CampusTab(val label: String) {
    TODAY("Today"),
    WEEK("Timetable"),
    DEADLINES("Deadlines"),
    SETTINGS("Settings")
}

enum class WeekViewMode {
    GRID,
    AGENDA
}

data class ScheduleUiState(
    val sessions: List<CourseSession> = emptyList(),
    val tasks: List<StudyTask> = emptyList(),
    val preferences: CampusPreferences = CampusPreferences(),
    val selectedDayOfWeek: Int = ScheduleTimeUtils.currentIsoDayOfWeek(),
    val todayIsoDayOfWeek: Int = ScheduleTimeUtils.currentIsoDayOfWeek(),
    val currentMinutesOfDay: Int = ScheduleTimeUtils.currentMinutesOfDay(),
    val activeTab: CampusTab = CampusTab.TODAY,
    val weekViewMode: WeekViewMode = WeekViewMode.GRID,
    val detailSession: CourseSession? = null,
    val showSessionEditor: Boolean = false,
    val editingSession: CourseSession? = null,
    val showTaskEditor: Boolean = false,
    val editingTask: StudyTask? = null
) {
    val sessionsForSelectedDay: List<CourseSession>
        get() = sessions
            .filter { it.dayOfWeek == selectedDayOfWeek }
            .sortedBy { it.startMinutes }

    val todaySessions: List<CourseSession>
        get() = sessions
            .filter { it.dayOfWeek == todayIsoDayOfWeek }
            .sortedBy { it.startMinutes }

    val currentLiveSession: CourseSession?
        get() = todaySessions.firstOrNull {
            currentMinutesOfDay in it.startMinutes until it.endMinutes
        }

    val nextSessionToday: CourseSession?
        get() = todaySessions.firstOrNull { it.startMinutes > currentMinutesOfDay }

    val nextUpcomingDaySession: Pair<Int, CourseSession>?
        get() {
            if (sessions.isEmpty()) return null
            for (offset in 1..7) {
                val targetDay = ((todayIsoDayOfWeek - 1 + offset) % 7) + 1
                val firstForDay = sessions
                    .filter { it.dayOfWeek == targetDay }
                    .minByOrNull { it.startMinutes }
                if (firstForDay != null) return targetDay to firstForDay
            }
            return null
        }

    val totalWeeklyHours: Float
        get() = sessions.sumOf { (it.endMinutes - it.startMinutes).coerceAtLeast(0) } / 60f

    val activeAlertsCount: Int
        get() = if (!preferences.notificationsEnabled) 0 else sessions.count { it.reminderEnabled }

    val pendingTasksCount: Int
        get() = tasks.count { !it.isCompleted }
}

private data class LocalNavState(
    val selectedDayOfWeek: Int = ScheduleTimeUtils.currentIsoDayOfWeek(),
    val todayIsoDayOfWeek: Int = ScheduleTimeUtils.currentIsoDayOfWeek(),
    val currentMinutesOfDay: Int = ScheduleTimeUtils.currentMinutesOfDay(),
    val activeTab: CampusTab = CampusTab.TODAY,
    val weekViewMode: WeekViewMode = WeekViewMode.GRID,
    val detailSessionId: Long? = null,
    val showSessionEditor: Boolean = false,
    val editingSession: CourseSession? = null,
    val showTaskEditor: Boolean = false,
    val editingTask: StudyTask? = null
)

class ScheduleViewModel(
    private val repository: ScheduleRepository
) : ViewModel() {

    private val navState = MutableStateFlow(LocalNavState())

    val uiState: StateFlow<ScheduleUiState> = combine(
        repository.allSessions,
        repository.allTasks,
        repository.preferences,
        navState
    ) { sessions, tasks, prefs, nav ->
        ScheduleUiState(
            sessions = sessions,
            tasks = tasks,
            preferences = prefs,
            selectedDayOfWeek = nav.selectedDayOfWeek,
            todayIsoDayOfWeek = nav.todayIsoDayOfWeek,
            currentMinutesOfDay = nav.currentMinutesOfDay,
            activeTab = nav.activeTab,
            weekViewMode = nav.weekViewMode,
            detailSession = nav.detailSessionId?.let { id -> sessions.firstOrNull { it.id == id } },
            showSessionEditor = nav.showSessionEditor,
            editingSession = nav.editingSession,
            showTaskEditor = nav.showTaskEditor,
            editingTask = nav.editingTask
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ScheduleUiState()
    )

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(30_000L)
                navState.value = navState.value.copy(
                    todayIsoDayOfWeek = ScheduleTimeUtils.currentIsoDayOfWeek(),
                    currentMinutesOfDay = ScheduleTimeUtils.currentMinutesOfDay()
                )
            }
        }
    }

    fun selectTab(tab: CampusTab) {
        navState.value = navState.value.copy(activeTab = tab)
    }

    fun selectDay(isoDay: Int) {
        navState.value = navState.value.copy(selectedDayOfWeek = isoDay.coerceIn(1, 7))
    }

    fun jumpToToday() {
        val today = ScheduleTimeUtils.currentIsoDayOfWeek()
        navState.value = navState.value.copy(
            selectedDayOfWeek = today,
            todayIsoDayOfWeek = today,
            currentMinutesOfDay = ScheduleTimeUtils.currentMinutesOfDay()
        )
    }

    fun setWeekViewMode(mode: WeekViewMode) {
        navState.value = navState.value.copy(weekViewMode = mode)
    }

    fun openSessionDetail(session: CourseSession) {
        navState.value = navState.value.copy(detailSessionId = session.id)
    }

    fun closeSessionDetail() {
        navState.value = navState.value.copy(detailSessionId = null)
    }

    fun openAddSession(prefillDay: Int? = null) {
        navState.value = navState.value.copy(
            detailSessionId = null,
            editingSession = null,
            selectedDayOfWeek = prefillDay ?: navState.value.selectedDayOfWeek,
            showSessionEditor = true
        )
    }

    fun openEditSession(session: CourseSession) {
        navState.value = navState.value.copy(
            detailSessionId = null,
            editingSession = session,
            showSessionEditor = true
        )
    }

    fun closeSessionEditor() {
        navState.value = navState.value.copy(
            showSessionEditor = false,
            editingSession = null
        )
    }

    fun saveSessions(baseSession: CourseSession, selectedDays: List<Int>) {
        viewModelScope.launch {
            repository.upsertSessionsForDays(baseSession, selectedDays)
            closeSessionEditor()
        }
    }

    fun deleteSession(session: CourseSession) {
        viewModelScope.launch {
            repository.deleteSession(session)
            navState.value = navState.value.copy(detailSessionId = null)
        }
    }

    fun toggleSessionReminder(session: CourseSession) {
        viewModelScope.launch {
            repository.toggleSessionReminder(session)
        }
    }

    fun openAddTask() {
        navState.value = navState.value.copy(
            editingTask = null,
            showTaskEditor = true
        )
    }

    fun openEditTask(task: StudyTask) {
        navState.value = navState.value.copy(
            editingTask = task,
            showTaskEditor = true
        )
    }

    fun closeTaskEditor() {
        navState.value = navState.value.copy(
            showTaskEditor = false,
            editingTask = null
        )
    }

    fun saveTask(task: StudyTask) {
        viewModelScope.launch {
            repository.upsertTask(task)
            closeTaskEditor()
        }
    }

    fun toggleTaskCompleted(task: StudyTask) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(task)
        }
    }

    fun deleteTask(task: StudyTask) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateNotificationsEnabled(enabled) }
    }

    fun setVibrateEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateVibrateEnabled(enabled) }
    }

    fun setRingtone(uri: String, title: String) {
        viewModelScope.launch { repository.updateRingtone(uri, title) }
    }

    fun setUse24HourClock(use24Hour: Boolean) {
        viewModelScope.launch { repository.updateUse24HourClock(use24Hour) }
    }

    fun setShowWeekends(show: Boolean) {
        viewModelScope.launch { repository.updateShowWeekends(show) }
    }

    fun setSemesterName(name: String) {
        viewModelScope.launch { repository.updateSemesterName(name) }
    }

    fun setDefaultReminderMinutes(minutes: Int) {
        viewModelScope.launch { repository.updateDefaultReminderMinutes(minutes) }
    }

    fun applyDefaultReminderToAll(minutes: Int) {
        viewModelScope.launch { repository.applyDefaultReminderToAllSessions(minutes) }
    }

    fun setDefaultClassDurationMinutes(minutes: Int) {
        viewModelScope.launch { repository.updateDefaultClassDurationMinutes(minutes) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.updateThemeMode(mode) }
    }

    fun setDynamicIslandEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateDynamicIslandEnabled(enabled) }
    }

    fun setDynamicIslandScale(scale: Float) {
        viewModelScope.launch { repository.updateDynamicIslandScale(scale) }
    }

    fun setDynamicIslandOffsetX(offsetX: Float) {
        viewModelScope.launch { repository.updateDynamicIslandOffsetX(offsetX) }
    }

    fun setDynamicIslandOffsetYDp(offsetYDp: Int) {
        viewModelScope.launch { repository.updateDynamicIslandOffsetYDp(offsetYDp) }
    }

    fun resetDynamicIslandLayout() {
        viewModelScope.launch { repository.resetDynamicIslandLayout() }
    }

    fun loadSampleSemester() {
        viewModelScope.launch {
            repository.loadSampleSemester()
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
        }
    }

    companion object {
        fun factory(repository: ScheduleRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ScheduleViewModel(repository) as T
                }
            }
    }
}
