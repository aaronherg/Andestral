package com.gooservis.andestral.presentation.screens.customer.perfil

import com.gooservis.andestral.librery.Resource
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.foundation.layout.size
import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.data.repository.customer.sesion.SesionRepository
import com.gooservis.andestral.data.repository.customer.sesion.Usuario
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.cargaInicial
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

data class CUSPerfilUiState(
    val cargando: Boolean = true,
    val usuario: Usuario = Usuario(),
    val proyectos: Int = 0,
    val agentes: Int = 0
) {
    val porcentaje: Int
        get() = with(usuario) { listOf(nombres, apellidos, documento, correo, telefono, direccion, empresa).count { it.isNotBlank() } * 100 / 7 }
}

class CUSPerfilViewModel(
    private val sesionRepository: SesionRepository,
    proyectoRepository: ProyectoRepository,
    equipoRepository: EquipoRepository
) : ViewModel() {
    private val editado = MutableStateFlow(sesionRepository.estado.value.usuario)
    val uiState = estado(
        combine(cargaInicial(), editado, proyectoRepository.proyectos, equipoRepository.miembros) { cargando, usuario, proyectos, miembros ->
            CUSPerfilUiState(cargando, usuario, proyectos.size, miembros.count { it.agente })
        },
        CUSPerfilUiState()
    )

    init {
        viewModelScope.launch {
            sesionRepository.estado.map { it.usuario }.distinctUntilChanged().collect { editado.value = it }
        }
    }

    fun cambiar(cambio: (Usuario) -> Usuario) = editado.update(cambio)

    fun guardar() {
        val u = editado.value
        if (u.nombres.isBlank() || u.apellidos.isBlank() || !u.correo.contains("@")) {
            Notificacion("Revisa los datos", "Nombres, apellidos y correo son obligatorios.", NotificationType.Advertencia)
            return
        }
        accion("Guardando...") {
            val respuesta = sesionRepository.actualizar(u)
            if (respuesta is Resource.Error) Notificacion("No se guardó", respuesta.message.orEmpty(), NotificationType.Error)
            else Notificacion("Guardado", "Tu perfil se actualizó.", NotificationType.Exitoso)
        }
    }
}
