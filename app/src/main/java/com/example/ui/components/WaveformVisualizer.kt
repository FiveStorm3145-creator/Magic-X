package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LiquidVioletGlow
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleLight

@Composable
fun WaveformVisualizer(
    bars: List<Float>,
    modifier: Modifier = Modifier,
    barWidth: Dp = 3.5.dp,
    barSpacing: Dp = 3.dp,
    maxHeight: Dp = 44.dp,
    gradientColors: List<Color> = listOf(LiquidVioletGlow, NeonPurpleLight, NeonCyan, NeonPurple)
) {
    val brush = Brush.verticalGradient(gradientColors)

    Row(
        modifier = modifier.height(maxHeight),
        horizontalArrangement = Arrangement.spacedBy(barSpacing, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        bars.forEach { amplitude ->
            val animatedHeightFraction by animateFloatAsState(
                targetValue = amplitude.coerceIn(0.12f, 1f),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "liquid_bar_height"
            )

            Box(
                modifier = Modifier
                    .width(barWidth)
                    .fillMaxHeight(fraction = animatedHeightFraction)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(brush)
            )
        }
    }
}
