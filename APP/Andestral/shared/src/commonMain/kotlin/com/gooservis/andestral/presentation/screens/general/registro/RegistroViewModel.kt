package com.gooservis.andestral.presentation.screens.general.registro

import com.gooservis.andestral.librery.Resource
import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.sesion.SesionRepository
import com.gooservis.andestral.data.repository.customer.sesion.Registro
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
    val desafio: String = "",
    val mensaje: String? = null,
    val registrado: Boolean = false
)

class RegistroViewModel(private val sesionRepository: SesionRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState = _uiState.asStateFlow()

    fun cambiar(cambio: (RegistroUiState) -> RegistroUiState) = _uiState.update { cambio(it).copy(mensaje = null) }

    fun atras(salir: () -> Unit) = if (_uiState.value.paso == 0) salir() else cambiar { it.copy(paso = it.paso - 1) }

    private fun datos() = _uiState.value.let { s ->
        Registro(s.nombres.trim(), s.apellidos.trim(), s.correo.trim(), s.clave, s.empresa.trim(), s.pais, s.prefijo, s.telefono.trim())
    }

    private fun error(mensaje: String) = _uiState.update { it.copy(mensaje = mensaje) }

    fun continuar() {
        val s = _uiState.value
        val fallo = when (s.paso) {
            0 -> if (s.nombres.isBlank() || s.apellidos.isBlank()) "Escribe tus nombres y apellidos." else if (!s.correo.contains("@")) "Escribe un correo válido." else null
            1 -> if (!claveValida(s.clave, s.repetir)) "La contraseña no cumple los requisitos." else null
            else -> if (s.codigo.length < 6) "Escribe el código de 6 dígitos." else null
        }
        if (fallo != null) {
            error(fallo)
            return
        }
        when (s.paso) {
            0 -> cambiar { it.copy(paso = 1) }
            1 -> accion("Enviando código...") {
                when (val respuesta = sesionRepository.registrar(datos())) {
                    is Resource.Success -> cambiar { it.copy(paso = 2, desafio = respuesta.data.orEmpty(), codigo = "") }
                    else -> error(respuesta.message.orEmpty())
                }
            }
            else -> accion("Creando tu cuenta...") {
                val respuesta = sesionRepository.confirmarRegistro(datos(), s.desafio, s.codigo)
                if (respuesta is Resource.Error) error(respuesta.message.orEmpty())
                else _uiState.update { it.copy(registrado = true) }
            }
        }
    }
}
