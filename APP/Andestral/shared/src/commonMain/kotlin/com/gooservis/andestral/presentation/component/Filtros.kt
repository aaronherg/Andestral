package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.ui.theme.lapiz
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

private val Semana = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

fun fechaDe(texto: String, pasado: Boolean = true): LocalDate {
    val actual = hoy()
    if (texto.startsWith("Ayer")) return actual.minus(1, DateTimeUnit.DAY)
    if (texto.startsWith("Mañana")) return actual.plus(1, DateTimeUnit.DAY)
    val dia = Semana.indexOfFirst { texto.startsWith(it) }
    if (dia >= 0) {
        val atras = pasado || texto.contains("pasado")
        val salto = if (atras) (actual.dayOfWeek.ordinal - dia + 7) % 7 else (dia - actual.dayOfWeek.ordinal + 7) % 7
        val dias = if (salto == 0) 7 else salto
        return if (atras) actual.minus(dias, DateTimeUnit.DAY) else actual.plus(dias, DateTimeUnit.DAY)
    }
    return leerFecha(texto) ?: actual
}

fun Filtro.fecha(valor: LocalDate): Boolean {
    val inicio = leerFecha(desde)
    val fin = leerFecha(hasta)
    return (inicio == null || valor >= inicio) && (fin == null || valor <= fin)
}

@Composable
fun BarraFiltros(
    filtro: Filtro,
    onFiltro: (Filtro) -> Unit,
    grupos: List<Pair<String, List<String>>> = emptyList(),
    personas: List<Pair<Int, String>> = emptyList(),
    fechas: Boolean = false
) {
    var abierto by remember { mutableStateOf(false) }
    val activos = buildList<Pair<String, () -> Unit>> {
        if (filtro.desde.isNotBlank()) add("Desde ${filtro.desde}" to { onFiltro(filtro.copy(desde = "")) })
        if (filtro.hasta.isNotBlank()) add("Hasta ${filtro.hasta}" to { onFiltro(filtro.copy(hasta = "")) })
        personas.filter { it.first in filtro.personas }.forEach { (id, nombre) -> add(nombre to { onFiltro(filtro.copy(personas = filtro.personas - id)) }) }
        filtro.opciones.forEach { o -> add(o to { onFiltro(filtro.copy(opciones = filtro.opciones - o)) }) }
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AndestralSearchBar(filtro.busqueda, { onFiltro(filtro.copy(busqueda = it)) }, Modifier.weight(1f))
            if (fechas || grupos.isNotEmpty() || personas.isNotEmpty()) {
                Chip(if (activos.isEmpty()) "Filtros" else "Filtros · ${activos.size}", activos.isNotEmpty(), { abierto = true }, lapiz.azul, Icono.Ajustes)
            }
        }
        if (activos.isNotEmpty()) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            activos.forEach { (texto, quitar) -> Chip(texto, true, quitar, lapiz.azul, Icono.Cerrar) }
            Chip("Limpiar todo", false, { onFiltro(Filtro(busqueda = filtro.busqueda)) })
        }
    }
    if (abierto) Modal("Filtros", { abierto = false }, ancho = 600.dp) {
        if (fechas) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SelectorFecha(filtro.desde, "Fecha desde", { onFiltro(filtro.copy(desde = it)) }, Modifier.weight(1f))
            SelectorFecha(filtro.hasta, "Fecha hasta", { onFiltro(filtro.copy(hasta = it)) }, Modifier.weight(1f))
        }
        grupos.forEach { (titulo, opciones) ->
            Texto(titulo, color = lapiz.suave)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                opciones.forEach { o -> Chip(o, o in filtro.opciones, { onFiltro(filtro.copy(opciones = if (o in filtro.opciones) filtro.opciones - o else filtro.opciones + o)) }, lapiz.verde) }
            }
        }
        if (personas.isNotEmpty()) {
            Texto("Quién", color = lapiz.suave)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                personas.forEach { (id, nombre) -> Chip(nombre, id in filtro.personas, { onFiltro(filtro.copy(personas = if (id in filtro.personas) filtro.personas - id else filtro.personas + id)) }, lapiz.verde) }
            }
        }
        Button("Ver resultados", { abierto = false })
        Button("Limpiar filtros", { onFiltro(Filtro(busqueda = filtro.busqueda)) }, principal = false)
    }
}
