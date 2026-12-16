package com.gooservis.andestral.di

import com.gooservis.andestral.data.remote.api.andestral.AndestralApi
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.*
import io.ktor.client.plugins.HttpRedirect
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

const val BASE_URL_API1 = "http://192.168.1.7:8086"

fun provideKtorClient(): HttpClient {
    return HttpClient {
        expectSuccess = false
        install(ContentNegotiation) {
            json(json = Json { ignoreUnknownKeys = true }, contentType = ContentType.Any)
        }
        install(HttpRedirect) {
            checkHttpMethod = false
            allowHttpsDowngrade = true
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 300_000
            socketTimeoutMillis = 180_000
        }
        install(WebSockets) {
            pingIntervalMillis = 20_000
        }
    }
}

fun provideAndestralApi(client: HttpClient): AndestralApi = AndestralApi(client, BASE_URL_API1)
