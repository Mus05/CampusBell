package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CourseSession
import com.example.data.ScheduleTimeUtils
import com.example.ui.ScheduleUiState
import com.example.ui.WeekViewMode
import com.example.ui.components.CampusAdaptiveCard
import com.example.ui.components.CampusEmptyScheduleCard
import com.example.ui.components.CampusPillBadge
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalIsLiquidGlass
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.VarsityTerracotta
import com.example.ui.theme.swatchById
import java.util.Locale

@Composable
fun WeekScreen(
    uiState: ScheduleUiState,
    onSetViewMode: (WeekViewMode) -> Unit,
    onOpenSessionDetail: (CourseSession) -> Unit,
    onAddClassClick: () -> Unit,
    onLoadSampleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = when (uiState.preferences.themeMode) {
        AppThemeMode.DARK, AppThemeMode.LIQUID_GLASS_2 -> true
        AppThemeMode.LIGHT, AppThemeMode.LIQUID_GLASS -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val hasWeekendClasses = uiState.sessions.any { it.dayOfWeek >= 6 }
    val visibleDays = if (uiState.preferences.showWeekends || hasWeekendClasses) {
        (1..7).toList()
    } else {
        (1..5).toList()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        // Header & Mode Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Weekly Timetable",
                    style = MaterialTheme.typography.headlineSmall
                )
                val hoursStr = String.format(Locale.US, "%.1f", uiState.totalWeeklyHours)
                Text(
                    text = "${uiState.sessions.size} classes • ${hoursStr}h/wk • ${uiState.activeAlertsCount} alerts",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.testTag("week_mode_toggle")
            ) {
                SegmentedButton(
                    selected = uiState.weekViewMode == WeekViewMode.GRID,
                    onClick = { onSetViewMode(WeekViewMode.GRID) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = {}
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarViewWeek,
                        contentDescription = "Timetable Grid",
                        modifier = Modifier.size(18.dp)
                    )
                }
                SegmentedButton(
                    selected = uiState.weekViewMode == WeekViewMode.AGENDA,
                    onClick = { onSetViewMode(WeekViewMode.AGENDA) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = {}
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ViewAgenda,
                        contentDescription = "Weekly Agenda",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.sessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                CampusEmptyScheduleCard(
                    title = "Build Your Weekly Timetable",
                    subtitle = "See every lecture, lab, and seminar mapped cleanly across your campus week.",
                    primaryButtonText = "Add First Class",
                    onPrimaryClick = onAddClassClick,
                    secondaryButtonText = "Load Sample Semester",
                    onSecondaryClick = onLoadSampleClick
                )
            }
        } else {
            when (uiState.weekViewMode) {
                WeekViewMode.GRID -> {
                    WeeklyTimetableGrid(
                        sessions = uiState.sessions,
                        visibleDays = visibleDays,
                        todayIso = uiState.todayIsoDayOfWeek,
                        currentMinutes = uiState.currentMinutesOfDay,
                        use24h = uiState.preferences.use24HourClock,
                        isDark = isDark,
                        onSessionClick = onOpenSessionDetail
                    )
                }

                WeekViewMode.AGENDA -> {
                    WeeklyAgendaList(
                        sessions = uiState.sessions,
                        visibleDays = visibleDays,
                        todayIso = uiState.todayIsoDayOfWeek,
                        use24h = uiState.preferences.use24HourClock,
                        onSessionClick = onOpenSessionDetail
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyTimetableGrid(
    sessions: List<CourseSession>,
    visibleDays: List<Int>,
    todayIso: Int,
    currentMinutes: Int,
    use24h: Boolean,
    isDark: Boolean,
    onSessionClick: (CourseSession) -> Unit
) {
    val earliestHour = ((sessions.minOfOrNull { it.startMinutes } ?: (8 * 60)) / 60)
        .coerceAtMost(8)
        .coerceAtLeast(6)
    val latestHour = (((sessions.maxOfOrNull { it.endMinutes } ?: (17 * 60)) + 59) / 60)
        .coerceAtLeast(18)
        .coerceAtMost(23)

    val totalHours = (latestHour - earliestHour).coerceAtLeast(8)
    val hourHeight = 64.dp
    val dayColumnWidth = 104.dp
    val timeGutterWidth = 52.dp
    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()
    val gridLineColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = Modifier.fillMaxSize()) {
        // Day Column Headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 8.dp)
        ) {
            Spacer(modifier = Modifier.width(timeGutterWidth))
            Row(modifier = Modifier.horizontalScroll(hScroll)) {
                visibleDays.forEach { day ->
                    val isToday = day == todayIso
                    Box(
                        modifier = Modifier.width(dayColumnWidth),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (isToday) MaterialTheme.colorScheme.primary else Color.Transparent
                        ) {
                            Text(
                                text = ScheduleTimeUtils.dayShortName(day).uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isToday) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Scrollable Time Grid
        Box(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(vScroll)
                .padding(bottom = 96.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                // Time Gutter
                Column(
                    modifier = Modifier
                        .width(timeGutterWidth)
                        .height(hourHeight * totalHours)
                ) {
                    for (h in earliestHour until latestHour) {
                        Box(
                            modifier = Modifier
                                .height(hourHeight)
                                .fillMaxWidth()
                                .padding(end = 6.dp),
                            contentAlignment = Alignment.TopEnd
                        ) {
                            Text(
                                text = ScheduleTimeUtils.formatCompactTime(h * 60, use24h),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Day Columns Canvas
                Row(
                    modifier = Modifier
                        .horizontalScroll(hScroll)
                        .height(hourHeight * totalHours)
                        .drawBehind {
                            val rowPx = hourHeight.toPx()
                            for (i in 0..totalHours) {
                                val y = i * rowPx
                                drawLine(
                                    color = gridLineColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                        }
                ) {
                    visibleDays.forEach { day ->
                        val daySessions = sessions.filter { it.dayOfWeek == day }
                        val isToday = day == todayIso

                        Box(
                            modifier = Modifier
                                .width(dayColumnWidth)
                                .height(hourHeight * totalHours)
                                .background(
                                    if (isToday) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.035f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .drawBehind {
                                    drawLine(
                                        color = gridLineColor.copy(alpha = 0.65f),
                                        start = Offset(0f, 0f),
                                        end = Offset(0f, size.height),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }
                        ) {
                            daySessions.forEach { session ->
                                val startOffsetHours = (session.startMinutes - earliestHour * 60) / 60f
                                val durationHours = ((session.endMinutes - session.startMinutes).coerceAtLeast(30)) / 60f
                                val topDp = hourHeight * startOffsetHours
                                val blockHeight = (hourHeight * durationHours - 3.dp).coerceAtLeast(34.dp)
                                val swatch = swatchById(session.colorIndex)

                                Surface(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .offset(y = topDp)
                                        .fillMaxWidth()
                                        .height(blockHeight)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSessionClick(session) }
                                        .testTag("grid_session_${session.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isDark) swatch.darkContainer else swatch.lightContainer,
                                    border = BorderStroke(1.dp, swatch.accent.copy(alpha = 0.55f))
                                ) {
                                    Row(modifier = Modifier.fillMaxSize()) {
                                        Box(
                                            modifier = Modifier
                                                .width(4.dp)
                                                .height(blockHeight)
                                                .background(swatch.accent)
                                        )
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 6.dp, vertical = 5.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = session.courseCode.ifBlank { session.sessionType },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDark) Color.White else swatch.accent,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (session.reminderEnabled) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.NotificationsActive,
                                                        contentDescription = null,
                                                        tint = if (isDark) Color.White else swatch.accent,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = session.title,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = 11.sp,
                                                    lineHeight = 13.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = if (durationHours >= 1.25f) 2 else 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (session.room.isNotBlank() && durationHours >= 1f) {
                                                Text(
                                                    text = session.room,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Live Current Time Marker Line
                            if (isToday && currentMinutes in (earliestHour * 60)..(latestHour * 60)) {
                                val nowOffsetDp = hourHeight * ((currentMinutes - earliestHour * 60) / 60f)
                                Row(
                                    modifier = Modifier
                                        .offset(y = nowOffsetDp - 4.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(VarsityTerracotta)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(2.dp)
                                            .background(VarsityTerracotta)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyAgendaList(
    sessions: List<CourseSession>,
    visibleDays: List<Int>,
    todayIso: Int,
    use24h: Boolean,
    onSessionClick: (CourseSession) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        visibleDays.forEach { day ->
            val daySessions = sessions.filter { it.dayOfWeek == day }
            item(key = "agenda_day_$day") {
                val isLiquidGlass = LocalIsLiquidGlass.current
                CampusAdaptiveCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    standardBorderWidth = if (day == todayIso) 1.5.dp else 1.dp,
                    standardBorderColor = if (day == todayIso) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                    glassTintAlpha = if (day == todayIso && isLiquidGlass) 0.64f else 0.50f
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = ScheduleTimeUtils.dayFullName(day),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (day == todayIso) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                if (day == todayIso) {
                                    CampusPillBadge(
                                        text = "TODAY",
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            Text(
                                text = "${daySessions.size} ${if (daySessions.size == 1) "class" else "classes"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (daySessions.isEmpty()) {
                            Text(
                                text = "No scheduled classes",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            daySessions.forEach { session ->
                                val swatch = swatchById(session.colorIndex)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .clickable { onSessionClick(session) }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(swatch.accent)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (session.courseCode.isNotBlank()) {
                                                "${session.courseCode} • ${session.title}"
                                            } else {
                                                session.title
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                append(
                                                    ScheduleTimeUtils.formatRange(
                                                        session.startMinutes,
                                                        session.endMinutes,
                                                        use24h
                                                    )
                                                )
                                                val loc = ScheduleTimeUtils.formatLocation(
                                                    session.room,
                                                    session.building
                                                )
                                                if (loc.isNotBlank()) append(" • $loc")
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = MonoFontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
