package com.gooservis.andestral.presentation.screens.general.andestral

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gooservis.andestral.data.repository.general.default.DefaultRepository
import com.gooservis.andestral.librery.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DefaultUiState(
    val cargando: Boolean = true,
    val nombre: String = "",
    val valor: String = "",
    val servidorDisponible: Boolean? = null,
    val verificando: Boolean = false,
    val mensaje: DefaultMensaje? = null
)

data class DefaultMensaje(
    val titulo: String,
    val descripcion: String,
    val exitoso: Boolean
)

class DefaultViewModel(
    private val repository: DefaultRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DefaultUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            when (val resultado = repository.getDefault().first()) {
                is Resource.Success -> _uiState.update {
                    it.copy(
                        cargando = false,
                        nombre = resultado.data?.nombre.orEmpty(),
                        valor = resultado.data?.valor.orEmpty()
                    )
                }
                else -> _uiState.update {
                    it.copy(
                        cargando = false,
                        mensaje = DefaultMensaje("Error", resultado.message ?: "No fue posible cargar la información", false)
                    )
                }
            }
        }
    }

    fun verificarServidor() {
        viewModelScope.launch {
            _uiState.update { it.copy(verificando = true) }
            val resultado = repository.servidorDisponible().first()
            val disponible = (resultado as? Resource.Success)?.data == true
            _uiState.update {
                it.copy(
                    verificando = false,
                    servidorDisponible = disponible,
                    mensaje = if (disponible) {
                        DefaultMensaje("Servidor disponible", "La conexión con el servidor es correcta", true)
                    } else {
                        DefaultMensaje("Sin conexión", resultado.message ?: "No fue posible conectar con el servidor", false)
                    }
                )
            }
        }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
