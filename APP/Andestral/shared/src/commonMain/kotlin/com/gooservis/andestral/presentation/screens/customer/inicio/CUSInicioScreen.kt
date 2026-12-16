package com.gooservis.andestral.presentation.screens.customer.inicio

import com.gooservis.andestral.presentation.component.hoy
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.EstadoTarea
import com.gooservis.andestral.data.repository.customer.trabajo.EstadoEntrega
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.BarrasRanking
import com.gooservis.andestral.presentation.component.Dona
import com.gooservis.andestral.presentation.component.Etiqueta
import com.gooservis.andestral.presentation.component.Fila
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.LineaBitacora
import com.gooservis.andestral.presentation.component.LineaTendencia
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.Porcion
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.SkeletonLista
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.colorAvance
import com.gooservis.andestral.presentation.component.colorEstado
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSInicioScreen(
    onProyecto: (Int) -> Unit,
    onReunion: (Int) -> Unit,
    onPermisos: () -> Unit,
    onMiembro: (Int) -> Unit,
    onTarea: (Int) -> Unit,
    onMotores: () -> Unit,
    onEstaciones: () -> Unit,
    viewModel: CUSInicioViewModel = koinViewModel()
) {
    val completo by viewModel.uiState.collectAsState()
    var filtro by remember { mutableStateOf(Filtro()) }
    val nombres = completo.proyectos.map { it.proyecto.nombre }
    val elegidos = completo.proyectos.filter { filtro.texto(it.proyecto.nombre) && filtro.elige(nombres, it.proyecto.nombre) }.map { it.proyecto.id }.toSet()
    val delProyecto = completo.tareas.filter { it.proyectoId in elegidos && filtro.persona(it.responsables) }
    val state = completo.copy(
        tareas = delProyecto,
        proyectos = completo.proyectos.filter { it.proyecto.id in elegidos },
        entregas = completo.entregas.filter { e -> delProyecto.any { it.id == e.tareaId } },
        actividad = completo.actividad.filter { it.tarea.proyectoId in elegidos }
    )
    Pantalla("Hola, ${state.nombre}", "Así va tu equipo hoy") {
        if (state.cargando) {
            SkeletonLista()
            return@Pantalla
        }
        BarraFiltros(filtro, { filtro = it }, listOf("Proyecto" to nombres), completo.miembros.map { it.id to it.nombre })
        val total = if (state.tareas.isEmpty()) 0f else state.tareas.sumOf { it.avance.toDouble() }.toFloat() / state.tareas.size
        val revisar = state.entregas.filter { it.estado == EstadoEntrega.EnRevision }
        Rejilla(listOf(0, 1, 2, 3), 280.dp) { bloque ->
            when (bloque) {
                0 -> Indicador("Avance general", "${state.tareas.count { it.estado == EstadoTarea.Hecha }} de ${state.tareas.size} tareas", total, "${(total * 100).toInt()}%", colorAvance(total), 901)
                1 -> Indicador("Entregas por revisar", "${state.entregas.count { it.estado == EstadoEntrega.Integrada }} ya integradas", revisar.size / state.entregas.size.coerceAtLeast(1).toFloat(), "${revisar.size}", lapiz.naranja, 902)
                2 -> Indicador("Permisos esperando", "${state.pendientes.count { it.urgente }} urgentes", state.pendientes.size / 5f, "${state.pendientes.size}", lapiz.rojo, 903, onPermisos)
                else -> {
                    val agentes = state.miembros.filter { it.agente }
                    val encendidos = agentes.count { it.conectado }
                    Indicador("Agentes conectados", "${state.estaciones.count { it.conectada }} estaciones encendidas", encendidos / agentes.size.coerceAtLeast(1).toFloat(), "$encendidos", lapiz.verde, 904, onEstaciones)
                }
            }
        }

        if (revisar.isNotEmpty() || state.pendientes.isNotEmpty()) {
            Titulo("Necesita de ti", tamano = 19)
            Rejilla(revisar.map { it.tareaId to null } + state.pendientes.map { null to it }, 340.dp) { (tareaId, pedido) ->
                if (pedido != null) {
                    Fila(pedido.titulo, "Pide tu permiso · ${pedido.cuando}", Icono.Escudo, semilla = pedido.id, color = if (pedido.urgente) lapiz.rojo else lapiz.naranja, onClick = onPermisos)
                } else {
                    val tarea = state.tareas.firstOrNull { it.id == tareaId }
                    Fila(tarea?.titulo.orEmpty(), "Entrega lista para revisar", Icono.Check, semilla = tareaId ?: 0, color = lapiz.azul, onClick = { tareaId?.let(onTarea) })
                }
            }
        }

        Rejilla(listOf(0, 1, 2, 3), 380.dp) { bloque ->
            when (bloque) {
                0 -> Tarjeta(semilla = 910) {
                    Titulo("Tareas cerradas por día", tamano = 16)
                    Spacer(Modifier.height(8.dp))
                    LineaTendencia(listOf("Lun" to 2, "Mar" to 4, "Mié" to 3, "Jue" to 6, "Vie" to 5, "Sáb" to 1, "Hoy" to 4))
                }
                1 -> Tarjeta(semilla = 911) {
                    Titulo("Estado de las tareas", tamano = 16)
                    Spacer(Modifier.height(8.dp))
                    Dona(EstadoTarea.entries.map { e -> Porcion(e.texto, state.tareas.count { it.estado == e }, colorEstado(e)) })
                }
                2 -> Tarjeta(semilla = 912) {
                    Titulo("Carga de cada agente", tamano = 16)
                    Spacer(Modifier.height(10.dp))
                    BarrasRanking(
                        state.miembros.filter { it.agente }
                            .map { m -> Porcion(m.nombre, state.tareas.count { m.id in it.responsables && it.estado != EstadoTarea.Hecha }, lapiz.azul) }
                            .sortedByDescending { it.cantidad }.take(6)
                    )
                }
                else -> Tarjeta(semilla = 913, onClick = onMotores) {
                    Titulo("Gasto en motores este mes", tamano = 16)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        state.motores.filter { it.conectado }.forEach { m ->
                            val limite = m.limiteMensual.toFloatOrNull() ?: 0f
                            val usado = if (limite > 0f) m.gastado / limite else 0f
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AnilloProgreso(usado, tamano = 104.dp, color = if (usado > 0.8f) lapiz.rojo else lapiz.verde, texto = "$${m.gastado}", detalle = if (limite > 0f) "de $${m.limiteMensual}" else "sin límite")
                                Titulo(m.nombre, tamano = 14)
                            }
                        }
                    }
                }
            }
        }

        Titulo("Proyectos", tamano = 19)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(26.dp)) {
            state.proyectos.forEach { p ->
                Column(Modifier.clickable { onProyecto(p.proyecto.id) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    AnilloProgreso(p.avance, tamano = 96.dp, color = colorAvance(p.avance))
                    Spacer(Modifier.height(4.dp))
                    Titulo(p.proyecto.nombre, tamano = 14)
                    Texto(p.proyecto.entrega, tamano = 12, color = lapiz.suave)
                }
            }
        }

        state.proxima?.let { r ->
            Fila(r.titulo, "Próxima reunión · ${r.dia} ${r.hora}", Icono.Calendario, color = lapiz.azul, onClick = { onReunion(r.id) }, final = { Etiqueta("Entrar", lapiz.verde) })
        }

        Titulo("Lo último que pasó", tamano = 19)
        Tarjeta(semilla = 914) {
            state.actividad.forEach { r ->
                LineaBitacora(state.miembros.firstOrNull { it.id == r.nota.autorId }, r.nota, r.tarea.titulo) { onTarea(r.tarea.id) }
            }
        }

        Titulo("Agentes", tamano = 19)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            state.miembros.filter { it.agente }.forEach { a ->
                Column(Modifier.clickable { onMiembro(a.id) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Avatar(a.nombre, true, tamano = 58.dp, activo = a.conectado)
                    Texto(a.nombre, tamano = 13)
                }
            }
        }
    }
}

@Composable
private fun Indicador(titulo: String, detalle: String, avance: Float, valor: String, color: Color, semilla: Int, onClick: (() -> Unit)? = null) {
    Tarjeta(semilla = semilla, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnilloProgreso(avance, tamano = 86.dp, color = color, texto = valor)
            Spacer(Modifier.width(14.dp))
            Column {
                Titulo(titulo, tamano = 16)
                Texto(detalle, tamano = 13, color = lapiz.suave)
            }
        }
    }
}
