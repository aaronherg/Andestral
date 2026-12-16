package com.gooservis.andestral.data.remote.api.andestral

import io.ktor.client.request.preparePost
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.isSuccess
import io.ktor.utils.io.readUTF8Line
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType

class AndestralApi(private val client: HttpClient, baseUrl: String) {
    private val baseUrl = baseUrl.trimEnd('/')

    suspend fun llamar(metodo: HttpMethod, ruta: String, cuerpo: String, token: String, cabeceras: Map<String, String>): HttpResponse =
        client.request("$baseUrl$ruta") {
            method = metodo
            contentType(ContentType.Application.Json)
            if (token.isNotEmpty()) header("Authorization", "Bearer $token")
            cabeceras.forEach { (nombre, valor) -> header(nombre, valor) }
            setBody(cuerpo)
        }

    suspend fun flujo(ruta: String, cuerpo: String, token: String, linea: suspend (String) -> Unit) {
        client.preparePost("$baseUrl$ruta") {
            contentType(ContentType.Application.Json)
            header("Authorization", "Bearer $token")
            setBody(cuerpo)
        }.execute { respuesta ->
            if (!respuesta.status.isSuccess()) {
                linea(respuesta.bodyAsText())
            } else {
                val canal = respuesta.bodyAsChannel()
                while (true) linea(canal.readUTF8Line() ?: break)
            }
        }
    }
}
