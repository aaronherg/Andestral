package com.gooservis.andestral.presentation.screens.customer.proyectos.detalle

import com.gooservis.andestral.data.repository.customer.proyectos.LIDER
import androidx.compose.foundation.layout.size
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.equipo.Nivel
import com.gooservis.andestral.data.repository.customer.proyectos.EstadoTarea
import com.gooservis.andestral.data.repository.customer.proyectos.Mensaje
import com.gooservis.andestral.data.repository.customer.proyectos.Nota
import com.gooservis.andestral.data.repository.customer.proyectos.Paso
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.data.repository.customer.proyectos.Tarea
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.estado
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CUSProyectoDetalleUiState(
    val proyecto: Proyecto? = null,
    val tareas: List<Tarea> = emptyList(),
    val miembros: List<Miembro> = emptyList(),
    val pestana: String = "Tablero",
    val filtro: EstadoTarea = EstadoTarea.EnCurso,
    val escribiendo: String? = null,
    val filtroLista: Filtro = Filtro()
)

class CUSProyectoDetalleViewModel(
    private val proyectoRepository: ProyectoRepository,
    private val equipoRepository: EquipoRepository
) : ViewModel() {
    private val id = MutableStateFlow(0)
    private val vista = MutableStateFlow(Triple("Tablero", EstadoTarea.EnCurso, null as String?))
    private val filtroLista = MutableStateFlow(Filtro())
    private val consulta = combine(vista, filtroLista) { v, f -> v to f }
    val uiState = estado(
        combine(id, consulta, proyectoRepository.proyectos, proyectoRepository.tareas, equipoRepository.miembros) { actual, (v, f), proyectos, tareas, miembros ->
            CUSProyectoDetalleUiState(proyectos.firstOrNull { it.id == actual }, tareas.filter { it.proyectoId == actual }, miembros, v.first, v.second, v.third, f)
        },
        CUSProyectoDetalleUiState()
    )

    fun cargar(proyectoId: Int) {
        id.value = proyectoId
    }

    fun pestana(valor: String) {
        filtroLista.value = Filtro()
        vista.update { it.copy(first = valor) }
    }

    fun filtrar(filtro: Filtro) {
        filtroLista.value = filtro
    }
    fun filtro(valor: EstadoTarea) = vista.update { it.copy(second = valor) }

    fun nuevaTarea(tarea: Tarea) {
        proyectoRepository.crearTarea(tarea.copy(proyectoId = id.value, notas = listOf(Nota(LIDER, "creó la tarea", "Ahora", true))))
    }

    fun mover(tarea: Tarea, estado: EstadoTarea) = proyectoRepository.guardarTarea(tarea.conEstado(estado, LIDER))

    fun alternarIntegrante(miembroId: Int) {
        val p = uiState.value.proyecto ?: return
        val lista = if (miembroId in p.integrantes) p.integrantes - miembroId else p.integrantes + miembroId
        proyectoRepository.guardarProyecto(p.copy(integrantes = lista))
    }

    fun enviar(texto: String) {
        val p = uiState.value.proyecto ?: return
        if (texto.isBlank()) return
        proyectoRepository.publicar(p.id, Mensaje(LIDER, texto.trim(), "Ahora"))
        val miembros = equipoRepository.miembros.value.filter { it.id in p.integrantes && it.agente }
        val roles = equipoRepository.roles.value
        fun puede(m: Miembro, accion: String) = roles.firstOrNull { it.id == m.rolId }?.nivel(accion) == Nivel.Libre
        val organizador = miembros.firstOrNull { puede(it, "Crear tareas") && puede(it, "Repartir responsables") } ?: miembros.firstOrNull { puede(it, "Crear tareas") }
        viewModelScope.launch {
            val quien = organizador ?: miembros.firstOrNull()
            if (quien == null) return@launch
            vista.update { it.copy(third = quien.nombre) }
            delay(1600)
            val pedidos = separarPedidos(texto)
            if (organizador == null || pedidos.isEmpty()) {
                proyectoRepository.publicar(p.id, Mensaje(quien.id, if (organizador == null) "Anotado. Ningún agente de este proyecto tiene permiso para crear tareas." else "Anotado. Si quieres que cree tareas, dime qué hay que hacer.", "Ahora"))
            } else {
                val creadas = pedidos.map { pedido ->
                    val responsable = elegirResponsable(pedido, miembros) ?: quien
                    proyectoRepository.crearTarea(
                        Tarea(
                            0, p.id, pedido, responsables = listOf(responsable.id), creadaPor = quien.id,
                            pasos = listOf(Paso("Entender el alcance"), Paso("Hacer el cambio"), Paso("Probar y mostrar")),
                            notas = listOf(Nota(quien.id, "creó la tarea y la asignó a ${responsable.nombre}", "Ahora", true))
                        )
                    )
                }
                val reparto = pedidos.map { elegirResponsable(it, miembros)?.nombre ?: quien.nombre }.distinct().joinToString(" y ")
                val cuantas = if (creadas.size == 1) "1 tarea" else "${creadas.size} tareas"
                proyectoRepository.publicar(p.id, Mensaje(quien.id, "Entendido. Creé $cuantas y la responsabilidad quedó en $reparto. Revísalas y dime si cambiamos algo.", "Ahora", creadas))
            }
            vista.update { it.copy(third = null) }
        }
    }

    private fun separarPedidos(texto: String): List<String> = texto
        .split(Regex("[\\n.;,]| y (?=[a-záéíóú]+[aei]r )| además | también "))
        .map { it.trim().removePrefix("necesito ").removePrefix("Necesito ").removePrefix("que ").removePrefix("quiero ").removePrefix("Quiero ").trim() }
        .filter { it.length > 7 }
        .map { it.replaceFirstChar(Char::uppercase) }
        .take(6)

    private fun elegirResponsable(pedido: String, miembros: List<Miembro>): Miembro? {
        val areas = listOf(
            listOf("diseñ", "pantalla", "color", "icono", "logo") to "Diseño",
            listOf("prueb", "error", "fallo", "revis") to "Pruebas",
            listOf("servidor", "base de datos", "api", "backend") to "Servidor",
            listOf("app", "móvil", "android", "escritorio", "botón") to "App",
            listOf("despleg", "subir", "instalador", "vps") to "Despliegues",
            listOf("document", "guía", "manual", "resum") to "Documentación",
            listOf("segur", "permiso", "clave") to "Seguridad"
        )
        val area = areas.firstOrNull { (claves, _) -> claves.any { pedido.contains(it, true) } }?.second
        return miembros.firstOrNull { area != null && it.especialidad.contains(area, true) }
            ?: miembros.firstOrNull { it.especialidad.contains("App", true) || it.especialidad.contains("Servidor", true) }
    }
}

fun Tarea.conEstado(nuevo: EstadoTarea, autorId: Int): Tarea = copy(
    estado = nuevo,
    inicio = if (inicio.isBlank() && nuevo != EstadoTarea.PorHacer) "Hoy" else inicio,
    fin = if (nuevo == EstadoTarea.Hecha) "Hoy" else "",
    notas = notas + Nota(autorId, "movió la tarea a ${nuevo.texto}", "Ahora", true)
)
