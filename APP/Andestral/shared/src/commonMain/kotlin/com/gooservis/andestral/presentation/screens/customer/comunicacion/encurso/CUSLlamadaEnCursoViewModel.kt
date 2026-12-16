package com.gooservis.andestral.presentation.screens.customer.comunicacion.encurso

import com.gooservis.andestral.librery.LLAMADA_VIVA
import com.gooservis.andestral.librery.LineaViva
import com.gooservis.andestral.librery.SesionViva
import com.gooservis.andestral.librery.EnVivo
import com.gooservis.andestral.data.repository.customer.voz.VozRepository
import com.gooservis.andestral.data.repository.customer.voz.TurnoVoz
import com.gooservis.andestral.librery.Conversador
import com.gooservis.andestral.librery.Reaccion
import com.gooservis.andestral.shared.Dicho
import com.gooservis.andestral.shared.crearOido
import kotlinx.coroutines.flow.catch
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
    val callado: Boolean = false,
    val parcial: String = "",
    val aviso: String = "",
    val hablando: Boolean = false
)

class CUSLlamadaEnCursoViewModel(
    private val equipoRepository: EquipoRepository,
    private val llamadaRepository: LlamadaRepository,
    vozRepository: VozRepository,
    private val enVivo: EnVivo
) : ViewModel() {
    private val _uiState = MutableStateFlow(CUSLlamadaEnCursoUiState())
    val uiState = _uiState.asStateFlow()
    private val conversador = Conversador(vozRepository)
    private var reloj: Job? = null
    private var escucha: Job? = null
    private var respuesta: Job? = null

    fun iniciar(miembroId: Int) {
        if (reloj != null && _uiState.value.miembro?.id == miembroId) return
        val miembro = equipoRepository.miembros.value.firstOrNull { it.id == miembroId } ?: return
        if (reloj != null) colgar()
        conversador.olvidar()
        val previa = enVivo.leer()?.takeIf { it.tipo == LLAMADA_VIVA && it.id == miembroId }
        _uiState.update { s ->
            s.copy(miembro = miembro, segundos = previa?.segundos ?: 0, frases = previa?.lineas.orEmpty().map { Frase(it.delAgente, it.texto) })
        }
        reloj = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update { it.copy(segundos = it.segundos + 1) }
            }
        }
        escucha = viewModelScope.launch {
            crearOido().escuchar()
                .catch { error -> _uiState.update { it.copy(aviso = error.message ?: "No se pudo usar el micrófono.") } }
                .collect(::oir)
        }
        responder(
            if (previa == null) "Acabo de llamarte. Salúdame en una frase corta." else "Se cortó la llamada y ya volvimos. Di en una frase corta por dónde íbamos.",
            visible = false
        )
    }

    private fun oir(dicho: Dicho) {
        if (dicho.voz) {
            if (!_uiState.value.silenciado && conversador.interrumpidoPorVoz()) interrumpir()
            return
        }
        if (dicho.aviso) {
            _uiState.update { it.copy(aviso = dicho.texto) }
            return
        }
        val s = _uiState.value
        if (s.silenciado) return
        when (conversador.oido(dicho.texto, dicho.final, listOfNotNull(s.miembro?.nombre))) {
            Reaccion.Ignorar -> if (dicho.final) _uiState.update { it.copy(parcial = "") }
            Reaccion.Interrumpe -> {
                interrumpir()
                if (dicho.final) responder(dicho.texto) else _uiState.update { it.copy(parcial = dicho.texto) }
            }
            Reaccion.Escuchar -> if (dicho.final) responder(dicho.texto) else _uiState.update { it.copy(parcial = dicho.texto) }
        }
    }

    private fun interrumpir() {
        respuesta?.cancel()
        conversador.callar()
        _uiState.update { it.copy(hablando = false) }
    }

    private fun responder(texto: String, visible: Boolean = true) {
        val miembro = _uiState.value.miembro ?: return
        interrumpir()
        val historial = _uiState.value.frases.map { TurnoVoz(it.delAgente, it.texto) }
        _uiState.update { it.copy(frases = if (visible) it.frases + Frase(false, texto) else it.frases, parcial = "", hablando = true) }
        guardar()
        respuesta = viewModelScope.launch {
            var primera = true
            val fallo = conversador.hablar(miembro.id, texto, historial, { !_uiState.value.callado }) { frase ->
                val nueva = primera
                primera = false
                _uiState.update { s ->
                    s.copy(frases = if (nueva) s.frases + Frase(true, frase) else s.frases.dropLast(1) + Frase(true, s.frases.last().texto + " " + frase))
                }
            }
            _uiState.update { it.copy(hablando = false, aviso = fallo) }
            guardar()
        }
    }

    private fun guardar() {
        val s = _uiState.value
        val miembro = s.miembro ?: return
        enVivo.guardar(SesionViva(LLAMADA_VIVA, miembro.id, s.frases.takeLast(40).map { LineaViva(if (it.delAgente) miembro.nombre else "Tú", it.texto, it.delAgente) }, segundos = s.segundos))
    }

    fun silenciar() = _uiState.update { it.copy(silenciado = !it.silenciado, parcial = "") }
    fun altavoz() = _uiState.update { it.copy(altavoz = !it.altavoz) }

    fun callar() {
        _uiState.update { it.copy(callado = !it.callado) }
        if (_uiState.value.callado) conversador.callar()
    }

    fun colgar() {
        reloj?.cancel()
        reloj = null
        escucha?.cancel()
        interrumpir()
        val s = _uiState.value
        val miembro = s.miembro ?: return
        _uiState.value = CUSLlamadaEnCursoUiState()
        enVivo.borrar()
        llamadaRepository.registrar(Llamada(0, miembro.id, "Llamada con ${miembro.nombre}", "Ahora", "${s.segundos / 60} min ${s.segundos % 60} s", TipoLlamada.Saliente, s.frases.lastOrNull()?.texto.orEmpty()))
    }
}
