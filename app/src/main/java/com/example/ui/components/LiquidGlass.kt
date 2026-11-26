package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalIsLiquidGlass
import com.example.ui.theme.LocalIsLiquidGlass2
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tactile 2026 spring bounce modifier for clickable cards, pills, and floating actions.
 */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.965f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncy_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.foundation.LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Animated caustic specular sheen that softly sweeps across prominent glass lenses.
 */
fun Modifier.animatedGlassSheen(
    enabled: Boolean,
    isDarkGlass: Boolean = false
): Modifier = composed {
    if (!enabled) return@composed this
    val transition = rememberInfiniteTransition(label = "glass_sheen")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheen_pos"
    )
    val peakAlpha = if (isDarkGlass) 0.10f else 0.24f
    this.drawWithContent {
        drawContent()
        val bandStart = size.width * progress
        val bandWidth = size.width * 0.42f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = peakAlpha),
                    Color.Transparent
                ),
                start = Offset(bandStart - bandWidth, 0f),
                end = Offset(bandStart + bandWidth, size.height)
            )
        )
    }
}

/**
 * Full-screen luminous aurora canvas behind the app when Liquid Glass 1.0 (Light) is active.
 * Tuned for 2026: dreamy drifting pastel orbs balanced so foreground text stays crystal-clear.
 */
@Composable
fun LiquidGlassBackdrop(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "liquid_glass_drift")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(radius = 48.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFE3F0FF),
                        Color(0xFFECE7FF),
                        Color(0xFFF9ECF2),
                        Color(0xFFE2F5F7)
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    val dx1 = cos(phase) * w * 0.08f
                    val dy1 = sin(phase) * h * 0.04f
                    val dx2 = sin(phase * 0.8f) * w * 0.09f
                    val dy2 = cos(phase * 0.8f) * h * 0.05f

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF60A5FA).copy(alpha = 0.44f),
                                Color(0xFF3B82F6).copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.18f + dx1, h * 0.14f + dy1),
                            radius = w * 0.72f
                        ),
                        radius = w * 0.72f,
                        center = Offset(w * 0.18f + dx1, h * 0.14f + dy1)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFA78BFA).copy(alpha = 0.40f),
                                Color(0xFFC084FC).copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.84f - dx2, h * 0.36f + dy2),
                            radius = w * 0.66f
                        ),
                        radius = w * 0.66f,
                        center = Offset(w * 0.84f - dx2, h * 0.36f + dy2)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFB9270).copy(alpha = 0.32f),
                                Color(0xFFFDA4AF).copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.24f + dx2 * 0.7f, h * 0.72f - dy1),
                            radius = w * 0.62f
                        ),
                        radius = w * 0.62f,
                        center = Offset(w * 0.24f + dx2 * 0.7f, h * 0.72f - dy1)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF38BDF8).copy(alpha = 0.36f),
                                Color(0xFF34D399).copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.80f - dx1 * 0.6f, h * 0.88f - dy2 * 0.6f),
                            radius = w * 0.60f
                        ),
                        radius = w * 0.60f,
                        center = Offset(w * 0.80f - dx1 * 0.6f, h * 0.88f - dy2 * 0.6f)
                    )
                }
        )
    }
}

/**
 * Pitch-black (#000000) luxury animated backdrop for Liquid Glass 2.0 with living, slowly
 * breathing midnight-sapphire and violet-ember refraction glows beneath OLED black.
 */
@Composable
fun LiquidGlass2Backdrop(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "liquid_glass2_drift")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "oled_orb_phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "oled_orb_pulse"
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(radius = 56.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    val dx = cos(phase) * w * 0.08f
                    val dy = sin(phase) * h * 0.04f

                    // Breathing midnight cobalt aura behind top floating mini-player
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF2563EB).copy(alpha = 0.24f * pulse),
                                Color(0xFF1E3A8A).copy(alpha = 0.09f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.20f + dx, h * 0.12f + dy),
                            radius = w * 0.66f
                        ),
                        radius = w * 0.66f,
                        center = Offset(w * 0.20f + dx, h * 0.12f + dy)
                    )
                    // Subtle teal refraction near mid-right
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF0EA5E9).copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.88f - dx * 0.7f, h * 0.46f - dy),
                            radius = w * 0.50f
                        ),
                        radius = w * 0.50f,
                        center = Offset(w * 0.88f - dx * 0.7f, h * 0.46f - dy)
                    )
                    // Warm violet-ember aura behind floating pill navigation bar
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF7C3AED).copy(alpha = 0.19f * pulse),
                                Color(0xFFD95D39).copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.78f - dx, h * 0.90f - dy * 0.7f),
                            radius = w * 0.62f
                        ),
                        radius = w * 0.62f,
                        center = Offset(w * 0.78f - dx, h * 0.90f - dy * 0.7f)
                    )
                }
        )
    }
}

