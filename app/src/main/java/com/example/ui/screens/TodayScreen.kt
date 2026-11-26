package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CourseSession
import com.example.data.ScheduleTimeUtils
import com.example.data.StudyTask
import com.example.ui.ScheduleUiState
import com.example.ui.components.CampusAdaptiveCard
import com.example.ui.components.CampusEmptyScheduleCard
import com.example.ui.components.CampusPillBadge
import com.example.ui.components.liquidGlass2ActivePill
import com.example.ui.components.liquidGlass2Surface
import com.example.ui.components.liquidGlassCard
import com.example.ui.components.notebookDotGrid
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.LocalIsLiquidGlass
import com.example.ui.theme.LocalIsLiquidGlass2
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OxfordNavy
import com.example.ui.theme.OxfordNavyDark
import com.example.ui.theme.VarsityTerracotta
import com.example.ui.theme.swatchById

@Composable
fun TodayScreen(
    uiState: ScheduleUiState,
    onSelectDay: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onOpenSessionDetail: (CourseSession) -> Unit,
    onToggleSessionReminder: (CourseSession) -> Unit,
    onAddClassClick: (Int) -> Unit,
    onLoadSampleClick: () -> Unit,
    onOpenDeadlinesTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = when (uiState.preferences.themeMode) {
        AppThemeMode.DARK, AppThemeMode.LIQUID_GLASS_2 -> true
        AppThemeMode.LIGHT, AppThemeMode.LIQUID_GLASS -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val use24h = uiState.preferences.use24HourClock
    val activeDeadlines = uiState.tasks.filter { !it.isCompleted }.take(2)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Architectural Campus Hero Banner + Live Spotlight
            item(key = "hero_spotlight") {
                CampusTodayHeroCard(
                    uiState = uiState,
                    use24h = use24h,
                    onSpotlightClick = { session -> onOpenSessionDetail(session) }
                )
            }

            // Interactive 7-day Strip
            item(key = "day_selector") {
                WeekdayStrip(
                    sessions = uiState.sessions,
                    selectedDay = uiState.selectedDayOfWeek,
                    todayDay = uiState.todayIsoDayOfWeek,
                    onSelectDay = onSelectDay
                )
            }

            // Section Title for Selected Day
            item(key = "day_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val isViewingToday = uiState.selectedDayOfWeek == uiState.todayIsoDayOfWeek
                        Text(
                            text = if (isViewingToday) {
                                "Today's Lectures"
                            } else {
                                "${ScheduleTimeUtils.dayFullName(uiState.selectedDayOfWeek)}'s Classes"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        val count = uiState.sessionsForSelectedDay.size
                        Text(
                            text = when (count) {
                                0 -> "Open study day"
                                1 -> "1 session scheduled"
                                else -> "$count sessions scheduled"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (uiState.selectedDayOfWeek != uiState.todayIsoDayOfWeek) {
                        TextButton(
                            onClick = onJumpToToday,
                            modifier = Modifier.testTag("jump_today_button")
                        ) {
                            Text("Back to Today")
                        }
                    }
                }
            }

            // Empty vs Timeline
            if (uiState.sessions.isEmpty()) {
                item(key = "empty_all") {
                    CampusEmptyScheduleCard(
                        title = "Your Semester Notebook is Ready",
                        subtitle = "Add your university classes once to get automatic local pre-class alerts and a live home screen timetable widget—100% offline.",
                        primaryButtonText = "Add First Class",
                        onPrimaryClick = { onAddClassClick(uiState.selectedDayOfWeek) },
                        secondaryButtonText = "Load Sample Semester",
                        onSecondaryClick = onLoadSampleClick
                    )
                }
            } else if (uiState.sessionsForSelectedDay.isEmpty()) {
                item(key = "empty_day") {
                    FreeStudyDayCard(
                        dayName = ScheduleTimeUtils.dayFullName(uiState.selectedDayOfWeek),
                        onAddClick = { onAddClassClick(uiState.selectedDayOfWeek) }
                    )
                }
            } else {
                items(
                    items = uiState.sessionsForSelectedDay,
                    key = { it.id }
                ) { session ->
                    val isLive = uiState.selectedDayOfWeek == uiState.todayIsoDayOfWeek &&
                        uiState.currentMinutesOfDay in session.startMinutes until session.endMinutes
                    val isPast = uiState.selectedDayOfWeek == uiState.todayIsoDayOfWeek &&
                        uiState.currentMinutesOfDay >= session.endMinutes

                    TimelineClassRow(
                        session = session,
                        use24h = use24h,
                        isDark = isDark,
                        isLive = isLive,
                        isPast = isPast,
                        globalNotificationsOn = uiState.preferences.notificationsEnabled,
                        onClick = { onOpenSessionDetail(session) },
                        onToggleReminder = { onToggleSessionReminder(session) }
                    )
                }
            }

            // Upcoming Deadlines Strip
            if (activeDeadlines.isNotEmpty()) {
                item(key = "upcoming_deadlines") {
                    UpcomingDeadlinesPreview(
                        tasks = activeDeadlines,
                        use24h = use24h,
                        onSeeAll = onOpenDeadlinesTab
                    )
                }
            }

            // App Copyright Footer
            item(key = "today_copyright_footer") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "© 2026 Mus.t.a Tech",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        modifier = Modifier.testTag("copyright_footer_today")
                    )
                }
            }
        }
    }
}

