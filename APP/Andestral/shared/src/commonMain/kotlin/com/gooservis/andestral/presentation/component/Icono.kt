package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.Regla
import com.gooservis.andestral.data.repository.customer.reuniones.Reunion
import com.gooservis.andestral.ui.theme.LocalTrazo
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.random.Random

enum class Icono(val trazos: String) {
    Inicio("M3 11 L12 4 L21 11 M5.5 10 L5.5 20 L18.5 20 L18.5 10 M10 20 L10 14 L14 14 L14 20"),
    Telefono("M5 4 L9 4 L11 9 L8.5 10.5 C10 14 11 15 13.5 15.5 L15 13 L20 15 L20 19 C20 20 19 20.5 18 20.5 C10 20 4 13 3.5 6 C3.5 5 4 4 5 4"),
    Colgar("M3 15 C3 9 21 9 21 15 L18.5 17 L15.5 15 L15.5 12.5 C13 11.7 11 11.7 8.5 12.5 L8.5 15 L5.5 17 Z"),
    Reunion("O8 8 3 O16.5 9 2.4 M2.5 20 C3 14 13 14 13.5 20 M14 15 C18 13.5 21.5 16 21.5 19.5"),
    Equipo("O12 7 3 M5.5 20 C6 12.5 18 12.5 18.5 20 O4.5 10 2 M1.5 18 C1.5 14.5 4 13.5 6 14 O19.5 10 2 M22.5 18 C22.5 14.5 20 13.5 18 14"),
    Persona("O12 8 4 M4 21 C4.5 13 19.5 13 20 21"),
    Agente("M5 8 L19 8 L19 19 L5 19 Z M12 8 L12 4 O12 3 1 O9 13 1.4 O15 13 1.4 M9 16.5 L15 16.5 M2.5 12 L2.5 15 M21.5 12 L21.5 15"),
    Escudo("M12 3 L20 6 C20 14 17 19 12 21 C7 19 4 14 4 6 Z M8.5 12 L11 14.5 L16 9"),
    Llave("O8 8 4.5 M11.2 11.2 L20 20 M16.5 16.5 L19 14 M14 14 L16 12"),
    Regla("M5 4 L19 4 L19 20 L5 20 Z M8 8.5 L16 8.5 M8 12 L16 12 M8 15.5 L13 15.5"),
    Campana("M6 16 L6 10 C6 2 18 2 18 10 L18 16 L20 18 L4 18 Z M10 21 L14 21"),
    Libro("M12 6 C9 4 5 4 3 5 L3 19 C5 18 9 18 12 20 C15 18 19 18 21 19 L21 5 C19 4 15 4 12 6 L12 20"),
    Calendario("M4 6 L20 6 L20 20 L4 20 Z M4 10 L20 10 M8 3 L8 8 M16 3 L16 8 M7.5 13.5 L9 13.5 M11.2 13.5 L12.8 13.5 M15 13.5 L16.5 13.5 M7.5 17 L9 17 M11.2 17 L12.8 17"),
    Reloj("O12 12 8.5 M12 7 L12 12 L15.5 14"),
    Microfono("M9 6 C9 2 15 2 15 6 L15 11 C15 15 9 15 9 11 Z M6 11 C6 19 18 19 18 11 M12 17 L12 21 M9 21 L15 21"),
    Silencio("M9 6 C9 2 15 2 15 6 L15 11 C15 15 9 15 9 11 Z M6 11 C6 19 18 19 18 11 M12 17 L12 21 M4 3 L20 21"),
    Altavoz("M4 9 L8 9 L13 5 L13 19 L8 15 L4 15 Z M16 9 C18 11 18 13 16 15 M18.5 6.5 C22 10 22 14 18.5 17.5"),
    Mano("M8 13 L8 6 C8 4.5 10.3 4.5 10.3 6 L10.3 11 L10.3 4.5 C10.3 3 12.7 3 12.7 4.5 L12.7 11 L12.7 5.5 C12.7 4 15 4 15 5.5 L15 12 L15 8 C15 6.5 17.3 6.5 17.3 8 L17.3 15 C17 20 14 21 12 21 C9 21 7 19 4.5 14 C4 12.5 6 11.5 8 13"),
    Ojo("M2.5 12 C7 5 17 5 21.5 12 C17 19 7 19 2.5 12 O12 12 3"),
    OjoCerrado("M2.5 10 C7 17 17 17 21.5 10 M6 14.5 L4.5 17 M12 15.5 L12 18.5 M18 14.5 L19.5 17"),
    Candado("M5 11 L19 11 L19 20 L5 20 Z M8 11 L8 8 C8 2.5 16 2.5 16 8 L16 11 M12 14.5 L12 17"),
    Huella("M5 8 C8 2 17 2.5 19 9 M4 13 C4 5 20 5 20 13 L19.5 17 M7 19 C6 16 7 13 7.5 11 C9 8 15 8 16.5 11.5 L16 17 L15.5 20 M10 20.5 C9 17 10 14 10 12.5 C11 10.5 13.5 11 13.5 13 C13.5 16 13 19 12.5 21"),
    Correo("M3 6 L21 6 L21 18 L3 18 Z M3 7 L12 13.5 L21 7"),
    Atras("M20 12 L4 12 M10 6 L4 12 L10 18"),
    Adelante("M9 5 L16 12 L9 19"),
    Abajo("M5 9 L12 16 L19 9"),
    Mas("M12 4 L12 20 M4 12 L20 12"),
    Cerrar("M5 5 L19 19 M19 5 L5 19"),
    Check("M4 13 L9.5 18.5 L20 6"),
    Salir("M14 4 L5 4 L5 20 L14 20 M10 12 L21 12 M17 8 L21 12 L17 16"),
    Ajustes("M3 7 L21 7 M3 17 L21 17 O9 7 2.6 O15.5 17 2.6"),
    Buscar("O10.5 10.5 6 M15 15 L21 21"),
    Editar("M4 20 L5 15.5 L16 4.5 L19.5 8 L8.5 19 Z M13.5 7 L17 10.5"),
    Basura("M5 7 L19 7 L17.5 21 L6.5 21 Z M9 7 L9 4 L15 4 L15 7 M10 11 L10 17 M14 11 L14 17"),
    Guardar("M4 4 L17 4 L20 7 L20 20 L4 20 Z M8 4 L8 9 L15 9 L15 4 M8 20 L8 13 L16 13 L16 20"),
    Sol("O12 12 4 M12 2 L12 5 M12 19 L12 22 M2 12 L5 12 M19 12 L22 12 M5 5 L7 7 M17 17 L19 19 M19 5 L17 7 M7 17 L5 19"),
    Luna("M20 14.5 C12 18 6 11 9.5 4 C1 6 1 20 12 20.5 C16 20.5 19 18 20 14.5"),
    Ayuda("O12 12 9 M9.5 9.5 C9.5 6 15 6 14.8 9.5 C14.7 11.5 12 11.5 12 14 M12 17 L12 17.6"),
    Info("O12 12 9 M12 11 L12 17 M12 7 L12 7.6"),
    Alerta("M12 4 L22 20 L2 20 Z M12 9.5 L12 14.5 M12 17 L12 17.6"),
    Mensaje("M4 5 L20 5 L20 16 L11 16 L6 20 L7 16 L4 16 Z M8 9 L16 9 M8 12.5 L13 12.5"),
    Dispositivo("M7 3 L17 3 L17 21 L7 21 Z M10.5 18 L13.5 18"),
    Computadora("M4 5 L20 5 L20 15 L4 15 Z M2 19 L22 19 M9 15 L8 19 M15 15 L16 19"),
    Proyecto("M3 7 L9 7 L11 9.5 L21 9.5 L21 19 L3 19 Z M7 13.5 L17 13.5 M7 16 L13 16"),
    Enviar("M3 11.5 L21 3.5 L14.5 20.5 L11 13.5 Z M11 13.5 L21 3.5"),
    Chispa("M12 3 C13 9 15 11 21 12 C15 13 13 15 12 21 C11 15 9 13 3 12 C9 11 11 9 12 3"),
    Bandera("M6 21 L6 4 L18 4 L15 8.5 L18 13 L6 13")
}

