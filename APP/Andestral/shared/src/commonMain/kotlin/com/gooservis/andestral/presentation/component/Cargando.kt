package com.gooservis.andestral.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import androidx.compose.ui.zIndex
import com.gooservis.andestral.ui.theme.VerdeModernoEnd
import com.gooservis.andestral.ui.theme.VerdeModernoStart


@Composable
fun Cargando() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f))
            .pointerInput(Unit) { }
            .zIndex(1f),
        contentAlignment = Alignment.Center
    ) {
        val ringCount = 3
        val rotations = remember { List(ringCount) { androidx.compose.runtime.mutableStateOf(0f) } }

        LaunchedEffect(Unit) {
            var lastTime = withFrameNanos { it }
            while (true) {
                val currentTime = withFrameNanos { it }
                val deltaMs = (currentTime - lastTime) / 1_000_000f
                lastTime = currentTime

                rotations.forEachIndexed { index, rotation ->
                    val speed = 0.1f + index * 0.05f
                    rotation.value = (rotation.value + speed * deltaMs) % 360f
                }
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = size.center
            val baseRadius = 40.dp.toPx()

            rotations.forEachIndexed { index, rotation ->
                val radius = baseRadius + index * 25.dp.toPx()
                val stroke = 6.dp.toPx() - index.dp.toPx()
                drawArc(
                    brush = Brush.sweepGradient(
                        0f to VerdeModernoStart,
                        0.5f to VerdeModernoEnd,
                        1f to VerdeModernoStart
                    ),
                    startAngle = rotation.value,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(center.x - radius, center.y - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(VerdeModernoEnd)
        )
    }
}


@Composable
fun CargandoLatidos() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f))
            .pointerInput(Unit) { }
            .zIndex(1f),
        contentAlignment = Alignment.Center
    ) {
        val pathPoints = remember { mutableStateListOf<Float>() }
        val maxPoints = 300
        val colorStart = VerdeModernoStart
        val colorEnd = VerdeModernoEnd
        val random = remember { kotlin.random.Random.Default }

        LaunchedEffect(Unit) {
            var x = 0
            while (true) {
                val y = when (x % 10) {
                    0, 1 -> 0f
                    2 -> random.nextFloat() * 0.6f
                    3 -> -random.nextFloat() * 0.3f
                    4 -> random.nextFloat() * 0.5f
                    5 -> -random.nextFloat() * 0.4f
                    6 -> random.nextFloat() * 0.3f
                    7 -> -random.nextFloat() * 0.2f
                    else -> 0f
                }

                pathPoints.add(y)
                if (pathPoints.size > maxPoints) pathPoints.removeFirst()
                x += 1
                kotlinx.coroutines.delay(16L)
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            val widthStep = size.width / maxPoints
            val centerY = size.height / 2

            for (i in 1 until pathPoints.size) {
                val startX = (i - 1) * widthStep
                val startY = centerY - pathPoints[i - 1] * size.height / 2
                val endX = i * widthStep
                val endY = centerY - pathPoints[i] * size.height / 2
                drawLine(
                    brush = Brush.linearGradient(listOf(colorStart, colorEnd)),
                    start = androidx.compose.ui.geometry.Offset(startX, startY),
                    end = androidx.compose.ui.geometry.Offset(endX, endY),
                    strokeWidth = 6f,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
        }
    }
}
