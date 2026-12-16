package com.gooservis.andestral.presentation.screens.customer.perfil.seguridad

import com.gooservis.andestral.librery.Resource
import com.gooservis.andestral.data.repository.customer.sesion.SesionAbierta
import com.gooservis.andestral.data.repository.customer.sesion.AccesoCuenta
import androidx.compose.foundation.layout.size
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gooservis.andestral.data.repository.customer.sesion.SesionRepository
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import com.gooservis.andestral.presentation.component.claveValida
import com.gooservis.andestral.shared.autenticarHuella
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CUSPerfilSeguridadUiState(
    val pestana: String = "Contraseña",
    val actual: String = "",
    val nueva: String = "",
    val repetir: String = "",
    val dosFactores: Boolean = false,
    val huella: Boolean = false,
    val filtro: Filtro = Filtro(),
    val sesiones: List<SesionAbierta> = emptyList(),
    val accesos: List<AccesoCuenta> = emptyList()
) {
    val puntaje: Int get() = 40 + (if (dosFactores) 30 else 0) + (if (huella) 15 else 0) + (if (sesiones.size <= 2) 15 else 5)
}

class CUSPerfilSeguridadViewModel(private val sesionRepository: SesionRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(CUSPerfilSeguridadUiState())
    val uiState = _uiState.asStateFlow()
    private var desafio = ""

    init {
        viewModelScope.launch {
            sesionRepository.estado.collect { estado -> _uiState.update { it.copy(dosFactores = estado.usuario.dosFactores, huella = estado.usuario.huella) } }
        }
        viewModelScope.launch {
            sesionRepository.seguridad.collect { seguridad -> _uiState.update { it.copy(sesiones = seguridad.sesiones, accesos = seguridad.accesos) } }
        }
        viewModelScope.launch { sesionRepository.cargarSeguridad() }
    }

    fun cambiar(cambio: (CUSPerfilSeguridadUiState) -> CUSPerfilSeguridadUiState) = _uiState.update(cambio)
    fun filtrar(filtro: Filtro) = _uiState.update { it.copy(filtro = filtro) }

    private fun fallo(respuesta: Resource<*>): Boolean {
        if (respuesta !is Resource.Error) return false
        Notificacion("No se pudo completar", respuesta.message.orEmpty(), NotificationType.Error)
        return true
    }

    fun pedirCodigo() = accion("Enviando código...") {
        val respuesta = sesionRepository.pedirCodigoDosFactores()
        if (!fallo(respuesta)) desafio = respuesta.data.orEmpty()
    }

    fun dosFactores(activo: Boolean, codigo: String) = accion(if (activo) "Activando..." else "Desactivando...") {
        if (!fallo(sesionRepository.dosFactores(activo, desafio, codigo))) {
            Notificacion("Verificación en dos pasos", if (activo) "Quedó activada." else "Quedó desactivada.", NotificationType.Exitoso)
        }
    }

    fun huella(activa: Boolean) {
        viewModelScope.launch {
            if (activa && !autenticarHuella("Activar el acceso con huella")) {
                Notificacion("Huella", "No se pudo verificar la huella.", NotificationType.Error)
                return@launch
            }
            fallo(if (activa) sesionRepository.activarHuella() else sesionRepository.desactivarHuella())
        }
    }

    fun cambiarClave() {
        val s = _uiState.value
        if (s.actual.isBlank() || !claveValida(s.nueva, s.repetir)) {
            Notificacion("Revisa los datos", "La contraseña no cumple los requisitos.", NotificationType.Advertencia)
            return
        }
        accion("Actualizando...") {
            if (!fallo(sesionRepository.cambiarClave(s.actual, s.nueva))) {
                _uiState.update { it.copy(actual = "", nueva = "", repetir = "") }
                sesionRepository.cargarSeguridad()
                Notificacion("Listo", "Tu contraseña se actualizó.", NotificationType.Exitoso)
            }
        }
    }

    fun cerrar(sesion: SesionAbierta) = accion("Cerrando sesión...") { fallo(sesionRepository.cerrarSesion(sesion.id)) }

    fun cerrarOtras() = accion("Cerrando sesiones...") { fallo(sesionRepository.cerrarOtras()) }
}
