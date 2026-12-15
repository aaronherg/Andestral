package com.gooservis.andestral.shared

import javafx.animation.KeyFrame
import javafx.animation.Timeline
import javafx.application.Platform
import javafx.concurrent.Worker
import javafx.embed.swing.JFXPanel
import javafx.event.EventHandler
import javafx.scene.web.WebView
import javafx.util.Duration
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.swing.SwingUtilities
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

actual suspend fun tokenizarTarjetaDLocal(
    publicKey: String,
    entorno: String,
    tarjeta: DLocalTarjetaTokenizacion
): DLocalTokenizacionResultado = suspendCancellableCoroutine { continuation ->
    val request = crearSolicitudTokenizacion(publicKey, tarjeta)
    val requestLiteral = Json.encodeToString(request)
    val html = htmlBridgeDLocal(scriptDLocal(entorno))

    SwingUtilities.invokeLater {
        JFXPanel()

        Platform.runLater {
            val webView = WebView()
            val engine = webView.engine
            var terminado = false
            var polling: Timeline? = null

            fun limpiar() {
                polling?.stop()
                polling = null
                runCatching { engine.load("about:blank") }
            }

            fun completar(raw: String) {
                if (terminado || !continuation.isActive) return
                terminado = true
                limpiar()

                runCatching { parsearRespuestaTokenizacion(raw) }
                    .onSuccess { continuation.resume(it) }
                    .onFailure { continuation.resumeWithException(it) }
            }

            engine.loadWorker.stateProperty().addListener { _, _, state ->
                if (state == Worker.State.SUCCEEDED && !terminado && continuation.isActive) {
                    runCatching {
                        engine.executeScript("window.handleMessageFromNative($requestLiteral);")

                        polling = Timeline(
                            KeyFrame(
                                Duration.millis(100.0),
                                EventHandler {
                                    if (!terminado && continuation.isActive) {
                                        val resultado = runCatching {
                                            engine.executeScript("window.__dlocalBridgeResult || null")
                                        }.getOrNull()

                                        if (resultado is String && resultado.isNotBlank()) {
                                            completar(resultado)
                                        }
                                    } else {
                                        limpiar()
                                    }
                                }
                            )
                        ).apply {
                            cycleCount = Timeline.INDEFINITE
                            play()
                        }
                    }.onFailure { error ->
                        if (!terminado && continuation.isActive) {
                            terminado = true
                            limpiar()
                            continuation.resumeWithException(error)
                        }
                    }
                }
            }

            continuation.invokeOnCancellation {
                terminado = true
                Platform.runLater {
                    limpiar()
                }
            }

            engine.loadContent(html)
        }
    }
}
