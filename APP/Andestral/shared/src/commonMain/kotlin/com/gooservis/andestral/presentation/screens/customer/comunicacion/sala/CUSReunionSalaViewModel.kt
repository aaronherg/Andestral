package com.gooservis.andestral.presentation.screens.customer.comunicacion.sala

import com.gooservis.andestral.data.repository.customer.voz.VozRepository
import com.gooservis.andestral.data.repository.customer.voz.TurnoVoz
import com.gooservis.andestral.librery.Conversador
import com.gooservis.andestral.shared.Dicho
import com.gooservis.andestral.shared.crearOido
import kotlinx.coroutines.flow.catch
import com.gooservis.andestral.data.repository.customer.proyectos.LIDER
import androidx.compose.foundation.layout.size
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.EstadoPalabra
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.proyectos.Nota
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.data.repository.customer.proyectos.Tarea
import com.gooservis.andestral.data.repository.customer.reuniones.Reunion
import com.gooservis.andestral.data.repository.customer.reuniones.ReunionRepository
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class Participante(
    val miembro: Miembro,
    val rol: String = "",
    val silenciado: Boolean = false,
    val manoLevantada: Boolean = false,
    val reaccion: Icono? = null,
    val intervenciones: Int = 0
)

data class Intervencion(val autor: String, val texto: String, val delAgente: Boolean)

data class CUSReunionSalaUiState(
    val reunion: Reunion? = null,
    val participantes: List<Participante> = emptyList(),
    val disponibles: List<Miembro> = emptyList(),
    val hablaId: Int? = null,
    val fraseActual: String = "",
    val fijadoId: Int? = null,
    val cola: List<Int> = emptyList(),
    val intervenciones: List<Intervencion> = emptyList(),
    val acuerdos: List<String> = emptyList(),
    val panel: String? = null,
    val micro: Boolean = true,
    val porTurnos: Boolean = false,
    val todosCallados: Boolean = false,
    val tema: Int = 0,
    val segundos: Int = 0,
    val vistaOrador: Boolean = false
)

