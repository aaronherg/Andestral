package com.gooservis.andestral.presentation.screens.general.login

import com.gooservis.andestral.librery.Resource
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

enum class LoginMode { Acceso, CodigoDosFactores, RecuperarCorreo, RecuperarCodigo, RecuperarClave }

data class LoginUiState(
    val mode: LoginMode = LoginMode.Acceso,
    val usuario: String = "",
    val contrasena: String = "",
    val correo: String = "",
    val codigo: String = "",
    val nuevaContrasena: String = "",
    val repetirContrasena: String = "",
    val desafio: String = "",
    val huellaDisponible: Boolean = false,
    val mensaje: String? = null,
    val ingresado: Boolean = false
)

class LoginViewModel(private val sesionRepository: SesionRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sesionRepository.estado.collect { estado -> _uiState.update { it.copy(huellaDisponible = estado.usuario.huella) } }
        }
    }

    fun onUsuarioChange(valor: String) = _uiState.update { it.copy(usuario = valor, mensaje = null) }
    fun onContrasenaChange(valor: String) = _uiState.update { it.copy(contrasena = valor, mensaje = null) }
    fun onCorreoChange(valor: String) = _uiState.update { it.copy(correo = valor, mensaje = null) }
    fun onCodigoChange(valor: String) = _uiState.update { it.copy(codigo = valor.filter(Char::isDigit).take(6), mensaje = null) }
    fun onNuevaChange(valor: String) = _uiState.update { it.copy(nuevaContrasena = valor, mensaje = null) }
    fun onRepetirChange(valor: String) = _uiState.update { it.copy(repetirContrasena = valor, mensaje = null) }
    fun volver() = _uiState.update { LoginUiState(usuario = it.usuario, huellaDisponible = it.huellaDisponible) }
    fun recuperar() = _uiState.update { it.copy(mode = LoginMode.RecuperarCorreo, mensaje = null) }

    fun huella() {
        viewModelScope.launch {
            if (!autenticarHuella("Entrar a Andestral")) error("No se pudo verificar la huella.")
            else accion("Verificando...") {
                val respuesta = sesionRepository.ingresarConHuella()
                if (respuesta is Resource.Error) error(respuesta.message.orEmpty()) else entrar()
            }
        }
    }

    fun continuar() {
        val s = _uiState.value
        when (s.mode) {
            LoginMode.Acceso ->
                if (s.usuario.isBlank() || s.contrasena.isBlank()) error("Escribe tu correo y tu contraseña.")
                else accion("Verificando...") {
                    when (val respuesta = sesionRepository.ingresar(s.usuario.trim(), s.contrasena)) {
                        is Resource.Success -> {
                            val desafio = respuesta.data.orEmpty()
                            if (desafio.isEmpty()) entrar()
                            else _uiState.update { it.copy(mode = LoginMode.CodigoDosFactores, desafio = desafio, codigo = "", mensaje = null) }
                        }
                        else -> error(respuesta.message.orEmpty())
                    }
                }
            LoginMode.CodigoDosFactores ->
                if (s.codigo.length < 6) error("Escribe el código de 6 dígitos.")
                else accion("Confirmando acceso...") {
                    val respuesta = sesionRepository.confirmarIngreso(s.desafio, s.codigo)
                    if (respuesta is Resource.Error) error(respuesta.message.orEmpty()) else entrar()
                }
            LoginMode.RecuperarCorreo ->
                if (!s.correo.contains("@")) error("Escribe un correo válido.")
                else accion("Enviando código...") {
                    when (val respuesta = sesionRepository.recuperar(s.correo.trim())) {
                        is Resource.Success -> _uiState.update { it.copy(mode = LoginMode.RecuperarCodigo, desafio = respuesta.data.orEmpty(), codigo = "", mensaje = null) }
                        else -> error(respuesta.message.orEmpty())
                    }
                }
            LoginMode.RecuperarCodigo ->
                if (s.codigo.length < 6) error("Escribe el código de 6 dígitos.")
                else accion("Comprobando...") {
                    val respuesta = sesionRepository.validarRecuperacion(s.desafio, s.codigo)
                    if (respuesta is Resource.Error) error(respuesta.message.orEmpty())
                    else _uiState.update { it.copy(mode = LoginMode.RecuperarClave, mensaje = null) }
                }
            LoginMode.RecuperarClave ->
                if (!claveValida(s.nuevaContrasena, s.repetirContrasena)) error("La contraseña no cumple los requisitos.")
                else accion("Actualizando...") {
                    val respuesta = sesionRepository.restablecer(s.desafio, s.codigo, s.nuevaContrasena)
                    if (respuesta is Resource.Error) error(respuesta.message.orEmpty())
                    else {
                        volver()
                        Notificacion("Listo", "Tu contraseña se actualizó.", NotificationType.Exitoso)
                    }
                }
        }
    }

    private fun error(mensaje: String) = _uiState.update { it.copy(mensaje = mensaje) }

    private fun entrar() {
        _uiState.update { it.copy(ingresado = true) }
    }
}
