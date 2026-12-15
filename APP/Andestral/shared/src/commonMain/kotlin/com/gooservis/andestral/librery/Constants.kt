package com.gooservis.andestral.librery

import io.ktor.client.HttpClient
import io.ktor.client.request.head
import kotlinx.coroutines.withTimeoutOrNull

private const val FILERED_HTTPS = "https://gooservis.com/FileRed/files"
private const val FILERED_HTTP = "http://gooservis.com/FileRed/files"
var fileRedBaseUrl = FILERED_HTTPS
    private set
const val SUPRADATA_API_KEY = ""
const val CPAY_API_KEY = ""

fun getFileRedUrl(ruta: String?): String {
    if (ruta.isNullOrBlank()) return ""
    if (ruta.startsWith("http://") || ruta.startsWith("https://") || ruta.startsWith("data:")) return ruta
    return "$fileRedBaseUrl/${ruta.trimStart('/')}"
}

suspend fun elegirProtocoloFileRed(client: HttpClient) {
    val seguro = withTimeoutOrNull(5_000) { runCatching { client.head(FILERED_HTTPS) }.isSuccess } == true
    fileRedBaseUrl = if (seguro) FILERED_HTTPS else FILERED_HTTP
}

object DataModes {
    const val REMOTE_ONLY = "REMOTE_ONLY"
    const val OFFLINE_FIRST = "OFFLINE_FIRST"
}
