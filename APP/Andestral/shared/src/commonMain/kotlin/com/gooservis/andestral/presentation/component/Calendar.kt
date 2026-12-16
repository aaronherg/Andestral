package com.gooservis.andestral.presentation.component

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

private val Meses = listOf("Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre")

fun hoy(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

fun fechaCorta(fecha: LocalDate): String {
    val base = "${fecha.day} ${Meses[fecha.month.ordinal].take(3).lowercase()}"
    return if (fecha.year == hoy().year) base else "$base ${fecha.year}"
}

fun leerFecha(texto: String): LocalDate? {
    if (texto == "Hoy") return hoy()
    if (texto == "Mañana") return hoy().plus(1, DateTimeUnit.DAY)
    val partes = texto.split(" ")
    val dia = partes.getOrNull(0)?.toIntOrNull() ?: return null
    val mes = Meses.indexOfFirst { it.take(3).equals(partes.getOrNull(1), true) }
    if (mes < 0) return null
    return runCatching { LocalDate(partes.getOrNull(2)?.toIntOrNull() ?: hoy().year, mes + 1, dia) }.getOrNull()
}

@Composable
fun CampoSelector(valor: String, etiqueta: String, icono: Icono, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier.boceto(color = lapiz.suave.copy(alpha = 0.7f), radio = 12.dp, relleno = lapiz.hoja, semilla = etiqueta.hashCode()).clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconoLapiz(icono, color = lapiz.suave, tamano = 22.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Texto(etiqueta, tamano = 12, color = lapiz.suave, lineas = 1)
            Texto(valor.ifBlank { "Elegir" }, tamano = 16, color = if (valor.isBlank()) lapiz.suave else lapiz.grafito, lineas = 1)
        }
    }
}

@Composable
fun SelectorFecha(valor: String, etiqueta: String, onCambio: (String) -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    var abierto by remember { mutableStateOf(false) }
    CampoSelector(valor, etiqueta, Icono.Calendario, modifier) { abierto = true }
    if (abierto) CalendarioModal(etiqueta, leerFecha(valor), { onCambio(it?.let(::fechaCorta).orEmpty()); abierto = false }) { abierto = false }
}

@Composable
fun CalendarioModal(titulo: String, elegida: LocalDate?, onElegir: (LocalDate?) -> Unit, onCerrar: () -> Unit) {
    val actual = hoy()
    var mes by remember { mutableStateOf((elegida ?: actual).let { LocalDate(it.year, it.month.ordinal + 1, 1) }) }
    var vista by remember { mutableStateOf(VistaCalendario.Dias) }
    var desde by remember { mutableStateOf(mes.year - mes.year % 12) }
    fun mover(sentido: Int) {
        when (vista) {
            VistaCalendario.Dias -> mes = mes.plus(sentido, DateTimeUnit.MONTH)
            VistaCalendario.Meses -> mes = mes.plus(sentido, DateTimeUnit.YEAR)
            VistaCalendario.Anios -> desde += sentido * 12
        }
    }
    Modal(titulo, onCerrar, ancho = 420.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoLapiz(Icono.Atras, Modifier.clickable { mover(-1) }.padding(8.dp), tamano = 24.dp, descripcion = "Anterior")
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                if (vista == VistaCalendario.Anios) Titulo("$desde – ${desde + 11}", tamano = 19)
                else {
                    Chip(Meses[mes.month.ordinal], vista == VistaCalendario.Meses, { vista = if (vista == VistaCalendario.Meses) VistaCalendario.Dias else VistaCalendario.Meses }, lapiz.azul, Icono.Abajo)
                    Chip("${mes.year}", false, {
                        desde = mes.year - mes.year % 12
                        vista = VistaCalendario.Anios
                    }, lapiz.azul, Icono.Abajo)
                }
            }
            IconoLapiz(Icono.Adelante, Modifier.clickable { mover(1) }.padding(8.dp), tamano = 24.dp, descripcion = "Siguiente")
        }
        if (vista == VistaCalendario.Meses) RejillaCalendario(Meses.map { it.take(3) }, mes.month.ordinal) {
            mes = LocalDate(mes.year, it + 1, 1)
            vista = VistaCalendario.Dias
        }
        if (vista == VistaCalendario.Anios) RejillaCalendario(List(12) { "${desde + it}" }, mes.year - desde) {
            mes = LocalDate(desde + it, mes.month.ordinal + 1, 1)
            vista = VistaCalendario.Meses
        }
        if (vista == VistaCalendario.Dias) {
        Row {
            listOf("Lu", "Ma", "Mi", "Ju", "Vi", "Sá", "Do").forEach { Texto(it, Modifier.weight(1f), tamano = 13, color = lapiz.suave, alineacion = TextAlign.Center) }
        }
        val vacios = mes.dayOfWeek.ordinal
        val dias = mes.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY).day
        (List(vacios) { 0 } + (1..dias)).chunked(7).forEach { semana ->
            Row {
                repeat(7) { i ->
                    val dia = semana.getOrNull(i) ?: 0
                    Box(Modifier.weight(1f).height(42.dp), contentAlignment = Alignment.Center) {
                        if (dia > 0) {
                            val fecha = LocalDate(mes.year, mes.month.ordinal + 1, dia)
                            val marcada = fecha == elegida
                            val marco = when {
                                marcada -> Modifier.boceto(radio = 20.dp, rayado = lapiz.verde.copy(alpha = 0.55f), color = lapiz.verde, grosor = 2.dp, semilla = dia)
                                fecha == actual -> Modifier.boceto(radio = 20.dp, color = lapiz.azul, grosor = 1.8.dp, semilla = dia)
                                else -> Modifier
                            }
                            Box(Modifier.size(38.dp).then(marco).clickable { onElegir(fecha) }, contentAlignment = Alignment.Center) {
                                Texto("$dia", tamano = 16, color = if (fecha < actual && !marcada) lapiz.suave else lapiz.grafito)
                            }
                        }
                    }
                }
            }
        }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("Hoy", false, { onElegir(actual) })
            Chip("Mañana", false, { onElegir(actual.plus(1, DateTimeUnit.DAY)) })
            Chip("En una semana", false, { onElegir(actual.plus(7, DateTimeUnit.DAY)) })
            Chip("Sin fecha", false, { onElegir(null) })
        }
    }
}

private enum class VistaCalendario { Dias, Meses, Anios }

@Composable
private fun RejillaCalendario(opciones: List<String>, elegida: Int, onElegir: (Int) -> Unit) {
    opciones.indices.chunked(3).forEach { fila ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            fila.forEach { i ->
                val marcada = i == elegida
                Box(
                    Modifier.weight(1f).height(52.dp)
                        .boceto(color = if (marcada) lapiz.verde else lapiz.tenue, radio = 14.dp, rayado = if (marcada) lapiz.verde.copy(alpha = 0.4f) else Color.Transparent, grosor = if (marcada) 2.dp else 1.2.dp, semilla = i + 370)
                        .clickable { onElegir(i) },
                    contentAlignment = Alignment.Center
                ) { Titulo(opciones[i], tamano = 16) }
            }
        }
    }
}
