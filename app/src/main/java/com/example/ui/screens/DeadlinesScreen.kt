package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ScheduleTimeUtils
import com.example.data.StudyTask
import com.example.ui.ScheduleUiState
import com.example.ui.components.CampusEmptyScheduleCard
import com.example.ui.components.CampusPillBadge
import com.example.ui.components.liquidGlassCard
import com.example.ui.theme.LocalIsLiquidGlass
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.swatchById

private enum class DeadlineFilter(val label: String) {
    UPCOMING("Upcoming"),
    EXAMS("Exams & Quizzes"),
    COMPLETED("Completed"),
    ALL("All")
}

@Composable
fun DeadlinesScreen(
    uiState: ScheduleUiState,
    onAddTask: () -> Unit,
    onEditTask: (StudyTask) -> Unit,
    onToggleTaskComplete: (StudyTask) -> Unit,
    onDeleteTask: (StudyTask) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(DeadlineFilter.UPCOMING) }
    val filteredTasks = remember(uiState.tasks, selectedFilter) {
        when (selectedFilter) {
            DeadlineFilter.UPCOMING -> uiState.tasks.filter { !it.isCompleted }
            DeadlineFilter.EXAMS -> uiState.tasks.filter {
                it.taskType.equals("Exam", ignoreCase = true) ||
                    it.taskType.equals("Quiz", ignoreCase = true)
            }
            DeadlineFilter.COMPLETED -> uiState.tasks.filter { it.isCompleted }
            DeadlineFilter.ALL -> uiState.tasks
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "deadlines_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Assignments & Exams",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "${uiState.pendingTasksCount} upcoming • stored privately on your device",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "deadlines_filters") {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DeadlineFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.label) },
                            modifier = Modifier.testTag("deadline_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                item(key = "deadlines_empty") {
                    CampusEmptyScheduleCard(
                        title = if (uiState.tasks.isEmpty()) {
                            "No Deadlines Tracked Yet"
                        } else {
                            "Nothing in ${selectedFilter.label}"
                        },
                        subtitle = "Log midterms, lab reports, and problem sets here to receive automatic 1-hour advance reminders.",
                        primaryButtonText = "Add Assignment or Exam",
                        onPrimaryClick = onAddTask
                    )
                }
            } else {
                items(
                    items = filteredTasks,
                    key = { it.id }
                ) { task ->
                    DeadlineTaskCard(
                        task = task,
                        use24h = uiState.preferences.use24HourClock,
                        onToggleComplete = { onToggleTaskComplete(task) },
                        onClick = { onEditTask(task) },
                        onDelete = { onDeleteTask(task) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DeadlineTaskCard(
    task: StudyTask,
    use24h: Boolean,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val swatch = swatchById(task.colorIndex)
    val now = System.currentTimeMillis()
    val isOverdue = !task.isCompleted && task.dueEpochMillis < now
    val isLiquidGlass = LocalIsLiquidGlass.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .then(
                if (isLiquidGlass) {
                    Modifier.liquidGlassCard(enabled = true, cornerRadius = 20.dp, tintAlpha = 0.52f)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .testTag("task_card_${task.id}"),
        shape = RoundedCornerShape(20.dp),
        color = if (isLiquidGlass) Color.Transparent else MaterialTheme.colorScheme.surface,
        border = if (isLiquidGlass && !isOverdue) {
            null
        } else {
            BorderStroke(
                width = 1.dp,
                color = if (isOverdue) {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                }
            )
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 48dp touch target circular completion toggle
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onToggleComplete)
                    .testTag("task_check_${task.id}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            if (task.isCompleted) swatch.accent else Color.Transparent
                        )
                        .border(
                            width = 2.dp,
                            color = if (task.isCompleted) swatch.accent else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (task.isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Completed",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (task.courseCode.isNotBlank()) {
                        CampusPillBadge(
                            text = task.courseCode,
                            containerColor = swatch.accent.copy(alpha = 0.14f),
                            contentColor = swatch.accent
                        )
                    }
                    CampusPillBadge(
                        text = task.taskType.uppercase(),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isOverdue) {
                        CampusPillBadge(
                            text = "OVERDUE",
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = ScheduleTimeUtils.formatEpochDate(task.dueEpochMillis, use24h),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = if (isOverdue) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    if (task.reminderEnabled && !task.isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "Reminder scheduled",
                            tint = swatch.accent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                if (task.notes.isNotBlank()) {
                    Text(
                        text = task.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("task_delete_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete deadline",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
