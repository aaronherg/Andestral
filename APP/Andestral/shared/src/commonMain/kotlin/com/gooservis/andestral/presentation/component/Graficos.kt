package com.gooservis.andestral.presentation.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun AnilloProgreso(
    avance: Float,
    modifier: Modifier = Modifier,
    tamano: Dp = 76.dp,
    color: Color = lapiz.verde,
    texto: String? = null,
    detalle: String = ""
) {
    val meta = avance.coerceIn(0f, 1f)
    val animado = remember { Animatable(0f) }
    LaunchedEffect(meta) { animado.animateTo(meta, tween(900, easing = FastOutSlowInEasing)) }
    val base = lapiz.tenue
    Box(modifier.size(tamano), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val grosor = size.minDimension * 0.1f
            val margen = grosor
            val area = Size(size.width - margen * 2, size.height - margen * 2)
            val esquina = Offset(margen, margen)
            drawArc(base.copy(alpha = 0.45f), 0f, 360f, false, esquina, area, style = Stroke(grosor * 0.22f))
            val barrido = 360f * animado.value
            if (barrido > 0.5f) {
                drawArc(color.copy(alpha = 0.85f), -90f, barrido, false, esquina, area, style = Stroke(grosor * 0.72f, cap = StrokeCap.Round))
                drawArc(color.copy(alpha = 0.4f), -87f, barrido * 0.97f, false, Offset(margen * 0.7f, margen * 1.15f), area, style = Stroke(grosor * 0.25f, cap = StrokeCap.Round))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Titulo(texto ?: "${(meta * 100).toInt()}%", tamano = (tamano.value * 0.21f).toInt().coerceAtLeast(10))
            if (detalle.isNotBlank()) Texto(detalle, tamano = (tamano.value * 0.1f).toInt().coerceAtLeast(10), color = lapiz.suave)
        }
    }
}

data class Porcion(val nombre: String, val cantidad: Int, val color: Color)

@Composable
fun Dona(porciones: List<Porcion>, modifier: Modifier = Modifier, tamano: Dp = 132.dp, detalle: String = "tareas") {
    val total = porciones.sumOf { it.cantidad }
    val animado = remember { Animatable(0f) }
    LaunchedEffect(total) { animado.animateTo(1f, tween(1000, easing = FastOutSlowInEasing)) }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(tamano), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val grosor = size.minDimension * 0.11f
                val area = Size(size.width - grosor * 2, size.height - grosor * 2)
                var inicio = -90f
                porciones.filter { it.cantidad > 0 }.forEach { p ->
                    val barrido = 360f * p.cantidad / total.coerceAtLeast(1) * animado.value
                    drawArc(p.color.copy(alpha = 0.85f), inicio + 3f, (barrido - 6f).coerceAtLeast(1f), false, Offset(grosor, grosor), area, style = Stroke(grosor * 0.75f, cap = StrokeCap.Round))
                    inicio += barrido
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Titulo("$total", tamano = 28)
                Texto(detalle, tamano = 13, color = lapiz.suave)
            }
        }
        Spacer(Modifier.width(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            porciones.forEach { p ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Punto(p.color)
                    Spacer(Modifier.width(8.dp))
                    Texto(p.nombre, tamano = 14, color = lapiz.suave)
                    Spacer(Modifier.width(8.dp))
                    Titulo("${p.cantidad}", tamano = 14)
                }
            }
        }
    }
}

@Composable
fun Punto(color: Color, tamano: Dp = 10.dp) = Box(Modifier.size(tamano).background(color, CircleShape))

@Composable
fun BarraAvance(avance: Float, modifier: Modifier = Modifier, color: Color = lapiz.verde) {
    val animado by animateFloatAsState(avance.coerceIn(0f, 1f), tween(700))
    val base = lapiz.tenue
    Canvas(modifier.fillMaxWidth().height(8.dp)) {
        val y = size.height / 2
        drawLine(base.copy(alpha = 0.4f), Offset(3f, y), Offset(size.width - 3f, y), size.height * 0.3f, StrokeCap.Round)
        if (animado > 0f) drawLine(color.copy(alpha = 0.85f), Offset(4f, y), Offset((size.width - 4f) * animado, y), size.height * 0.85f, StrokeCap.Round)
    }
}

@Composable
fun BarrasActividad(valores: List<Pair<String, Int>>, modifier: Modifier = Modifier, color: Color = lapiz.azul) {
    val maximo = valores.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    val animado = remember { Animatable(0f) }
    LaunchedEffect(Unit) { animado.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    Row(modifier.fillMaxWidth().height(140.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
        valores.forEach { (dia, valor) ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Texto("$valor", tamano = 12, color = lapiz.suave)
                Box(
                    Modifier.width(22.dp).height((92 * valor / maximo * animado.value).coerceAtLeast(4f).dp)
                        .boceto(color = color.copy(alpha = 0.8f), radio = 6.dp, rayado = color.copy(alpha = 0.45f), semilla = dia.hashCode())
                )
                Spacer(Modifier.height(6.dp))
                Texto(dia, tamano = 12, color = lapiz.suave)
            }
        }
    }
}
