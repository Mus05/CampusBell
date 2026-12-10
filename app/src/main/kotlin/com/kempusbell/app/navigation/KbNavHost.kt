package com.kempusbell.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.kempusbell.feature.onboarding.navigation.onboardingScreen
import com.kempusbell.feature.settings.navigation.settingsScreen
import com.kempusbell.feature.tasks.navigation.tasksScreen
import com.kempusbell.feature.timetable.navigation.timetableScreen
import com.kempusbell.feature.today.navigation.TodayRoute
import com.kempusbell.feature.today.navigation.todayScreen

@Composable
fun KbNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = TodayRoute,
        modifier = modifier,
    ) {
        todayScreen()
        timetableScreen()
        tasksScreen()
        settingsScreen()
        onboardingScreen()
    }
}
