package com.gooservis.andestral.data.repository.general.tiemporeal

import com.gooservis.andestral.data.repository.general.conexion.Conexion
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.http.encodeURLParameter
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import io.ktor.websocket.send
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

@Serializable
data class CredencialTiempoReal(
    val disponible: Boolean = false,
    val url: String = "",
    val usuario: String = "",
    val apikey: String = ""
)

class TiempoReal(private val conexion: Conexion, private val client: HttpClient) {
    init {
        conexion.alcance.launch {
            conexion.activa.collectLatest { if (it) escuchar() }
        }
    }

    private suspend fun escuchar() {
        while (true) {
            val credencial = conexion.uno<CredencialTiempoReal>("/api/tiempoReal/credencial")
            if (credencial?.disponible == true) {
                try {
                    conectar(credencial)
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    delay(2_000)
                }
                delay(1_000)
            } else {
                delay(15_000)
                conexion.avisar("todo")
            }
        }
    }

    private suspend fun conectar(credencial: CredencialTiempoReal) {
        val direccion = "${credencial.url}?apikey=${credencial.apikey.encodeURLParameter()}&usuario=${credencial.usuario.encodeURLParameter()}"
        client.webSocket(direccion) {
            conexion.avisar("todo")
            for (trama in incoming) {
                if (trama !is Frame.Text) continue
                val evento = runCatching { conexion.json.parseToJsonElement(trama.readText()).jsonObject }.getOrNull() ?: continue
                if (evento["type"]?.jsonPrimitive?.contentOrNull != "message") continue
                val mensaje = evento["mensaje"]?.let { runCatching { it.jsonObject }.getOrNull() }
                mensaje?.get("modulo")?.jsonPrimitive?.contentOrNull?.let(conexion::avisar)
                val id = evento["mensajeId"]?.jsonPrimitive?.contentOrNull ?: continue
                val origen = evento["origen"]?.jsonPrimitive?.contentOrNull ?: continue
                send(buildJsonObject { put("type", "seen"); put("mensajeId", id); put("destino", origen) }.toString())
            }
        }
    }
}
