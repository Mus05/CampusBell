package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ReminderLeadOptions
import com.example.notifications.ClassAlarmScheduler
import com.example.ui.ScheduleUiState
import com.example.ui.components.CampusAdaptiveCard
import com.example.ui.components.CampusPillBadge
import com.example.ui.components.WidgetGallerySection
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.MonoFontFamily
import com.example.widget.CampusWidgetKind
import kotlin.math.roundToInt

private val DurationPresetOptions = listOf(50, 60, 75, 90, 120)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsHubScreen(
    uiState: ScheduleUiState,
    hasNotificationPermission: Boolean,
    hasOverlayPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onPickRingtoneClick: () -> Unit,
    onResetRingtoneClick: () -> Unit,
    onSendTestNotification: () -> Unit,
    onPreviewDynamicIslandPopup: () -> Unit,
    onPinWidgetClick: (CampusWidgetKind) -> Unit,
    onRefreshWidgetClick: () -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetVibrateEnabled: (Boolean) -> Unit,
    onSetDefaultLeadMinutes: (Int) -> Unit,
    onApplyLeadToAllClasses: (Int) -> Unit,
    onSetDefaultClassDuration: (Int) -> Unit,
    onSetUse24HourClock: (Boolean) -> Unit,
    onSetShowWeekends: (Boolean) -> Unit,
    onSetSemesterName: (String) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetDynamicIslandEnabled: (Boolean) -> Unit,
    onSetDynamicIslandScale: (Float) -> Unit,
    onSetDynamicIslandOffsetX: (Float) -> Unit,
    onSetDynamicIslandOffsetYDp: (Int) -> Unit,
    onResetDynamicIslandLayout: () -> Unit,
    onLoadSampleSemester: () -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = uiState.preferences
    val exactAlarmsGranted = remember(prefs.notificationsEnabled) {
        ClassAlarmScheduler.canScheduleExactAlarms(context)
    }
    val batteryUnrestricted = remember {
        val pm = context.getSystemService(PowerManager::class.java)
        pm?.isIgnoringBatteryOptimizations(context.packageName) ?: true
    }

    var showSemesterDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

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
            item(key = "settings_header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Ringtone, Liquid Glass theme, Dynamic Island, widgets & offline schedule controls.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1. APPEARANCE & LIQUID GLASS THEME
            item(key = "appearance_card") {
                CampusAdaptiveCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Appearance & Theme",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = when (prefs.themeMode) {
                                        AppThemeMode.LIQUID_GLASS_2 -> "Liquid Glass 2.0 — pitch-black OLED, floating pill nav & 3D convex lenses"
                                        AppThemeMode.LIQUID_GLASS -> "Liquid Glass — luminous frosted blur & mirror sheen"
                                        else -> "Switch between Paper, Chalk Dark, Liquid Glass, or Liquid Glass 2.0"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val themeOptions = listOf(
                                AppThemeMode.SYSTEM to "System",
                                AppThemeMode.LIGHT to "Paper",
                                AppThemeMode.DARK to "Chalk Dark",
                                AppThemeMode.LIQUID_GLASS to "Liquid Glass",
                                AppThemeMode.LIQUID_GLASS_2 to "Liquid Glass 2.0"
                            )
                            themeOptions.forEach { (mode, label) ->
                                FilterChip(
                                    selected = prefs.themeMode == mode,
                                    onClick = { onSetThemeMode(mode) },
                                    label = { Text(label) },
                                    leadingIcon = if (mode == AppThemeMode.LIQUID_GLASS || mode == AppThemeMode.LIQUID_GLASS_2) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else null,
                                    modifier = Modifier.testTag("theme_${mode.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // 2. DYNAMIC ISLAND CUSTOMIZATION STUDIO
            item(key = "dynamic_island_card") {
                CampusAdaptiveCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DynamicFeed,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Dynamic Island Notifications",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "iOS-style system notification popup over home screen & other apps",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.dynamicIslandEnabled,
                                onCheckedChange = onSetDynamicIslandEnabled,
                                modifier = Modifier.testTag("switch_dynamic_island")
                            )
                        }

                        if (prefs.dynamicIslandEnabled) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            // System Overlay Permission Banner
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (hasOverlayPermission) {
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (hasOverlayPermission) {
                                            Icons.Rounded.CheckCircle
                                        } else {
                                            Icons.Rounded.WarningAmber
                                        },
                                        contentDescription = null,
                                        tint = if (hasOverlayPermission) {
                                            MaterialTheme.colorScheme.tertiary
                                        } else {
                                            MaterialTheme.colorScheme.secondary
                                        }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (hasOverlayPermission) {
                                                "System overlay active"
                                            } else {
                                                "Overlay permission required"
                                            },
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = if (hasOverlayPermission) {
                                                "Popups appear at the top of your screen outside the app."
                                            } else {
                                                "Allow 'Display over other apps' so notifications pop up like iOS Dynamic Island."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!hasOverlayPermission) {
                                        TextButton(
                                            onClick = onRequestOverlayPermission,
                                            modifier = Modifier.testTag("grant_overlay_button")
                                        ) {
                                            Text("Allow")
                                        }
                                    }
                                }
                            }

                            // Size Scale Slider + Quick Presets
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Popup Size",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${(prefs.dynamicIslandScale * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = MonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Slider(
                                    value = prefs.dynamicIslandScale,
                                    onValueChange = onSetDynamicIslandScale,
                                    valueRange = 0.75f..1.30f,
                                    modifier = Modifier.testTag("slider_island_size")
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(0.80f to "Small", 1.0f to "Standard", 1.22f to "Large").forEach { (s, label) ->
                                        FilterChip(
                                            selected = kotlin.math.abs(prefs.dynamicIslandScale - s) < 0.04f,
                                            onClick = { onSetDynamicIslandScale(s) },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }

                            // Horizontal Position Slider
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                val posLabel = when {
                                    prefs.dynamicIslandOffsetX < -0.25f -> "Left"
                                    prefs.dynamicIslandOffsetX > 0.25f -> "Right"
                                    else -> "Center"
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Horizontal Position",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = posLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = MonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Slider(
                                    value = prefs.dynamicIslandOffsetX,
                                    onValueChange = onSetDynamicIslandOffsetX,
                                    valueRange = -1.0f..1.0f,
                                    modifier = Modifier.testTag("slider_island_x")
                                )
                            }

                            // Vertical Top Offset Slider
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Top Position Offset",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${prefs.dynamicIslandOffsetYDp} dp",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = MonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Slider(
                                    value = prefs.dynamicIslandOffsetYDp.toFloat(),
                                    onValueChange = { onSetDynamicIslandOffsetYDp(it.roundToInt()) },
                                    valueRange = 0f..72f,
                                    modifier = Modifier.testTag("slider_island_y")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onPreviewDynamicIslandPopup,
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .height(46.dp)
                                        .testTag("preview_island_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Preview Popup")
                                }
                                OutlinedButton(
                                    onClick = onResetDynamicIslandLayout,
                                    modifier = Modifier
                                        .weight(0.8f)
                                        .height(46.dp)
                                        .testTag("reset_island_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reset")
                                }
                            }
                        }
                    }
                }
            }

            // 3. NOTIFICATIONS, RINGTONE & RELIABILITY ENGINE
            item(key = "notifications_card") {
                CampusAdaptiveCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Notifications & Ringtone",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${uiState.activeAlertsCount} recurring class alarms armed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.notificationsEnabled,
                                onCheckedChange = onSetNotificationsEnabled,
                                modifier = Modifier.testTag("master_notifications_switch")
                            )
                        }

                        // Ringtone Picker Row
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Class Alert Ringtone",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = prefs.ringtoneTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    if (prefs.ringtoneUri.isNotBlank()) {
                                        TextButton(onClick = onResetRingtoneClick) {
                                            Text("Default")
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = onPickRingtoneClick,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .testTag("pick_ringtone_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Choose Notification Ringtone")
                                }
                            }
                        }

                        // Vibration toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Vibrate on Class Alert",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Useful when phone is silenced inside lecture halls",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.vibrateEnabled,
                                onCheckedChange = onSetVibrateEnabled,
                                modifier = Modifier.testTag("switch_vibrate")
                            )
                        }

                        // Notification Permission Status Banner
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (hasNotificationPermission) {
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (hasNotificationPermission) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Rounded.WarningAmber
                                    },
                                    contentDescription = null,
                                    tint = if (hasNotificationPermission) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        MaterialTheme.colorScheme.secondary
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (hasNotificationPermission) {
                                            "Notifications permitted"
                                        } else {
                                            "Notification permission needed"
                                        },
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = if (hasNotificationPermission) {
                                            "Ready to chime before lectures & exams."
                                        } else {
                                            "Grant permission so CampusBell can alert you before class."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!hasNotificationPermission) {
                                    TextButton(
                                        onClick = onRequestNotificationPermission,
                                        modifier = Modifier.testTag("grant_notification_button")
                                    ) {
                                        Text("Allow")
                                    }
                                }
                            }
                        }

                        // Exact Alarm & Background Battery Reliability shortcuts
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactAlarmsGranted) {
                            ReliabilityActionRow(
                                title = "Exact Alarm Timing",
                                subtitle = "Allow Alarms & Reminders for exact minute delivery.",
                                actionText = "Enable",
                                onClick = {
                                    val intent = Intent(
                                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                    runCatching { context.startActivity(intent) }
                                }
                            )
                        }

                        if (!batteryUnrestricted) {
                            ReliabilityActionRow(
                                title = "Background Battery Optimization",
                                subtitle = "Set CampusBell to Unrestricted so widgets & alarms stay reliable.",
                                actionText = "Open",
                                onClick = {
                                    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                    runCatching { context.startActivity(intent) }
                                }
                            )
                        }

                        // Default Lead Time + Bulk Apply
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Alert Lead Time",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (uiState.sessions.isNotEmpty()) {
                                    TextButton(
                                        onClick = { onApplyLeadToAllClasses(prefs.defaultReminderMinutes) }
                                    ) {
                                        Text("Apply ${prefs.defaultReminderMinutes}m to all")
                                    }
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ReminderLeadOptions.forEach { mins ->
                                    FilterChip(
                                        selected = prefs.defaultReminderMinutes == mins,
                                        onClick = { onSetDefaultLeadMinutes(mins) },
                                        label = { Text("$mins min") }
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onSendTestNotification,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("test_notification_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Test Alert & Ringtone")
                        }
                    }
                }
            }

            // 4. HOME SCREEN WIDGET GALLERY (ALL 4 WIDGETS)
            item(key = "widget_gallery") {
                WidgetGallerySection(
                    uiState = uiState,
                    onPinWidget = onPinWidgetClick,
                    onRefreshAllWidgets = onRefreshWidgetClick
                )
            }

            // 5. ESSENTIAL SCHEDULE & PRIVACY SETTINGS
            item(key = "campus_prefs_card") {
                CampusAdaptiveCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Schedule & App Settings",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        // Semester Name Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Current Semester",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = prefs.semesterName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(
                                onClick = { showSemesterDialog = true },
                                modifier = Modifier.testTag("edit_semester_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Rename")
                            }
                        }

                        // Default Class Duration
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Default Class Length (when adding new classes)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DurationPresetOptions.forEach { dur ->
                                    val label = when (dur) {
                                        60 -> "1h"
                                        90 -> "1h 30m"
                                        120 -> "2h"
                                        else -> "${dur}m"
                                    }
                                    FilterChip(
                                        selected = prefs.defaultClassDurationMinutes == dur,
                                        onClick = { onSetDefaultClassDuration(dur) },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "24-Hour Clock Format",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Display times as 14:30 instead of 2:30 PM",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.use24HourClock,
                                onCheckedChange = onSetUse24HourClock,
                                modifier = Modifier.testTag("switch_24h_clock")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Show Weekend Columns",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Include Saturday & Sunday in Weekly Timetable",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = prefs.showWeekends,
                                onCheckedChange = onSetShowWeekends,
                                modifier = Modifier.testTag("switch_weekends")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // Privacy Badge
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "100% On-Device Storage & Zero Servers",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "Your timetable, ringtone preferences, and reminders live strictly on-device with zero internet permissions.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onLoadSampleSemester,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("settings_load_sample"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sample Data")
                            }
                            OutlinedButton(
                                onClick = { showClearDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("settings_clear_data"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteForever,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reset All")
                            }
                        }
                    }
                }
            }

            // App Copyright Footer
            item(key = "copyright_footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "© 2026 Mus.t.a Tech",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("copyright_footer_settings")
                    )
                    Text(
                        text = "CampusBell • All Rights Reserved",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }

    if (showSemesterDialog) {
        var draft by remember { mutableStateOf(prefs.semesterName) }
        AlertDialog(
            onDismissRequest = { showSemesterDialog = false },
            title = { Text("Semester Title") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it.take(28) },
                    label = { Text("e.g. Fall 2026 / Sem 2") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSetSemesterName(draft)
                    showSemesterDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSemesterDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear entire timetable?") },
            text = {
                Text("This permanently deletes all local classes, deadlines, and scheduled reminders on this device.")
            },
            confirmButton = {
                TextButton(onClick = {
                    onClearAllData()
                    showClearDialog = false
                }) {
                    Text("Clear All", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ReliabilityActionRow(
    title: String,
    subtitle: String,
    actionText: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.BatteryChargingFull,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onClick) {
                Text(actionText)
            }
        }
    }
}
