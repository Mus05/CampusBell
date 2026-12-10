package com.kempusbell.feature.today

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kempusbell.core.designsystem.component.PlaceholderScreen

@Composable
internal fun TodayScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = stringResource(R.string.feature_today_title),
        subtitle = stringResource(R.string.feature_today_placeholder),
        modifier = modifier,
    )
}
