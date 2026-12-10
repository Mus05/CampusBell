package com.kempusbell.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.kempusbell.core.designsystem.component.PlaceholderScreen

@Composable
internal fun OnboardingScreen(modifier: Modifier = Modifier) {
    PlaceholderScreen(
        title = stringResource(R.string.feature_onboarding_title),
        subtitle = stringResource(R.string.feature_onboarding_placeholder),
        modifier = modifier,
    )
}
