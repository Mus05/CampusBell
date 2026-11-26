package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.CalendarViewWeek
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notifications.DynamicIslandWindowController
import com.example.notifications.NotificationHelper
import com.example.ui.CampusTab
import com.example.ui.ScheduleViewModel
import com.example.ui.components.AddEditClassBottomSheet
import com.example.ui.components.AddEditTaskBottomSheet
import com.example.ui.components.ClassDetailBottomSheet
import com.example.ui.components.LiquidGlass2Backdrop
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.animatedGlassSheen
import com.example.ui.components.bouncyClickable
import com.example.ui.components.liquidGlass1ActivePill
import com.example.ui.components.liquidGlass2ActivePill
import com.example.ui.components.liquidGlass2Surface
import com.example.ui.components.liquidGlassCard
import com.example.ui.screens.DeadlinesScreen
import com.example.ui.screens.SettingsHubScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WeekScreen
import com.example.ui.theme.CampusBellTheme
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.LocalIsLiquidGlass
import com.example.ui.theme.LocalIsLiquidGlass2
import com.example.widget.CampusScheduleWidgetProvider
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: ScheduleViewModel by viewModels {
        val app = application as CampusBellApp
        ScheduleViewModel.factory(app.scheduleRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleWidgetIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            CampusBellTheme(themeMode = uiState.preferences.themeMode) {
                CampusBellRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleWidgetIntent(intent)
    }

    private fun handleWidgetIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_OPEN_ADD_CLASS, false) == true) {
            intent.removeExtra(EXTRA_OPEN_ADD_CLASS)
            viewModel.openAddSession()
        } else if (intent?.getBooleanExtra(EXTRA_OPEN_DEADLINES, false) == true) {
            intent.removeExtra(EXTRA_OPEN_DEADLINES)
            viewModel.selectTab(CampusTab.DEADLINES)
        }
    }

    companion object {
        const val EXTRA_OPEN_ADD_CLASS = "com.example.EXTRA_OPEN_ADD_CLASS"
        const val EXTRA_OPEN_DEADLINES = "com.example.EXTRA_OPEN_DEADLINES"
    }
}

