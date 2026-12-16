package com.gooservis.andestral.presentation.screens.customer.proyectos.detalle.nuevatarea

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.proyectos.Paso
import com.gooservis.andestral.data.repository.customer.proyectos.Prioridad
import com.gooservis.andestral.data.repository.customer.proyectos.Tarea
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Chip
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.Modal
import com.gooservis.andestral.presentation.component.SelectorFecha
import com.gooservis.andestral.presentation.component.SelectorMiembros
import com.gooservis.andestral.presentation.component.TextArea
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.colorPrioridad
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun CUSNuevaTareaModal(equipo: List<Miembro>, onCrear: (Tarea) -> Unit, onCerrar: () -> Unit) {
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var inicio by remember { mutableStateOf("") }
    var prioridad by remember { mutableStateOf(Prioridad.Media) }
    var responsables by remember { mutableStateOf(setOf<Int>()) }
    var pasos by remember { mutableStateOf("") }
    Modal("Nueva tarea", onCerrar, "Qué hay que hacer y quién responde", ancho = 600.dp) {
        Input(titulo, { titulo = it }, "Título")
        TextArea(descripcion, { descripcion = it }, "Detalle", minHeight = 70)
        Texto("Responsables", color = lapiz.suave)
        SelectorMiembros(equipo, responsables) { responsables = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Prioridad.entries.forEach { Chip(it.texto, it == prioridad, { prioridad = it }, colorPrioridad(it), Icono.Bandera) }
        }
        SelectorFecha(inicio, "Inicio", { inicio = it })
        TextArea(pasos, { pasos = it }, "Pasos, uno por línea (opcional)", minHeight = 70)
        Button("Crear tarea", {
            onCrear(
                Tarea(
                    0, 0, titulo.trim(), descripcion.trim(), prioridad = prioridad, responsables = responsables.toList(), inicio = inicio,
                    pasos = pasos.lines().filter { it.isNotBlank() }.map { Paso(it.trim()) }
                )
            )
            onCerrar()
        }, enabled = titulo.isNotBlank() && responsables.isNotEmpty())
    }
}
