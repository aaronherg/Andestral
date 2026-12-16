package com.gooservis.andestral.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class CargaGlobalState(val visible: Boolean = false, val mensaje: String = "Procesando...")

private var cargaGlobalState by mutableStateOf(CargaGlobalState())

fun mostrarCargaGlobal(mensaje: String = "Procesando...") {
    cargaGlobalState = CargaGlobalState(visible = true, mensaje = mensaje)
}

fun ocultarCargaGlobal() {
    cargaGlobalState = CargaGlobalState()
}

@Composable
fun CargaGlobalHost() {
    val state = cargaGlobalState
    if (!state.visible) return
    val c = lapiz
    Box(
        Modifier.fillMaxSize().background(c.papel.copy(alpha = 0.88f)).pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) awaitPointerEvent().changes.forEach { it.consume() }
            }
        },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Garabato(Modifier.size(84.dp))
            Titulo(state.mensaje, tamano = 18, alineacion = TextAlign.Center)
        }
    }
}

@Composable
fun Garabato(modifier: Modifier = Modifier, color: Color = lapiz.grafito) {
    val transicion = rememberInfiniteTransition()
    val avance by transicion.animateFloat(0f, 1f, infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart))
    Canvas(modifier) {
        val centro = Offset(size.width / 2, size.height / 2)
        val pasos = 90
        var anterior: Offset? = null
        for (i in 0..pasos) {
            val t = i / pasos.toFloat()
            val angulo = (t * 3.2f + avance) * 2f * PI.toFloat()
            val radio = size.minDimension * (0.18f + 0.28f * t) + sin(angulo * 2.7f) * 2.5f
            val punto = Offset(centro.x + cos(angulo) * radio, centro.y + sin(angulo) * radio * 0.86f)
            anterior?.let { drawLine(color.copy(alpha = 0.15f + 0.75f * t), it, punto, 2.2.dp.toPx(), StrokeCap.Round) }
            anterior = punto
        }
    }
}
