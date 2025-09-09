package com.example.edgelight

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun EdgeLighting(
    modifier: Modifier = Modifier,
    color: Color = Color.Cyan,
    thickness: Float = 42f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "edgeBlink")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alphaAnim"
    )

    Canvas(modifier = modifier) {
        val strokeWidth = thickness.dp.toPx()
        val inset = strokeWidth / 2
        val rect = Rect(
            left = inset,
            top = inset,
            right = size.width - inset,
            bottom = size.height - inset
        )

        drawRoundRect(
            color = color.copy(alpha = alpha),
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = CornerRadius(40f, 40f),
            style = Stroke(width = strokeWidth)
        )
    }
}
