package com.gooservis.andestral.presentation.screens.customer.proyectos.detalle

import com.gooservis.andestral.data.repository.customer.proyectos.LIDER
import androidx.compose.foundation.layout.size
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.proyectos.EstadoTarea
import com.gooservis.andestral.data.repository.customer.proyectos.Mensaje
import com.gooservis.andestral.data.repository.customer.proyectos.Nota
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.data.repository.customer.proyectos.Tarea
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.estado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CUSProyectoDetalleUiState(
    val proyecto: Proyecto? = null,
    val tareas: List<Tarea> = emptyList(),
    val miembros: List<Miembro> = emptyList(),
    val pestana: String = "Tablero",
    val filtro: EstadoTarea = EstadoTarea.EnCurso,
    val escribiendo: String? = null,
    val filtroLista: Filtro = Filtro()
)

class CUSProyectoDetalleViewModel(
    private val proyectoRepository: ProyectoRepository,
    private val equipoRepository: EquipoRepository
) : ViewModel() {
    private val id = MutableStateFlow(0)
    private val vista = MutableStateFlow(Triple("Tablero", EstadoTarea.EnCurso, null as String?))
    private val filtroLista = MutableStateFlow(Filtro())
    private val consulta = combine(vista, filtroLista) { v, f -> v to f }
    val uiState = estado(
        combine(id, consulta, proyectoRepository.proyectos, proyectoRepository.tareas, equipoRepository.miembros) { actual, (v, f), proyectos, tareas, miembros ->
            CUSProyectoDetalleUiState(proyectos.firstOrNull { it.id == actual }, tareas.filter { it.proyectoId == actual }, miembros, v.first, v.second, v.third, f)
        },
        CUSProyectoDetalleUiState()
    )

    fun cargar(proyectoId: Int) {
        id.value = proyectoId
    }

    fun pestana(valor: String) {
        filtroLista.value = Filtro()
        vista.update { it.copy(first = valor) }
    }

    fun filtrar(filtro: Filtro) {
        filtroLista.value = filtro
    }
    fun filtro(valor: EstadoTarea) = vista.update { it.copy(second = valor) }

    fun nuevaTarea(tarea: Tarea) {
        viewModelScope.launch { proyectoRepository.crearTarea(tarea.copy(proyectoId = id.value)) }
    }

    fun mover(tarea: Tarea, estado: EstadoTarea) = proyectoRepository.guardarTarea(tarea.conEstado(estado, LIDER))

    fun autonomo(activo: Boolean) {
        val p = uiState.value.proyecto ?: return
        proyectoRepository.guardarProyecto(p.copy(autonomo = activo))
    }

    fun alternarIntegrante(miembroId: Int) {
        val p = uiState.value.proyecto ?: return
        val lista = if (miembroId in p.integrantes) p.integrantes - miembroId else p.integrantes + miembroId
        proyectoRepository.guardarProyecto(p.copy(integrantes = lista))
    }

    fun enviar(texto: String) {
        val p = uiState.value.proyecto ?: return
        if (texto.isBlank()) return
        proyectoRepository.publicar(p.id, Mensaje(LIDER, texto.trim(), "Ahora"))
    }
}

fun Tarea.conEstado(nuevo: EstadoTarea, autorId: Int): Tarea = copy(
    estado = nuevo,
    inicio = if (inicio.isBlank() && nuevo != EstadoTarea.PorHacer) "Hoy" else inicio,
    fin = if (nuevo == EstadoTarea.Hecha) "Hoy" else "",
    notas = notas + Nota(autorId, "movió la tarea a ${nuevo.texto}", "Ahora", true)
)
