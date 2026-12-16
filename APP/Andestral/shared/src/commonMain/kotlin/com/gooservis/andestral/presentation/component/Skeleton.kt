package com.gooservis.andestral.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    cornerRadius: Dp? = null
) {
    val transicion = rememberInfiniteTransition()
    val pulso by transicion.animateFloat(0.14f, 0.34f, infiniteRepeatable(tween(760, easing = LinearEasing), RepeatMode.Reverse))
    Box(modifier.boceto(color = lapiz.tenue, radio = cornerRadius ?: 12.dp, rayado = lapiz.grafito.copy(alpha = pulso), semilla = 61))
}

@Composable
fun SkeletonLista(filas: Int = 4) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(filas) { SkeletonBox(Modifier.fillMaxWidth().height(72.dp)) }
    }
}
