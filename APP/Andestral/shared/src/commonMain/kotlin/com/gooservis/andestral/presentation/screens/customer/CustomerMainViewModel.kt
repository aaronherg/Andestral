package com.gooservis.andestral.presentation.screens.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.sesion.SesionRepository
import com.gooservis.andestral.librery.estado
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CustomerMainUiState(val nombre: String = "", val empresa: String = "", val agentesConectados: Int = 0)

class CustomerMainViewModel(
    private val sesionRepository: SesionRepository,
    equipoRepository: EquipoRepository
) : ViewModel() {
    val uiState = combine(sesionRepository.estado, equipoRepository.miembros) { sesion, miembros ->
        CustomerMainUiState(sesion.usuario.completo, sesion.usuario.empresa, miembros.count { it.agente && it.conectado })
    }.stateIn(viewModelScope, SharingStarted.Eagerly, CustomerMainUiState())

    fun cerrarSesion() = sesionRepository.cerrar()
}
