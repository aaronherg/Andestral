package com.gooservis.andestral.presentation.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    cornerRadius: Dp? = null
) {
    val transition = rememberInfiniteTransition()
    val offset by transition.animateFloat(
        initialValue = -700f,
        targetValue = 1400f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val resolvedShape = cornerRadius?.let(::RoundedCornerShape) ?: shape

    Box(
        modifier = modifier
            .clip(resolvedShape)
            .drawWithCache {
                val brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.055f),
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.055f)
                    ),
                    start = Offset(offset - 280f, 0f),
                    end = Offset(offset, size.height)
                )
                onDrawBehind {
                    drawRect(brush)
                }
            }
    )
}
