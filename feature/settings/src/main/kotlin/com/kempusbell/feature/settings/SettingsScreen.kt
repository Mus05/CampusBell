package com.kempusbell.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kempusbell.core.designsystem.component.PlaceholderScreen

@Composable
internal fun SettingsScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = stringResource(R.string.feature_settings_title),
        subtitle = stringResource(R.string.feature_settings_placeholder),
        modifier = modifier,
    )
}
