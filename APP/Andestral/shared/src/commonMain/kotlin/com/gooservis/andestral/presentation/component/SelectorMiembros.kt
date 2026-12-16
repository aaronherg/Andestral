package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun SelectorMiembros(miembros: List<Miembro>, elegidos: Set<Int>, onCambio: (Set<Int>) -> Unit) {
    var texto by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Todos") }
    val visibles = miembros.filter {
        (tipo == "Todos" || it.agente == (tipo == "Agentes")) && (texto.isBlank() || (it.nombre + " " + it.especialidad).contains(texto.trim(), true))
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AndestralSearchBar(texto, { texto = it })
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Todos", "Agentes", "Personas").forEach { Chip(it, it == tipo, { tipo = it }, lapiz.azul) }
            Chip("Marcar todos", false, { onCambio(elegidos + visibles.map { it.id }) })
            if (elegidos.isNotEmpty()) Chip("Quitar ${elegidos.size}", false, { onCambio(emptySet()) }, icono = Icono.Cerrar)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            visibles.forEach { m ->
                Chip(m.nombre, m.id in elegidos, { onCambio(if (m.id in elegidos) elegidos - m.id else elegidos + m.id) }, lapiz.verde, if (m.agente) Icono.Agente else Icono.Persona)
            }
        }
        if (visibles.isEmpty()) Texto("Nadie coincide con la búsqueda.", color = lapiz.suave)
    }
}
