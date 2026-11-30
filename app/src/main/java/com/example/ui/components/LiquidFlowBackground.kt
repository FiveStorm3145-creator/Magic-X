package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DarkBg
import com.example.ui.theme.DarkCharcoal
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleLight
import com.example.ui.theme.NeonViolet

/**
 * Lightweight, smooth Liquid Flow background canvas that renders gently drifting
 * neon purple, violet, and cyan radial glow fields over a deep obsidian/charcoal base.
 */
@Composable
fun LiquidFlowBackground(
    modifier: Modifier = Modifier,
    primaryColor: Color = NeonPurple,
    secondaryColor: Color = NeonViolet,
    tertiaryColor: Color = NeonCyan,
    intensity: Float = 0.28f
) {
    val animatedPrimary by animateColorAsState(
        targetValue = primaryColor,
        animationSpec = tween(durationMillis = 900),
        label = "liquid_primary_color"
    )
    val animatedSecondary by animateColorAsState(
        targetValue = secondaryColor,
        animationSpec = tween(durationMillis = 900),
        label = "liquid_secondary_color"
    )
    val animatedTertiary by animateColorAsState(
        targetValue = tertiaryColor,
        animationSpec = tween(durationMillis = 900),
        label = "liquid_tertiary_color"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "liquid_flow_motion")

    val driftA by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liquid_drift_a"
    )

    val driftB by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liquid_drift_b"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkCharcoal, DarkBg, DarkBg)
                )
            )
    ) {
        val w = size.width
        val h = size.height
        val radiusPrimary = (w.coerceAtLeast(h) * 0.62f).coerceAtLeast(100f)
        val radiusSecondary = (w.coerceAtLeast(h) * 0.54f).coerceAtLeast(100f)
        val radiusTertiary = (w.coerceAtLeast(h) * 0.48f).coerceAtLeast(100f)

        // Top-left / center-top liquid violet orb
        val centerA = Offset(
            x = w * (0.18f + 0.25f * driftA),
            y = h * (0.12f + 0.14f * driftB)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    animatedPrimary.copy(alpha = intensity),
                    animatedPrimary.copy(alpha = intensity * 0.35f),
                    Color.Transparent
                ),
                center = centerA,
                radius = radiusPrimary
            ),
            radius = radiusPrimary,
            center = centerA
        )

        // Mid-right liquid neon purple orb
        val centerB = Offset(
            x = w * (0.82f - 0.24f * driftB),
            y = h * (0.38f + 0.16f * driftA)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    animatedSecondary.copy(alpha = intensity * 0.85f),
                    animatedSecondary.copy(alpha = intensity * 0.25f),
                    Color.Transparent
                ),
                center = centerB,
                radius = radiusSecondary
            ),
            radius = radiusSecondary,
            center = centerB
        )

        // Lower ambient accent wave
        val centerC = Offset(
            x = w * (0.35f + 0.30f * driftB),
            y = h * (0.78f - 0.12f * driftA)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    animatedTertiary.copy(alpha = intensity * 0.55f),
                    Color.Transparent
                ),
                center = centerC,
                radius = radiusTertiary
            ),
            radius = radiusTertiary,
            center = centerC
        )
    }
}

/**
 * Translucent glassmorphic card container with a subtle luminous border gradient.
 */
@Composable
fun LiquidGlassBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    isHighlighted: Boolean = false,
    accentColor: Color = NeonPurpleLight,
    containerColor: Color = GlassSurface,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = if (isHighlighted) {
        Brush.linearGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.85f),
                NeonCyan.copy(alpha = 0.60f),
                accentColor.copy(alpha = 0.30f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                GlassHighlight,
                NeonPurple.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.05f)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor, shape)
            .border(width = 1.dp, brush = borderBrush, shape = shape),
        content = content
    )
}
