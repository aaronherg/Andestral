package com.gooservis.andestral.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SelectorHora(valor: String, etiqueta: String, onCambio: (String) -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    var abierto by remember { mutableStateOf(false) }
    CampoSelector(valor, etiqueta, Icono.Reloj, modifier) { abierto = true }
    if (abierto) RelojModal(etiqueta, valor, { onCambio(it); abierto = false }) { abierto = false }
}

@Composable
fun RelojModal(titulo: String, inicial: String, onElegir: (String) -> Unit, onCerrar: () -> Unit) {
    var hora by remember { mutableStateOf(inicial.substringBefore(":").toIntOrNull() ?: 9) }
    var minuto by remember { mutableStateOf(inicial.substringAfter(":", "").take(2).toIntOrNull() ?: 0) }
    var tarde by remember { mutableStateOf(inicial.contains("p.")) }
    var eligiendoMinuto by remember { mutableStateOf(false) }
    val texto = "$hora:${minuto.toString().padStart(2, '0')} ${if (tarde) "p. m." else "a. m."}"
    Modal(titulo, onCerrar, ancho = 400.dp) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            Chip("$hora h", !eligiendoMinuto, { eligiendoMinuto = false }, lapiz.azul)
            Chip("${minuto.toString().padStart(2, '0')} min", eligiendoMinuto, { eligiendoMinuto = true }, lapiz.azul)
            Chip("a. m.", !tarde, { tarde = false }, lapiz.naranja)
            Chip("p. m.", tarde, { tarde = true }, lapiz.naranja)
        }
        Box(Modifier.align(Alignment.CenterHorizontally).size(264.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxSize().boceto(radio = 132.dp, relleno = lapiz.hoja, grosor = 2.dp, semilla = 333))
            val paso = if (eligiendoMinuto) minuto / 5 else hora % 12
            val aguja = lapiz.azul
            val angulo = -PI / 2 + 2 * PI * paso / 12
            val avance by animateFloatAsState(angulo.toFloat(), spring(dampingRatio = .7f, stiffness = 300f))
            Canvas(Modifier.fillMaxSize()) {
                val punta = Offset(center.x + size.width * 0.3f * cos(avance), center.y + size.height * 0.3f * sin(avance))
                drawLine(aguja, center, punta, 3.dp.toPx(), StrokeCap.Round)
                drawCircle(aguja, 6.dp.toPx(), center)
            }
            repeat(12) { i ->
                val a = -PI / 2 + 2 * PI * i / 12
                val numero = if (eligiendoMinuto) i * 5 else if (i == 0) 12 else i
                val marcado = i == paso
                Box(
                    Modifier
                        .offset(x = (102 * cos(a)).toFloat().dp, y = (102 * sin(a)).toFloat().dp)
                        .size(42.dp)
                        .then(if (marcado) Modifier.boceto(radio = 21.dp, color = aguja, rayado = aguja.copy(alpha = 0.4f), grosor = 2.dp, semilla = i + 340) else Modifier)
                        .clickable {
                            if (eligiendoMinuto) minuto = numero
                            else {
                                hora = numero
                                eligiendoMinuto = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) { Titulo(if (eligiendoMinuto) numero.toString().padStart(2, '0') else "$numero", tamano = 16) }
            }
        }
        Button("Usar $texto", { onElegir(texto) })
    }
}
