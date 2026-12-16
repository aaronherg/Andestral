package com.gooservis.andestral.presentation.screens.general.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gooservis.andestral.data.repository.customer.sesion.SesionRepository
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

enum class LoginMode { Acceso, MetodoDosFactores, CodigoDosFactores, RecuperarCorreo, RecuperarCodigo, RecuperarClave }

data class LoginUiState(
    val mode: LoginMode = LoginMode.Acceso,
    val usuario: String = "",
    val contrasena: String = "",
    val correo: String = "",
    val codigo: String = "",
    val nuevaContrasena: String = "",
    val repetirContrasena: String = "",
    val medio: String = "",
    val huellaDisponible: Boolean = true,
    val mensaje: String? = null,
    val ingresado: Boolean = false
)

private const val CODIGO_DEMO = "123456"

class LoginViewModel(private val sesionRepository: SesionRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState(huellaDisponible = sesionRepository.estado.value.usuario.huella))
    val uiState = _uiState.asStateFlow()

    fun onUsuarioChange(valor: String) = _uiState.update { it.copy(usuario = valor, mensaje = null) }
    fun onContrasenaChange(valor: String) = _uiState.update { it.copy(contrasena = valor, mensaje = null) }
    fun onCorreoChange(valor: String) = _uiState.update { it.copy(correo = valor, mensaje = null) }
    fun onCodigoChange(valor: String) = _uiState.update { it.copy(codigo = valor.filter(Char::isDigit).take(6), mensaje = null) }
    fun onNuevaChange(valor: String) = _uiState.update { it.copy(nuevaContrasena = valor, mensaje = null) }
    fun onRepetirChange(valor: String) = _uiState.update { it.copy(repetirContrasena = valor, mensaje = null) }
    fun volver() = _uiState.update { LoginUiState(usuario = it.usuario, huellaDisponible = it.huellaDisponible) }
    fun recuperar() = _uiState.update { it.copy(mode = LoginMode.RecuperarCorreo, mensaje = null) }

    fun seleccionarMetodo(medio: String) = accion("Enviando código...") {
        _uiState.update { it.copy(mode = LoginMode.CodigoDosFactores, medio = medio, codigo = "") }
    }

    fun huella() {
        viewModelScope.launch {
            if (autenticarHuella("Entrar a Andestral")) entrar()
            else _uiState.update { it.copy(mensaje = "No se pudo verificar la huella.") }
        }
    }

    fun continuar() {
        val s = _uiState.value
        when (s.mode) {
            LoginMode.Acceso ->
                if (s.usuario.isBlank() || s.contrasena.isBlank()) error("Escribe tu usuario y tu contraseña.")
                else accion("Verificando...") {
                    if (sesionRepository.estado.value.usuario.dosFactores) _uiState.update { it.copy(mode = LoginMode.MetodoDosFactores, mensaje = null) }
                    else entrar()
                }
            LoginMode.CodigoDosFactores ->
                if (s.codigo != CODIGO_DEMO) error("Código incorrecto.") else accion("Confirmando acceso...") { entrar() }
            LoginMode.RecuperarCorreo ->
                if (!s.correo.contains("@")) error("Escribe un correo válido.")
                else accion("Enviando código...") { _uiState.update { it.copy(mode = LoginMode.RecuperarCodigo, codigo = "") } }
            LoginMode.RecuperarCodigo ->
                if (s.codigo != CODIGO_DEMO) error("Código incorrecto.") else _uiState.update { it.copy(mode = LoginMode.RecuperarClave, mensaje = null) }
            LoginMode.RecuperarClave ->
                if (!claveValida(s.nuevaContrasena, s.repetirContrasena)) error("La contraseña no cumple los requisitos.")
                else accion("Actualizando...") {
                    volver()
                    Notificacion("Listo", "Tu contraseña se actualizó.", NotificationType.Exitoso)
                }
            LoginMode.MetodoDosFactores -> Unit
        }
    }

    private fun error(mensaje: String) = _uiState.update { it.copy(mensaje = mensaje) }

    private fun entrar() {
        sesionRepository.iniciar()
        _uiState.update { it.copy(ingresado = true) }
    }
}
