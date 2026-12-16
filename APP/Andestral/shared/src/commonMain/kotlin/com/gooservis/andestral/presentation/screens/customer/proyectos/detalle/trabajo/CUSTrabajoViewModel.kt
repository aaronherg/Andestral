package com.gooservis.andestral.presentation.screens.customer.proyectos.detalle.trabajo

import com.gooservis.andestral.data.repository.customer.proyectos.LIDER
import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.proyectos.EstadoTarea
import com.gooservis.andestral.data.repository.customer.proyectos.Nota
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.data.repository.customer.proyectos.Tarea
import com.gooservis.andestral.data.repository.customer.trabajo.Computadora
import com.gooservis.andestral.data.repository.customer.trabajo.Entrega
import com.gooservis.andestral.data.repository.customer.trabajo.EspacioTrabajo
import com.gooservis.andestral.data.repository.customer.trabajo.EstadoEntrega
import com.gooservis.andestral.data.repository.customer.trabajo.TrabajoRepository
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

data class CUSTrabajoUiState(
    val espacio: EspacioTrabajo? = null,
    val computadoras: List<Computadora> = emptyList(),
    val entregas: List<Entrega> = emptyList(),
    val tareas: List<Tarea> = emptyList(),
    val miembros: List<Miembro> = emptyList()
)

class CUSTrabajoViewModel(
    private val trabajoRepository: TrabajoRepository,
    private val proyectoRepository: ProyectoRepository,
    equipoRepository: EquipoRepository
) : ViewModel() {
    private val id = MutableStateFlow(0)
    private val trabajo = combine(trabajoRepository.espacios, trabajoRepository.computadoras, trabajoRepository.entregas) { e, c, en -> Triple(e, c, en) }
    val uiState = estado(
        combine(id, trabajo, proyectoRepository.tareas, equipoRepository.miembros) { actual, (espacios, computadoras, entregas), tareas, miembros ->
            CUSTrabajoUiState(espacios.firstOrNull { it.proyectoId == actual }, computadoras, entregas.filter { it.proyectoId == actual }, tareas.filter { it.proyectoId == actual }, miembros)
        },
        CUSTrabajoUiState()
    )

    fun cargar(proyectoId: Int) {
        id.value = proyectoId
    }

    fun conectar(espacio: EspacioTrabajo) = accion("Guardando...") {
        trabajoRepository.conectar(espacio.copy(proyectoId = id.value))
        Notificacion("Guardado", "Lugar de trabajo actualizado.", NotificationType.Exitoso)
    }

    fun desconectar() = accion("Desconectando...") { trabajoRepository.desconectar(id.value) }

    fun resolver(entrega: Entrega, integrar: Boolean, motivo: String) = accion(if (integrar) "Integrando..." else "Devolviendo...") {
        trabajoRepository.guardarEntrega(entrega.copy(estado = if (integrar) EstadoEntrega.Integrada else EstadoEntrega.Devuelta, motivo = motivo))
        uiState.value.tareas.firstOrNull { it.id == entrega.tareaId }?.let { tarea ->
            val texto = if (integrar) "integró la entrega de la rama ${entrega.rama}" else "devolvió la entrega: $motivo"
            proyectoRepository.guardarTarea(
                tarea.copy(
                    estado = if (integrar) EstadoTarea.Hecha else EstadoTarea.EnCurso,
                    fin = if (integrar) "Hoy" else "",
                    notas = tarea.notas + Nota(LIDER, texto, "Ahora", true)
                )
            )
        }
    }
}
