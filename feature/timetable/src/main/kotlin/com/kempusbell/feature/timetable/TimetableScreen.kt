package com.kempusbell.feature.timetable

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kempusbell.core.designsystem.component.PlaceholderScreen

@Composable
internal fun TimetableScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = stringResource(R.string.feature_timetable_title),
        subtitle = stringResource(R.string.feature_timetable_placeholder),
        modifier = modifier,
    )
}
