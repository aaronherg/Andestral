package com.gooservis.andestral.presentation.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.launch

@Composable
fun BotonSostenido(
    texto: String,
    icono: Icono,
    onCompletar: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = lapiz.verde,
    segundos: Int = 10
) {
    val progreso = remember { Animatable(0f) }
    var borrando by remember { mutableStateOf(false) }
    var pulsado by remember { mutableStateOf(false) }
    val alCompletar by rememberUpdatedState(onCompletar)
    val alcance = rememberCoroutineScope()
    val escala by animateFloatAsState(if (pulsado) 0.95f else 1f, spring(dampingRatio = .55f, stiffness = 500f))
    val trazo = lapiz.grafito
    val tenue = lapiz.tenue
    val goma = lapiz.rojo
    val madera = lapiz.naranja

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier
                .size(250.dp)
                .graphicsLayer {
                    scaleX = escala
                    scaleY = escala
                }
                .pointerInput(Unit) {
                    detectTapGestures(onPress = {
                        borrando = false
                        pulsado = true
                        val dibujo = alcance.launch {
                            progreso.animateTo(1f, tween(((1f - progreso.value) * segundos * 1000).toInt(), easing = LinearEasing))
                            pulsado = false
                            alCompletar()
                            progreso.snapTo(0f)
                        }
                        tryAwaitRelease()
                        pulsado = false
                        if (dibujo.isActive && progreso.value < 1f) {
                            dibujo.cancel()
                            borrando = true
                            alcance.launch {
                                progreso.animateTo(0f, tween((progreso.value * 3000).toInt().coerceAtLeast(300), easing = LinearEasing))
                                borrando = false
                            }
                        }
                    })
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val p = progreso.value
                val radio = size.minDimension / 2 - 26.dp.toPx()
                val centro = center
                val circulo = Path().apply { addOval(Rect(centro.x - radio, centro.y - radio, centro.x + radio, centro.y + radio)) }
                val punteado = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 9.dp.toPx()))
                drawCircle(tenue, radio, centro, style = Stroke(1.6.dp.toPx(), pathEffect = punteado))

                if (p > 0f) {
                    clipPath(circulo) {
                        val alto = radio * 2 * p
                        val arriba = centro.y + radio - alto
                        val rayas = rayadoALapiz(radio * 2, alto, 7.dp.toPx(), 71)
                        rayas.translate(Offset(centro.x - radio, arriba))
                        drawRect(color.copy(alpha = 0.14f), Offset(centro.x - radio, arriba), Size(radio * 2, alto))
                        drawPath(rayas, color.copy(alpha = 0.75f), style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
                    }
                    repeat(3) { pasada ->
                        val azar = Random(40 + pasada)
                        val linea = Path()
                        val pasos = (90 * p).toInt().coerceAtLeast(1)
                        for (i in 0..pasos) {
                            val a = -PI.toFloat() / 2 + 2 * PI.toFloat() * p * i / pasos
                            val r = radio + (pasada - 1) * 4.dp.toPx() + (azar.nextFloat() - 0.5f) * 2.4.dp.toPx()
                            val x = centro.x + cos(a) * r
                            val y = centro.y + sin(a) * r
                            if (i == 0) linea.moveTo(x, y) else linea.lineTo(x, y)
                        }
                        drawPath(linea, (if (pasada == 1) color else trazo).copy(alpha = if (pasada == 1) 0.95f else 0.55f), style = Stroke((if (pasada == 1) 6 else 1).dp.toPx() + 0.6.dp.toPx(), cap = StrokeCap.Round))
                    }

                    val angulo = -PI.toFloat() / 2 + 2 * PI.toFloat() * p
                    val punta = Offset(centro.x + cos(angulo) * radio, centro.y + sin(angulo) * radio)
                    val temblor = sin(p * 260f) * 2.5.dp.toPx()
                    translate(punta.x, punta.y + temblor) {
                        rotate(if (borrando) angulo * 180f / PI.toFloat() + 90f else angulo * 180f / PI.toFloat() + 45f, Offset.Zero) {
                            if (borrando) {
                                val ancho = 30.dp.toPx()
                                val grueso = 19.dp.toPx()
                                drawRoundRect(goma, Offset(-ancho / 2, -grueso / 2), Size(ancho, grueso), CornerRadius(5.dp.toPx()))
                                drawRect(trazo.copy(alpha = 0.75f), Offset(-ancho * 0.08f, -grueso / 2), Size(ancho * 0.22f, grueso))
                                drawRoundRect(trazo, Offset(-ancho / 2, -grueso / 2), Size(ancho, grueso), CornerRadius(5.dp.toPx()), style = Stroke(1.8.dp.toPx()))
                            } else {
                                val cerdas = Path().apply {
                                    moveTo(0f, 0f)
                                    quadraticTo(-9.dp.toPx(), -7.dp.toPx(), -2.dp.toPx(), -16.dp.toPx())
                                    lineTo(4.dp.toPx(), -16.dp.toPx())
                                    quadraticTo(10.dp.toPx(), -7.dp.toPx(), 0f, 0f)
                                    close()
                                }
                                drawPath(cerdas, color)
                                drawPath(cerdas, trazo, style = Stroke(1.6.dp.toPx()))
                                drawRect(tenue, Offset(-3.dp.toPx(), -23.dp.toPx()), Size(8.dp.toPx(), 7.dp.toPx()))
                                drawLine(madera, Offset(1.dp.toPx(), -23.dp.toPx()), Offset(1.dp.toPx(), -52.dp.toPx()), 7.dp.toPx(), StrokeCap.Round)
                                drawLine(trazo.copy(alpha = 0.7f), Offset(-2.5.dp.toPx(), -23.dp.toPx()), Offset(-2.5.dp.toPx(), -50.dp.toPx()), 1.dp.toPx())
                            }
                        }
                    }

                    val azar = Random((p * 140).toInt())
                    repeat(if (borrando) 14 else 7) {
                        val dispersion = if (borrando) 34.dp.toPx() else 18.dp.toPx()
                        val miga = punta + Offset((azar.nextFloat() - 0.5f) * dispersion, azar.nextFloat() * dispersion)
                        drawCircle((if (borrando) goma else color).copy(alpha = 0.7f), (1 + azar.nextFloat() * 2).dp.toPx(), miga)
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconoLapiz(icono, color = trazo, tamano = 56.dp, descripcion = texto)
                if (progreso.value > 0f) Titulo("${ceil((1f - progreso.value) * segundos).toInt()}", tamano = 34)
                else Titulo("Mantén", tamano = 18)
            }
        }
        Titulo(
            when {
                borrando -> "Borrando…"
                pulsado -> "Sigue, no sueltes"
                else -> texto
            },
            tamano = 18,
            color = if (borrando) goma else trazo,
            alineacion = TextAlign.Center
        )
        Texto("Mantén pulsado $segundos segundos. Si sueltas antes, se borra.", tamano = 13, color = lapiz.suave, alineacion = TextAlign.Center)
    }
}
