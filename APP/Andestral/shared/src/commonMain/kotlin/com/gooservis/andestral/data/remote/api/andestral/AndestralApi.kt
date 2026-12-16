package com.gooservis.andestral.data.remote.api.andestral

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
}
