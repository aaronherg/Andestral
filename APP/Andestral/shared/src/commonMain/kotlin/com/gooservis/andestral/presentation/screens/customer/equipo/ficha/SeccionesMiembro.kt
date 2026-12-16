package com.gooservis.andestral.presentation.screens.customer.equipo.ficha

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.CatalogoAcciones
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.equipo.Nivel
import com.gooservis.andestral.data.repository.customer.proyectos.EstadoTarea
import com.gooservis.andestral.data.repository.customer.proyectos.Mensaje
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.Dona
import com.gooservis.andestral.presentation.component.Etiqueta
import com.gooservis.andestral.presentation.component.Fila
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.LineaBitacora
import com.gooservis.andestral.presentation.component.LineaTendencia
import com.gooservis.andestral.presentation.component.Porcion
import com.gooservis.andestral.presentation.component.RadarLapiz
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.Vacio
import com.gooservis.andestral.presentation.component.boceto
import com.gooservis.andestral.presentation.component.colorAvance
import com.gooservis.andestral.presentation.component.colorEstado
import com.gooservis.andestral.presentation.component.fecha
import com.gooservis.andestral.presentation.component.fechaDe
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun PortadaMiembro(m: Miembro, state: CUSMiembroFichaUiState) {
    val avance = if (state.tareas.isEmpty()) 0f else state.tareas.sumOf { it.avance.toDouble() }.toFloat() / state.tareas.size
    val color = if (m.conectado) lapiz.verde else lapiz.suave
    Column(
        Modifier.fillMaxWidth().boceto(color = color, radio = 28.dp, relleno = lapiz.hoja, rayado = color.copy(alpha = 0.08f), grosor = 2.2.dp, semilla = m.id + 800, dibujar = true).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnilloProgreso(avance, tamano = 172.dp, color = colorAvance(avance), texto = "")
            Avatar(m.nombre, m.agente, tamano = 112.dp, activo = m.conectado)
        }
        Titulo(m.nombre, tamano = 32)
        Texto(m.especialidad.ifBlank { state.rol?.descripcion.orEmpty() }, color = lapiz.suave, alineacion = TextAlign.Center)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiqueta(if (m.conectado) "Conectado" else "Fuera", color)
            state.rol?.let { Etiqueta(it.nombre, lapiz.azul, Icono.Llave) }
            if (m.agente && m.motor.isNotBlank()) Etiqueta(m.motor, lapiz.naranja, Icono.Chispa)
            Etiqueta(m.palabra.texto, icono = Icono.Mensaje)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf(
                "${state.tareas.count { it.estado != EstadoTarea.Hecha }}" to "Abiertas",
                "${state.tareas.count { it.estado == EstadoTarea.Hecha }}" to "Terminadas",
                "${state.entregas.size}" to "Entregas",
                "${state.proyectos.size}" to "Proyectos",
                "${(avance * 100).toInt()}%" to "Avance"
            ).forEach { (valor, nombre) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Titulo(valor, tamano = 24)
                    Texto(nombre, tamano = 12, color = lapiz.suave)
                }
            }
        }
    }
}

@Composable
fun ResumenMiembro(state: CUSMiembroFichaUiState) {
    val rol = state.rol
    Rejilla(listOf(0, 1, 2), 360.dp) { bloque ->
        when (bloque) {
            0 -> Tarjeta(semilla = 810) {
                Titulo("Capacidades", tamano = 16)
                Texto("Cuánto puede hacer en cada área", tamano = 13, color = lapiz.suave)
                RadarLapiz(CatalogoAcciones.map { grupo ->
                    grupo.nombre to (grupo.acciones.sumOf { a ->
                        when (rol?.nivel(a)) {
                            Nivel.Libre -> 2
                            Nivel.Permiso -> 1
                            else -> 0
                        }.toInt()
                    } / (grupo.acciones.size * 2f))
                })
            }
            1 -> Tarjeta(semilla = 811) {
                Titulo("Sus tareas por estado", tamano = 16)
                Spacer(Modifier.height(10.dp))
                Dona(EstadoTarea.entries.map { e -> Porcion(e.texto, state.tareas.count { it.estado == e }, colorEstado(e)) }, tamano = 112.dp)
            }
            else -> Tarjeta(semilla = 812) {
                Titulo("Intervenciones de la semana", tamano = 16)
                Spacer(Modifier.height(10.dp))
                val base = state.miembro?.id ?: 1
                LineaTendencia(listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Hoy").mapIndexed { i, d -> d to (base * 3 + i * 5) % 9 + 1 })
            }
        }
    }
    if (state.proyectos.isNotEmpty()) {
        Titulo("Participa en", tamano = 18)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.proyectos.forEach { Etiqueta(it.nombre, lapiz.verde, Icono.Proyecto) }
        }
    }
}

@Composable
fun TareasMiembro(state: CUSMiembroFichaUiState, onFiltro: (Filtro) -> Unit, onTarea: (Int) -> Unit) {
    val estados = EstadoTarea.entries.map { it.texto }
    val nombres = state.proyectos.map { it.nombre }
    BarraFiltros(state.filtro, onFiltro, listOf("Estado" to estados, "Proyecto" to nombres), fechas = true)
    val visibles = state.tareas.filter { t ->
        state.filtro.texto(t.titulo, t.descripcion) && state.filtro.elige(estados, t.estado.texto) &&
            state.filtro.elige(nombres, state.proyectos.firstOrNull { it.id == t.proyectoId }?.nombre.orEmpty()) &&
            ((state.filtro.desde.isBlank() && state.filtro.hasta.isBlank()) || (t.inicio.isNotBlank() && state.filtro.fecha(fechaDe(t.inicio))))
    }
    if (visibles.isEmpty()) Vacio("Sin tareas", "Nada coincide con los filtros.", Icono.Bandera)
    Rejilla(visibles, 340.dp) { t ->
        Fila(t.titulo, "${t.estado.texto} · ${state.proyectos.firstOrNull { it.id == t.proyectoId }?.nombre.orEmpty()}", semilla = t.id, onClick = { onTarea(t.id) }, final = { AnilloProgreso(t.avance, tamano = 46.dp, color = colorEstado(t.estado)) })
    }
}

@Composable
fun ActividadMiembro(state: CUSMiembroFichaUiState, onFiltro: (Filtro) -> Unit, onTarea: (Int) -> Unit) {
    val tipos = listOf("Intervenciones", "Cambios")
    BarraFiltros(state.filtro, onFiltro, listOf("Tipo" to tipos), fechas = true)
    val entradas = state.tareas.flatMap { t -> t.notas.filter { it.autorId == state.miembro?.id }.map { t to it } }.asReversed().filter { (t, n) ->
        state.filtro.texto(n.texto, t.titulo) && state.filtro.elige(tipos, if (n.cambio) tipos[1] else tipos[0]) && state.filtro.fecha(fechaDe(n.cuando))
    }
    if (entradas.isEmpty()) Vacio("Sin actividad", "Aún no hay intervenciones suyas con esos criterios.")
    entradas.forEach { (t, n) -> LineaBitacora(state.miembro, n, t.titulo) { onTarea(t.id) } }
}
