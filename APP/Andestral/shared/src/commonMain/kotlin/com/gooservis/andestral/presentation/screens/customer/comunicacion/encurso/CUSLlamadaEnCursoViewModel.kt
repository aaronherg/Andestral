package com.gooservis.andestral.presentation.screens.customer.comunicacion.encurso

import androidx.compose.foundation.layout.size
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.llamadas.Frase
import com.gooservis.andestral.data.repository.customer.llamadas.Llamada
import com.gooservis.andestral.data.repository.customer.llamadas.LlamadaRepository
import com.gooservis.andestral.data.repository.customer.llamadas.TipoLlamada
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CUSLlamadaEnCursoUiState(
    val miembro: Miembro? = null,
    val frases: List<Frase> = emptyList(),
    val segundos: Int = 0,
    val silenciado: Boolean = false,
    val altavoz: Boolean = false,
    val callado: Boolean = false
)

class CUSLlamadaEnCursoViewModel(
    private val equipoRepository: EquipoRepository,
    private val llamadaRepository: LlamadaRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CUSLlamadaEnCursoUiState())
    val uiState = _uiState.asStateFlow()
    private var trabajo: Job? = null

    fun iniciar(miembroId: Int) {
        if (trabajo != null && _uiState.value.miembro?.id == miembroId) return
        val miembro = equipoRepository.miembros.value.firstOrNull { it.id == miembroId } ?: return
        if (trabajo != null) colgar()
        _uiState.update { it.copy(miembro = miembro) }
        val guion = llamadaRepository.conversacion(miembroId)
        trabajo = viewModelScope.launch {
            var siguiente = 0
            while (true) {
                delay(1000)
                _uiState.update { it.copy(segundos = it.segundos + 1) }
                val s = _uiState.value
                if (s.segundos % 3 == 1 && siguiente < guion.size) {
                    val frase = guion[siguiente]
                    if (!(frase.delAgente && s.callado)) {
                        siguiente++
                        _uiState.update { it.copy(frases = it.frases + frase) }
                    }
                }
            }
        }
    }

    fun silenciar() = _uiState.update { it.copy(silenciado = !it.silenciado) }
    fun altavoz() = _uiState.update { it.copy(altavoz = !it.altavoz) }
    fun callar() = _uiState.update { it.copy(callado = !it.callado) }

    fun colgar() {
        trabajo?.cancel()
        trabajo = null
        val s = _uiState.value
        val miembro = s.miembro ?: return
        _uiState.value = CUSLlamadaEnCursoUiState()
        llamadaRepository.registrar(Llamada(0, miembro.id, "Llamada con ${miembro.nombre}", "Ahora", "${s.segundos / 60} min ${s.segundos % 60} s", TipoLlamada.Saliente, s.frases.lastOrNull()?.texto.orEmpty()))
    }
}