private data class NavItemSpec(
    val tab: CampusTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val CampusNavItems = listOf(
    NavItemSpec(CampusTab.TODAY, "Today", Icons.Rounded.Today, Icons.Outlined.Today),
    NavItemSpec(CampusTab.WEEK, "Week", Icons.Rounded.CalendarViewWeek, Icons.Outlined.CalendarViewWeek),
    NavItemSpec(CampusTab.DEADLINES, "Tasks", Icons.Rounded.Assignment, Icons.Outlined.Assignment),
    NavItemSpec(CampusTab.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
)

@Composable
private fun CampusBellRoot(viewModel: ScheduleViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isLiquidGlass = LocalIsLiquidGlass.current
    val isLiquidGlass2 = LocalIsLiquidGlass2.current
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current

    // Keep Android status bar & navigation bar icons crisp against Light, Dark, Liquid Glass 1.0 & 2.0
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val insetsController = WindowCompat.getInsetsController(window, view)
        insetsController.isAppearanceLightStatusBars = !isDarkTheme
        insetsController.isAppearanceLightNavigationBars = !isDarkTheme
    }

    var hasNotifPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }
    var hasOverlayPermission by remember {
        mutableStateOf(DynamicIslandWindowController.canDrawOverlays(context))
    }

    // Refresh runtime permissions whenever user returns from system Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = NotificationHelper.hasNotificationPermission(context)
                hasOverlayPermission = DynamicIslandWindowController.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || NotificationHelper.hasNotificationPermission(context)
        scope.launch {
            snackbarHostState.showSnackbar(
                if (hasNotifPermission) {
                    "Automatic class reminders enabled!"
                } else {
                    "Notifications denied. You can enable them later in Android Settings."
                }
            )
        }
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            @Suppress("DEPRECATION")
            val pickedUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            if (pickedUri != null) {
                val title = runCatching {
                    RingtoneManager.getRingtone(context, pickedUri)?.getTitle(context)
                }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Custom Sound"
                viewModel.setRingtone(pickedUri.toString(), title)
                scope.launch {
                    snackbarHostState.showSnackbar("Class ringtone set to $title")
                }
            } else {
                viewModel.setRingtone("", "Silent")
                scope.launch {
                    snackbarHostState.showSnackbar("Class alert sound set to Silent")
                }
            }
        }
    }

    fun launchRingtonePicker() {
        val currentUri = uiState.preferences.ringtoneUri.takeIf { it.isNotBlank() }
            ?.let { runCatching { Uri.parse(it) }.getOrNull() }
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Class Alert Ringtone")
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, currentUri)
        }
        runCatching { ringtonePickerLauncher.launch(intent) }.onFailure {
            scope.launch {
                snackbarHostState.showSnackbar("No ringtone picker available on this device")
            }
        }
    }

    fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        runCatching { context.startActivity(intent) }.onFailure {
            scope.launch {
                snackbarHostState.showSnackbar("Open Android Settings → Display over other apps → CampusBell")
            }
        }
    }

    fun ensureNotificationPermissionIfNeeded() {
        hasNotifPermission = NotificationHelper.hasNotificationPermission(context)
        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(Unit) {
        CampusScheduleWidgetProvider.requestUpdate(context)
    }

    BackHandler(enabled = uiState.activeTab != CampusTab.TODAY) {
        viewModel.selectTab(CampusTab.TODAY)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isLiquidGlass -> LiquidGlassBackdrop(modifier = Modifier.fillMaxSize())
            isLiquidGlass2 -> LiquidGlass2Backdrop(modifier = Modifier.fillMaxSize())
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            val fabContent: @Composable () -> Unit = {
                AnimatedVisibility(
                    visible = uiState.activeTab != CampusTab.SETTINGS,
                    enter = fadeIn(tween(220)) + scaleIn(
                        initialScale = 0.82f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ),
                    exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.85f)
                ) {
                    val isDeadlines = uiState.activeTab == CampusTab.DEADLINES
                    val label = if (isDeadlines) "Add Deadline" else "Add Class"
                    val action: () -> Unit = {
                        if (isDeadlines) viewModel.openAddTask() else viewModel.openAddSession(uiState.selectedDayOfWeek)
                    }
                    val tag = if (isDeadlines) "fab_add_task" else "fab_add_class"

                    AnimatedContent(
                        targetState = label,
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.92f)) togetherWith
                                (fadeOut(tween(120)) + scaleOut(targetScale = 0.92f))
                        },
                        label = "fab_label_transition"
                    ) { currentLabel ->
                        when {
                            isLiquidGlass2 -> {
                                LiquidGlass2QuickActionButton(
                                    label = currentLabel,
                                    onClick = action,
                                    modifier = Modifier.testTag(tag)
                                )
                            }

                            isLiquidGlass -> {
                                LiquidGlass1QuickActionButton(
                                    label = currentLabel,
                                    onClick = action,
                                    modifier = Modifier.testTag(tag)
                                )
                            }

                            else -> {
                                ExtendedFloatingActionButton(
                                    onClick = action,
                                    shape = RoundedCornerShape(18.dp),
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.testTag(tag)
                                ) {
                                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(currentLabel)
                                }
                            }
                        }
                    }
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = if (isLiquidGlass || isLiquidGlass2) {
                    Color.Transparent
                } else {
                    MaterialTheme.colorScheme.background
                },
                contentColor = MaterialTheme.colorScheme.onBackground,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                floatingActionButton = fabContent,
                bottomBar = {
                    if (!useNavigationRail) {
                        when {
                            isLiquidGlass2 -> {
                                FloatingLiquidGlass2NavBar(
                                    activeTab = uiState.activeTab,
                                    onSelectTab = viewModel::selectTab
                                )
                            }

                            isLiquidGlass -> {
                                FloatingLiquidGlass1NavBar(
                                    activeTab = uiState.activeTab,
                                    onSelectTab = viewModel::selectTab
                                )
                            }

                            else -> {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 2.dp
                                ) {
                                    CampusNavItems.forEach { item ->
                                        val selected = uiState.activeTab == item.tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(item.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            },
                                            label = { Text(item.label) },
                                            modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            modifier = Modifier
                                .fillMaxHeight()
                                .then(
                                    when {
                                        isLiquidGlass2 -> Modifier
                                            .padding(10.dp)
                                            .liquidGlass2Surface(cornerRadius = 28.dp, elevation = 20.dp)
                                        isLiquidGlass -> Modifier.liquidGlassCard(
                                            enabled = true,
                                            cornerRadius = 0.dp,
                                            tintAlpha = 0.56f
                                        )
                                        else -> Modifier
                                    }
                                ),
                            containerColor = if (isLiquidGlass || isLiquidGlass2) {
                                Color.Transparent
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ) {
                            CampusNavItems.forEach { item ->
                                val selected = uiState.activeTab == item.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    modifier = Modifier.testTag("rail_${item.tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = uiState.activeTab,
                            transitionSpec = {
                                val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                                (fadeIn(tween(240)) + slideInHorizontally(tween(260)) { it / 14 * direction }) togetherWith
                                    (fadeOut(tween(180)) + slideOutHorizontally(tween(200)) { -it / 16 * direction })
                            },
                            label = "campus_tab_transition"
                        ) { activeTab ->
                            when (activeTab) {
                            CampusTab.TODAY -> TodayScreen(
                                uiState = uiState,
                                onSelectDay = viewModel::selectDay,
                                onJumpToToday = viewModel::jumpToToday,
                                onOpenSessionDetail = viewModel::openSessionDetail,
                                onToggleSessionReminder = { session ->
                                    if (!session.reminderEnabled) ensureNotificationPermissionIfNeeded()
                                    viewModel.toggleSessionReminder(session)
                                },
                                onAddClassClick = { day -> viewModel.openAddSession(day) },
                                onLoadSampleClick = {
                                    viewModel.loadSampleSemester()
                                    ensureNotificationPermissionIfNeeded()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Sample semester loaded locally!")
                                    }
                                },
                                onOpenDeadlinesTab = { viewModel.selectTab(CampusTab.DEADLINES) }
                            )

                            CampusTab.WEEK -> WeekScreen(
                                uiState = uiState,
                                onSetViewMode = viewModel::setWeekViewMode,
                                onOpenSessionDetail = viewModel::openSessionDetail,
                                onAddClassClick = { viewModel.openAddSession() },
                                onLoadSampleClick = {
                                    viewModel.loadSampleSemester()
                                    ensureNotificationPermissionIfNeeded()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Sample semester loaded locally!")
                                    }
                                }
                            )

                            CampusTab.DEADLINES -> DeadlinesScreen(
                                uiState = uiState,
                                onAddTask = viewModel::openAddTask,
                                onEditTask = viewModel::openEditTask,
                                onToggleTaskComplete = viewModel::toggleTaskCompleted,
                                onDeleteTask = { task ->
                                    viewModel.deleteTask(task)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Deadline removed")
                                    }
                                }
                            )

                            CampusTab.SETTINGS -> SettingsHubScreen(
                                uiState = uiState,
                                hasNotificationPermission = hasNotifPermission,
                                hasOverlayPermission = hasOverlayPermission,
                                onRequestNotificationPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        hasNotifPermission = NotificationHelper.hasNotificationPermission(context)
                                    }
                                },
                                onRequestOverlayPermission = ::openOverlayPermissionSettings,
                                onPickRingtoneClick = ::launchRingtonePicker,
                                onResetRingtoneClick = {
                                    viewModel.setRingtone("", "System Default")
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Reset to System Default ringtone")
                                    }
                                },
                                onSendTestNotification = {
                                    hasNotifPermission = NotificationHelper.hasNotificationPermission(context)
                                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        val sent = NotificationHelper.showTestNotification(context, uiState.preferences)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (sent) {
                                                    "Test notification sent (${uiState.preferences.ringtoneTitle})"
                                                } else {
                                                    "Enable notifications in Android Settings to test alerts."
                                                }
                                            )
                                        }
                                    }
                                },
                                onPreviewDynamicIslandPopup = {
                                    hasOverlayPermission = DynamicIslandWindowController.canDrawOverlays(context)
                                    if (!hasOverlayPermission) {
                                        openOverlayPermissionSettings()
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Allow 'Display over other apps' so Dynamic Island pops up outside the app!")
                                        }
                                    } else {
                                        val next = uiState.currentLiveSession
                                            ?: uiState.nextSessionToday
                                            ?: uiState.nextUpcomingDaySession?.second
                                        DynamicIslandWindowController.showNotificationPopup(
                                            context = context,
                                            title = next?.let {
                                                if (it.courseCode.isNotBlank()) "${it.courseCode} • ${it.title}" else it.title
                                            } ?: "CS 204 • Algorithms Lecture",
                                            subtitle = next?.let {
                                                "Starts in ${it.reminderMinutesBefore}m • ${it.room.ifBlank { it.sessionType }}"
                                            } ?: "Starts in 15 min • Room ENG-204 • Engineering Hall",
                                            badge = "DYNAMIC",
                                            accentColorInt = 0xFFFF7A59.toInt(),
                                            prefs = uiState.preferences,
                                            startExpanded = true
                                        )
                                    }
                                },
                                onPinWidgetClick = { kind ->
                                    val requested = CampusScheduleWidgetProvider.requestPinWidget(context, kind)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (requested) {
                                                "Pinning ${kind.title} to your home screen!"
                                            } else {
                                                "Long-press your home screen → Widgets → ${kind.title}"
                                            }
                                        )
                                    }
                                },
                                onRefreshWidgetClick = {
                                    CampusScheduleWidgetProvider.requestUpdate(context)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("All 4 home screen widget styles synced")
                                    }
                                },
                                onSetNotificationsEnabled = { enabled ->
                                    if (enabled) ensureNotificationPermissionIfNeeded()
                                    viewModel.setNotificationsEnabled(enabled)
                                },
                                onSetVibrateEnabled = viewModel::setVibrateEnabled,
                                onSetDefaultLeadMinutes = viewModel::setDefaultReminderMinutes,
                                onApplyLeadToAllClasses = { mins ->
                                    viewModel.applyDefaultReminderToAll(mins)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Updated all classes to ${mins}m advance alert")
                                    }
                                },
                                onSetDefaultClassDuration = viewModel::setDefaultClassDurationMinutes,
                                onSetUse24HourClock = viewModel::setUse24HourClock,
                                onSetShowWeekends = viewModel::setShowWeekends,
                                onSetSemesterName = viewModel::setSemesterName,
                                onSetThemeMode = viewModel::setThemeMode,
                                onSetDynamicIslandEnabled = { enabled ->
                                    viewModel.setDynamicIslandEnabled(enabled)
                                    if (!enabled) {
                                        DynamicIslandWindowController.dismiss(context)
                                    } else if (!DynamicIslandWindowController.canDrawOverlays(context)) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Tap 'Allow Overlay' to show Dynamic Island over other apps & home screen.")
                                        }
                                    }
                                },
                                onSetDynamicIslandScale = { newScale ->
                                    viewModel.setDynamicIslandScale(newScale)
                                    DynamicIslandWindowController.updateLivePreview(
                                        context,
                                        uiState.preferences.copy(dynamicIslandScale = newScale)
                                    )
                                },
                                onSetDynamicIslandOffsetX = { newX ->
                                    viewModel.setDynamicIslandOffsetX(newX)
                                    DynamicIslandWindowController.updateLivePreview(
                                        context,
                                        uiState.preferences.copy(dynamicIslandOffsetX = newX)
                                    )
                                },
                                onSetDynamicIslandOffsetYDp = { newY ->
                                    viewModel.setDynamicIslandOffsetYDp(newY)
                                    DynamicIslandWindowController.updateLivePreview(
                                        context,
                                        uiState.preferences.copy(dynamicIslandOffsetYDp = newY)
                                    )
                                },
                                onResetDynamicIslandLayout = {
                                    viewModel.resetDynamicIslandLayout()
                                    DynamicIslandWindowController.updateLivePreview(
                                        context,
                                        uiState.preferences.copy(
                                            dynamicIslandScale = 1.0f,
                                            dynamicIslandOffsetX = 0.0f,
                                            dynamicIslandOffsetYDp = 8
                                        )
                                    )
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Dynamic Island position & size reset")
                                    }
                                },
                                onLoadSampleSemester = {
                                    viewModel.loadSampleSemester()
                                    ensureNotificationPermissionIfNeeded()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Sample university timetable loaded!")
                                    }
                                },
                                onClearAllData = {
                                    viewModel.clearAllData()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("All local data cleared")
                                    }
                                }
                            )
                            }
                        }
                    }
                }
            }
        }

        val detailSession = uiState.detailSession
        if (detailSession != null) {
            ClassDetailBottomSheet(
                session = detailSession,
                use24HourClock = uiState.preferences.use24HourClock,
                onDismiss = viewModel::closeSessionDetail,
                onEdit = { viewModel.openEditSession(detailSession) },
                onDelete = {
                    viewModel.deleteSession(detailSession)
                    scope.launch { snackbarHostState.showSnackbar("Class removed from schedule") }
                },
                onToggleReminder = {
                    if (!detailSession.reminderEnabled) ensureNotificationPermissionIfNeeded()
                    viewModel.toggleSessionReminder(detailSession)
                }
            )
        }

        if (uiState.showSessionEditor) {
            AddEditClassBottomSheet(
                editingSession = uiState.editingSession,
                defaultDayOfWeek = uiState.selectedDayOfWeek,
                defaultReminderMinutes = uiState.preferences.defaultReminderMinutes,
                defaultClassDurationMinutes = uiState.preferences.defaultClassDurationMinutes,
                use24HourClock = uiState.preferences.use24HourClock,
                onDismiss = viewModel::closeSessionEditor,
                onSave = { session, days ->
                    if (session.reminderEnabled) ensureNotificationPermissionIfNeeded()
                    viewModel.saveSessions(session, days)
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (session.id != 0L) {
                                "Class updated & reminder synced"
                            } else if (days.size > 1) {
                                "${session.title} added to ${days.size} days"
                            } else {
                                "${session.title} added to schedule"
                            }
                        )
                    }
                }
            )
        }

        if (uiState.showTaskEditor) {
            val courseCodes = remember(uiState.sessions) {
                uiState.sessions.mapNotNull { it.courseCode.trim().takeIf { c -> c.isNotEmpty() } }
                    .distinct()
                    .sorted()
            }
            AddEditTaskBottomSheet(
                editingTask = uiState.editingTask,
                availableCourseCodes = courseCodes,
                use24HourClock = uiState.preferences.use24HourClock,
                onDismiss = viewModel::closeTaskEditor,
                onSave = { task ->
                    if (task.reminderEnabled) ensureNotificationPermissionIfNeeded()
                    viewModel.saveTask(task)
                    scope.launch {
                        snackbarHostState.showSnackbar("Deadline saved locally")
                    }
                }
            )
        }
    }
}

