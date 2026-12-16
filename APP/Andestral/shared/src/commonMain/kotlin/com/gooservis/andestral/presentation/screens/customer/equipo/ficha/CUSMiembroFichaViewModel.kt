package com.gooservis.andestral.presentation.screens.customer.equipo.ficha

import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.EstadoPalabra
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.equipo.Rol
import com.gooservis.andestral.data.repository.customer.motores.Motor
import com.gooservis.andestral.data.repository.customer.motores.MotorRepository
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.data.repository.customer.proyectos.Tarea
import com.gooservis.andestral.data.repository.customer.trabajo.Entrega
import com.gooservis.andestral.data.repository.customer.trabajo.TrabajoRepository
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

data class CUSMiembroFichaUiState(
    val miembro: Miembro? = null,
    val rol: Rol? = null,
    val roles: List<Rol> = emptyList(),
    val motores: List<Motor> = emptyList(),
    val tareas: List<Tarea> = emptyList(),
    val entregas: List<Entrega> = emptyList(),
    val proyectos: List<Proyecto> = emptyList(),
    val pestana: String = "Resumen",
    val filtro: Filtro = Filtro()
)

class CUSMiembroFichaViewModel(
    private val equipoRepository: EquipoRepository,
    proyectoRepository: ProyectoRepository,
    motorRepository: MotorRepository,
    trabajoRepository: TrabajoRepository
) : ViewModel() {
    private val id = MutableStateFlow(0)
    private val vista = MutableStateFlow("Resumen" to Filtro())
    private val equipo = combine(equipoRepository.miembros, equipoRepository.roles, motorRepository.motores) { m, r, mo -> Triple(m, r, mo) }
    private val trabajo = combine(proyectoRepository.tareas, proyectoRepository.proyectos, trabajoRepository.entregas) { t, p, e -> Triple(t, p, e) }
    val uiState = estado(
        combine(id, vista, equipo, trabajo) { actual, (pestana, filtro), (miembros, roles, motores), (tareas, proyectos, entregas) ->
            val miembro = miembros.firstOrNull { it.id == actual }
            CUSMiembroFichaUiState(
                miembro, roles.firstOrNull { it.id == miembro?.rolId }, roles, motores,
                tareas.filter { actual in it.responsables }, entregas.filter { it.autorId == actual },
                proyectos.filter { actual in it.integrantes }, pestana, filtro
            )
        },
        CUSMiembroFichaUiState()
    )

    fun cargar(miembroId: Int) {
        if (id.value != miembroId) vista.value = "Resumen" to Filtro()
        id.value = miembroId
    }

    fun pestana(valor: String) = vista.update { valor to Filtro() }
    fun filtrar(filtro: Filtro) = vista.update { it.first to filtro }

    fun guardar(miembro: Miembro) = accion("Guardando...") {
        equipoRepository.guardarMiembro(miembro)
        Notificacion("Guardado", miembro.nombre, NotificationType.Exitoso)
    }

    fun cambiarPalabra(miembro: Miembro, palabra: EstadoPalabra) = equipoRepository.guardarMiembro(miembro.copy(palabra = palabra))

    fun eliminar(miembroId: Int, alTerminar: () -> Unit) = accion("Quitando del equipo...") {
        alTerminar()
        equipoRepository.eliminarMiembro(miembroId)
    }
}
