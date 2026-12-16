package com.gooservis.andestral.presentation.screens.customer.estaciones

import com.gooservis.andestral.data.repository.customer.motores.ACCESO_EQUIPO
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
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
import com.gooservis.andestral.data.repository.customer.trabajo.Computadora
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.Etiqueta
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.IconoLapiz
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.SkeletonLista
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.TarjetaAgregar
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.screens.customer.estaciones.configurar.CUSEstacionModal
import com.gooservis.andestral.presentation.screens.customer.estaciones.vincular.CUSVincularEquipoModal
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSEstacionesScreen(viewModel: CUSEstacionesViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var vincular by remember { mutableStateOf(false) }
    var abierta by remember { mutableStateOf<Int?>(null) }
    val codigo by viewModel.codigo.collectAsState()
    if (vincular) CUSVincularEquipoModal(codigo) { vincular = false }
    state.estaciones.firstOrNull { it.id == abierta }?.let { estacion ->
        CUSEstacionModal(estacion, state.proyectos, state.espacios, { nombre, proyectos -> viewModel.guardar(estacion.copy(nombre = nombre), proyectos) }, { viewModel.quitar(estacion) }) { abierta = null }
    }
    Pantalla("Estaciones", "Los lugares donde trabajan tus agentes") {
        if (state.cargando) {
            SkeletonLista(3)
            return@Pantalla
        }
        val estados = listOf("Encendidas", "Apagadas")
        BarraFiltros(state.filtro, viewModel::filtrar, listOf("Estado" to estados))
        val visibles = state.estaciones.filter { state.filtro.texto(it.nombre, it.sistema) && state.filtro.elige(estados, if (it.conectada) estados[0] else estados[1]) }
        Titulo("Equipos físicos", tamano = 18)
        Rejilla<Computadora?>(listOf<Computadora?>(null) + visibles, 340.dp) { e ->
            if (e == null) {
                TarjetaAgregar("Agregar equipo", "Una PC o un servidor con el programa de escritorio") { vincular = true; viewModel.pedirCodigo() }
                return@Rejilla
            }
            val color = if (e.conectada) lapiz.verde else lapiz.rojo
            val proyectos = state.proyectos.filter { p -> state.espacios.any { it.proyectoId == p.id && it.computadoraId == e.id } }
            val motores = state.motores.filter { it.conectado && it.acceso == ACCESO_EQUIPO && it.computadoraId == e.id }
            Tarjeta(semilla = e.id + 200, color = color, onClick = { abierta = e.id }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoLapiz(Icono.Computadora, color = color, tamano = 48.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Titulo(e.nombre, tamano = 19)
                        Texto("${e.sistema} · ${e.motores.joinToString()}", tamano = 13, color = lapiz.suave)
                    }
                    Etiqueta(if (e.conectada) "Encendida" else "Apagada", color)
                }
                Spacer(Modifier.height(10.dp))
                Texto("${proyectos.size} proyectos · ${motores.size} motores", tamano = 14)
                Texto(if (proyectos.isEmpty()) "Sin proyectos marcados" else proyectos.joinToString { it.nombre }, tamano = 13, color = lapiz.azul)
            }
        }
        Titulo("Repositorios en la nube", tamano = 18)
        Rejilla(listOf("repositorio"), 340.dp) {
            TarjetaAgregar("Agregar repositorio", "GitHub y GitLab llegarán más adelante", apagada = true) {
                Notificacion("Repositorios bloqueados", "Por ahora trabaja con un equipo físico.", NotificationType.Advertencia)
            }
        }
    }
}
