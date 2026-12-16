package com.gooservis.andestral.presentation.screens.customer.equipo

import androidx.compose.foundation.layout.size
import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.equipo.Rol
import com.gooservis.andestral.data.repository.customer.motores.Motor
import com.gooservis.andestral.data.repository.customer.motores.MotorRepository
import com.gooservis.andestral.data.repository.customer.proyectos.EstadoTarea
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.cargaInicial
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

data class CargaMiembro(val miembro: Miembro, val rol: String, val abiertas: Int, val avance: Float)

data class CUSEquipoUiState(
    val cargando: Boolean = true,
    val pestana: String = "Agentes",
    val filtro: Filtro = Filtro(),
    val miembros: List<CargaMiembro> = emptyList(),
    val roles: List<Rol> = emptyList(),
    val porRol: Map<Int, Int> = emptyMap(),
    val motores: List<Motor> = emptyList()
)

class CUSEquipoViewModel(
    private val equipoRepository: EquipoRepository,
    proyectoRepository: ProyectoRepository,
    motorRepository: MotorRepository
) : ViewModel() {
    private val vista = MutableStateFlow("Agentes" to Filtro())
    private val equipo = combine(equipoRepository.miembros, equipoRepository.roles) { m, r -> m to r }
    val uiState = estado(
        combine(cargaInicial(), vista, equipo, proyectoRepository.tareas, motorRepository.motores) { cargando, (tab, filtro), (miembros, roles), tareas, motores ->
            val conexion = listOf("Conectados", "Fuera")
            val lista = miembros.filter { m ->
                m.agente == (tab == "Agentes") && filtro.texto(m.nombre, m.especialidad, m.motor) &&
                    filtro.elige(roles.map { it.nombre }, roles.firstOrNull { it.id == m.rolId }?.nombre.orEmpty()) &&
                    filtro.elige(miembros.map { it.motor }, m.motor) &&
                    filtro.elige(conexion, if (m.conectado) conexion[0] else conexion[1])
            }.map { m ->
                val suyas = tareas.filter { m.id in it.responsables }
                val avance = if (suyas.isEmpty()) 0f else suyas.sumOf { it.avance.toDouble() }.toFloat() / suyas.size
                CargaMiembro(m, roles.firstOrNull { it.id == m.rolId }?.nombre ?: "Sin rol", suyas.count { it.estado != EstadoTarea.Hecha }, avance)
            }
            CUSEquipoUiState(cargando, tab, filtro, lista, roles, miembros.groupingBy { it.rolId }.eachCount(), motores)
        },
        CUSEquipoUiState()
    )

    fun guardar(miembro: Miembro) = accion("Guardando...") {
        equipoRepository.guardarMiembro(miembro)
        Notificacion("Guardado", miembro.nombre, NotificationType.Exitoso)
    }

    fun pestana(valor: String) = vista.update { valor to Filtro() }
    fun filtrar(filtro: Filtro) = vista.update { it.first to filtro }
}
