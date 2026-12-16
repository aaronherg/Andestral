package com.gooservis.andestral.presentation.screens.customer.motores

import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.motores.Motor
import com.gooservis.andestral.data.repository.customer.motores.MotorRepository
import com.gooservis.andestral.data.repository.customer.trabajo.Computadora
import com.gooservis.andestral.data.repository.customer.trabajo.TrabajoRepository
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.cargaInicial
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import kotlinx.coroutines.flow.combine

data class CUSMotoresUiState(
    val cargando: Boolean = true,
    val motores: List<Motor> = emptyList(),
    val computadoras: List<Computadora> = emptyList(),
    val miembros: List<Miembro> = emptyList()
)

class CUSMotoresViewModel(
    private val motorRepository: MotorRepository,
    trabajoRepository: TrabajoRepository,
    equipoRepository: EquipoRepository
) : ViewModel() {
    val uiState = estado(
        combine(cargaInicial(), motorRepository.motores, trabajoRepository.computadoras, equipoRepository.miembros) { cargando, motores, computadoras, miembros ->
            CUSMotoresUiState(cargando, motores, computadoras, miembros)
        },
        CUSMotoresUiState()
    )

    fun guardar(motor: Motor, clave: String) = accion("Guardando...") {
        motorRepository.guardar(motor, clave)
        Notificacion("Motor listo", "${motor.nombre} ya está disponible para tu equipo.", NotificationType.Exitoso)
    }

    fun desconectar(motor: Motor) = accion("Desconectando...") { motorRepository.desconectar(motor.id) }
}
