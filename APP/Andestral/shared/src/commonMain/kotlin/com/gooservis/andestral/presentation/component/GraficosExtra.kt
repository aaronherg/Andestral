package com.gooservis.andestral.presentation.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun LineaTendencia(valores: List<Pair<String, Int>>, modifier: Modifier = Modifier, color: Color = lapiz.verde) {
    val maximo = valores.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    val avance = remember { Animatable(0f) }
    LaunchedEffect(valores) { avance.animateTo(1f, tween(1200, easing = FastOutSlowInEasing)) }
    val guia = lapiz.tenue
    Column(modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val margen = 8.dp.toPx()
            val paso = (size.width - margen * 2) / (valores.size - 1).coerceAtLeast(1)
            val puntos = valores.mapIndexed { i, v -> Offset(margen + paso * i, size.height - margen - (size.height - margen * 2) * v.second / maximo) }
            repeat(3) { drawLine(guia.copy(alpha = 0.35f), Offset(0f, size.height * (it + 1) / 4), Offset(size.width, size.height * (it + 1) / 4), 1f) }
            val linea = Path()
            puntos.forEachIndexed { i, p ->
                if (i == 0) linea.moveTo(p.x, p.y)
                else {
                    val a = puntos[i - 1]
                    linea.cubicTo((a.x + p.x) / 2, a.y, (a.x + p.x) / 2, p.y, p.x, p.y)
                }
            }
            val area = Path().apply {
                addPath(linea)
                lineTo(puntos.last().x, size.height)
                lineTo(puntos.first().x, size.height)
                close()
            }
            clipRect(right = size.width * avance.value) {
                drawPath(area, color.copy(alpha = 0.12f))
                drawPath(linea, color, style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round))
                puntos.forEach { drawCircle(color, 4.dp.toPx(), it) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            valores.forEach { Texto(it.first, tamano = 12, color = lapiz.suave) }
        }
    }
}

@Composable
fun BarrasRanking(filas: List<Porcion>, modifier: Modifier = Modifier) {
    val maximo = filas.maxOfOrNull { it.cantidad }?.coerceAtLeast(1) ?: 1
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        filas.forEach { fila ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Texto(fila.nombre, Modifier.width(78.dp), tamano = 14, lineas = 1)
                BarraAvance(fila.cantidad.toFloat() / maximo, Modifier.weight(1f), fila.color)
                Spacer(Modifier.width(10.dp))
                Titulo("${fila.cantidad}", tamano = 14)
            }
        }
    }
}