@Composable
private fun CampusTodayHeroCard(
    uiState: ScheduleUiState,
    use24h: Boolean,
    onSpotlightClick: (CourseSession) -> Unit
) {
    val liveSession = uiState.currentLiveSession
    val nextToday = uiState.nextSessionToday
    val nextFuture = uiState.nextUpcomingDaySession
    val isLiquidGlass = LocalIsLiquidGlass.current
    val isLiquidGlass2 = LocalIsLiquidGlass2.current

    if (isLiquidGlass2) {
        LiquidGlass2MiniPlayerBanner(
            uiState = uiState,
            use24h = use24h,
            onSpotlightClick = onSpotlightClick
        )
        return
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isLiquidGlass) {
                    Modifier.liquidGlassCard(enabled = true, cornerRadius = 26.dp, tintAlpha = 0.20f)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(26.dp),
        color = if (isLiquidGlass) Color(0xBD143057) else OxfordNavy
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = if (isLiquidGlass) {
                            listOf(Color(0xB8183C6E), Color(0xCC112647))
                        } else {
                            listOf(OxfordNavy, OxfordNavyDark)
                        }
                    )
                )
                .notebookDotGrid(
                    dotColor = Color.White.copy(alpha = 0.09f),
                    spacing = 18.dp,
                    radius = 1.dp
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // Top Row: Semester + Offline Privacy Chip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = uiState.preferences.semesterName.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFB5CCE8)
                        )
                        Text(
                            text = ScheduleTimeUtils.formatTodayHeaderDate(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Color.White.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Offline private storage",
                                tint = Color(0xFF9EE0C0),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Local",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE7F1FC)
                            )
                        }
                    }
                }

                // Dynamic Spotlight Inset
                when {
                    liveSession != null -> {
                        val totalDuration = (liveSession.endMinutes - liveSession.startMinutes).coerceAtLeast(1)
                        val elapsed = (uiState.currentMinutesOfDay - liveSession.startMinutes).coerceIn(0, totalDuration)
                        val remaining = (liveSession.endMinutes - uiState.currentMinutesOfDay).coerceAtLeast(1)
                        val progress = elapsed.toFloat() / totalDuration.toFloat()

                        SpotlightSessionInset(
                            badgeText = "IN CLASS • ${ScheduleTimeUtils.formatCountdown(remaining)} LEFT",
                            badgeColor = VarsityTerracotta,
                            session = liveSession,
                            use24h = use24h,
                            progress = progress,
                            onClick = { onSpotlightClick(liveSession) }
                        )
                    }

                    nextToday != null -> {
                        val until = (nextToday.startMinutes - uiState.currentMinutesOfDay).coerceAtLeast(1)
                        SpotlightSessionInset(
                            badgeText = "UP NEXT IN ${ScheduleTimeUtils.formatCountdown(until).uppercase()}",
                            badgeColor = VarsityTerracotta,
                            session = nextToday,
                            use24h = use24h,
                            progress = null,
                            onClick = { onSpotlightClick(nextToday) }
                        )
                    }

                    nextFuture != null -> {
                        val (dayIso, futureSession) = nextFuture
                        val tomorrowIso = (uiState.todayIsoDayOfWeek % 7) + 1
                        val dayBadge = if (dayIso == tomorrowIso) {
                            "TOMORROW • FIRST CLASS"
                        } else {
                            "NEXT ON ${ScheduleTimeUtils.dayFullName(dayIso).uppercase()}"
                        }
                        SpotlightSessionInset(
                            badgeText = dayBadge,
                            badgeColor = Color(0xFF2D6A4F),
                            session = futureSession,
                            use24h = use24h,
                            progress = null,
                            onClick = { onSpotlightClick(futureSession) }
                        )
                    }

                    else -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.10f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = Color(0xFFF3B39F),
                                    modifier = Modifier.size(22.dp)
                                )
                                Column {
                                    Text(
                                        text = "Automatic lecture bells ready",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Add courses below to track rooms, countdowns, and alerts.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFC5D7EE)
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
private fun SpotlightSessionInset(
    badgeText: String,
    badgeColor: Color,
    session: CourseSession,
    use24h: Boolean,
    progress: Float?,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("spotlight_card"),
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CampusPillBadge(
                    text = badgeText,
                    containerColor = badgeColor,
                    contentColor = Color.White
                )
                Text(
                    text = ScheduleTimeUtils.formatRange(
                        session.startMinutes,
                        session.endMinutes,
                        use24h
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFE1ECF9)
                )
            }

            Text(
                text = if (session.courseCode.isNotBlank()) {
                    "${session.courseCode} — ${session.title}"
                } else {
                    session.title
                },
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            val loc = ScheduleTimeUtils.formatLocation(session.room, session.building)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (loc.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFFF3B39F),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = loc,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFDDE8F6),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (session.instructor.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonOutline,
                            contentDescription = null,
                            tint = Color(0xFFB5CCE8),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = session.instructor,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC5D7EE),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = VarsityTerracotta,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
            }
        }
    }
}

