package com.gooservis.andestral.presentation.screens.customer.proyectos.detalle

import com.gooservis.andestral.presentation.component.Ajuste
import com.gooservis.andestral.data.repository.customer.proyectos.LIDER
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.EstadoTarea
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.Avatares
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.Fila
import com.gooservis.andestral.presentation.component.LineaBitacora
import com.gooservis.andestral.presentation.component.Marca
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.Pestanas
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Vacio
import com.gooservis.andestral.presentation.component.colorAvance
import com.gooservis.andestral.presentation.component.fecha
import com.gooservis.andestral.presentation.component.fechaDe
import com.gooservis.andestral.presentation.screens.customer.proyectos.detalle.trabajo.TrabajoProyecto
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSProyectoDetalleScreen(proyectoId: Int, onRetroceder: () -> Unit, onTarea: (Int) -> Unit, onEstaciones: () -> Unit, viewModel: CUSProyectoDetalleViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(proyectoId) { viewModel.cargar(proyectoId) }
    val p = state.proyecto ?: return
    val avance = if (state.tareas.isEmpty()) 0f else state.tareas.sumOf { it.avance.toDouble() }.toFloat() / state.tareas.size
    Pantalla(p.nombre, "${p.inicio} → ${p.entrega}", onRetroceder) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnilloProgreso(avance, tamano = 92.dp, color = colorAvance(avance))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Texto(p.objetivo, color = lapiz.suave)
                Spacer(Modifier.height(8.dp))
                Avatares(state.miembros.filter { it.id in p.integrantes }, 8)
            }
        }
        Ajuste("El equipo trabaja solo", "El Project Manager reparte y los demás avanzan sin esperarte. Consume tu plan o tu API.", p.autonomo, viewModel::autonomo)
        Pestanas(listOf("Tablero", "Conversación", "Trabajo", "Equipo", "Bitácora"), state.pestana, viewModel::pestana)
        when (state.pestana) {
            "Tablero" -> Tablero(state, p, viewModel, onTarea)
            "Conversación" -> ConversacionProyecto(state, p, state.filtroLista, viewModel::filtrar, viewModel::enviar, onTarea)
            "Trabajo" -> TrabajoProyecto(p.id, onTarea, onEstaciones)
            "Equipo" -> {
                Texto("Toca para sumar o quitar del proyecto.", color = lapiz.suave)
                val filtro = state.filtroLista
                val pertenencia = listOf("En el proyecto", "Fuera del proyecto")
                val tipos = listOf("Agentes", "Personas")
                BarraFiltros(filtro, viewModel::filtrar, listOf("Participación" to pertenencia, "Tipo" to tipos))
                Rejilla(state.miembros.filter { filtro.texto(it.nombre, it.especialidad, it.motor) && filtro.elige(pertenencia, if (it.id in p.integrantes) pertenencia[0] else pertenencia[1]) && filtro.elige(tipos, if (it.agente) tipos[0] else tipos[1]) }, 280.dp) { m ->
                    val dentro = m.id in p.integrantes
                    Fila(
                        m.nombre, "${m.especialidad}\n${state.tareas.count { m.id in it.responsables && it.estado != EstadoTarea.Hecha }} tareas abiertas",
                        semilla = m.id, color = if (dentro) lapiz.verde else lapiz.grafito,
                        avatar = { Avatar(m.nombre, m.agente, activo = m.conectado) },
                        onClick = { viewModel.alternarIntegrante(m.id) },
                        final = { Marca(dentro, { viewModel.alternarIntegrante(m.id) }) }
                    )
                }
            }
            else -> {
                val filtro = state.filtroLista
                val tipos = listOf("Intervenciones", "Cambios")
                val titulos = state.tareas.map { it.titulo }
                BarraFiltros(filtro, viewModel::filtrar, listOf("Tipo" to tipos, "Tarea" to titulos), listOf(LIDER to "Tú") + state.miembros.filter { it.id in p.integrantes }.map { it.id to it.nombre }, fechas = true)
                val entradas = state.tareas.flatMap { t -> t.notas.map { t to it } }.asReversed().filter { (t, n) ->
                    filtro.texto(n.texto, t.titulo) && filtro.persona(n.autorId) && filtro.elige(tipos, if (n.cambio) tipos[1] else tipos[0]) &&
                        filtro.elige(titulos, t.titulo) && filtro.fecha(fechaDe(n.cuando))
                }
                if (entradas.isEmpty()) Vacio("Sin movimientos", "Nada coincide con los filtros.")
                entradas.forEach { (tarea, nota) ->
                    LineaBitacora(state.miembros.firstOrNull { it.id == nota.autorId }, nota, tarea.titulo) { onTarea(tarea.id) }
                }
            }
        }
    }
}
