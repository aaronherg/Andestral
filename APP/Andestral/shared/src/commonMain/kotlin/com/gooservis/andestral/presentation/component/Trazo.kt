package com.gooservis.andestral.presentation.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.LocalTrazo
import com.gooservis.andestral.ui.theme.TemaApp
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.random.Random

private const val PASO = 26f

private fun Random.ruido(amplitud: Float) = (nextFloat() - 0.5f) * 2f * amplitud

fun Path.lineaALapiz(a: Offset, b: Offset, azar: Random, temblor: Float) {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val largo = sqrt(dx * dx + dy * dy)
    if (largo <= 0.5f) return
    val tramos = max(1, (largo / (PASO * 2.2f)).toInt())
    moveTo(a.x + azar.ruido(temblor), a.y + azar.ruido(temblor))
    for (i in 1..tramos) {
        val t = i / tramos.toFloat()
        val m = t - 0.5f / tramos
        quadraticTo(
            a.x + dx * m + azar.ruido(temblor * 1.6f), a.y + dy * m + azar.ruido(temblor * 1.6f),
            a.x + dx * t + azar.ruido(temblor * 0.6f), a.y + dy * t + azar.ruido(temblor * 0.6f)
        )
    }
}

fun cajaALapiz(ancho: Float, alto: Float, radio: Float, semilla: Int, temblor: Float, pasadas: Int = 2): Path {
    val azar = Random(semilla)
    val r = min(radio, min(ancho, alto) / 2f)
    val path = Path()
    for (pasada in 0 until pasadas) {
        val d = if (pasada == 0) 0f else temblor * 0.9f
        val izq = temblor + d
        val sup = temblor - d * 0.4f
        val der = ancho - temblor - d * 0.3f
        val inf = alto - temblor + d * 0.2f
        val sobra = if (r < temblor * 4) temblor * 2.4f else 0f
        path.lineaALapiz(Offset(izq + r - sobra, sup), Offset(der - r + sobra, sup), azar, temblor)
        path.lineaALapiz(Offset(der, sup + r - sobra), Offset(der, inf - r + sobra), azar, temblor)
        path.lineaALapiz(Offset(der - r + sobra, inf), Offset(izq + r - sobra, inf), azar, temblor)
        path.lineaALapiz(Offset(izq, inf - r + sobra), Offset(izq, sup + r - sobra), azar, temblor)
        if (r >= temblor * 4) {
            path.moveTo(der - r, sup + azar.ruido(temblor))
            path.quadraticTo(der + azar.ruido(temblor), sup + azar.ruido(temblor), der, sup + r)
            path.moveTo(der + azar.ruido(temblor), inf - r)
            path.quadraticTo(der + azar.ruido(temblor), inf + azar.ruido(temblor), der - r, inf)
            path.moveTo(izq + r, inf + azar.ruido(temblor))
            path.quadraticTo(izq + azar.ruido(temblor), inf + azar.ruido(temblor), izq, inf - r)
            path.moveTo(izq + azar.ruido(temblor), sup + r)
            path.quadraticTo(izq + azar.ruido(temblor), sup + azar.ruido(temblor), izq + r, sup)
        }
    }
    return path
}

fun rayadoALapiz(ancho: Float, alto: Float, separacion: Float, semilla: Int): Path {
    val azar = Random(semilla)
    val path = Path()
    var x = -alto
    while (x < ancho) {
        path.lineaALapiz(Offset(x + azar.ruido(2f), alto), Offset(x + alto * 0.8f + azar.ruido(2f), 0f), azar, 0.8f)
        x += separacion + azar.ruido(separacion * 0.2f)
    }
    return path
}

@Composable
fun Modifier.boceto(
    color: Color = lapiz.grafito,
    radio: Dp = 14.dp,
    relleno: Color = Color.Transparent,
    rayado: Color = Color.Transparent,
    grosor: Dp = 1.2.dp,
    semilla: Int = 7,
    vivo: Boolean = false,
    dibujar: Boolean = false
): Modifier {
    val cuadro = LocalTrazo.current
    val avance = remember { Animatable(if (dibujar && TemaApp.movimiento) 0f else 1f) }
    LaunchedEffect(Unit) { avance.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
    return drawWithCache {
        val temblor = 0.75.dp.toPx()
        val forma = RoundRect(0f, 0f, size.width, size.height, CornerRadius(radio.toPx()))
        val recorte = Path().apply { addRoundRect(forma) }
        val bordes = List(3) { cajaALapiz(size.width, size.height, radio.toPx(), semilla * 31 + it, temblor, if (grosor >= 1.7.dp) 2 else 1) }
        val rayas = if (rayado.alpha > 0f) rayadoALapiz(size.width, size.height, 6.dp.toPx(), semilla) else null
        val linea = Stroke(width = grosor.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val fina = Stroke(width = grosor.toPx() * 0.6f, cap = StrokeCap.Round)
        onDrawBehind {
            if (relleno.alpha > 0f) drawPath(recorte, relleno)
            if (rayas != null) clipPath(recorte) { drawPath(rayas, rayado, style = fina) }
            val borde = bordes[if (vivo) cuadro.value else 0]
            if (avance.value >= 1f) {
                drawPath(borde, color.copy(alpha = color.alpha * 0.82f), style = linea)
            } else {
                clipRect(right = size.width * avance.value) { drawPath(borde, color.copy(alpha = color.alpha * 0.82f), style = linea) }
            }
        }
    }
}

@Composable
fun Modifier.papel(margen: Boolean = false): Modifier {
    val c = lapiz
    return drawWithCache {
        val azar = Random(91)
        val granos = List((size.width * size.height / 900f).toInt().coerceAtMost(2600)) {
            Offset(azar.nextFloat() * size.width, azar.nextFloat() * size.height)
        }
        onDrawBehind {
            drawRect(c.papel)
            drawPoints(granos, PointMode.Points, c.grafito.copy(alpha = 0.045f), strokeWidth = 1.6f, cap = StrokeCap.Round)
            if (margen) drawLine(c.rojo.copy(alpha = 0.22f), Offset(14.dp.toPx(), 0f), Offset(14.dp.toPx(), size.height), 1.5f)
        }
    }
}

@Composable
fun LineaALapiz(modifier: Modifier = Modifier, color: Color = lapiz.tenue, semilla: Int = 3) {
    val cuadro = LocalTrazo.current
    Canvas(modifier.fillMaxWidth().height(6.dp)) {
        val path = Path()
        path.lineaALapiz(Offset(0f, size.height / 2), Offset(size.width, size.height / 2), Random(semilla * 13 + cuadro.value), 1.2.dp.toPx())
        drawPath(path, color, style = Stroke(1.3.dp.toPx(), cap = StrokeCap.Round))
    }
}
