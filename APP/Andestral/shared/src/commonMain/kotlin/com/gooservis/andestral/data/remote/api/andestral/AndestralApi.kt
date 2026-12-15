package com.gooservis.andestral.data.remote.api.andestral

import io.ktor.client.HttpClient
import io.ktor.client.request.get

class AndestralApi(private val client: HttpClient, baseUrl: String) {
    private val baseUrl = baseUrl.trimEnd('/')

    suspend fun servidorDisponible(): Boolean =
        runCatching { client.get("$baseUrl/pages/"); true }.getOrDefault(false)
}
