package com.gooservis.andestral.presentation.screens.customer.perfil.seguridad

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

data class Sesion(val nombre: String, val detalle: String, val computadora: Boolean, val actual: Boolean = false)

data class AccesoCuenta(val equipo: String, val metodo: String, val lugar: String, val cuando: String, val permitido: Boolean)

data class CUSPerfilSeguridadUiState(
    val pestana: String = "Contraseña",
    val actual: String = "",
    val nueva: String = "",
    val repetir: String = "",
    val dosFactores: Boolean = true,
    val huella: Boolean = true,
    val filtro: Filtro = Filtro(),
    val sesiones: List<Sesion> = listOf(
        Sesion("Este equipo", "Santo Domingo · Activo ahora", true, true),
        Sesion("Teléfono Android", "Santiago · Hace 2 horas", false),
        Sesion("Tableta", "La Vega · Ayer", false)
    ),
    val accesos: List<AccesoCuenta> = listOf(
        AccesoCuenta("Este equipo", "Contraseña y código", "Santo Domingo", "Hoy 8:02 a. m.", true),
        AccesoCuenta("Teléfono Android", "Huella", "Santiago", "Hoy 7:15 a. m.", true),
        AccesoCuenta("Equipo desconocido", "Contraseña", "Miami", "Ayer 11:48 p. m.", false),
        AccesoCuenta("Tableta", "Huella", "La Vega", "Ayer 3:20 p. m.", true),
        AccesoCuenta("Este equipo", "Contraseña y código", "Santo Domingo", "10 dic", true)
    )
) {
    val puntaje: Int get() = 40 + (if (dosFactores) 30 else 0) + (if (huella) 15 else 0) + (if (sesiones.size <= 2) 15 else 5)
}

class CUSPerfilSeguridadViewModel(private val sesionRepository: SesionRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(sesionRepository.estado.value.usuario.let { CUSPerfilSeguridadUiState(dosFactores = it.dosFactores, huella = it.huella) })
    val uiState = _uiState.asStateFlow()

    fun cambiar(cambio: (CUSPerfilSeguridadUiState) -> CUSPerfilSeguridadUiState) = _uiState.update(cambio)
    fun filtrar(filtro: Filtro) = _uiState.update { it.copy(filtro = filtro) }

    fun dosFactores(activo: Boolean) = accion(if (activo) "Activando..." else "Desactivando...") {
        _uiState.update { it.copy(dosFactores = activo) }
        sesionRepository.actualizar(sesionRepository.estado.value.usuario.copy(dosFactores = activo))
        Notificacion("Verificación en dos pasos", if (activo) "Quedó activada." else "Quedó desactivada.", NotificationType.Exitoso)
    }

    fun huella(activa: Boolean) {
        viewModelScope.launch {
            if (activa && !autenticarHuella("Activar el acceso con huella")) {
                Notificacion("Huella", "No se pudo verificar la huella.", NotificationType.Error)
                return@launch
            }
            _uiState.update { it.copy(huella = activa) }
            sesionRepository.actualizar(sesionRepository.estado.value.usuario.copy(huella = activa))
        }
    }

    fun cambiarClave() {
        val s = _uiState.value
        if (s.actual.isBlank() || !claveValida(s.nueva, s.repetir)) {
            Notificacion("Revisa los datos", "La contraseña no cumple los requisitos.", NotificationType.Advertencia)
            return
        }
        accion("Actualizando...") {
            _uiState.update { it.copy(actual = "", nueva = "", repetir = "") }
            Notificacion("Listo", "Tu contraseña se actualizó.", NotificationType.Exitoso)
        }
    }

    fun cerrar(sesion: Sesion) = accion("Cerrando sesión...") { _uiState.update { it.copy(sesiones = it.sesiones - sesion) } }

    fun cerrarOtras() = accion("Cerrando sesiones...") { _uiState.update { it.copy(sesiones = it.sesiones.filter { s -> s.actual }) } }
}
