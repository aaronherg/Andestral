package com.gooservis.andestral.presentation.screens.customer.equipo.rol

import androidx.compose.foundation.layout.size
import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.GrupoAcciones
import com.gooservis.andestral.data.repository.customer.equipo.Nivel
import com.gooservis.andestral.data.repository.customer.equipo.Rol
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CUSRolUiState(val rol: Rol = Rol(0, "", ""), val guardado: Boolean = false)

class CUSRolViewModel(private val equipoRepository: EquipoRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(CUSRolUiState())
    val uiState = _uiState.asStateFlow()
    private var cargado = false

    fun cargar(id: Int) {
        if (cargado) return
        cargado = true
        equipoRepository.roles.value.firstOrNull { it.id == id }?.let { rol -> _uiState.update { it.copy(rol = rol) } }
    }

    fun cambiar(cambio: (Rol) -> Rol) = _uiState.update { it.copy(rol = cambio(it.rol)) }

    fun alternar(accion: String) = cambiar {
        val siguiente = Nivel.entries[(it.nivel(accion).ordinal + 1) % Nivel.entries.size]
        it.copy(acciones = it.acciones + (accion to siguiente))
    }

    fun grupo(grupo: GrupoAcciones, nivel: Nivel) = cambiar { it.copy(acciones = it.acciones + grupo.acciones.associateWith { nivel }) }

    fun guardar() {
        val rol = _uiState.value.rol
        if (rol.nombre.isBlank()) {
            Notificacion("Faltan datos", "El rol necesita un nombre.", NotificationType.Advertencia)
            return
        }
        accion("Guardando rol...") {
            equipoRepository.guardarRol(rol)
            Notificacion("Guardado", rol.nombre, NotificationType.Exitoso)
            _uiState.update { it.copy(guardado = true) }
        }
    }
}
