package com.gooservis.andestral.presentation.screens.customer.proyectos

import androidx.compose.foundation.layout.size
import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.proyectos.EstadoTarea
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.cargaInicial
import com.gooservis.andestral.librery.estado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine

data class ResumenProyecto(val proyecto: Proyecto, val avance: Float, val hechas: Int, val total: Int, val integrantes: List<Miembro>)

data class CUSProyectosUiState(val cargando: Boolean = true, val proyectos: List<ResumenProyecto> = emptyList(), val miembros: List<Miembro> = emptyList())

class CUSProyectosViewModel(private val proyectoRepository: ProyectoRepository, equipoRepository: EquipoRepository) : ViewModel() {
    private val _filtro = MutableStateFlow(Filtro())
    val filtro = _filtro.asStateFlow()

    fun filtrar(valor: Filtro) {
        _filtro.value = valor
    }

    val uiState = estado(
        combine(cargaInicial(), proyectoRepository.proyectos, proyectoRepository.tareas, equipoRepository.miembros) { cargando, proyectos, tareas, miembros ->
            CUSProyectosUiState(cargando, proyectos.map { p ->
                val suyas = tareas.filter { it.proyectoId == p.id }
                val avance = if (suyas.isEmpty()) 0f else suyas.sumOf { it.avance.toDouble() }.toFloat() / suyas.size
                ResumenProyecto(p, avance, suyas.count { it.estado == EstadoTarea.Hecha }, suyas.size, miembros.filter { it.id in p.integrantes })
            }, miembros)
        },
        CUSProyectosUiState()
    )

    fun crear(nombre: String, objetivo: String, integrantes: Set<Int>, inicio: String, entrega: String, alCrear: (Int) -> Unit) = accion("Creando proyecto...") {
        val id = proyectoRepository.crearProyecto(nombre.trim(), objetivo.trim(), integrantes.toList())
        proyectoRepository.proyectos.value.firstOrNull { it.id == id }?.let {
            proyectoRepository.guardarProyecto(it.copy(inicio = inicio.ifBlank { "Hoy" }, entrega = entrega.ifBlank { "Sin fecha" }))
        }
        alCrear(id)
    }
}
