package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CourseSession
import com.example.data.ScheduleTimeUtils
import com.example.ui.ScheduleUiState
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OxfordNavy
import com.example.ui.theme.VarsityTerracotta
import com.example.ui.theme.WarmIvoryBackground
import com.example.ui.theme.swatchById
import com.example.widget.CampusScheduleWidgetProvider
import com.example.widget.CampusWidgetKind

@Composable
fun WidgetGallerySection(
    uiState: ScheduleUiState,
    onPinWidget: (CampusWidgetKind) -> Unit,
    onRefreshAllWidgets: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val spotlight = uiState.currentLiveSession
        ?: uiState.nextSessionToday
        ?: uiState.nextUpcomingDaySession?.second
    val totalInstalled = CampusScheduleWidgetProvider.getInstalledWidgetCount(context)

    CampusAdaptiveCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Home Screen Widget Gallery",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (totalInstalled > 0) {
                            "$totalInstalled active widget(s) • 4 styles available"
                        } else {
                            "Choose from 4 live offline widgets for your home screen"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onRefreshAllWidgets,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("refresh_widget_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sync")
                }
            }

            CampusWidgetKind.entries.forEach { kind ->
                val installedForKind = CampusScheduleWidgetProvider.getInstalledWidgetCount(context, kind)
                WidgetShowcaseItem(
                    kind = kind,
                    installedCount = installedForKind,
                    uiState = uiState,
                    spotlight = spotlight,
                    onPinClick = { onPinWidget(kind) }
                )
            }

            Text(
                text = "Tip: You can also long-press your Android home screen → Widgets → CampusBell to place or resize any of the 4 widgets.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WidgetShowcaseItem(
    kind: CampusWidgetKind,
    installedCount: Int,
    uiState: ScheduleUiState,
    spotlight: CourseSession?,
    onPinClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = kind.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        CampusPillBadge(
                            text = kind.sizeLabel,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = kind.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Visual Live Mini-Preview per Widget Style
            when (kind) {
                CampusWidgetKind.CLASSIC_SCHEDULE -> ClassicSchedulePreview(uiState, spotlight)
                CampusWidgetKind.COMPACT_PILL -> CompactPillPreview(uiState, spotlight)
                CampusWidgetKind.LIQUID_GLASS -> LiquidGlassWidgetPreview(uiState, spotlight)
                CampusWidgetKind.DEADLINES_BOARD -> DeadlinesBoardPreview(uiState)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (installedCount > 0) "$installedCount on home screen" else "Ready to pin",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (installedCount > 0) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Button(
                    onClick = onPinClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("pin_widget_${kind.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddToHomeScreen,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Widget")
                }
            }
        }
    }
}

@Composable
private fun ClassicSchedulePreview(uiState: ScheduleUiState, spotlight: CourseSession?) {
    val use24h = uiState.preferences.use24HourClock
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = WarmIvoryBackground,
        border = BorderStroke(1.dp, Color(0xFFDDD7CA))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OxfordNavy)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CampusBell • ${uiState.preferences.semesterName}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFF7F5F0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = ScheduleTimeUtils.formatWidgetDate(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFBFD2EA)
                )
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = spotlight?.let {
                        if (it.courseCode.isNotBlank()) "${it.courseCode} • ${it.title}" else it.title
                    } ?: "CS 204 • Data Structures & Algorithms",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF171C26),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = spotlight?.let {
                        "${ScheduleTimeUtils.formatRange(it.startMinutes, it.endMinutes, use24h)} • ${it.room.ifBlank { it.sessionType }}"
                    } ?: "09:00 – 10:30 • ENG-204 • +3 upcoming",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = Color(0xFF5B677B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CompactPillPreview(uiState: ScheduleUiState, spotlight: CourseSession?) {
    val use24h = uiState.preferences.use24HourClock
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(listOf(Color(0xFF172A45), Color(0xFF0F1B2E)))
            )
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(22.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(30.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(spotlight?.let { swatchById(it.colorIndex).accent } ?: VarsityTerracotta)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CampusPillBadge(
                        text = if (uiState.currentLiveSession != null) "IN CLASS" else "UP NEXT",
                        containerColor = VarsityTerracotta,
                        contentColor = Color.White
                    )
                    Text(
                        text = spotlight?.let {
                            ScheduleTimeUtils.formatRange(it.startMinutes, it.endMinutes, use24h)
                        } ?: "09:00 – 10:30",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = Color(0xFFBFD2EA)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = spotlight?.let {
                        if (it.courseCode.isNotBlank()) "${it.courseCode} • ${it.title}" else it.title
                    } ?: "CS 204 • Algorithms Lecture",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LiquidGlassWidgetPreview(uiState: ScheduleUiState, spotlight: CourseSession?) {
    val use24h = uiState.preferences.use24HourClock
    // Simulated colorful wallpaper strip behind the frosted widget preview
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF60A5FA), Color(0xFFA78BFA), Color(0xFFFB9270))
                )
            )
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassCard(enabled = true, cornerRadius = 16.dp, tintAlpha = 0.58f)
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CampusBell Glass",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF132A4A)
                    )
                    Text(
                        text = spotlight?.let {
                            ScheduleTimeUtils.formatCompactTime(it.startMinutes, use24h)
                        } ?: "9:00a",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = Color(0xFF15437D),
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = spotlight?.let {
                        if (it.courseCode.isNotBlank()) "${it.courseCode} • ${it.title}" else it.title
                    } ?: "Frosted mirror schedule on any wallpaper",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF0F1A2B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DeadlinesBoardPreview(uiState: ScheduleUiState) {
    val pending = uiState.tasks.filter { !it.isCompleted }
    val firstTask = pending.firstOrNull()
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = WarmIvoryBackground,
        border = BorderStroke(1.dp, Color(0xFFDDD7CA))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VarsityTerracotta)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Exams & Deadlines",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
                Text(
                    text = "${pending.size} DUE",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = Color(0xFFFDEAE4)
                )
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = firstTask?.let {
                        if (it.courseCode.isNotBlank()) "${it.courseCode} • ${it.title}" else it.title
                    } ?: "Midterm Exam & Lab Reports",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF171C26),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = firstTask?.let {
                        "${it.taskType.uppercase()} • ${ScheduleTimeUtils.formatEpochDate(it.dueEpochMillis, uiState.preferences.use24HourClock)}"
                    } ?: "Tracks your next 3 upcoming deadlines locally",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = Color(0xFF5B677B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
