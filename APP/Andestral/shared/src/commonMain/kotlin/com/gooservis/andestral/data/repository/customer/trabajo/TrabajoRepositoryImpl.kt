package com.gooservis.andestral.data.repository.customer.trabajo

import com.gooservis.andestral.data.repository.general.conexion.Conexion
import com.gooservis.andestral.data.repository.general.conexion.ProyectoDto
import com.gooservis.andestral.data.repository.general.conexion.cuerpo
import io.ktor.http.HttpMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

@Serializable
private data class EstacionDto(
    val estacionId: Int = 0,
    val nombre: String = "",
    val sistema: String = "",
    val motores: List<String> = emptyList(),
    val conectada: Boolean = false
)

@Serializable
private data class EntregaDto(
    val entregaId: Int = 0,
    val proyectoId: Int = 0,
    val tareaId: Int = 0,
    val miembroId: Int? = null,
    val rama: String = "",
    val resumen: String = "",
    val archivos: String = "",
    val agregadas: Int = 0,
    val quitadas: Int = 0,
    val estadoEntrega: String = "Trabajando",
    val motivo: String = ""
)

private const val ESTACIONES = "/api/estaciones"
private const val ENTREGAS = "/api/proyectos/seguimiento/entregas"
private const val MODULO = "estaciones"

class TrabajoRepositoryImpl(private val conexion: Conexion) : TrabajoRepository {
    private val _computadoras = MutableStateFlow<List<Computadora>>(emptyList())
    private val _espacios = MutableStateFlow<List<EspacioTrabajo>>(emptyList())
    private val _entregas = MutableStateFlow<List<Entrega>>(emptyList())
    override val computadoras = _computadoras.asStateFlow()
    override val espacios = _espacios.asStateFlow()
    override val entregas = _entregas.asStateFlow()
    private var proyectos = emptyMap<Int, ProyectoDto>()

    init {
        conexion.observar(setOf(MODULO, "proyectos"), ::refrescar) {
            proyectos = emptyMap()
            _computadoras.value = emptyList()
            _espacios.value = emptyList()
            _entregas.value = emptyList()
        }
    }

    private suspend fun refrescar() {
        conexion.lista<EstacionDto>("$ESTACIONES/getAll")?.let { lista ->
            _computadoras.value = lista.sortedBy { it.estacionId }.map { Computadora(it.estacionId, it.nombre, it.sistema, it.conectada, it.motores) }
        }
        conexion.lista<ProyectoDto>("/api/proyectos/getAll")?.let { lista ->
            proyectos = lista.associateBy { it.proyectoId }
            _espacios.value = lista.mapNotNull { dto -> dto.estacionId?.let { EspacioTrabajo(dto.proyectoId, it, dto.revisionObligatoria) } }
        }
        conexion.lista<EntregaDto>("$ENTREGAS/getAll")?.let { lista ->
            _entregas.value = lista.sortedByDescending { it.entregaId }.map { dto ->
                Entrega(
                    dto.entregaId,
                    dto.proyectoId,
                    dto.tareaId,
                    dto.miembroId ?: 0,
                    dto.rama,
                    dto.resumen,
                    dto.archivos.split("\n").filter { it.isNotBlank() },
                    dto.agregadas,
                    dto.quitadas,
                    EstadoEntrega.entries.firstOrNull { it.name == dto.estadoEntrega } ?: EstadoEntrega.Trabajando,
                    dto.motivo
                )
            }
        }
    }

    override suspend fun codigoVinculo(): String {
        val respuesta = conexion.pedir(HttpMethod.Post, "$ESTACIONES/codigo")
        return (respuesta.data as? JsonObject)?.get("codigo")?.jsonPrimitive?.contentOrNull.orEmpty()
    }

    override fun guardarComputadora(computadora: Computadora) {
        conexion.enviar(HttpMethod.Put, "$ESTACIONES/update", buildJsonObject {
            put("estacionId", computadora.id)
            put("nombre", computadora.nombre)
            put("sistema", computadora.sistema)
            put("motores", JsonArray(computadora.motores.map { JsonPrimitive(it) }))
        }, MODULO)
    }

    override fun quitarComputadora(id: Int) {
        conexion.enviar(HttpMethod.Delete, "$ESTACIONES/delete", buildJsonObject { put("estacionId", id) }, MODULO)
    }

    override fun asignar(computadoraId: Int, proyectos: Set<Int>) {
        conexion.enviar(HttpMethod.Put, "$ESTACIONES/proyectos", buildJsonObject {
            put("estacionId", computadoraId)
            put("proyectos", JsonArray(proyectos.map { JsonPrimitive(it) }))
        }, "proyectos")
    }

    private fun actualizar(proyectoId: Int, cambio: (ProyectoDto) -> ProyectoDto) {
        val actual = proyectos[proyectoId] ?: return
        conexion.enviar(HttpMethod.Put, "/api/proyectos/update", cambio(actual).cuerpo(), "proyectos")
    }

    override fun conectar(espacio: EspacioTrabajo) =
        actualizar(espacio.proyectoId) { it.copy(estacionId = espacio.computadoraId, revisionObligatoria = espacio.revisionObligatoria) }

    override fun desconectar(proyectoId: Int) = actualizar(proyectoId) { it.copy(estacionId = null) }

    override fun guardarEntrega(entrega: Entrega) {
        conexion.enviar(HttpMethod.Put, ENTREGAS, buildJsonObject {
            put("entregaId", entrega.id)
            put("integrar", entrega.estado == EstadoEntrega.Integrada)
            put("motivo", entrega.motivo)
        }, "proyectos")
    }
}