@Composable
private fun WeekdayStrip(
    sessions: List<CourseSession>,
    selectedDay: Int,
    todayDay: Int,
    onSelectDay: (Int) -> Unit
) {
    val isLiquidGlass2 = LocalIsLiquidGlass2.current
    CampusAdaptiveCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = if (isLiquidGlass2) 24.dp else 20.dp,
        prominentGlass2 = true
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            (1..7).forEach { day ->
                val isSelected = day == selectedDay
                val isToday = day == todayDay
                val classCount = sessions.count { it.dayOfWeek == day }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (isSelected && isLiquidGlass2) {
                                Modifier.liquidGlass2ActivePill(cornerRadius = 16.dp)
                            } else {
                                Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                                    )
                            }
                        )
                        .clickable { onSelectDay(day) }
                        .padding(vertical = 8.dp)
                        .testTag("day_chip_$day"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = ScheduleTimeUtils.dayShortName(day),
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isSelected && isLiquidGlass2 -> Color.White.copy(alpha = 0.85f)
                            isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            isToday -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = ScheduleTimeUtils.daySingleLetter(day),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isSelected && isLiquidGlass2 -> Color.White
                            isSelected -> MaterialTheme.colorScheme.onPrimary
                            isToday -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.height(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val dots = classCount.coerceAtMost(3)
                        repeat(dots) {
                            Box(
                                modifier = Modifier
                                    .size(4.5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) {
                                            Color(0xFFFF8C6B)
                                        } else {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating iOS-style dark media mini-player banner for Liquid Glass 2.0 mode:
 * deep convex translucent lens hovering over pitch-black #000000 with specular rim,
 * glowing subject tile, pure-white typography, and live progress indicator.
 */
@Composable
private fun LiquidGlass2MiniPlayerBanner(
    uiState: ScheduleUiState,
    use24h: Boolean,
    onSpotlightClick: (CourseSession) -> Unit
) {
    val liveSession = uiState.currentLiveSession
    val nextToday = uiState.nextSessionToday
    val nextFuture = uiState.nextUpcomingDaySession
    val activeSession = liveSession ?: nextToday ?: nextFuture?.second
    val accentColor = activeSession?.let { swatchById(it.colorIndex).accent } ?: VarsityTerracotta

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Minimal editorial header directly on pitch-black OLED canvas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = uiState.preferences.semesterName.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF9A9AA4)
                )
                Text(
                    text = ScheduleTimeUtils.formatTodayHeaderDate(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
            }
            Box(
                modifier = Modifier
                    .liquidGlass2ActivePill(cornerRadius = 99.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Offline private storage",
                        tint = Color(0xFF5EEAD4),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "On-Device",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }

        // Floating Mini-Player Liquid Glass 2.0 Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass2Surface(
                    cornerRadius = 28.dp,
                    elevation = 28.dp,
                    baseAlpha = 0.65f,
                    accentGlow = accentColor
                )
                .then(
                    if (activeSession != null) {
                        Modifier.clickable { onSpotlightClick(activeSession) }
                    } else {
                        Modifier
                    }
                )
                .padding(16.dp)
                .testTag("spotlight_card")
        ) {
            if (activeSession == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(VarsityTerracotta, Color(0xFF8C351E))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CampusBell Ready",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Add your classes to activate live countdowns & alerts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9A9AA4)
                        )
                    }
                }
            } else {
                val badgeText = when {
                    liveSession != null -> {
                        val rem = (liveSession.endMinutes - uiState.currentMinutesOfDay).coerceAtLeast(1)
                        "LIVE • ${ScheduleTimeUtils.formatCountdown(rem)} LEFT"
                    }
                    nextToday != null -> {
                        val until = (nextToday.startMinutes - uiState.currentMinutesOfDay).coerceAtLeast(1)
                        "UP NEXT • ${ScheduleTimeUtils.formatCountdown(until)}"
                    }
                    else -> {
                        val dayIso = nextFuture?.first ?: activeSession.dayOfWeek
                        val tomorrowIso = (uiState.todayIsoDayOfWeek % 7) + 1
                        if (dayIso == tomorrowIso) "TOMORROW" else ScheduleTimeUtils.dayShortName(dayIso).uppercase()
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Mini-player album-style course emblem tile
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(accentColor, accentColor.copy(alpha = 0.55f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeSession.courseCode
                                    .ifBlank { activeSession.title }
                                    .take(6),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                maxLines = 1
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .liquidGlass2ActivePill(cornerRadius = 99.dp)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (liveSession != null) Color(0xFFFF8C6B) else Color(0xFF8EC5FF)
                                    )
                                }
                            }
                            Text(
                                text = activeSession.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val loc = ScheduleTimeUtils.formatLocation(activeSession.room, activeSession.building)
                            val meta = listOf(
                                ScheduleTimeUtils.formatRange(activeSession.startMinutes, activeSession.endMinutes, use24h),
                                loc
                            ).filter { it.isNotBlank() }.joinToString(" • ")
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = Color(0xFF9A9AA4),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (liveSession != null) {
                        val total = (liveSession.endMinutes - liveSession.startMinutes).coerceAtLeast(1)
                        val elapsed = (uiState.currentMinutesOfDay - liveSession.startMinutes).coerceIn(0, total)
                        LinearProgressIndicator(
                            progress = { elapsed.toFloat() / total.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = accentColor,
                            trackColor = Color.White.copy(alpha = 0.14f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineClassRow(
    session: CourseSession,
    use24h: Boolean,
    isDark: Boolean,
    isLive: Boolean,
    isPast: Boolean,
    globalNotificationsOn: Boolean,
    onClick: () -> Unit,
    onToggleReminder: () -> Unit
) {
    val swatch = swatchById(session.colorIndex)
    val cardAlpha = if (isPast) 0.65f else 1f
    val reminderActive = globalNotificationsOn && session.reminderEnabled

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Left Monospace Time Rail
        Column(
            modifier = Modifier
                .width(64.dp)
                .padding(top = 12.dp, end = 8.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = ScheduleTimeUtils.formatCompactTime(session.startMinutes, use24h),
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                color = if (isLive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = ScheduleTimeUtils.formatCompactTime(session.endMinutes, use24h),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Course Card with Left Color Ribbon
        val isLiquidGlass = LocalIsLiquidGlass.current
        Surface(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .then(
                    if (isLiquidGlass && !isLive) {
                        Modifier.liquidGlassCard(enabled = true, cornerRadius = 20.dp, tintAlpha = 0.50f)
                    } else {
                        Modifier
                    }
                )
                .clickable(onClick = onClick)
                .testTag("class_card_${session.id}"),
            shape = RoundedCornerShape(20.dp),
            color = when {
                isLive -> if (isDark) swatch.darkContainer else swatch.lightContainer.copy(
                    alpha = if (isLiquidGlass) 0.82f else 1f
                )
                isLiquidGlass -> Color.Transparent
                else -> MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha)
            },
            border = if (isLiquidGlass && !isLive) {
                null
            } else {
                BorderStroke(
                    width = if (isLive) 1.5.dp else 1.dp,
                    color = if (isLive) swatch.accent else MaterialTheme.colorScheme.outlineVariant
                )
            }
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                // Subject Accent Bar
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(108.dp)
                        .background(swatch.accent)
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (session.courseCode.isNotBlank()) {
                            CampusPillBadge(
                                text = session.courseCode,
                                containerColor = swatch.accent.copy(alpha = if (isDark) 0.28f else 0.13f),
                                contentColor = if (isDark) Color.White else swatch.accent
                            )
                        }
                        Text(
                            text = session.sessionType,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isLive) {
                            CampusPillBadge(
                                text = "NOW",
                                containerColor = VarsityTerracotta,
                                contentColor = Color.White
                            )
                        }
                    }

                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    val loc = ScheduleTimeUtils.formatLocation(session.room, session.building)
                    if (loc.isNotBlank() || session.instructor.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (loc.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = swatch.accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = loc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (session.instructor.isNotBlank()) {
                                Text(
                                    text = session.instructor,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Quick Bell Toggle (48dp touch target)
                Column(
                    modifier = Modifier.padding(top = 6.dp, end = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(
                        onClick = onToggleReminder,
                        modifier = Modifier.testTag("toggle_bell_${session.id}")
                    ) {
                        Icon(
                            imageVector = if (reminderActive) {
                                Icons.Rounded.NotificationsActive
                            } else {
                                Icons.Outlined.NotificationsOff
                            },
                            contentDescription = if (reminderActive) {
                                "Mute class reminder"
                            } else {
                                "Enable class reminder"
                            },
                            tint = if (reminderActive) {
                                swatch.accent
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            }
                        )
                    }
                    if (reminderActive) {
                        Text(
                            text = "${session.reminderMinutesBefore}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FreeStudyDayCard(
    dayName: String,
    onAddClick: () -> Unit
) {
    CampusAdaptiveCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
            Text(
                text = "No lectures on $dayName",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Great window for library reading, labs, or catching up on assignments.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = onAddClick,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Class on $dayName")
            }
        }
    }
}

@Composable
private fun UpcomingDeadlinesPreview(
    tasks: List<StudyTask>,
    use24h: Boolean,
    onSeeAll: () -> Unit
) {
    CampusAdaptiveCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Assignment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Upcoming Deadlines",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onSeeAll) {
                    Text("See All")
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            tasks.forEach { task ->
                val swatch = swatchById(task.colorIndex)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .clickable(onClick = onSeeAll)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(swatch.accent)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                if (task.courseCode.isNotBlank()) append("${task.courseCode} • ")
                                append(ScheduleTimeUtils.formatEpochDate(task.dueEpochMillis, use24h))
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CampusPillBadge(
                        text = task.taskType,
                        containerColor = swatch.accent.copy(alpha = 0.14f),
                        contentColor = swatch.accent
                    )
                }
            }
        }
    }
}
