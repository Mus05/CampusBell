package com.kempusbell.feature.tasks.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.kempusbell.feature.tasks.TasksScreen
import kotlinx.serialization.Serializable

@Serializable
data object TasksRoute

fun NavGraphBuilder.tasksScreen() {
    composable<TasksRoute> { TasksScreen() }
}