/**
 * Liquid Glass 1.0 (Light Frosted Crystal — 2026 Readability Optimized):
 * Uses a richer frosted-milk glass base (default 0.76 alpha) + delicate mirror sheen + crisp
 * specular rim so every headline, subtitle, and badge maintains sharp WCAG contrast over the aurora.
 */
fun Modifier.liquidGlassCard(
    enabled: Boolean,
    cornerRadius: Dp = 22.dp,
    tintAlpha: Float = 0.76f
): Modifier {
    if (!enabled) return this
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = 8.dp,
            shape = shape,
            ambientColor = Color(0xFF1E3A5F).copy(alpha = 0.14f),
            spotColor = Color(0xFF1E3A5F).copy(alpha = 0.16f)
        )
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (tintAlpha + 0.12f).coerceAtMost(0.92f)),
                    Color(0xFFF1F7FF).copy(alpha = tintAlpha.coerceIn(0.20f, 0.88f)),
                    Color.White.copy(alpha = (tintAlpha + 0.08f).coerceAtMost(0.90f))
                )
            ),
            shape = shape
        )
        .drawWithContent {
            drawContent()
            drawRect(
                brush = Brush.linearGradient(
                    0.0f to Color.White.copy(alpha = 0.28f),
                    0.24f to Color.White.copy(alpha = 0.05f),
                    0.50f to Color.Transparent,
                    0.82f to Color(0xFFBAE6FD).copy(alpha = 0.06f),
                    1.0f to Color.White.copy(alpha = 0.16f),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
            )
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.95f),
                        Color.White.copy(alpha = 0.95f),
                        Color.Transparent
                    )
                ),
                start = Offset(size.width * 0.08f, 1.dp.toPx()),
                end = Offset(size.width * 0.92f, 1.dp.toPx()),
                strokeWidth = 1.25.dp.toPx()
            )
        }
        .border(
            width = 1.25.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.95f),
                    Color(0xFF9AC0E8).copy(alpha = 0.55f),
                    Color.White.copy(alpha = 0.82f)
                )
            ),
            shape = shape
        )
}

/**
 * Liquid Glass 2.0 (Dark iOS Luxury Convex Lens — 2026 Optimized):
 * - Deep dark translucent fill: rgba(20, 20, 22, 0.74) with subtle internal depth
 * - Specular Glass Rim: 1dp diagonal gradient border — bright crisp white rgba(255,255,255,0.38)
 *   at top-left & bottom-right fading to near-transparent rgba(255,255,255,0.06) on opposite sides
 * - 3D Glass Thickness: inset top highlight rgba(255,255,255,0.25) + soft inner dark bottom shadow rgba(0,0,0,0.44)
 * - Elevation: deep ambient drop shadow floating over pitch-black #000000.
 */
fun Modifier.liquidGlass2Surface(
    cornerRadius: Dp = 28.dp,
    elevation: Dp = 24.dp,
    baseAlpha: Float = 0.74f,
    accentGlow: Color? = null
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.75f),
            spotColor = Color.Black.copy(alpha = 0.88f)
        )
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF1F1F25).copy(alpha = (baseAlpha + 0.08f).coerceAtMost(0.90f)),
                    Color(20, 20, 22).copy(alpha = baseAlpha),
                    Color(0xFF0E0E12).copy(alpha = (baseAlpha + 0.14f).coerceAtMost(0.92f))
                )
            ),
            shape = shape
        )
        .drawWithContent {
            if (accentGlow != null) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentGlow.copy(alpha = 0.24f),
                            accentGlow.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.14f, size.height * 0.22f),
                        radius = size.maxDimension * 0.65f
                    ),
                    radius = size.maxDimension * 0.65f,
                    center = Offset(size.width * 0.14f, size.height * 0.22f)
                )
            }

            drawContent()

            val radiusPx = cornerRadius.toPx()

            // 3D Glass Thickness — Inset Top Specular Highlight
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.White.copy(alpha = 0.25f),
                    0.08f to Color.White.copy(alpha = 0.08f),
                    0.24f to Color.Transparent,
                    startY = 0f,
                    endY = size.height
                ),
                cornerRadius = CornerRadius(radiusPx, radiusPx)
            )
            // Razor-thin top curved lens catchlight
            drawLine(
                brush = Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.18f to Color.White.copy(alpha = 0.30f),
                    0.50f to Color.White.copy(alpha = 0.24f),
                    0.82f to Color.White.copy(alpha = 0.16f),
                    1.0f to Color.Transparent
                ),
                start = Offset(radiusPx * 0.55f, 1.dp.toPx()),
                end = Offset(size.width - radiusPx * 0.55f, 1.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )

            // 3D Glass Thickness — Soft Inner Bottom Dark Shadow
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.70f to Color.Transparent,
                    0.92f to Color.Black.copy(alpha = 0.28f),
                    1.0f to Color.Black.copy(alpha = 0.45f),
                    startY = 0f,
                    endY = size.height
                ),
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(radiusPx, radiusPx)
            )
        }
        // Specular Glass Rim: 1dp diagonal gradient bright white (0.38) top-left & bottom-right
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                0.00f to Color.White.copy(alpha = 0.38f),
                0.28f to Color.White.copy(alpha = 0.07f),
                0.54f to Color.White.copy(alpha = 0.06f),
                0.76f to Color.White.copy(alpha = 0.12f),
                1.00f to Color.White.copy(alpha = 0.36f),
                start = Offset.Zero,
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            ),
            shape = shape
        )
}