@Composable
private fun FloatingLiquidGlass1NavBar(
    activeTab: CampusTab,
    onSelectTab: (CampusTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .liquidGlassCard(
                    enabled = true,
                    cornerRadius = 34.dp,
                    tintAlpha = 0.84f
                )
                .animatedGlassSheen(enabled = true, isDarkGlass = false)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CampusNavItems.forEach { item ->
                val selected = activeTab == item.tab
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.10f else 1.0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "lg1_nav_scale"
                )
                val contentTint by animateColorAsState(
                    targetValue = if (selected) Color.White else Color(0xFF1F3654),
                    animationSpec = tween(200),
                    label = "lg1_nav_tint"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .then(
                            if (selected) {
                                Modifier.liquidGlass1ActivePill(cornerRadius = 26.dp)
                            } else {
                                Modifier.clip(RoundedCornerShape(26.dp))
                            }
                        )
                        .bouncyClickable(pressedScale = 0.94f) { onSelectTab(item.tab) }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("nav_${item.tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = contentTint,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        color = contentTint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingLiquidGlass2NavBar(
    activeTab: CampusTab,
    onSelectTab: (CampusTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .liquidGlass2Surface(
                    cornerRadius = 36.dp,
                    elevation = 28.dp,
                    baseAlpha = 0.78f
                )
                .animatedGlassSheen(enabled = true, isDarkGlass = true)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CampusNavItems.forEach { item ->
                val selected = activeTab == item.tab
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.12f else 1.0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "lg2_nav_scale"
                )
                val contentTint by animateColorAsState(
                    targetValue = if (selected) Color.White else Color(0xFFB0B0BE),
                    animationSpec = tween(200),
                    label = "lg2_nav_tint"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .then(
                            if (selected) {
                                Modifier.liquidGlass2ActivePill(cornerRadius = 28.dp)
                            } else {
                                Modifier.clip(RoundedCornerShape(28.dp))
                            }
                        )
                        .bouncyClickable(pressedScale = 0.94f) { onSelectTab(item.tab) }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("nav_${item.tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = contentTint,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                    )
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = contentTint,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun LiquidGlass1QuickActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .liquidGlassCard(
                enabled = true,
                cornerRadius = 99.dp,
                tintAlpha = 0.88f
            )
            .animatedGlassSheen(enabled = true, isDarkGlass = false)
            .bouncyClickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = Color(0xFFD94F2E),
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF0A1D36),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun LiquidGlass2QuickActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .liquidGlass2Surface(
                cornerRadius = 99.dp,
                elevation = 24.dp,
                baseAlpha = 0.82f,
                accentGlow = MaterialTheme.colorScheme.secondary
            )
            .animatedGlassSheen(enabled = true, isDarkGlass = true)
            .bouncyClickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = Color(0xFFFF8C6B),
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}
