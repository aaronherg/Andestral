package com.gooservis.andestral.presentation.screens.customer.proyectos.tarea

import com.gooservis.andestral.data.repository.customer.proyectos.LIDER
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.proyectos.EstadoTarea
import com.gooservis.andestral.data.repository.customer.proyectos.Nota
import com.gooservis.andestral.data.repository.customer.proyectos.Paso
import com.gooservis.andestral.data.repository.customer.proyectos.Prioridad
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.data.repository.customer.proyectos.Tarea
import com.gooservis.andestral.data.repository.customer.trabajo.Entrega
import com.gooservis.andestral.data.repository.customer.trabajo.EstadoEntrega
import com.gooservis.andestral.data.repository.customer.trabajo.TrabajoRepository
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import com.gooservis.andestral.presentation.screens.customer.proyectos.detalle.conEstado
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class CUSTareaUiState(val tarea: Tarea? = null, val proyecto: Proyecto? = null, val miembros: List<Miembro> = emptyList())

class CUSTareaViewModel(
    private val proyectoRepository: ProyectoRepository,
    equipoRepository: EquipoRepository,
    private val trabajoRepository: TrabajoRepository
) : ViewModel() {
    private val id = MutableStateFlow(0)
    val uiState = estado(
        combine(id, proyectoRepository.tareas, proyectoRepository.proyectos, equipoRepository.miembros) { actual, tareas, proyectos, miembros ->
            val tarea = tareas.firstOrNull { it.id == actual }
            CUSTareaUiState(tarea, proyectos.firstOrNull { it.id == tarea?.proyectoId }, miembros)
        },
        CUSTareaUiState()
    )

    fun cargar(tareaId: Int) {
        id.value = tareaId
    }

    private fun cambiar(cambio: (Tarea) -> Tarea) {
        val tarea = uiState.value.tarea ?: return
        proyectoRepository.guardarTarea(cambio(tarea))
    }

    private fun Tarea.anotar(texto: String, esCambio: Boolean = true) = copy(notas = notas + Nota(LIDER, texto, "Ahora", esCambio))

    fun estado(nuevo: EstadoTarea) = cambiar { it.conEstado(nuevo, LIDER) }
    fun prioridad(nueva: Prioridad) = cambiar { it.copy(prioridad = nueva).anotar("puso prioridad ${nueva.texto.lowercase()}") }
    fun fechas(inicio: String, fin: String) = cambiar { it.copy(inicio = inicio, fin = fin) }
    fun comentar(texto: String) = cambiar { it.anotar(texto.trim(), false) }

    fun responsable(miembro: Miembro) = cambiar {
        val estaba = miembro.id in it.responsables
        it.copy(responsables = if (estaba) it.responsables - miembro.id else it.responsables + miembro.id)
            .anotar(if (estaba) "quitó a ${miembro.nombre}" else "asignó a ${miembro.nombre}")
    }

    fun paso(indice: Int) = cambiar {
        val pasos = it.pasos.mapIndexed { i, p -> if (i == indice) p.copy(hecho = !p.hecho) else p }
        it.copy(pasos = pasos).anotar("${if (pasos[indice].hecho) "completó" else "reabrió"} \"${pasos[indice].texto}\"")
    }

    fun nuevoPaso(texto: String) = cambiar { it.copy(pasos = it.pasos + Paso(texto.trim())) }

    fun trabajar() {
        val tarea = uiState.value.tarea ?: return
        val agente = uiState.value.miembros.firstOrNull { it.id in tarea.responsables && it.agente }
        val espacio = trabajoRepository.espacios.value.firstOrNull { it.proyectoId == tarea.proyectoId }
        val equipo = trabajoRepository.computadoras.value.firstOrNull { it.id == espacio?.computadoraId }
        val problema = when {
            agente == null -> "Asigna primero un agente como responsable."
            espacio == null -> "El proyecto no tiene lugar de trabajo. Conéctalo en la pestaña Trabajo."
            equipo?.conectada != true -> "El equipo de trabajo está apagado."
            trabajoRepository.entregas.value.any { it.tareaId == tarea.id && it.estado == EstadoEntrega.Trabajando } -> "Ya hay un agente trabajando en esta tarea."
            else -> null
        }
        if (problema != null || agente == null) {
            Notificacion("No se puede empezar", problema.orEmpty(), NotificationType.Advertencia)
            return
        }
        val rama = "tarea/" + tarea.titulo.lowercase().replace(Regex("[^a-z0-9áéíóúñ]+"), "-").trim('-').take(40)
        val entrega = Entrega(0, tarea.proyectoId, tarea.id, agente.id, rama, "Cambios para: ${tarea.titulo}")
        val id = trabajoRepository.crearEntrega(entrega)
        proyectoRepository.guardarTarea(tarea.conEstado(EstadoTarea.EnCurso, agente.id).let { it.copy(notas = it.notas + Nota(agente.id, "empezó a trabajar en la rama $rama desde ${equipo?.nombre}", "Ahora", true)) })
        viewModelScope.launch {
            delay(6000)
            trabajoRepository.guardarEntrega(entrega.copy(id = id, estado = EstadoEntrega.EnRevision, archivos = listOf("Cambios de ejemplo.kt", "Pruebas de ejemplo.kt"), agregadas = 128, quitadas = 34))
            proyectoRepository.tareas.value.firstOrNull { it.id == tarea.id }?.let {
                proyectoRepository.guardarTarea(it.copy(estado = EstadoTarea.EnRevision, notas = it.notas + Nota(agente.id, "terminó y pidió revisión", "Ahora", true)))
            }
            Notificacion("Entrega lista", "${agente.nombre} espera tu revisión.", NotificationType.Informacion)
        }
    }

    fun eliminar(alTerminar: () -> Unit) {
        val tarea = uiState.value.tarea ?: return
        accion("Eliminando...") {
            alTerminar()
            proyectoRepository.eliminarTarea(tarea.id)
        }
    }
}
