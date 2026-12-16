package com.gooservis.andestral.presentation.screens.customer.estaciones.configurar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.data.repository.customer.trabajo.Computadora
import com.gooservis.andestral.data.repository.customer.trabajo.EspacioTrabajo
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Chip
import com.gooservis.andestral.presentation.component.Dialogo
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.Modal
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun CUSEstacionModal(
    estacion: Computadora,
    proyectos: List<Proyecto>,
    espacios: List<EspacioTrabajo>,
    onGuardar: (String, Set<Int>) -> Unit,
    onQuitar: () -> Unit,
    onCerrar: () -> Unit
) {
    var nombre by remember { mutableStateOf(estacion.nombre) }
    var marcados by remember { mutableStateOf(espacios.filter { it.computadoraId == estacion.id }.map { it.proyectoId }.toSet()) }
    var confirmar by remember { mutableStateOf(false) }
    if (confirmar) Dialogo("¿Desvincular ${estacion.nombre}?", "Los proyectos y motores que la usan quedarán sin lugar de trabajo.", "Desvincular", {
        onQuitar()
        onCerrar()
    }, { confirmar = false }, peligro = true)
    Modal("Configurar estación", onCerrar, "${estacion.sistema} · ${estacion.motores.joinToString()}", ancho = 600.dp) {
        Input(nombre, { nombre = it }, "Nombre del equipo")
        Texto("Proyectos que se trabajan aquí", color = lapiz.suave)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            proyectos.forEach { p ->
                Chip(p.nombre, p.id in marcados, { marcados = if (p.id in marcados) marcados - p.id else marcados + p.id }, lapiz.verde, Icono.Proyecto)
            }
        }
        Texto("El programa de escritorio instalado en el equipo define la carpeta de cada proyecto que marques.", tamano = 13, color = lapiz.suave)
        Button("Guardar cambios", {
            onGuardar(nombre.trim(), marcados)
            onCerrar()
        }, enabled = nombre.isNotBlank())
        Button("Desvincular equipo", { confirmar = true }, peligro = true, principal = false)
    }
}
