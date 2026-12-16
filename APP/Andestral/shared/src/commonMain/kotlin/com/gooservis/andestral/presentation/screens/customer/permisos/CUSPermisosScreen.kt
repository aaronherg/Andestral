package com.gooservis.andestral.presentation.screens.customer.permisos

import androidx.compose.foundation.layout.Arrangement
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
import com.gooservis.andestral.data.repository.customer.autorizaciones.Autorizacion
import com.gooservis.andestral.data.repository.customer.autorizaciones.EstadoAutorizacion
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Dona
import com.gooservis.andestral.presentation.component.Fila
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Marca
import com.gooservis.andestral.presentation.component.ModalTexto
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.Pestanas
import com.gooservis.andestral.presentation.component.Porcion
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.SkeletonLista
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.Vacio
import com.gooservis.andestral.presentation.component.fecha
import com.gooservis.andestral.presentation.component.fechaDe
import com.gooservis.andestral.presentation.screens.customer.permisos.regla.CUSReglaModal
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSPermisosScreen(viewModel: CUSPermisosViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var nueva by remember { mutableStateOf(false) }
    var respuesta by remember { mutableStateOf<Pair<Autorizacion, Boolean>?>(null) }
    respuesta?.let { (pedido, aprobar) ->
        ModalTexto(
            if (aprobar) "Aprobar pedido" else "Negar pedido",
            if (aprobar) "Motivo o condiciones (opcional)" else "Explica por qué lo niegas",
            if (aprobar) "Aprobar" else "Negar",
            { viewModel.responder(pedido.id, aprobar, it) },
            { respuesta = null },
            descripcion = pedido.titulo,
            obligatorio = !aprobar,
            peligro = !aprobar
        )
    }
    if (nueva) CUSReglaModal(viewModel::agregar) { nueva = false }
    Pantalla("Permisos", "Lo que espera tu visto bueno y las reglas del equipo") {
        Pestanas(listOf("Pendientes", "Reglas", "Historial"), state.pestana, viewModel::pestana)
        if (state.cargando) {
            SkeletonLista()
            return@Pantalla
        }
        when (state.pestana) {
            "Pendientes" -> {
                val pendientes = state.pedidos.filter { it.estado == EstadoAutorizacion.Pendiente }
                Tarjeta(semilla = 930) {
                    Dona(
                        listOf(
                            Porcion("Aprobadas", state.pedidos.count { it.estado == EstadoAutorizacion.Aprobada }, lapiz.verde),
                            Porcion("Pendientes", pendientes.size, lapiz.naranja),
                            Porcion("Negadas", state.pedidos.count { it.estado == EstadoAutorizacion.Negada }, lapiz.rojo)
                        ),
                        tamano = 112.dp, detalle = "pedidos"
                    )
                }
                val urgencia = listOf("Urgentes", "Normales")
                BarraFiltros(state.filtro, viewModel::filtrar, listOf("Urgencia" to urgencia), state.miembros.map { it.id to it.nombre })
                val visibles = pendientes.filter { state.filtro.texto(it.titulo, it.motivo) && state.filtro.persona(it.solicitanteId) && state.filtro.elige(urgencia, if (it.urgente) urgencia[0] else urgencia[1]) }
                if (visibles.isEmpty()) Vacio("Todo al día", "No hay pedidos con esos criterios.", Icono.Check)
                Rejilla(visibles, 360.dp) { p ->
                    val quien = state.miembros.firstOrNull { it.id == p.solicitanteId }
                    Tarjeta(semilla = p.id, color = if (p.urgente) lapiz.rojo else lapiz.grafito) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(quien?.nombre.orEmpty(), quien?.agente == true)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Titulo(p.titulo, tamano = 16)
                                Texto("${quien?.nombre.orEmpty()} · ${p.cuando}", tamano = 13, color = lapiz.suave)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Texto(p.motivo, tamano = 15)
                        Texto(p.cadena.joinToString(" → "), tamano = 13, color = lapiz.azul)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button("Aprobar", { respuesta = p to true }, Modifier.weight(1f), icono = Icono.Check)
                            Button("Negar", { respuesta = p to false }, Modifier.weight(1f), peligro = true, principal = false, icono = Icono.Cerrar)
                        }
                    }
                }
            }
            "Reglas" -> {
                Button("Nueva regla", { nueva = true }, icono = Icono.Mas)
                val vigencia = listOf("Activas", "Apagadas")
                BarraFiltros(state.filtro, viewModel::filtrar, listOf("Estado" to vigencia))
                Rejilla(state.reglas.filter { state.filtro.texto(it.titulo, it.detalle) && state.filtro.elige(vigencia, if (it.activa) vigencia[0] else vigencia[1]) }, 340.dp) { regla ->
                    Tarjeta(semilla = regla.id + 50, onClick = { viewModel.alternar(regla) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Marca(regla.activa, { viewModel.alternar(regla) })
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Titulo(regla.titulo, tamano = 16)
                                Texto(regla.detalle, tamano = 14, color = lapiz.suave)
                            }
                        }
                    }
                }
            }
            else -> {
                val hechos = listOf("Aprobó", "Negó", "Pidió o escaló")
                val nombres = state.bitacora.map { it.quien }.distinct()
                BarraFiltros(state.filtro, viewModel::filtrar, listOf("Qué pasó" to hechos, "Quién" to nombres), fechas = true)
                val registros = state.bitacora.filter {
                    val hecho = if (it.accion.startsWith("aprobó")) hechos[0] else if (it.accion.startsWith("negó")) hechos[1] else hechos[2]
                    state.filtro.texto(it.quien, it.accion) && state.filtro.elige(hechos, hecho) && state.filtro.elige(nombres, it.quien) && state.filtro.fecha(fechaDe(it.cuando))
                }
                if (registros.isEmpty()) Vacio("Sin anotaciones", "Nada coincide con los filtros.")
                registros.forEach { Fila("${it.quien} ${it.accion}", it.cuando, Icono.Libro, semilla = it.id) }
            }
        }
    }
}
