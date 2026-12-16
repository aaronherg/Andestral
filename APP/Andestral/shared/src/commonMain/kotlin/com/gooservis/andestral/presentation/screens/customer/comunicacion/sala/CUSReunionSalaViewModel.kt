package com.gooservis.andestral.presentation.screens.customer.comunicacion.sala

import com.gooservis.andestral.librery.REUNION_VIVA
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

private const val TURNOS_ENTRE_ELLOS = 3

class CUSReunionSalaViewModel(
    private val reunionRepository: ReunionRepository,
    private val equipoRepository: EquipoRepository,
    private val proyectoRepository: ProyectoRepository,
    vozRepository: VozRepository,
    private val enVivo: EnVivo
) : ViewModel() {
    private val _uiState = MutableStateFlow(CUSReunionSalaUiState())
    val uiState = _uiState.asStateFlow()
    private var trabajo: Job? = null
    private val conversador = Conversador(vozRepository)
    private val pendientes = ArrayDeque<Pair<Int, String>>()
    private var respuesta: Job? = null
    private var cadena = 0
    private var pasos = 0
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
        val previa = enVivo.leer()?.takeIf { it.tipo == REUNION_VIVA && it.id == id }
        _uiState.update {
            it.copy(
                reunion = reunion,
                participantes = dentro.map(::participante),
                disponibles = fuera,
                intervenciones = previa?.lineas.orEmpty().map { linea -> Intervencion(linea.autor, linea.texto, linea.delAgente) },
                acuerdos = previa?.acuerdos.orEmpty(),
                segundos = previa?.segundos ?: 0,
                tema = previa?.tema ?: 0
            )
        }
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
        cadena = 0
        pasos = 0
        val abre = _uiState.value.participantes.filter { it.miembro.agente && !it.silenciado }
            .let { lista -> lista.firstOrNull { it.rol.contains("Manager", true) } ?: lista.firstOrNull() }
        if (abre != null) pedir(
            abre.miembro.id,
            if (previa == null) "Abre la reunión en una o dos frases y dale la palabra por su nombre a quien deba empezar."
            else "Se cortó la reunión y ya volvimos. Resume en una frase por dónde iban y sigan desde ahí."
        )
    }

    private fun oir(dicho: Dicho) {
        val s = _uiState.value
        if (dicho.aviso || !s.micro) return
        if (dicho.voz) {
            if (conversador.interrumpidoPorVoz()) {
                interrumpir()
                pendientes.clear()
            }
            return
        }
        when (conversador.oido(dicho.texto, dicho.final, s.participantes.map { it.miembro.nombre })) {
            Reaccion.Ignorar -> return
            Reaccion.Interrumpe -> {
                interrumpir()
                pendientes.clear()
                if (dicho.final) enviar(dicho.texto)
            }
            Reaccion.Escuchar -> if (dicho.final) enviar(dicho.texto) else {
                pendientes.clear()
                if (respuesta?.isActive == true) interrumpir()
            }
        }
    }

    private fun guardar() {
        val s = _uiState.value
        val reunion = s.reunion ?: return
        enVivo.guardar(SesionViva(REUNION_VIVA, reunion.id, s.intervenciones.takeLast(40).map { LineaViva(it.autor, it.texto, it.delAgente) }, s.acuerdos, s.segundos, s.tema))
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
        val presentes = s.participantes.filter { it.miembro.id != id }.joinToString { "${it.miembro.nombre} (${it.rol})" }
        val contexto = "Estás en la reunión \"${s.reunion?.titulo}\". Tema actual: ${s.reunion?.temas?.getOrNull(s.tema).orEmpty()}. " +
            "Contigo están: $presentes y el líder. Habla como en una mesa de trabajo: breve, sin presentarte cada vez, y si necesitas algo de un compañero pregúntale por su nombre. "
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
            val dicho = _uiState.value.intervenciones.lastOrNull { it.autor == quien.miembro.nombre }?.texto.orEmpty()
            _uiState.update { it.copy(hablaId = null, fraseActual = "") }
            if (primera) pasos++ else pasos = 0
            if (fallo.isNotEmpty()) Notificacion("No pudo responder", fallo, NotificationType.Advertencia)
            respuesta = null
            guardar()
            if (fallo.isEmpty()) seguirConversacion(quien.miembro.nombre, if (primera) "" else dicho)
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
        val dicho = sencillo(texto)
        val agentes = s.participantes.filter { it.miembro.agente && !it.silenciado }
        val ultimo = s.intervenciones.lastOrNull { it.delAgente }?.autor
        val porTurno = agentes.sortedWith(compareBy({ it.miembro.nombre == ultimo }, { it.intervenciones }))
        val nombrados = agentes.filter { nombra(dicho, it.miembro.nombre) }.sortedBy { dicho.indexOf(sencillo(it.miembro.nombre).take(4)) }
        val atodos = Regex("\\b(todos|todas|ustedes|demas|cada uno|los otros|equipo)\\b").containsMatchIn(dicho)
        val libres = porTurno.filter { it.miembro.palabra == EstadoPalabra.Libre }
        interrumpir()
        pendientes.clear()
        cadena = 0
        pasos = 0
        _uiState.update { it.copy(intervenciones = it.intervenciones + Intervencion("Tú", texto.trim(), false), todosCallados = false) }
        guardar()
        when {
            nombrados.isNotEmpty() -> nombrados.forEach { pedir(it.miembro.id, texto.trim()) }
            atodos -> porTurno.forEach { pedir(it.miembro.id, texto.trim() + " (Responde desde tu rol, sin repetir lo que ya dijeron.)") }
            else -> libres.firstOrNull()?.let { pedir(it.miembro.id, texto.trim()) }
        }
    }

    private fun sencillo(texto: String) = texto.lowercase()
        .replace('á', 'a').replace('é', 'e').replace('í', 'i').replace('ó', 'o').replace('ú', 'u')

    private fun nombra(dicho: String, nombre: String): Boolean {
        val corto = sencillo(nombre).substringBefore(' ')
        return dicho.split(Regex("[^a-z0-9ñ]+")).any { it == corto || (corto.length >= 5 && it.length >= 4 && corto.startsWith(it.take(4))) }
    }

    private fun seguirConversacion(quien: String, texto: String) {
        if (pendientes.isNotEmpty() || cadena >= TURNOS_ENTRE_ELLOS || pasos >= 1) return
        val s = _uiState.value
        if (s.todosCallados) return
        val otros = s.participantes.filter { it.miembro.agente && !it.silenciado && it.miembro.nombre != quien }
        val cerrar = cadena == TURNOS_ENTRE_ELLOS - 1
        val jefe = s.participantes.firstOrNull { it.miembro.agente && !it.silenciado && it.rol.contains("Manager", true) }
        val aludido = if (texto.isEmpty() || cerrar) null else otros.firstOrNull { nombra(sencillo(texto), it.miembro.nombre) }
        val siguiente = if (cerrar) jefe?.takeIf { it.miembro.nombre != quien } else aludido ?: if (s.porTurnos) null
        else otros.filter { it.miembro.palabra == EstadoPalabra.Libre }.minByOrNull { it.intervenciones }
        if (siguiente == null) return
        cadena++
        pedir(
            siguiente.miembro.id,
            if (cerrar) "Cierra el tema en una o dos frases: la decisión tomada y quién hace qué. No preguntes nada más."
            else if (aludido != null) "$quien te acaba de hablar. Contéstale directamente y, si hace falta, pregunta o propón algo."
            else "Solo si tienes algo nuevo e importante que sumar a lo de $quien, dilo en una frase. Si estás de acuerdo o no aportas nada distinto, responde solo: PASO."
        )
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
        enVivo.borrar()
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