/**
 * Subtle inner frosted pill used for the active tab inside Floating Navigation Bars
 * and active Day Selector Pills.
 */
fun Modifier.liquidGlass2ActivePill(cornerRadius: Dp = 99.dp): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.22f),
                    Color.White.copy(alpha = 0.12f)
                )
            ),
            shape = shape
        )
        .border(
            width = 0.9.dp,
            brush = Brush.linearGradient(
                0.0f to Color.White.copy(alpha = 0.38f),
                0.5f to Color.White.copy(alpha = 0.08f),
                1.0f to Color.White.copy(alpha = 0.28f)
            ),
            shape = shape
        )
}

/**
 * Subtle inner crystal pill for active tabs in Liquid Glass 1.0 Floating Navigation Bar.
 */
fun Modifier.liquidGlass1ActivePill(cornerRadius: Dp = 99.dp): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0D3E7E),
                    Color(0xFF1755A6)
                )
            ),
            shape = shape
        )
        .border(
            width = 0.9.dp,
            brush = Brush.linearGradient(
                0.0f to Color.White.copy(alpha = 0.65f),
                0.5f to Color.White.copy(alpha = 0.18f),
                1.0f to Color.White.copy(alpha = 0.45f)
            ),
            shape = shape
        )
}

/**
 * High-contrast FilterChip colors tuned specifically for Liquid Glass 1.0 & 2.0
 * so selected and unselected labels never lose contrast against frosted surfaces.
 */
@Composable
fun campusFilterChipColors(): SelectableChipColors {
    val isLiquidGlass = LocalIsLiquidGlass.current
    val isLiquidGlass2 = LocalIsLiquidGlass2.current
    return when {
        isLiquidGlass2 -> FilterChipDefaults.filterChipColors(
            containerColor = Color(0xFF1A1A22),
            labelColor = Color(0xFFE4E4EE),
            iconColor = Color(0xFFB8B8C6),
            selectedContainerColor = Color(0xFF28466B),
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color(0xFF8EC5FF)
        )

        isLiquidGlass -> FilterChipDefaults.filterChipColors(
            containerColor = Color(0xD9FFFFFF),
            labelColor = Color(0xFF0E223D),
            iconColor = Color(0xFF1B4578),
            selectedContainerColor = Color(0xFF0D3E7E),
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White
        )

        else -> FilterChipDefaults.filterChipColors()
    }
}

/**
 * Clean, contrast-guaranteed adaptive card wrapper:
 * Always provides [LocalContentColor] = [MaterialTheme.colorScheme.onSurface] so nested text
 * without an explicit color parameter NEVER inherits wrong or invisible colors on Liquid Glass.
 */
@Composable
fun CampusAdaptiveCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    standardColor: Color = MaterialTheme.colorScheme.surface,
    standardBorderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    standardBorderWidth: Dp = 1.dp,
    glassTintAlpha: Float = 0.78f,
    prominentGlass2: Boolean = false,
    accentGlow: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isLiquidGlass = LocalIsLiquidGlass.current
    val isLiquidGlass2 = LocalIsLiquidGlass2.current
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    when {
        isLiquidGlass -> {
            CompositionLocalProvider(LocalContentColor provides onSurfaceColor) {
                Box(
                    modifier = modifier.liquidGlassCard(
                        enabled = true,
                        cornerRadius = cornerRadius,
                        tintAlpha = glassTintAlpha
                    ),
                    content = content
                )
            }
        }

        isLiquidGlass2 && prominentGlass2 -> {
            CompositionLocalProvider(LocalContentColor provides onSurfaceColor) {
                Box(
                    modifier = modifier.liquidGlass2Surface(
                        cornerRadius = cornerRadius,
                        accentGlow = accentGlow
                    ),
                    content = content
                )
            }
        }

        isLiquidGlass2 -> {
            // Subtle, crisp dark card for background lists/settings so floating Liquid Glass 2.0 elements pop
            Surface(
                modifier = modifier,
                shape = shape,
                color = Color(0xFF121216),
                contentColor = onSurfaceColor,
                border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Box(content = content)
            }
        }

        else -> {
            Surface(
                modifier = modifier,
                shape = shape,
                color = standardColor,
                contentColor = onSurfaceColor,
                border = BorderStroke(standardBorderWidth, standardBorderColor)
            ) {
                Box(content = content)
            }
        }
    }
}
