package com.gooservis.andestral.presentation.screens.customer.proyectos.detalle

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.EstadoTarea
import com.gooservis.andestral.data.repository.customer.proyectos.Prioridad
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Chip
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Punto
import com.gooservis.andestral.presentation.component.TarjetaTarea
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.Vacio
import com.gooservis.andestral.presentation.component.colorEstado
import com.gooservis.andestral.presentation.component.fecha
import com.gooservis.andestral.presentation.component.fechaDe
import com.gooservis.andestral.presentation.screens.customer.proyectos.detalle.nuevatarea.CUSNuevaTareaModal
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun Tablero(state: CUSProyectoDetalleUiState, proyecto: Proyecto, viewModel: CUSProyectoDetalleViewModel, onTarea: (Int) -> Unit) {
    var nueva by remember { mutableStateOf(false) }
    val equipo = state.miembros.filter { it.id in proyecto.integrantes }
    val filtro = state.filtroLista
    val prioridades = Prioridad.entries.map { "Prioridad ${it.texto.lowercase()}" }
    val visibles = state.tareas.filter {
        filtro.texto(it.titulo, it.descripcion) && filtro.persona(it.responsables) &&
            filtro.elige(prioridades, "Prioridad ${it.prioridad.texto.lowercase()}") &&
            ((filtro.desde.isBlank() && filtro.hasta.isBlank()) || (it.inicio.isNotBlank() && filtro.fecha(fechaDe(it.inicio))))
    }
    if (nueva) CUSNuevaTareaModal(equipo, viewModel::nuevaTarea) { nueva = false }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val amplio = maxWidth >= 820.dp
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BarraFiltros(filtro, viewModel::filtrar, listOf("Prioridad" to prioridades), equipo.map { it.id to it.nombre }, fechas = true)
            Button("Nueva tarea", { nueva = true }, icono = Icono.Mas)
            if (amplio) Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                EstadoTarea.entries.forEach { estado ->
                    val lista = visibles.filter { it.estado == estado }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Punto(colorEstado(estado))
                            Spacer(Modifier.width(8.dp))
                            Titulo(estado.texto, tamano = 16)
                            Spacer(Modifier.width(6.dp))
                            Texto("${lista.size}", color = lapiz.suave)
                        }
                        lista.forEach { t -> TarjetaTarea(t, state.miembros, { onTarea(t.id) }, { viewModel.mover(t, it) }) }
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EstadoTarea.entries.forEach { e -> Chip("${e.texto} ${visibles.count { it.estado == e }}", e == state.filtro, { viewModel.filtro(e) }, colorEstado(e)) }
                }
                val lista = visibles.filter { it.estado == state.filtro }
                if (lista.isEmpty()) Vacio("Nada ${state.filtro.texto.lowercase()}", "Agrega una tarea o pídela en la conversación.", Icono.Bandera)
                lista.forEach { t -> TarjetaTarea(t, state.miembros, { onTarea(t.id) }, { viewModel.mover(t, it) }) }
            }
        }
    }
}
