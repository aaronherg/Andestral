package com.gooservis.andestral.presentation.screens.customer.comunicacion.sala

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
    private val proyectoRepository: ProyectoRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CUSReunionSalaUiState())
    val uiState = _uiState.asStateFlow()
    private var trabajo: Job? = null
    private var turno = 0
    private val frases = listOf(
        "Mi idea es empezar por lo más visible y mostrarlo pronto.",
        "De acuerdo. Puedo tenerlo listo esta semana.",
        "Ojo: eso necesita una prueba antes de publicar.",
        "Propongo repartirlo así y revisar el viernes.",
        "Yo me encargo de anotar lo que quede acordado.",
        "Si me autorizas, adelanto la parte del servidor."
    )

    private fun participante(m: Miembro) = Participante(
        m,
        equipoRepository.roles.value.firstOrNull { it.id == m.rolId }?.nombre.orEmpty(),
        silenciado = m.palabra == EstadoPalabra.Silencio
    )

    fun iniciar(id: Int) {
        if (trabajo != null && _uiState.value.reunion?.id == id) return
        val reunion = reunionRepository.reuniones.value.firstOrNull { it.id == id } ?: return
        if (trabajo != null) salir()
        turno = 0
        val (dentro, fuera) = equipoRepository.miembros.value.partition { it.id in reunion.participantes }
        _uiState.update { it.copy(reunion = reunion, participantes = dentro.map(::participante), disponibles = fuera) }
        trabajo = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update { it.copy(segundos = it.segundos + 1) }
                if (_uiState.value.segundos % 4 == 0) siguienteVoz()
            }
        }
    }

    private fun siguienteVoz() {
        val s = _uiState.value
        if (s.todosCallados) return
        val enCola = s.cola.firstOrNull { id -> s.participantes.any { it.miembro.id == id && !it.silenciado } }
        val libres = s.participantes.filter { it.miembro.agente && !it.silenciado && it.miembro.palabra == EstadoPalabra.Libre }
        val habla = enCola ?: if (s.porTurnos || libres.isEmpty()) null else libres[turno % libres.size].miembro.id
        if (habla == null) {
            _uiState.update { it.copy(hablaId = null, fraseActual = "") }
            return
        }
        hablar(habla, frases[turno % frases.size])
        turno++
    }

    private fun hablar(id: Int, frase: String) = _uiState.update { s ->
        val quien = s.participantes.firstOrNull { it.miembro.id == id } ?: return@update s
        s.copy(
            hablaId = id,
            fraseActual = frase,
            cola = s.cola - id,
            participantes = s.participantes.map { if (it.miembro.id == id) it.copy(manoLevantada = false, intervenciones = it.intervenciones + 1) else it },
            intervenciones = s.intervenciones + Intervencion(quien.miembro.nombre, frase, true)
        )
    }

    private fun cambiar(id: Int, cambio: (Participante) -> Participante) = _uiState.update { s ->
        s.copy(participantes = s.participantes.map { if (it.miembro.id == id) cambio(it) else it })
    }

    fun darPalabra(id: Int) {
        cambiar(id) { it.copy(silenciado = false) }
        _uiState.update { it.copy(todosCallados = false) }
        hablar(id, "Gracias. ${frases[turno++ % frases.size]}")
    }

    fun ponerEnCola(id: Int) {
        cambiar(id) { it.copy(manoLevantada = !it.manoLevantada) }
        _uiState.update { s -> s.copy(cola = if (id in s.cola) s.cola - id else s.cola + id) }
    }

    fun silenciar(id: Int) {
        cambiar(id) { it.copy(silenciado = !it.silenciado) }
        _uiState.update { s -> if (s.hablaId == id) s.copy(hablaId = null, fraseActual = "") else s }
    }

    fun fijar(id: Int) = _uiState.update { it.copy(fijadoId = if (it.fijadoId == id) null else id, vistaOrador = it.fijadoId != id) }

    fun resumen(id: Int) {
        cambiar(id) { it.copy(silenciado = false) }
        hablar(id, "En resumen: avanzamos según lo previsto y necesito una decisión sobre el tema actual.")
    }

    fun encargar(id: Int, texto: String) {
        val s = _uiState.value
        val miembro = s.participantes.firstOrNull { it.miembro.id == id }?.miembro ?: return
        val tema = texto.ifBlank { return }
        val proyecto = proyectoRepository.proyectos.value.firstOrNull { id in it.integrantes } ?: proyectoRepository.proyectos.value.firstOrNull() ?: return
        proyectoRepository.crearTarea(Tarea(0, proyecto.id, tema, responsables = listOf(id), notas = listOf(Nota(LIDER, "la encargó en la reunión \"${s.reunion?.titulo}\"", "Ahora", true))))
        _uiState.update { it.copy(acuerdos = it.acuerdos + "${miembro.nombre}: $tema") }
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

    fun callarTodos() = _uiState.update {
        val callar = !it.todosCallados
        it.copy(todosCallados = callar, hablaId = null, fraseActual = "", participantes = it.participantes.map { p -> p.copy(silenciado = callar) })
    }

    fun ronda() = _uiState.update { s ->
        val ids = s.participantes.filter { !it.silenciado && it.miembro.agente }.map { it.miembro.id }
        s.copy(cola = ids, porTurnos = true, participantes = s.participantes.map { it.copy(manoLevantada = it.miembro.id in ids) })
    }

    fun enviar(texto: String) {
        if (texto.isBlank()) return
        _uiState.update { it.copy(intervenciones = it.intervenciones + Intervencion("Tú", texto.trim(), false), todosCallados = false) }
        val s = _uiState.value
        val nombrado = s.participantes.firstOrNull { texto.contains(it.miembro.nombre, true) }
        val responde = nombrado ?: s.participantes.firstOrNull { it.miembro.agente && !it.silenciado } ?: return
        _uiState.update { it.copy(cola = listOf(responde.miembro.id) + (it.cola - responde.miembro.id)) }
    }

    fun anotar(texto: String) {
        if (texto.isNotBlank()) _uiState.update { it.copy(acuerdos = it.acuerdos + texto.trim()) }
    }

    fun siguienteTema() = _uiState.update { it.copy(tema = (it.tema + 1) % (it.reunion?.temas?.size ?: 1).coerceAtLeast(1)) }

    fun salir() {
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
