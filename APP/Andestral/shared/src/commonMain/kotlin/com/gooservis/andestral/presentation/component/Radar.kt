package com.gooservis.andestral.presentation.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RadarLapiz(ejes: List<Pair<String, Float>>, modifier: Modifier = Modifier, color: Color = lapiz.azul) {
    val avance = remember { Animatable(0f) }
    LaunchedEffect(ejes) { avance.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    val guia = lapiz.tenue
    BoxWithConstraints(modifier.fillMaxWidth().height(290.dp), contentAlignment = Alignment.Center) {
        val radio = minOf(maxWidth - 150.dp, 190.dp) / 2
        Canvas(Modifier.fillMaxSize()) {
            val r = radio.toPx()
            fun punto(i: Int, f: Float): Offset {
                val a = -PI.toFloat() / 2 + 2 * PI.toFloat() * i / ejes.size
                return Offset(center.x + cos(a) * r * f, center.y + sin(a) * r * f)
            }
            fun poligono(valor: (Int) -> Float) = Path().apply {
                ejes.indices.forEach { i -> punto(i, valor(i)).let { if (i == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } }
                close()
            }
            for (nivel in 1..4) drawPath(poligono { nivel / 4f }, guia.copy(alpha = 0.55f), style = Stroke(1.dp.toPx()))
            ejes.indices.forEach { drawLine(guia.copy(alpha = 0.55f), center, punto(it, 1f), 1f) }
            val forma = poligono { ejes[it].second.coerceIn(0.04f, 1f) * avance.value }
            drawPath(forma, color.copy(alpha = 0.2f))
            drawPath(forma, color, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            ejes.indices.forEach { drawCircle(color, 4.dp.toPx(), punto(it, ejes[it].second.coerceIn(0.04f, 1f) * avance.value)) }
        }
        ejes.forEachIndexed { i, (nombre, valor) ->
            val a = -PI.toFloat() / 2 + 2 * PI.toFloat() * i / ejes.size
            Column(Modifier.offset(x = (radio + 40.dp) * cos(a), y = (radio + 24.dp) * sin(a)).width(104.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Texto(nombre, tamano = 12, color = lapiz.suave, alineacion = TextAlign.Center, lineas = 2)
                Titulo("${(valor * 100).toInt()}%", tamano = 13)
            }
        }
    }
}

@Composable
fun BotonFlotante(icono: Icono, etiqueta: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = lapiz.verde) {
    val transicion = rememberInfiniteTransition()
    val pulso by transicion.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart))
    Box(modifier.size(104.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) { drawCircle(color.copy(alpha = 0.55f * (1f - pulso)), 36.dp.toPx() + 16.dp.toPx() * pulso, style = Stroke(2.dp.toPx())) }
        Box(
            Modifier.size(72.dp).boceto(color = color, radio = 36.dp, relleno = lapiz.hoja, rayado = color.copy(alpha = 0.45f), grosor = 2.6.dp, semilla = 990, vivo = true).clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) { IconoLapiz(icono, color = lapiz.grafito, tamano = 32.dp, descripcion = etiqueta) }
    }
}
