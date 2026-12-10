package com.kempusbell.feature.tasks

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kempusbell.core.designsystem.component.PlaceholderScreen

@Composable
internal fun TasksScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = stringResource(R.string.feature_tasks_title),
        subtitle = stringResource(R.string.feature_tasks_placeholder),
        modifier = modifier,
    )
}