private val cache = mutableMapOf<Pair<Icono, Int>, Path>()

private fun construir(icono: Icono, semilla: Int): Path {
    val azar = Random(semilla * 101 + icono.ordinal)
    val partes = Regex("[MLCZO]|-?\\d+(\\.\\d+)?").findAll(icono.trazos).map { it.value }.toList()
    val path = Path()
    var i = 0
    var actual = Offset.Zero
    var inicio = Offset.Zero
    fun n() = partes[i++].toFloat()
    fun temblar(v: Float) = v + (azar.nextFloat() - 0.5f) * 0.5f
    while (i < partes.size) {
        when (partes[i++]) {
            "M" -> {
                actual = Offset(temblar(n()), temblar(n()))
                inicio = actual
                path.moveTo(actual.x, actual.y)
            }
            "L" -> {
                val destino = Offset(temblar(n()), temblar(n()))
                path.quadraticTo(temblar((actual.x + destino.x) / 2), temblar((actual.y + destino.y) / 2), destino.x, destino.y)
                actual = destino
            }
            "C" -> {
                val a = Offset(n(), n())
                val b = Offset(n(), n())
                val destino = Offset(temblar(n()), temblar(n()))
                path.cubicTo(temblar(a.x), temblar(a.y), temblar(b.x), temblar(b.y), destino.x, destino.y)
                actual = destino
            }
            "Z" -> {
                path.quadraticTo(temblar((actual.x + inicio.x) / 2), temblar((actual.y + inicio.y) / 2), inicio.x, inicio.y)
                actual = inicio
            }
            "O" -> {
                val x = n()
                val y = n()
                val r = n()
                path.addOval(Rect(temblar(x - r), temblar(y - r), temblar(x + r), temblar(y + r)))
            }
        }
    }
    return path
}

@Composable
fun IconoLapiz(icono: Icono, modifier: Modifier = Modifier, color: Color = lapiz.grafito, tamano: Dp = 24.dp, descripcion: String? = null) {
    Canvas(modifier.size(tamano).semantics { if (descripcion != null) contentDescription = descripcion }) {
        val escala = size.minDimension / 24f
        scale(escala, escala, pivot = Offset.Zero) {
            val trazo = Stroke(width = if (tamano < 20.dp) 1.8f else 1.45f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(cache.getOrPut(icono to 0) { construir(icono, 0) }, color, style = trazo)
        }
    }
}
