package com.gooservis.andestral.presentation.screens.customer.proyectos.detalle.trabajo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.trabajo.Computadora
import com.gooservis.andestral.data.repository.customer.trabajo.Entrega
import com.gooservis.andestral.data.repository.customer.trabajo.EstadoEntrega
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.Etiqueta
import com.gooservis.andestral.presentation.component.Fila
import com.gooservis.andestral.presentation.component.Garabato
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.IconoLapiz
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.TarjetaAgregar
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.sin
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TrabajoProyecto(proyectoId: Int, onTarea: (Int) -> Unit, onEstaciones: () -> Unit, viewModel: CUSTrabajoViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(proyectoId) { viewModel.cargar(proyectoId) }
    var repositorio by remember { mutableStateOf(false) }
    var revisar by remember { mutableStateOf<Entrega?>(null) }
    val espacio = state.espacio
    var filtro by remember { mutableStateOf(Filtro()) }

    if (repositorio) CUSRepositorioModal(espacio, state.computadoras, viewModel::conectar, viewModel::desconectar) { repositorio = false }
    revisar?.let { entrega -> CUSEntregaModal(entrega, state, { integrar, motivo -> viewModel.resolver(entrega, integrar, motivo) }) { revisar = null } }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.clickable(onClick = onEstaciones).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoLapiz(Icono.Ajustes, color = lapiz.azul, tamano = 15.dp)
            Spacer(Modifier.width(6.dp))
            Texto("Administrar estaciones", tamano = 13, color = lapiz.azul)
        }
    }
    if (espacio == null) {
        TarjetaAgregar("Elegir equipo físico", "Para que los agentes puedan cambiar el proyecto de verdad") { repositorio = true }
    } else {
        val equipo = state.computadoras.firstOrNull { it.id == espacio.computadoraId }
        val color = if (equipo?.conectada == true) lapiz.verde else lapiz.rojo
        Fila(
            "Equipo físico",
            "${equipo?.nombre ?: "Sin equipo"} · ${equipo?.sistema.orEmpty()}\n${if (espacio.revisionObligatoria) "Nada entra sin tu aprobación" else "Entra al pasar las pruebas"}",
            Icono.Computadora, color = color, onClick = { repositorio = true },
            final = { Etiqueta(if (equipo?.conectada == true) "Encendido" else "Apagado", color) }
        )
    }

    Titulo("Entregas", tamano = 18)
    if (state.entregas.isEmpty()) Texto("Aún no hay entregas. Abre una tarea y toca \"Poner a trabajar\".", color = lapiz.suave)
    val estados = EstadoEntrega.entries.map { it.texto }
    BarraFiltros(filtro, { filtro = it }, listOf("Estado" to estados), state.miembros.filter { m -> state.entregas.any { it.autorId == m.id } }.map { it.id to it.nombre })
    Rejilla(state.entregas.filter { filtro.texto(it.resumen, it.rama) && filtro.persona(it.autorId) && filtro.elige(estados, it.estado.texto) }, 360.dp) { e ->
        val autor = state.miembros.firstOrNull { it.id == e.autorId }
        val color = colorEntrega(e.estado)
        Tarjeta(semilla = e.id + 120, color = color, onClick = { if (e.estado == EstadoEntrega.EnRevision) revisar = e else onTarea(e.tareaId) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(autor?.nombre.orEmpty(), autor?.agente == true)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Titulo(state.tareas.firstOrNull { it.id == e.tareaId }?.titulo ?: e.resumen, tamano = 15)
                    Texto(e.rama, tamano = 12, color = lapiz.azul, lineas = 1)
                }
                if (e.estado == EstadoEntrega.Trabajando) Garabato(Modifier.size(34.dp))
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Etiqueta(e.estado.texto, color)
                Spacer(Modifier.weight(1f))
                if (e.agregadas > 0) {
                    Texto("+${e.agregadas}", tamano = 14, color = lapiz.verde)
                    Spacer(Modifier.width(8.dp))
                    Texto("−${e.quitadas}", tamano = 14, color = lapiz.rojo)
                }
            }
        }
    }
}

@Composable
private fun colorEntrega(estado: EstadoEntrega): Color = when (estado) {
    EstadoEntrega.Trabajando -> lapiz.azul
    EstadoEntrega.EnRevision -> lapiz.naranja
    EstadoEntrega.Integrada -> lapiz.verde
    EstadoEntrega.Devuelta -> lapiz.rojo
}
