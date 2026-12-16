package com.gooservis.andestral.data.remote.remotedatasource.andestral

import com.gooservis.andestral.data.remote.api.andestral.AndestralApi
import com.gooservis.andestral.librery.Resource
import com.gooservis.andestral.librery.ResourceErrorType
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpMethod
import io.ktor.http.isSuccess
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class AndestralSource(private val api: AndestralApi) {

    suspend fun pedir(
        metodo: HttpMethod,
        ruta: String,
        cuerpo: JsonObject,
        token: String,
        cabeceras: Map<String, String> = emptyMap()
    ): Resource<JsonElement> = try {
        val respuesta = api.llamar(metodo, ruta, cuerpo.toString(), token, cabeceras)
        val raiz = runCatching { Json.parseToJsonElement(respuesta.bodyAsText()).jsonObject }.getOrNull()
        val mensaje = raiz?.get("mensage")?.jsonPrimitive?.contentOrNull.orEmpty()
        if (respuesta.status.isSuccess() && raiz != null) {
            Resource.Success(raiz["data"] ?: JsonNull)
        } else {
            val vencida = token.isNotEmpty() && (respuesta.status.value == 401 || (respuesta.status.value == 403 && mensaje.contains("sesi", true)))
            Resource.Error(
                mensaje.ifBlank { "El servidor no pudo completar la solicitud." },
                type = if (vencida) ResourceErrorType.SESION else ResourceErrorType.GENERAL
            )
        }
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Resource.Error("No fue posible conectar con el servidor.", type = ResourceErrorType.CONNECTION)
    }

    suspend fun flujo(ruta: String, cuerpo: JsonObject, token: String, linea: suspend (String) -> Unit) =
        api.flujo(ruta, cuerpo.toString(), token, linea)
}
