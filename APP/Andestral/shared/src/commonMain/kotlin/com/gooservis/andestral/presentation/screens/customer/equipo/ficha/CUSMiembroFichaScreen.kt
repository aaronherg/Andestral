package com.gooservis.andestral.presentation.screens.customer.equipo.ficha

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.EstadoPalabra
import com.gooservis.andestral.presentation.component.BotonFlotante
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Dialogo
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.Pestanas
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.screens.customer.equipo.nuevo.CUSMiembroModal
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.sin
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSMiembroFichaScreen(miembroId: Int, onRetroceder: () -> Unit, onLlamar: (Int) -> Unit, onTarea: (Int) -> Unit, viewModel: CUSMiembroFichaViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(miembroId) { viewModel.cargar(miembroId) }
    var editar by remember { mutableStateOf(false) }
    var confirmar by remember { mutableStateOf(false) }
    val m = state.miembro ?: return
    Box(Modifier.fillMaxSize()) {
        Pantalla(m.nombre, "${state.rol?.nombre ?: "Sin rol"} · ${if (m.agente) m.motor else "Persona"}", onRetroceder, Icono.Editar, "Editar", { editar = true }) {
            PortadaMiembro(m, state)
            Pestanas(listOf("Resumen", "Tareas", "Actividad", "Ajustes"), state.pestana, viewModel::pestana)
            when (state.pestana) {
                "Resumen" -> ResumenMiembro(state)
                "Tareas" -> TareasMiembro(state, viewModel::filtrar, onTarea)
                "Actividad" -> ActividadMiembro(state, viewModel::filtrar, onTarea)
                else -> {
                    if (m.agente) Tarjeta(semilla = 803, onClick = { editar = true }) {
                        Titulo("${state.motores.firstOrNull { it.id == m.motorId }?.nombre ?: "Sin motor"} · ${m.motor}", tamano = 18)
                        Texto("Modo: ${m.modo.ifBlank { "sin definir" }}", color = lapiz.suave)
                        Texto("Razonamiento: ${m.esfuerzo.ifBlank { "sin definir" }} · Internet: ${if (m.busquedaWeb) "sí" else "no"}", color = lapiz.suave)
                        if (m.instrucciones.isNotBlank()) Texto(m.instrucciones)
                        Texto("Toca para cambiar", tamano = 13, color = lapiz.azul)
                    }
                    Titulo("Palabra en reuniones", tamano = 18)
                    Pestanas(EstadoPalabra.entries.map { it.texto }, m.palabra.texto) { t -> viewModel.cambiarPalabra(m, EstadoPalabra.entries.first { it.texto == t }) }
                    Button("Quitar del equipo", { confirmar = true }, peligro = true, principal = false, icono = Icono.Basura)
                }
            }
            Spacer(Modifier.height(90.dp))
        }
        BotonFlotante(Icono.Telefono, "Llamar a ${m.nombre}", { onLlamar(m.id) }, Modifier.align(Alignment.BottomEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp))
    }
    if (editar) CUSMiembroModal(m, state.roles, state.motores, viewModel::guardar) { editar = false }
    if (confirmar) Dialogo("¿Quitar a ${m.nombre}?", "Dejará de participar en proyectos, llamadas y reuniones.", "Quitar", {
        confirmar = false
        viewModel.eliminar(m.id, onRetroceder)
    }, { confirmar = false }, peligro = true)
}
