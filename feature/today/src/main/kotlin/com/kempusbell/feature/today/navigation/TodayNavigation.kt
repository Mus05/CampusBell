package com.kempusbell.feature.today.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.kempusbell.feature.today.TodayScreen
import kotlinx.serialization.Serializable

@Serializable
data object TodayRoute

fun NavGraphBuilder.todayScreen() {
    composable<TodayRoute> { TodayScreen() }
}
