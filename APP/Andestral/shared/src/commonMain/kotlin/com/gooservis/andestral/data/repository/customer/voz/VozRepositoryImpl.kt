package com.gooservis.andestral.data.repository.customer.voz

import com.gooservis.andestral.data.repository.general.conexion.Conexion
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.serialization.Serializable
import io.ktor.http.HttpMethod
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class LineaVoz(val texto: String = "", val audio: String = "", val error: String = "", val mensage: String = "")

@Serializable
private data class VozDto(val id: String = "", val nombre: String = "", val genero: String = "", val acento: String = "")

class VozRepositoryImpl(private val conexion: Conexion) : VozRepository {

    override suspend fun voces(): List<VozDisponible> =
        conexion.lista<VozDto>("/api/equipo/miembros/voces").orEmpty().map { VozDisponible(it.id, it.nombre, it.genero, it.acento) }

    @OptIn(ExperimentalEncodingApi::class)
    override suspend fun muestra(voz: String, texto: String): ByteArray {
        val respuesta = conexion.pedir(HttpMethod.Post, "/api/voz/hablar", buildJsonObject { put("texto", texto); put("voz", voz) })
        val audio = (respuesta.data as? JsonPrimitive)?.contentOrNull.orEmpty()
        return if (audio.isEmpty()) ByteArray(0) else Base64.decode(audio)
    }

    @OptIn(ExperimentalEncodingApi::class)
    override fun conversar(miembroId: Int, texto: String, historial: List<TurnoVoz>): Flow<Trozo> = channelFlow {
        val anteriores: JsonArray = buildJsonArray {
            historial.takeLast(20).forEach { add(buildJsonObject { put("delAgente", it.delAgente); put("texto", it.texto) }) }
        }
        val cuerpo = buildJsonObject {
            put("miembroId", miembroId)
            put("texto", texto)
            put("historial", anteriores)
        }
        conexion.flujo("/api/voz/conversar", cuerpo) { linea ->
            val dato = runCatching { conexion.json.decodeFromString<LineaVoz>(linea) }.getOrNull() ?: return@flujo
            val error = dato.error.ifEmpty { dato.mensage }
            if (error.isNotEmpty()) send(Trozo(error = error))
            else if (dato.texto.isNotEmpty()) send(Trozo(dato.texto, if (dato.audio.isEmpty()) ByteArray(0) else Base64.decode(dato.audio)))
        }
    }
}
