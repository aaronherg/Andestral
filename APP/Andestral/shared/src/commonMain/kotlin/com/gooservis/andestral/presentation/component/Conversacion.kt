package com.gooservis.andestral.presentation.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

@Composable
fun BurbujaFrase(autor: String, texto: String, izquierda: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (izquierda) Arrangement.Start else Arrangement.End) {
        Column(
            Modifier.widthIn(max = 820.dp).boceto(radio = 18.dp, relleno = lapiz.hoja, rayado = if (izquierda) Color.Transparent else lapiz.grafito.copy(alpha = 0.10f), semilla = texto.hashCode(), vivo = false, dibujar = true).padding(horizontal = 14.dp, vertical = 9.dp)
        ) {
            Texto(autor, tamano = 12, color = lapiz.suave)
            Texto(texto, tamano = 16)
        }
    }
}

@Composable
fun OndaVoz(activa: Boolean, modifier: Modifier = Modifier) {
    val transicion = rememberInfiniteTransition()
    val fase by transicion.animateFloat(0f, 2f * PI.toFloat(), infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart))
    val color = lapiz.grafito
    Canvas(modifier) {
        val medio = size.height / 2
        repeat(3) { capa ->
            val path = Path()
            val pasos = 70
            for (i in 0..pasos) {
                val t = i / pasos.toFloat()
                val envolvente = sin(t * PI.toFloat())
                val amplitud = if (activa) medio * 0.8f * envolvente / (capa + 1) else 1.5f
                val y = medio + sin(t * 18f + fase * (capa + 1) + capa) * amplitud
                if (i == 0) path.moveTo(0f, y) else path.lineTo(t * size.width, y)
            }
            drawPath(path, color.copy(alpha = 0.75f - capa * 0.22f), style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}
