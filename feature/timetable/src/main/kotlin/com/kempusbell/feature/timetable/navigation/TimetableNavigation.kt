package com.kempusbell.feature.timetable.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.kempusbell.feature.timetable.TimetableScreen
import kotlinx.serialization.Serializable

@Serializable
data object TimetableRoute

fun NavGraphBuilder.timetableScreen() {
    composable<TimetableRoute> { TimetableScreen() }
}
