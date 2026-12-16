package com.gooservis.andestral.presentation.screens.customer.comunicacion.sala

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.Mensaje
import com.gooservis.andestral.presentation.component.BotonRedondo
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun ControlesSala(state: CUSReunionSalaUiState, viewModel: CUSReunionSalaViewModel, onTerminar: () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            val tam = 52.dp
            BotonRedondo(if (state.micro) Icono.Microfono else Icono.Silencio, viewModel::micro, "Mi voz", activo = !state.micro, tamano = tam)
            BotonRedondo(Icono.Silencio, viewModel::callarTodos, if (state.todosCallados) "Reanudar" else "Callar todos", color = lapiz.rojo, activo = state.todosCallados, tamano = tam)
            BotonRedondo(Icono.Mano, viewModel::turnos, "Por turnos", color = lapiz.naranja, activo = state.porTurnos, tamano = tam)
            BotonRedondo(Icono.Reloj, viewModel::ronda, "Ronda", color = lapiz.azul, tamano = tam)
            BotonRedondo(Icono.Mensaje, { viewModel.panel("Chat") }, "Chat", activo = state.panel == "Chat", tamano = tam)
            BotonRedondo(Icono.Equipo, { viewModel.panel("Personas") }, "Personas", activo = state.panel == "Personas", tamano = tam)
            BotonRedondo(Icono.Check, { viewModel.panel("Acuerdos") }, "Acuerdos", color = lapiz.verde, activo = state.panel == "Acuerdos", tamano = tam)
            BotonRedondo(Icono.Colgar, onTerminar, "Terminar", color = lapiz.rojo, activo = true, tamano = tam)
        }
    }
}
