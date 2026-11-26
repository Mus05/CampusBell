package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CourseSession
import com.example.data.ReminderLeadOptions
import com.example.data.ScheduleTimeUtils
import com.example.data.SessionTypes
import com.example.data.StudyTask
import com.example.data.TaskTypes
import com.example.ui.theme.CourseSwatches
import com.example.ui.theme.LocalIsLiquidGlass2
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.swatchById
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassDetailBottomSheet(
    session: CourseSession,
    use24HourClock: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleReminder: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val swatch = swatchById(session.colorIndex)
    val isLiquidGlass2 = LocalIsLiquidGlass2.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isLiquidGlass2) Color(0xD9141416) else MaterialTheme.colorScheme.surface,
        scrimColor = if (isLiquidGlass2) Color.Black.copy(alpha = 0.72f) else MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(swatch.accent)
                )
                if (session.courseCode.isNotBlank()) {
                    CampusPillBadge(
                        text = session.courseCode,
                        containerColor = swatch.accent.copy(alpha = 0.14f),
                        contentColor = swatch.accent
                    )
                }
                CampusPillBadge(
                    text = session.sessionType.uppercase(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = session.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailInfoRow(
                        icon = Icons.Rounded.AccessTime,
                        label = ScheduleTimeUtils.dayFullName(session.dayOfWeek),
                        value = ScheduleTimeUtils.formatRange(
                            session.startMinutes,
                            session.endMinutes,
                            use24HourClock
                        ),
                        isMono = true
                    )
                    val location = ScheduleTimeUtils.formatLocation(session.room, session.building)
                    if (location.isNotBlank()) {
                        DetailInfoRow(
                            icon = Icons.Rounded.LocationOn,
                            label = "Campus Location",
                            value = location
                        )
                    }
                    if (session.instructor.isNotBlank()) {
                        DetailInfoRow(
                            icon = Icons.Rounded.PersonOutline,
                            label = "Instructor",
                            value = session.instructor
                        )
                    }
                    if (session.notes.isNotBlank()) {
                        DetailInfoRow(
                            icon = Icons.Rounded.StickyNote2,
                            label = "Class Notes",
                            value = session.notes
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (session.reminderEnabled) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleReminder() }
                    .testTag("detail_toggle_reminder")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (session.reminderEnabled) {
                            Icons.Rounded.NotificationsActive
                        } else {
                            Icons.Rounded.NotificationsOff
                        },
                        contentDescription = null,
                        tint = if (session.reminderEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (session.reminderEnabled) {
                                "Automatic reminder active"
                            } else {
                                "Reminder muted for this class"
                            },
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (session.reminderEnabled) {
                                "Notifies ${session.reminderMinutesBefore} min before every ${ScheduleTimeUtils.dayFullName(session.dayOfWeek)}"
                            } else {
                                "Tap to re-enable local notifications"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = session.reminderEnabled,
                        onCheckedChange = { onToggleReminder() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("detail_delete_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Remove")
                }
                Button(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("detail_edit_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Class")
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Remove this class?") },
            text = {
                Text("This deletes ${session.title} from your local timetable and cancels its scheduled notifications.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    modifier = Modifier.testTag("confirm_delete_session")
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    isMono: Boolean = false
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = if (isMono) {
                    MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily)
                } else {
                    MaterialTheme.typography.titleSmall
                },
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditClassBottomSheet(
    editingSession: CourseSession?,
    defaultDayOfWeek: Int,
    defaultReminderMinutes: Int,
    defaultClassDurationMinutes: Int = 90,
    use24HourClock: Boolean,
    onDismiss: () -> Unit,
    onSave: (CourseSession, List<Int>) -> Unit
) {
    val isEditing = editingSession != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var courseCode by remember(editingSession) { mutableStateOf(editingSession?.courseCode.orEmpty()) }
    var title by remember(editingSession) { mutableStateOf(editingSession?.title.orEmpty()) }
    var sessionType by remember(editingSession) {
        mutableStateOf(editingSession?.sessionType ?: "Lecture")
    }
    val selectedDays = remember(editingSession, defaultDayOfWeek) {
        mutableStateListOf(editingSession?.dayOfWeek ?: defaultDayOfWeek)
    }
    var startMinutes by remember(editingSession) {
        mutableIntStateOf(editingSession?.startMinutes ?: (9 * 60))
    }
    var endMinutes by remember(editingSession, defaultClassDurationMinutes) {
        mutableIntStateOf(
            editingSession?.endMinutes ?: (9 * 60 + defaultClassDurationMinutes).coerceAtMost(23 * 60 + 45)
        )
    }
    var room by remember(editingSession) { mutableStateOf(editingSession?.room.orEmpty()) }
    var building by remember(editingSession) { mutableStateOf(editingSession?.building.orEmpty()) }
    var instructor by remember(editingSession) { mutableStateOf(editingSession?.instructor.orEmpty()) }
    var notes by remember(editingSession) { mutableStateOf(editingSession?.notes.orEmpty()) }
    var colorIndex by remember(editingSession) { mutableIntStateOf(editingSession?.colorIndex ?: 0) }
    var reminderEnabled by remember(editingSession) {
        mutableStateOf(editingSession?.reminderEnabled ?: true)
    }
    var reminderLead by remember(editingSession) {
        mutableIntStateOf(editingSession?.reminderMinutesBefore ?: defaultReminderMinutes)
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    var activeTimePickerTarget by remember { mutableStateOf<String?>(null) } // "start" or "end"

    val isLiquidGlass2 = LocalIsLiquidGlass2.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isLiquidGlass2) Color(0xD9141416) else MaterialTheme.colorScheme.surface,
        scrimColor = if (isLiquidGlass2) Color.Black.copy(alpha = 0.72f) else MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isEditing) "Edit Class Session" else "Add University Class",
                style = MaterialTheme.typography.headlineSmall
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = courseCode,
                    onValueChange = { courseCode = it.uppercase().take(14) },
                    label = { Text("Code") },
                    placeholder = { Text("CS 204") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(0.38f)
                        .testTag("input_course_code"),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    label = { Text("Course Title *") },
                    placeholder = { Text("Algorithms") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(0.62f)
                        .testTag("input_course_title"),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            // Class Type chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Class Type",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SessionTypes.forEach { type ->
                        FilterChip(
                            selected = sessionType == type,
                            onClick = { sessionType = type },
                            label = { Text(type) }
                        )
                    }
                }
            }

            // Day of Week Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isEditing) "Day of Week" else "Repeats Weekly On",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (1..7).forEach { day ->
                        val isSelected = selectedDays.contains(day)
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (isEditing) {
                                        selectedDays.clear()
                                        selectedDays.add(day)
                                    } else {
                                        if (isSelected && selectedDays.size > 1) {
                                            selectedDays.remove(day)
                                        } else if (!isSelected) {
                                            selectedDays.add(day)
                                        }
                                    }
                                }
                                .testTag("editor_day_$day")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = ScheduleTimeUtils.daySingleLetter(day),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Start & End Time Cards + Quick Duration Presets
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Schedule Time",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TimeBoxSelector(
                        label = "Starts",
                        formattedTime = ScheduleTimeUtils.formatMinutes(startMinutes, use24HourClock),
                        onClick = { activeTimePickerTarget = "start" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_start_time")
                    )
                    TimeBoxSelector(
                        label = "Ends",
                        formattedTime = ScheduleTimeUtils.formatMinutes(endMinutes, use24HourClock),
                        onClick = { activeTimePickerTarget = "end" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_end_time")
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf(50 to "50m", 75 to "1h 15m", 90 to "1h 30m", 120 to "2h Lab").forEach { (dur, label) ->
                        val active = (endMinutes - startMinutes) == dur
                        FilterChip(
                            selected = active,
                            onClick = {
                                endMinutes = (startMinutes + dur).coerceAtMost(23 * 60 + 45)
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }

            // Room & Building
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Room") },
                    placeholder = { Text("ENG-204") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(0.45f)
                        .testTag("input_room"),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = building,
                    onValueChange = { building = it },
                    label = { Text("Building") },
                    placeholder = { Text("Science Hall") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(0.55f)
                        .testTag("input_building"),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            OutlinedTextField(
                value = instructor,
                onValueChange = { instructor = it },
                label = { Text("Professor / TA") },
                placeholder = { Text("Dr. Maya Lin") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_instructor"),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                placeholder = { Text("Bring lab coat, office hours Tue 3pm...") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            // Color Tag Picker
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Subject Color Tag",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CourseSwatchSelectorRow(
                    swatches = CourseSwatches,
                    selectedIndex = colorIndex,
                    onSelect = { colorIndex = it }
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Automatic Reminder Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Automatic Pre-Class Alert",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Local notification scheduled offline every week",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it },
                    modifier = Modifier.testTag("editor_reminder_switch")
                )
            }

            if (reminderEnabled) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReminderLeadOptions.forEach { mins ->
                        FilterChip(
                            selected = reminderLead == mins,
                            onClick = { reminderLead = mins },
                            label = { Text("$mins min before") }
                        )
                    }
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    val trimmedTitle = title.trim()
                    if (trimmedTitle.isEmpty()) {
                        validationError = "Please enter a course title."
                        return@Button
                    }
                    if (endMinutes <= startMinutes) {
                        validationError = "End time must be after start time."
                        return@Button
                    }
                    val targetDays = selectedDays.toList().ifEmpty { listOf(defaultDayOfWeek) }
                    val session = CourseSession(
                        id = editingSession?.id ?: 0L,
                        courseCode = courseCode.trim(),
                        title = trimmedTitle,
                        sessionType = sessionType,
                        dayOfWeek = targetDays.first(),
                        startMinutes = startMinutes,
                        endMinutes = endMinutes,
                        room = room.trim(),
                        building = building.trim(),
                        instructor = instructor.trim(),
                        notes = notes.trim(),
                        colorIndex = colorIndex,
                        reminderEnabled = reminderEnabled,
                        reminderMinutesBefore = reminderLead
                    )
                    onSave(session, targetDays)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_class_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (isEditing) {
                        "Save Changes"
                    } else if (selectedDays.size > 1) {
                        "Add Class (${selectedDays.size} days/week)"
                    } else {
                        "Add to Schedule"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    if (activeTimePickerTarget != null) {
        val isStart = activeTimePickerTarget == "start"
        val initialMinutes = if (isStart) startMinutes else endMinutes
        val pickerState = rememberTimePickerState(
            initialHour = initialMinutes / 60,
            initialMinute = initialMinutes % 60,
            is24Hour = use24HourClock
        )
        AlertDialog(
            onDismissRequest = { activeTimePickerTarget = null },
            title = { Text(if (isStart) "Select Start Time" else "Select End Time") },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(onClick = {
                    val chosen = pickerState.hour * 60 + pickerState.minute
                    if (isStart) {
                        val oldDuration = (endMinutes - startMinutes).coerceAtLeast(30)
                        startMinutes = chosen
                        endMinutes = (chosen + oldDuration).coerceAtMost(23 * 60 + 50)
                    } else {
                        endMinutes = chosen.coerceAtLeast((startMinutes + 15).coerceAtMost(23 * 60 + 55))
                    }
                    activeTimePickerTarget = null
                }) {
                    Text("Set Time")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeTimePickerTarget = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun TimeBoxSelector(
    label: String,
    formattedTime: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskBottomSheet(
    editingTask: StudyTask?,
    availableCourseCodes: List<String>,
    use24HourClock: Boolean,
    onDismiss: () -> Unit,
    onSave: (StudyTask) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val defaultDue = remember {
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 0)
        }.timeInMillis
    }

    var title by remember(editingTask) { mutableStateOf(editingTask?.title.orEmpty()) }
    var courseCode by remember(editingTask) { mutableStateOf(editingTask?.courseCode.orEmpty()) }
    var taskType by remember(editingTask) { mutableStateOf(editingTask?.taskType ?: "Assignment") }
    var dueMillis by remember(editingTask) {
        mutableLongStateOf(editingTask?.dueEpochMillis ?: defaultDue)
    }
    var colorIndex by remember(editingTask) { mutableIntStateOf(editingTask?.colorIndex ?: 1) }
    var reminderEnabled by remember(editingTask) {
        mutableStateOf(editingTask?.reminderEnabled ?: true)
    }
    var notes by remember(editingTask) { mutableStateOf(editingTask?.notes.orEmpty()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val isLiquidGlass2 = LocalIsLiquidGlass2.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isLiquidGlass2) Color(0xD9141416) else MaterialTheme.colorScheme.surface,
        scrimColor = if (isLiquidGlass2) Color.Black.copy(alpha = 0.72f) else MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f),
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editingTask != null) "Edit Academic Deadline" else "Add Assignment or Exam",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMsg = null
                },
                label = { Text("Title *") },
                placeholder = { Text("Midterm Exam / Lab Report 3") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_task_title"),
                shape = RoundedCornerShape(14.dp)
            )

            // Type Chips
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskTypes.forEach { type ->
                    FilterChip(
                        selected = taskType == type,
                        onClick = { taskType = type },
                        label = { Text(type) }
                    )
                }
            }

            OutlinedTextField(
                value = courseCode,
                onValueChange = { courseCode = it.uppercase().take(14) },
                label = { Text("Course Code (optional)") },
                placeholder = { Text("CS 204") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            if (availableCourseCodes.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableCourseCodes.forEach { code ->
                        FilterChip(
                            selected = courseCode == code,
                            onClick = { courseCode = code },
                            label = { Text(code) }
                        )
                    }
                }
            }

            // Due Date & Time Row
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = ScheduleTimeUtils.formatEpochDate(dueMillis, use24HourClock),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Pick Date")
                        }
                        OutlinedButton(
                            onClick = { showTimePicker = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Pick Time")
                        }
                    }
                }
            }

            CourseSwatchSelectorRow(
                swatches = CourseSwatches,
                selectedIndex = colorIndex,
                onSelect = { colorIndex = it }
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes / Chapters") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "1-Hour Advance Alert", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Sends an offline reminder before deadline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it }
                )
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isEmpty()) {
                        errorMsg = "Please enter a deadline title."
                        return@Button
                    }
                    onSave(
                        StudyTask(
                            id = editingTask?.id ?: 0L,
                            title = trimmed,
                            courseCode = courseCode.trim(),
                            taskType = taskType,
                            dueEpochMillis = dueMillis,
                            colorIndex = colorIndex,
                            isCompleted = editingTask?.isCompleted ?: false,
                            reminderEnabled = reminderEnabled,
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_task_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (editingTask != null) "Save Deadline" else "Add Deadline")
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dueMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val pickedUtc = datePickerState.selectedDateMillis
                    if (pickedUtc != null) {
                        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                            timeInMillis = pickedUtc
                        }
                        val localCal = Calendar.getInstance().apply {
                            timeInMillis = dueMillis
                            set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                            set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                            set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                        }
                        dueMillis = localCal.timeInMillis
                    }
                    showDatePicker = false
                }) {
                    Text("Set Date")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val cal = remember(dueMillis) { Calendar.getInstance().apply { timeInMillis = dueMillis } }
        val timeState = rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            is24Hour = use24HourClock
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Deadline Time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    val updated = Calendar.getInstance().apply {
                        timeInMillis = dueMillis
                        set(Calendar.HOUR_OF_DAY, timeState.hour)
                        set(Calendar.MINUTE, timeState.minute)
                        set(Calendar.SECOND, 0)
                    }
                    dueMillis = updated.timeInMillis
                    showTimePicker = false
                }) { Text("Set Time") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}
