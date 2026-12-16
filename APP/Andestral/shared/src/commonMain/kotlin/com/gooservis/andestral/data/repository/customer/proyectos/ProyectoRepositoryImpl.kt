package com.gooservis.andestral.data.repository.customer.proyectos

import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.gooservis.andestral.data.repository.general.conexion.Conexion
import com.gooservis.andestral.data.repository.general.conexion.ProyectoDto
import com.gooservis.andestral.data.repository.general.conexion.cuandoTexto
import com.gooservis.andestral.data.repository.general.conexion.cuerpo
import com.gooservis.andestral.data.repository.general.conexion.diaTexto
import com.gooservis.andestral.data.repository.general.conexion.fechaServidor
import com.gooservis.andestral.librery.Resource
import com.gooservis.andestral.presentation.component.NotificationType
import com.gooservis.andestral.presentation.component.Notificacion
import io.ktor.http.HttpMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

@Serializable
private data class ActividadDto(val proyectoId: Int = 0, val nombre: String = "", val haciendo: String = "")

@Serializable
private data class PasoDto(val pasoId: Int = 0, val texto: String = "", val hecho: Boolean = false)

@Serializable
private data class NotaDto(val miembroId: Int? = null, val texto: String = "", val cambio: Boolean = false, val fechaCreacion: String = "")

@Serializable
private data class TareaDto(
    val tareaId: Int = 0,
    val proyectoId: Int = 0,
    val titulo: String = "",
    val descripcion: String = "",
    val estadoTarea: String = "PorHacer",
    val prioridad: String = "Media",
    val creadaPorMiembroId: Int? = null,
    val fechaInicio: String? = null,
    val fechaFin: String? = null,
    val responsables: List<Int> = emptyList(),
    val pasos: List<PasoDto> = emptyList(),
    val notas: List<NotaDto> = emptyList()
)

@Serializable
private data class MensajeDto(val miembroId: Int? = null, val texto: String = "", val tareas: String = "", val fechaCreacion: String = "")

private const val PROYECTOS = "/api/proyectos"
private const val TAREAS = "/api/proyectos/tareas"
private const val SEGUIMIENTO = "/api/proyectos/seguimiento"
private const val MODULO = "proyectos"

class ProyectoRepositoryImpl(private val conexion: Conexion) : ProyectoRepository {
    private val _proyectos = MutableStateFlow<List<Proyecto>>(emptyList())
    private val _tareas = MutableStateFlow<List<Tarea>>(emptyList())
    override val proyectos = _proyectos.asStateFlow()
    override val tareas = _tareas.asStateFlow()
    private var originales = emptyMap<Int, ProyectoDto>()

    init {
        conexion.observar(setOf(MODULO, "mensajes"), ::refrescar) {
            originales = emptyMap()
            _proyectos.value = emptyList()
            _tareas.value = emptyList()
        }
        conexion.alcance.launch {
            while (true) {
                delay(8_000)
                if (_proyectos.value.any { it.actividad.isNotEmpty() }) refrescar()
            }
        }
    }

    private suspend fun refrescar() {
        val actividad = conexion.lista<ActividadDto>("$SEGUIMIENTO/actividad").orEmpty()
        conexion.lista<ProyectoDto>("$PROYECTOS/getAll")?.let { lista ->
            originales = lista.associateBy { it.proyectoId }
            _proyectos.value = lista.sortedBy { it.proyectoId }.map { dto ->
                val mensajes = conexion.lista<MensajeDto>("$SEGUIMIENTO/mensajes/getAll", buildJsonObject { put("proyectoId", dto.proyectoId) }).orEmpty()
                Proyecto(
                    dto.proyectoId,
                    dto.nombre,
                    dto.objetivo,
                    dto.integrantes,
                    diaTexto(dto.fechaInicio),
                    diaTexto(dto.fechaEntrega).ifBlank { "Sin fecha" },
                    mensajes.map { m ->
                        Mensaje(m.miembroId ?: LIDER, m.texto, cuandoTexto(m.fechaCreacion), m.tareas.split(",", "\n").mapNotNull { it.trim().toIntOrNull() })
                    },
                    dto.autonomo,
                    actividad.filter { it.proyectoId == dto.proyectoId }.map { "${it.nombre}: ${it.haciendo}" }
                )
            }
        }
        conexion.lista<TareaDto>("$TAREAS/getAll")?.let { lista ->
            _tareas.value = lista.sortedBy { it.tareaId }.map { dto ->
                Tarea(
                    id = dto.tareaId,
                    proyectoId = dto.proyectoId,
                    titulo = dto.titulo,
                    descripcion = dto.descripcion,
                    estado = EstadoTarea.entries.firstOrNull { it.name == dto.estadoTarea } ?: EstadoTarea.PorHacer,
                    prioridad = Prioridad.entries.firstOrNull { it.name == dto.prioridad } ?: Prioridad.Media,
                    responsables = dto.responsables,
                    creadaPor = dto.creadaPorMiembroId ?: LIDER,
                    inicio = diaTexto(dto.fechaInicio),
                    fin = diaTexto(dto.fechaFin),
                    pasos = dto.pasos.map { Paso(it.texto, it.hecho, it.pasoId) },
                    notas = dto.notas.map { Nota(it.miembroId ?: LIDER, it.texto, cuandoTexto(it.fechaCreacion), it.cambio) }
                )
            }
        }
    }

