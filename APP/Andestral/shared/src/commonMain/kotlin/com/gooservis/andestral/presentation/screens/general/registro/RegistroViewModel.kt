package com.gooservis.andestral.presentation.screens.general.registro

import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.sesion.SesionRepository
import com.gooservis.andestral.data.repository.customer.sesion.Usuario
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.presentation.component.claveValida
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RegistroUiState(
    val paso: Int = 0,
    val nombres: String = "",
    val apellidos: String = "",
    val empresa: String = "",
    val correo: String = "",
    val telefono: String = "",
    val prefijo: String = "+1",
    val pais: String = "DO",
    val clave: String = "",
    val repetir: String = "",
    val codigo: String = "",
    val mensaje: String? = null,
    val registrado: Boolean = false
)

class RegistroViewModel(private val sesionRepository: SesionRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState = _uiState.asStateFlow()

    fun cambiar(cambio: (RegistroUiState) -> RegistroUiState) = _uiState.update { cambio(it).copy(mensaje = null) }

    fun atras(salir: () -> Unit) = if (_uiState.value.paso == 0) salir() else cambiar { it.copy(paso = it.paso - 1) }

    fun continuar() {
        val s = _uiState.value
        val error = when (s.paso) {
            0 -> if (s.nombres.isBlank() || s.apellidos.isBlank()) "Escribe tus nombres y apellidos." else if (!s.correo.contains("@")) "Escribe un correo válido." else null
            1 -> if (!claveValida(s.clave, s.repetir)) "La contraseña no cumple los requisitos." else null
            else -> if (s.codigo != "123456") "Código incorrecto." else null
        }
        if (error != null) {
            _uiState.update { it.copy(mensaje = error) }
            return
        }
        if (s.paso < 2) {
            cambiar { it.copy(paso = it.paso + 1) }
        } else {
            accion("Creando tu cuenta...") {
                sesionRepository.iniciar(Usuario(s.nombres.trim(), s.apellidos.trim(), s.correo.trim(), s.telefono, s.empresa.ifBlank { "Mi empresa" }).copy(prefijo = s.prefijo, pais = s.pais))
                _uiState.update { it.copy(registrado = true) }
            }
        }
    }
}
