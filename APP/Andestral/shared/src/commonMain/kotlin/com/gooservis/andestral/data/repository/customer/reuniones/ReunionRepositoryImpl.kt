package com.gooservis.andestral.data.repository.customer.reuniones

import com.gooservis.andestral.data.repository.general.conexion.Conexion
import com.gooservis.andestral.data.repository.general.conexion.diaServidor
import com.gooservis.andestral.data.repository.general.conexion.diaTexto
import com.gooservis.andestral.data.repository.general.conexion.horaServidor
import com.gooservis.andestral.data.repository.general.conexion.horaTexto
import io.ktor.http.HttpMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class AcuerdoDto(val miembroId: Int? = null, val texto: String = "")

@Serializable
private data class ReunionDto(
    val reunionId: Int = 0,
    val titulo: String = "",
    val fecha: String = "",
    val hora: String = "",
    val temas: String = "",
    val pasada: Boolean = false,
    val participantes: List<Int> = emptyList(),
    val acuerdos: List<AcuerdoDto> = emptyList()
)

private const val REUNIONES = "/api/comunicaciones/reuniones"
private const val MODULO = "comunicaciones"

class ReunionRepositoryImpl(private val conexion: Conexion) : ReunionRepository {
    private val _reuniones = MutableStateFlow<List<Reunion>>(emptyList())
    override val reuniones = _reuniones.asStateFlow()

    init {
        conexion.observar(setOf(MODULO), ::refrescar) { _reuniones.value = emptyList() }
    }

    private suspend fun refrescar() {
        conexion.lista<ReunionDto>("$REUNIONES/getAll")?.let { lista ->
            _reuniones.value = lista.sortedBy { it.fecha + it.hora }.map { dto ->
                Reunion(
                    dto.reunionId,
                    dto.titulo,
                    diaTexto(dto.fecha),
                    horaTexto(dto.hora),
                    dto.participantes,
                    dto.temas.split("\n").filter { it.isNotBlank() },
                    dto.pasada,
                    dto.acuerdos.map { Acuerdo(it.texto, it.miembroId ?: 0) }
                )
            }
        }
    }

    override fun programar(reunion: Reunion) {
        conexion.enviar(HttpMethod.Post, "$REUNIONES/add", buildJsonObject {
            put("titulo", reunion.titulo)
            put("fecha", diaServidor(reunion.dia))
            put("hora", horaServidor(reunion.hora))
            put("temas", JsonArray(reunion.temas.map { JsonPrimitive(it) }))
            put("participantes", JsonArray(reunion.participantes.filter { it > 0 }.map { JsonPrimitive(it) }))
        }, MODULO)
    }

    override fun acordar(id: Int, texto: String, miembroId: Int) {
        conexion.enviar(HttpMethod.Post, "$REUNIONES/acuerdos", buildJsonObject {
            put("reunionId", id)
            put("texto", texto)
            if (miembroId > 0) put("miembroId", miembroId)
        }, MODULO)
    }

    override fun cerrar(id: Int) {
        _reuniones.update { lista -> lista.map { if (it.id == id) it.copy(pasada = true) else it } }
        conexion.enviar(HttpMethod.Put, "$REUNIONES/cerrar", buildJsonObject { put("reunionId", id) }, MODULO)
    }
}
