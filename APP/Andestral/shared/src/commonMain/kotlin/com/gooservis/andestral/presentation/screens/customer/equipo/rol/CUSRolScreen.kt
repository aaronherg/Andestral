package com.gooservis.andestral.presentation.screens.customer.equipo.rol

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.gooservis.andestral.data.repository.customer.equipo.CatalogoAcciones
import com.gooservis.andestral.data.repository.customer.equipo.Nivel
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.Chip
import com.gooservis.andestral.presentation.component.Dona
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.Porcion
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.Vacio
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSRolScreen(rolId: Int, onRetroceder: () -> Unit, viewModel: CUSRolViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(rolId) { viewModel.cargar(rolId) }
    LaunchedEffect(state.guardado) { if (state.guardado) onRetroceder() }
    val rol = state.rol
    val todas = CatalogoAcciones.flatMap { it.acciones }
    var filtro by remember { mutableStateOf(Filtro()) }
    val niveles = Nivel.entries.map { it.texto }
    val areas = CatalogoAcciones.map { it.nombre }
    Pantalla(if (rolId == 0) "Nuevo rol" else rol.nombre, "Toca una acción para cambiar su nivel", onRetroceder, Icono.Guardar, "Guardar", viewModel::guardar) {
        Input(rol.nombre, { v -> viewModel.cambiar { it.copy(nombre = v) } }, "Nombre del rol")
        Input(rol.descripcion, { v -> viewModel.cambiar { it.copy(descripcion = v) } }, "Descripción")
        Tarjeta(semilla = 801) {
            Dona(
                listOf(
                    Porcion("Puede", todas.count { rol.nivel(it) == Nivel.Libre }, lapiz.verde),
                    Porcion("Pide permiso", todas.count { rol.nivel(it) == Nivel.Permiso }, lapiz.naranja),
                    Porcion("No puede", todas.count { rol.nivel(it) == Nivel.No }, lapiz.tenue)
                ),
                detalle = "acciones"
            )
        }
        BarraFiltros(filtro, { filtro = it }, listOf("Nivel" to niveles, "Área" to areas))
        val visibles = CatalogoAcciones.filter { filtro.elige(areas, it.nombre) }
            .map { g -> g to g.acciones.filter { filtro.texto(it) && filtro.elige(niveles, rol.nivel(it).texto) } }
            .filter { it.second.isNotEmpty() }
        if (visibles.isEmpty()) Vacio("Sin acciones", "Nada coincide con los filtros.", Icono.Llave)
        Rejilla(visibles, 340.dp) { (grupo, acciones) ->
            val concedidas = grupo.acciones.count { rol.nivel(it) != Nivel.No }
            Tarjeta(semilla = grupo.nombre.hashCode()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnilloProgreso(concedidas.toFloat() / grupo.acciones.size, tamano = 48.dp, color = lapiz.azul, texto = "$concedidas")
                    Spacer(Modifier.width(12.dp))
                    Titulo(grupo.nombre, Modifier.weight(1f), tamano = 17)
                    Chip(if (concedidas == grupo.acciones.size) "Ninguna" else "Todas", false, { viewModel.grupo(grupo, if (concedidas == grupo.acciones.size) Nivel.No else Nivel.Libre) })
                }
                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    acciones.forEach { accion ->
                        val nivel = rol.nivel(accion)
                        Chip(
                            accion, nivel != Nivel.No, { viewModel.alternar(accion) },
                            if (nivel == Nivel.Permiso) lapiz.naranja else lapiz.verde,
                            when (nivel) {
                                Nivel.Libre -> Icono.Check
                                Nivel.Permiso -> Icono.Escudo
                                Nivel.No -> null
                            }
                        )
                    }
                }
            }
        }
    }
}
