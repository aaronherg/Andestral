package com.gooservis.andestral.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.min

@Composable
fun TarjetaAgregar(titulo: String, detalle: String, modifier: Modifier = Modifier, apagada: Boolean = false, onClick: () -> Unit) {
    val color = if (apagada) lapiz.tenue else lapiz.suave
    val interaccion = remember { MutableInteractionSource() }
    val encima by interaccion.collectIsHoveredAsState()
    val escala by animateFloatAsState(if (encima) 1.02f else 1f, spring(dampingRatio = .6f))
    Column(
        modifier
            .fillMaxWidth()
            .heightIn(min = 132.dp)
            .graphicsLayer {
                scaleX = escala
                scaleY = escala
            }
            .drawWithCache {
                val borde = cajaALapiz(size.width, size.height, 18.dp.toPx(), titulo.hashCode(), 0.8.dp.toPx(), 1)
                val trazo = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 8.dp.toPx())))
                onDrawBehind { drawPath(borde, color, style = trazo) }
            }
            .clickable(interactionSource = interaccion, indication = null, onClick = onClick)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IconoLapiz(if (apagada) Icono.Candado else Icono.Mas, color = color, tamano = 38.dp)
        Spacer(Modifier.height(6.dp))
        Titulo(titulo, tamano = 16, color = color, alineacion = TextAlign.Center)
        Texto(detalle, tamano = 13, color = color, alineacion = TextAlign.Center)
    }
}