class CUSReunionSalaViewModel(
    private val reunionRepository: ReunionRepository,
    private val equipoRepository: EquipoRepository,
    private val proyectoRepository: ProyectoRepository,
    vozRepository: VozRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CUSReunionSalaUiState())
    val uiState = _uiState.asStateFlow()
    private var trabajo: Job? = null
    private val conversador = Conversador(vozRepository)
    private val pendientes = ArrayDeque<Pair<Int, String>>()
    private var respuesta: Job? = null
    private var escucha: Job? = null

    private fun participante(m: Miembro) = Participante(
        m,
        equipoRepository.roles.value.firstOrNull { it.id == m.rolId }?.nombre.orEmpty(),
        silenciado = m.palabra == EstadoPalabra.Silencio
    )

    fun iniciar(id: Int) {
        if (trabajo != null && _uiState.value.reunion?.id == id) return
        val reunion = reunionRepository.reuniones.value.firstOrNull { it.id == id } ?: return
        if (trabajo != null) salir()
        conversador.olvidar()
        val (dentro, fuera) = equipoRepository.miembros.value.partition { it.id in reunion.participantes }
        _uiState.update { it.copy(reunion = reunion, participantes = dentro.map(::participante), disponibles = fuera) }
        trabajo = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update { it.copy(segundos = it.segundos + 1) }
            }
        }
        escucha = viewModelScope.launch {
            crearOido().escuchar()
                .catch { error -> Notificacion("Micrófono", error.message.orEmpty(), NotificationType.Advertencia) }
                .collect(::oir)
        }
    }

    private fun oir(dicho: Dicho) {
        val s = _uiState.value
        if (dicho.aviso || !s.micro) return
        if (s.hablaId != null && conversador.esEco(dicho.texto)) return
        if (s.hablaId != null && dicho.texto.trim().contains(' ')) interrumpir()
        if (dicho.final && !conversador.esEco(dicho.texto)) enviar(dicho.texto)
    }

    private fun interrumpir() {
        respuesta?.cancel()
        respuesta = null
        conversador.callar()
        _uiState.update { it.copy(hablaId = null, fraseActual = "") }
    }

    private fun pedir(id: Int, pedido: String) {
        pendientes.addLast(id to pedido)
        siguiente()
    }

    private fun siguiente() {
        if (respuesta?.isActive == true) return
        val s = _uiState.value
        if (s.todosCallados) return
        val (id, pedido) = pendientes.removeFirstOrNull() ?: return
        val quien = s.participantes.firstOrNull { it.miembro.id == id && it.miembro.agente && !it.silenciado } ?: return siguiente()
        val historial = s.intervenciones.takeLast(20).map {
            val propio = it.autor == quien.miembro.nombre
            TurnoVoz(propio, if (propio) it.texto else "${it.autor}: ${it.texto}")
        }
        _uiState.update {
            it.copy(
                hablaId = id,
                cola = it.cola - id,
                participantes = it.participantes.map { p -> if (p.miembro.id == id) p.copy(manoLevantada = false, intervenciones = p.intervenciones + 1) else p }
            )
        }
        val contexto = "Estás en la reunión \"${s.reunion?.titulo}\". Tema actual: ${s.reunion?.temas?.getOrNull(s.tema).orEmpty()}. "
        respuesta = viewModelScope.launch {
            var primera = true
            val fallo = conversador.hablar(id, contexto + pedido, historial, { true }) { frase ->
                val nueva = primera
                primera = false
                _uiState.update {
                    val lista = if (nueva) it.intervenciones + Intervencion(quien.miembro.nombre, frase, true)
                    else it.intervenciones.dropLast(1) + Intervencion(quien.miembro.nombre, it.intervenciones.last().texto + " " + frase, true)
                    it.copy(fraseActual = frase, intervenciones = lista)
                }
            }
            _uiState.update { it.copy(hablaId = null, fraseActual = "") }
            if (fallo.isNotEmpty()) Notificacion("No pudo responder", fallo, NotificationType.Advertencia)
            respuesta = null
            siguiente()
        }
    }

    private fun cambiar(id: Int, cambio: (Participante) -> Participante) = _uiState.update { s ->
        s.copy(participantes = s.participantes.map { if (it.miembro.id == id) cambio(it) else it })
    }

    fun darPalabra(id: Int) {
        cambiar(id) { it.copy(silenciado = false) }
        _uiState.update { it.copy(todosCallados = false) }
        interrumpir()
        pendientes.clear()
        pedir(id, "Te doy la palabra. Da tu punto en pocas frases.")
    }

    fun ponerEnCola(id: Int) {
        cambiar(id) { it.copy(manoLevantada = !it.manoLevantada) }
        _uiState.update { s -> s.copy(cola = if (id in s.cola) s.cola - id else s.cola + id) }
    }

    fun silenciar(id: Int) {
        cambiar(id) { it.copy(silenciado = !it.silenciado) }
        if (_uiState.value.hablaId == id) {
            interrumpir()
            siguiente()
        }
    }

    fun fijar(id: Int) = _uiState.update { it.copy(fijadoId = if (it.fijadoId == id) null else id, vistaOrador = it.fijadoId != id) }

    fun resumen(id: Int) {
        cambiar(id) { it.copy(silenciado = false) }
        pedir(id, "Resume en pocas frases lo hablado y qué decisión hace falta.")
    }

    fun encargar(id: Int, texto: String) {
        val s = _uiState.value
        val miembro = s.participantes.firstOrNull { it.miembro.id == id }?.miembro ?: return
        val tema = texto.ifBlank { return }
        val proyecto = proyectoRepository.proyectos.value.firstOrNull { id in it.integrantes } ?: proyectoRepository.proyectos.value.firstOrNull() ?: return
        viewModelScope.launch { proyectoRepository.crearTarea(Tarea(0, proyecto.id, tema, "Encargada en la reunión \"${s.reunion?.titulo}\"", responsables = listOf(id))) }
        _uiState.update { it.copy(acuerdos = it.acuerdos + "${miembro.nombre}: $tema") }
        s.reunion?.let { reunionRepository.acordar(it.id, tema, id) }
        cambiar(id) { it.copy(reaccion = Icono.Check) }
        Notificacion("Tarea creada", "${miembro.nombre} en ${proyecto.nombre}", NotificationType.Exitoso)
    }

    fun sacar(id: Int) = _uiState.update { s ->
        val fuera = s.participantes.firstOrNull { it.miembro.id == id } ?: return@update s
        s.copy(
            participantes = s.participantes - fuera,
            disponibles = s.disponibles + fuera.miembro,
            cola = s.cola - id,
            hablaId = s.hablaId.takeIf { it != id },
            fijadoId = s.fijadoId.takeIf { it != id }
        )
    }

    fun invitar(miembro: Miembro) = _uiState.update { it.copy(participantes = it.participantes + participante(miembro), disponibles = it.disponibles - miembro) }

    fun micro() = _uiState.update { it.copy(micro = !it.micro) }
    fun turnos() = _uiState.update { it.copy(porTurnos = !it.porTurnos) }
    fun vista() = _uiState.update { it.copy(vistaOrador = !it.vistaOrador) }
    fun panel(nombre: String?) = _uiState.update { it.copy(panel = if (it.panel == nombre) null else nombre) }

    fun callarTodos() {
        val callar = !_uiState.value.todosCallados
        if (callar) {
            pendientes.clear()
            interrumpir()
        }
        _uiState.update { it.copy(todosCallados = callar, participantes = it.participantes.map { p -> p.copy(silenciado = callar) }) }
    }

    fun ronda() {
        val ids = _uiState.value.participantes.filter { !it.silenciado && it.miembro.agente }.map { it.miembro.id }
        _uiState.update { s -> s.copy(cola = ids, porTurnos = true, participantes = s.participantes.map { it.copy(manoLevantada = it.miembro.id in ids) }) }
        ids.forEach { pedir(it, "Es tu turno en la ronda. Di tu avance en pocas frases.") }
    }

    fun enviar(texto: String) {
        if (texto.isBlank()) return
        val s = _uiState.value
        val nombrado = s.participantes.firstOrNull { texto.contains(it.miembro.nombre, true) && it.miembro.agente }
        val responde = nombrado ?: s.participantes.firstOrNull { it.miembro.agente && !it.silenciado && it.miembro.palabra == EstadoPalabra.Libre }
        interrumpir()
        pendientes.clear()
        _uiState.update { it.copy(intervenciones = it.intervenciones + Intervencion("Tú", texto.trim(), false), todosCallados = false) }
        if (responde != null) pedir(responde.miembro.id, texto.trim())
    }

    fun anotar(texto: String) {
        if (texto.isBlank()) return
        _uiState.update { it.copy(acuerdos = it.acuerdos + texto.trim()) }
        _uiState.value.reunion?.let { reunionRepository.acordar(it.id, texto.trim()) }
    }

    fun siguienteTema() = _uiState.update { it.copy(tema = (it.tema + 1) % (it.reunion?.temas?.size ?: 1).coerceAtLeast(1)) }

    fun salir() {
        escucha?.cancel()
        pendientes.clear()
        interrumpir()
        trabajo?.cancel()
        trabajo = null
        _uiState.value = CUSReunionSalaUiState()
    }

    fun finalizar(alTerminar: () -> Unit) {
        val id = _uiState.value.reunion?.id ?: return
        accion("Anotando acuerdos...") {
            reunionRepository.cerrar(id)
            alTerminar()
            salir()
        }
    }
}
