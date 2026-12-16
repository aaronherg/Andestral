package com.gooservis.andestral.presentation.screens.customer.equipo.nuevo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.EstadoPalabra
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.equipo.Rol
import com.gooservis.andestral.data.repository.customer.motores.Motor
import com.gooservis.andestral.presentation.component.Ajuste
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Chip
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.Marca
import com.gooservis.andestral.presentation.component.Modal
import com.gooservis.andestral.presentation.component.Pestanas
import com.gooservis.andestral.presentation.component.Select
import com.gooservis.andestral.presentation.component.TextArea
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun CUSMiembroModal(miembro: Miembro?, roles: List<Rol>, motores: List<Motor>, onGuardar: (Miembro) -> Unit, onCerrar: () -> Unit) {
    val base = miembro ?: Miembro(0, "", true, 0)
    var tipo by remember { mutableStateOf(if (base.agente) "Agente" else "Persona") }
    var nombre by remember { mutableStateOf(base.nombre) }
    var rol by remember { mutableStateOf(if (base.rolId > 0) base.rolId.toString() else "") }
    var especialidad by remember { mutableStateOf(base.especialidad) }
    var motorId by remember { mutableStateOf(base.motorId) }
    var modelo by remember { mutableStateOf(base.motor) }
    var modo by remember { mutableStateOf(base.modo) }
    var esfuerzo by remember { mutableStateOf(base.esfuerzo) }
    var instrucciones by remember { mutableStateOf(base.instrucciones) }
    var web by remember { mutableStateOf(base.busquedaWeb) }
    var limite by remember { mutableStateOf(base.limiteTarea) }
    var palabra by remember { mutableStateOf(base.palabra) }
    var voz by remember { mutableStateOf(base.voz) }
    val agente = tipo == "Agente"
    val motor = motores.firstOrNull { it.id == motorId }
    val completo = nombre.isNotBlank() && rol.isNotBlank() && (!agente || (motor != null && modelo in motor.habilitados && modo.isNotBlank() && esfuerzo.isNotBlank()))
    Modal(if (miembro == null) "Agregar al equipo" else "Editar a ${miembro.nombre}", onCerrar, "Un agente o una persona", ancho = 620.dp) {
        Pestanas(listOf("Agente", "Persona"), tipo) { tipo = it }
        Input(nombre, { nombre = it }, "Nombre")
        Select(rol, { rol = it }, "Rol", roles.map { it.id.toString() to it.nombre })
        Input(especialidad, { especialidad = it }, "Especialidad")
        if (agente) {
            SelectorVoz(base.id, nombre, voz) { voz = it }
            Titulo("Motor", tamano = 17)
            val disponibles = motores.filter { it.conectado }
            if (disponibles.isEmpty()) Texto("No hay motores conectados. Configúralos en el menú Motores.", color = lapiz.rojo)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                disponibles.forEach { m ->
                    Chip(m.nombre, m.id == motorId, {
                        if (motorId != m.id) {
                            motorId = m.id
                            modelo = ""
                            modo = ""
                            esfuerzo = ""
                        }
                    }, lapiz.verde, Icono.Chispa)
                }
            }
            if (motor != null) {
                Select(modelo, { modelo = it }, "Modelo", motor.modelos.filter { it in motor.habilitados }.map { it to it })
                Texto("Modo de trabajo", color = lapiz.suave)
                motor.modos.forEach { opcion ->
                    Row(Modifier.fillMaxWidth().clickable { modo = opcion.nombre }, verticalAlignment = Alignment.CenterVertically) {
                        Marca(modo == opcion.nombre, { modo = opcion.nombre })
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Texto(opcion.nombre, tamano = 16)
                            Texto(opcion.detalle, tamano = 13, color = lapiz.suave)
                        }
                    }
                }
                Texto("Nivel de razonamiento", color = lapiz.suave)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    motor.esfuerzos.forEach { Chip(it, it == esfuerzo, { esfuerzo = it }, lapiz.azul) }
                }
                TextArea(instrucciones, { instrucciones = it }, "Instrucciones: cómo debe trabajar y qué debe evitar", minHeight = 90)
                Ajuste("Buscar en internet", "Puede consultar la web mientras trabaja.", web) { web = it }
                Input(limite, { limite = it }, "Límite de gasto por tarea en US$ (opcional)", type = "Number")
            }
        }
        Texto("Palabra en reuniones", color = lapiz.suave)
        Pestanas(EstadoPalabra.entries.map { it.texto }, palabra.texto) { t -> palabra = EstadoPalabra.entries.first { it.texto == t } }
        Button("Guardar", {
            onGuardar(
                base.copy(
                    nombre = nombre.trim(), agente = agente, rolId = rol.toInt(), especialidad = especialidad.trim(), palabra = palabra,
                    motorId = if (agente) motorId else "", motor = if (agente) modelo else "", modo = if (agente) modo else "",
                    esfuerzo = if (agente) esfuerzo else "", instrucciones = if (agente) instrucciones.trim() else "",
                    busquedaWeb = agente && web, limiteTarea = if (agente) limite else "",
                    voz = if (agente) voz else ""
                )
            )
            onCerrar()
        }, enabled = completo)
    }
}
