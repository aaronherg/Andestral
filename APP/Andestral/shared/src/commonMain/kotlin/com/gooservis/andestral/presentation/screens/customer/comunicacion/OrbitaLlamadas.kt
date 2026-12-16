package com.gooservis.andestral.presentation.screens.customer.comunicacion

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OrbitaLlamadas(agentes: List<Miembro>, onLlamar: (Int) -> Unit, modifier: Modifier) {
    val transicion = rememberInfiniteTransition()
    val giro by transicion.animateFloat(0f, 2f * PI.toFloat(), infiniteRepeatable(tween(90000, easing = LinearEasing), RepeatMode.Restart))
    val pulso by transicion.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart))
    Tarjeta(modifier, semilla = 961) {
        Titulo("Llama con un toque", tamano = 16)
        BoxWithConstraints(Modifier.fillMaxWidth().height(310.dp), contentAlignment = Alignment.Center) {
            val radio = minOf(maxWidth, 310.dp) / 2 - 34.dp
            val aro = lapiz.tenue
            val onda = lapiz.verde
            val visibles = agentes.take(10)
            Canvas(Modifier.fillMaxSize()) {
                val r = radio.toPx()
                val punteado = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 8.dp.toPx()))
                drawCircle(aro, r, style = Stroke(1.4.dp.toPx(), pathEffect = punteado))
                drawCircle(aro.copy(alpha = 0.5f), r * 0.56f, style = Stroke(1.dp.toPx(), pathEffect = punteado))
                drawCircle(onda.copy(alpha = 0.45f * (1f - pulso)), 36.dp.toPx() + r * 0.7f * pulso, style = Stroke(2.dp.toPx()))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Avatar("Tú", false, tamano = 64.dp)
                Titulo("Tú", tamano = 14)
            }
            visibles.forEachIndexed { i, m ->
                val angulo = giro + 2 * PI.toFloat() * i / visibles.size
                Column(
                    Modifier.offset(x = radio * cos(angulo), y = radio * sin(angulo)).clickable(enabled = m.conectado) { onLlamar(m.id) }.graphicsLayer { alpha = if (m.conectado) 1f else 0.4f },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Avatar(m.nombre, true, tamano = 44.dp, activo = m.conectado)
                    Texto(m.nombre, tamano = 12)
                }
            }
        }
    }
}
