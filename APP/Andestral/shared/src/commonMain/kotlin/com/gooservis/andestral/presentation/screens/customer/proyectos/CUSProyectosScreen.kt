package com.gooservis.andestral.presentation.screens.customer.proyectos

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.Avatares
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.SkeletonLista
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.Vacio
import com.gooservis.andestral.presentation.component.colorAvance
import com.gooservis.andestral.presentation.screens.customer.proyectos.nuevo.CUSProyectoNuevoModal
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSProyectosScreen(onProyecto: (Int) -> Unit, viewModel: CUSProyectosViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val filtro by viewModel.filtro.collectAsState()
    var nuevo by remember { mutableStateOf(false) }
    Pantalla("Proyectos", "Cada uno con su equipo, tareas y conversación", accion = Icono.Mas, accionTexto = "Nuevo", onAccion = { nuevo = true }) {
        if (state.cargando) {
            SkeletonLista(3)
            return@Pantalla
        }
        val avances = listOf("Sin empezar", "En marcha", "Terminados")
        BarraFiltros(filtro, viewModel::filtrar, listOf("Avance" to avances), state.miembros.map { it.id to it.nombre })
        val visibles = state.proyectos.filter {
            filtro.texto(it.proyecto.nombre, it.proyecto.objetivo) && filtro.persona(it.proyecto.integrantes) &&
                filtro.elige(avances, if (it.avance >= 1f) avances[2] else if (it.avance <= 0f) avances[0] else avances[1])
        }
        if (visibles.isEmpty()) Vacio("Sin proyectos", "Nada coincide con los filtros.", Icono.Proyecto)
        Rejilla(visibles, 340.dp) { r ->
            Tarjeta(semilla = r.proyecto.id, onClick = { onProyecto(r.proyecto.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnilloProgreso(r.avance, tamano = 84.dp, color = colorAvance(r.avance))
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Titulo(r.proyecto.nombre, tamano = 20)
                        Texto(r.proyecto.objetivo, tamano = 14, color = lapiz.suave, lineas = 2)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatares(r.integrantes)
                    Spacer(Modifier.weight(1f))
                    Texto("${r.hechas}/${r.total} tareas · ${r.proyecto.entrega}", tamano = 13, color = lapiz.suave)
                }
            }
        }
    }
    if (nuevo) CUSProyectoNuevoModal(state.miembros, { n, o, i, desde, hasta -> viewModel.crear(n, o, i, desde, hasta, onProyecto) }) { nuevo = false }
}
