package com.gooservis.andestral.presentation.screens.customer.comunicacion.sala

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.Mensaje
import com.gooservis.andestral.presentation.component.AndestralSearchBar
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.BotonRedondo
import com.gooservis.andestral.presentation.component.BurbujaFrase
import com.gooservis.andestral.presentation.component.Chip
import com.gooservis.andestral.presentation.component.Fila
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.IconoLapiz
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.LineaALapiz
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.boceto
import com.gooservis.andestral.presentation.component.papel
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun PanelSala(state: CUSReunionSalaUiState, viewModel: CUSReunionSalaViewModel, modifier: Modifier) {
    val panel = state.panel ?: return
    var texto by remember(panel) { mutableStateOf("") }
    var busqueda by remember(panel) { mutableStateOf("") }
    Column(modifier.boceto(radio = 18.dp, relleno = lapiz.papel, semilla = 920).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Titulo(panel, Modifier.weight(1f), tamano = 18)
            IconoLapiz(Icono.Cerrar, Modifier.clickable { viewModel.panel(null) }.padding(4.dp), color = lapiz.suave, tamano = 16.dp, descripcion = "Cerrar panel")
        }
        LineaALapiz()
        AndestralSearchBar(busqueda, { busqueda = it })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (panel) {
                "Chat" -> {
                    if (state.intervenciones.isEmpty()) Texto("Lo que se diga aparecerá aquí.", color = lapiz.suave)
                    state.intervenciones.filter { (it.autor + " " + it.texto).contains(busqueda.trim(), true) }.forEach { BurbujaFrase(it.autor, it.texto, it.delAgente) }
                }
                "Personas" -> {
                    state.participantes.filter { it.miembro.nombre.contains(busqueda.trim(), true) }.forEach { p ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(p.miembro.nombre, p.miembro.agente, tamano = 34.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Texto(p.miembro.nombre)
                                Texto(if (p.silenciado) "En silencio" else p.miembro.palabra.texto, tamano = 12, color = lapiz.suave)
                            }
                            IconoLapiz(Icono.Mensaje, Modifier.clickable { viewModel.darPalabra(p.miembro.id) }.padding(6.dp), tamano = 18.dp, descripcion = "Dar la palabra")
                            IconoLapiz(if (p.silenciado) Icono.Silencio else Icono.Microfono, Modifier.clickable { viewModel.silenciar(p.miembro.id) }.padding(6.dp), color = if (p.silenciado) lapiz.rojo else lapiz.grafito, tamano = 18.dp, descripcion = "Silenciar")
                        }
                    }
                    if (state.disponibles.isNotEmpty()) {
                        Titulo("Invitar", tamano = 15)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.disponibles.filter { it.nombre.contains(busqueda.trim(), true) }.forEach { m -> Chip(m.nombre, false, { viewModel.invitar(m) }, icono = Icono.Mas) }
                        }
                    }
                }
                else -> {
                    if (state.acuerdos.isEmpty()) Texto("Anota un acuerdo o encarga un tema desde un cuadro.", color = lapiz.suave)
                    state.acuerdos.filter { it.contains(busqueda.trim(), true) }.forEach { Fila(it, icono = Icono.Check) }
                }
            }
        }
        if (panel != "Personas") Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Input(texto, { texto = it }, if (panel == "Chat") "Escribe o nombra a un agente…" else "Nuevo acuerdo…", modifier = Modifier.weight(1f))
            BotonRedondo(Icono.Enviar, {
                if (panel == "Chat") viewModel.enviar(texto) else viewModel.anotar(texto)
                texto = ""
            }, tamano = 46.dp)
        }
    }
}