    private suspend fun crear(ruta: String, cuerpo: JsonObject, campo: String): Int {
        val respuesta = conexion.pedir(HttpMethod.Post, ruta, cuerpo)
        if (respuesta is Resource.Error) {
            Notificacion("No se guardó", respuesta.message.orEmpty(), NotificationType.Error)
            return 0
        }
        refrescar()
        conexion.avisar("equipo")
        return (respuesta.data as? JsonObject)?.get(campo)?.jsonPrimitive?.int ?: 0
    }

    override suspend fun crearProyecto(nombre: String, objetivo: String, integrantes: List<Int>, inicio: String, entrega: String): Int =
        crear(
            "$PROYECTOS/add",
            ProyectoDto(
                nombre = nombre,
                objetivo = objetivo,
                fechaInicio = fechaServidor(inicio),
                fechaEntrega = fechaServidor(entrega),
                integrantes = integrantes
            ).cuerpo(),
            "proyectoId"
        )

    override fun guardarProyecto(proyecto: Proyecto) {
        val original = originales[proyecto.id] ?: return
        _proyectos.update { lista -> lista.map { if (it.id == proyecto.id) proyecto else it } }
        val cambiado = original.copy(
            nombre = proyecto.nombre,
            objetivo = proyecto.objetivo,
            integrantes = proyecto.integrantes,
            autonomo = proyecto.autonomo,
            fechaInicio = fechaServidor(proyecto.inicio) ?: original.fechaInicio,
            fechaEntrega = fechaServidor(proyecto.entrega)
        )
        originales = originales + (proyecto.id to cambiado)
        conexion.enviar(HttpMethod.Put, "$PROYECTOS/update", cambiado.cuerpo(), MODULO)
    }

    private fun cuerpo(tarea: Tarea): JsonObject = buildJsonObject {
        if (tarea.id > 0) put("tareaId", tarea.id)
        put("proyectoId", tarea.proyectoId)
        put("titulo", tarea.titulo)
        put("descripcion", tarea.descripcion)
        put("estadoTarea", tarea.estado.name)
        put("prioridad", tarea.prioridad.name)
        if (tarea.creadaPor != LIDER) put("creadaPorMiembroId", tarea.creadaPor)
        fechaServidor(tarea.inicio)?.let { put("fechaInicio", it) }
        fechaServidor(tarea.fin)?.let { put("fechaFin", it) }
        put("responsables", JsonArray(tarea.responsables.map { JsonPrimitive(it) }))
    }

    override suspend fun crearTarea(tarea: Tarea): Int = crear("$TAREAS/add", cuerpo(tarea.copy(id = 0)), "tareaId")

    override fun guardarTarea(tarea: Tarea) {
        val anterior = _tareas.value.firstOrNull { it.id == tarea.id } ?: return
        _tareas.update { lista -> lista.map { if (it.id == tarea.id) tarea else it } }
        val soloSeguimiento = anterior.copy(estado = tarea.estado, pasos = tarea.pasos, notas = tarea.notas)
        if (soloSeguimiento != tarea) conexion.enviar(HttpMethod.Put, "$TAREAS/update", cuerpo(tarea), MODULO)
        if (anterior.estado != tarea.estado) {
            conexion.enviar(HttpMethod.Put, "$SEGUIMIENTO/estado", buildJsonObject { put("tareaId", tarea.id); put("estadoTarea", tarea.estado.name) }, MODULO)
        }
        tarea.pasos.forEach { paso ->
            val previo = anterior.pasos.firstOrNull { it.id == paso.id && paso.id > 0 }
            if (paso.id == 0) {
                conexion.enviar(HttpMethod.Post, "$SEGUIMIENTO/pasos", buildJsonObject { put("tareaId", tarea.id); put("texto", paso.texto) }, MODULO)
            } else if (previo != null && previo.hecho != paso.hecho) {
                conexion.enviar(HttpMethod.Put, "$SEGUIMIENTO/pasos", buildJsonObject { put("tareaId", tarea.id); put("pasoId", paso.id); put("hecho", paso.hecho) }, MODULO)
            }
        }
        val delServidor = listOf("movió la tarea", "completó", "reabrió", "integró la entrega", "devolvió la entrega")
        tarea.notas.drop(anterior.notas.size).filterNot { nota -> nota.cambio && delServidor.any(nota.texto::startsWith) }.forEach { nota ->
            conexion.enviar(HttpMethod.Post, "$SEGUIMIENTO/notas", buildJsonObject { put("tareaId", tarea.id); put("texto", nota.texto); put("hecho", nota.cambio) }, MODULO)
        }
    }

    override suspend fun trabajar(tareaId: Int): String {
        val respuesta = conexion.pedir(HttpMethod.Post, "$TAREAS/trabajar", buildJsonObject { put("tareaId", tareaId) })
        conexion.avisar(MODULO)
        return if (respuesta is Resource.Error) respuesta.message.orEmpty() else ""
    }

    override fun eliminarTarea(id: Int) {
        _tareas.update { lista -> lista.filterNot { it.id == id } }
        conexion.enviar(HttpMethod.Delete, "$TAREAS/delete", buildJsonObject { put("tareaId", id) }, MODULO)
    }

    override fun publicar(proyectoId: Int, mensaje: Mensaje) {
        _proyectos.update { lista -> lista.map { if (it.id == proyectoId) it.copy(mensajes = it.mensajes + mensaje) else it } }
        conexion.enviar(HttpMethod.Post, "$SEGUIMIENTO/mensajes/add", buildJsonObject { put("proyectoId", proyectoId); put("texto", mensaje.texto) }, MODULO)
    }
}
