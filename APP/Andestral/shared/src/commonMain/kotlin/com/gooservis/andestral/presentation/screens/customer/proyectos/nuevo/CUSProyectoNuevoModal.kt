package com.gooservis.andestral.presentation.screens.customer.proyectos.nuevo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.Modal
import com.gooservis.andestral.presentation.component.SelectorFecha
import com.gooservis.andestral.presentation.component.SelectorMiembros
import com.gooservis.andestral.presentation.component.TextArea
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun CUSProyectoNuevoModal(miembros: List<Miembro>, onCrear: (String, String, Set<Int>, String, String) -> Unit, onCerrar: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var objetivo by remember { mutableStateOf("") }
    var inicio by remember { mutableStateOf("") }
    var entrega by remember { mutableStateOf("") }
    var elegidos by remember { mutableStateOf(setOf<Int>()) }
    Modal("Nuevo proyecto", onCerrar, "Qué queremos lograr y con quién", ancho = 600.dp) {
        Input(nombre, { nombre = it }, "Nombre del proyecto")
        TextArea(objetivo, { objetivo = it }, "Objetivo", minHeight = 80)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SelectorFecha(inicio, "Empieza", { inicio = it }, Modifier.weight(1f))
            SelectorFecha(entrega, "Entrega", { entrega = it }, Modifier.weight(1f))
        }
        Texto("Integrantes", color = lapiz.suave)
        SelectorMiembros(miembros, elegidos) { elegidos = it }
        Button("Crear proyecto", {
            onCrear(nombre, objetivo, elegidos, inicio, entrega)
            onCerrar()
        }, enabled = nombre.isNotBlank() && elegidos.isNotEmpty())
    }
}
