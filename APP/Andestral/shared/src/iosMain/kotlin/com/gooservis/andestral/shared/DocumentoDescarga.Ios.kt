package com.gooservis.andestral.shared

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import kotlin.io.encoding.Base64

actual suspend fun obtenerImagenBytesParaDescarga(
    origen: String,
    httpClient: HttpClient,
    resolverUrl: (String) -> String
): ByteArray? = obtenerBytes(origen, httpClient, resolverUrl)

private suspend fun obtenerBytes(
    origen: String,
    httpClient: HttpClient,
    resolverUrl: (String) -> String
): ByteArray? {
    val fuente = origen.trim()
    if (fuente.isBlank()) return null

    if (esBase64(fuente)) return decodificarBase64(fuente)

    return runCatching {
        val url = if (fuente.startsWith("http://", true) || fuente.startsWith("https://", true)) fuente else resolverUrl(fuente)
        val response = httpClient.get(url)
        if (!response.status.isSuccess()) return@runCatching null
        response.body<ByteArray>()
    }.getOrNull()
}

private fun esBase64(origen: String): Boolean {
    val fuente = origen.trim()
    if (fuente.startsWith("data:", true) && fuente.contains(";base64,", true)) return true
    if (fuente.startsWith("http://", true) || fuente.startsWith("https://", true)) return false

    val limpio = fuente.filterNot { it.isWhitespace() }
    if (limpio.length < 128) return false

    val pareceRuta = limpio.startsWith("/") || limpio.startsWith("./") || limpio.startsWith("../") ||
        (limpio.contains('/') && limpio.substringAfterLast('/').contains('.')) ||
        (limpio.contains('\\') && limpio.substringAfterLast('\\').contains('.'))
    if (pareceRuta) return false

    return limpio.all { it.isLetterOrDigit() || it == '+' || it == '/' || it == '=' || it == '-' || it == '_' }
}

private fun decodificarBase64(origen: String): ByteArray? {
    val contenido = origen.trim().substringAfter(";base64,", origen.trim()).filterNot { it.isWhitespace() }
    return runCatching { Base64.Default.decode(contenido) }
        .recoverCatching { Base64.UrlSafe.decode(contenido) }
        .getOrNull()
}