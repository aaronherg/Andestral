@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.gooservis.andestral.shared

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import platform.CoreGraphics.CGRectMake
import platform.WebKit.WKScriptMessage
import platform.WebKit.WKScriptMessageHandlerProtocol
import platform.WebKit.WKUserContentController
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.darwin.DISPATCH_TIME_NOW
import platform.darwin.NSObject
import platform.darwin.dispatch_after
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_time
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private class DLocalIosBridge(
    private val onMessage: (String) -> Unit
) : NSObject(), WKScriptMessageHandlerProtocol {

    override fun userContentController(
        userContentController: WKUserContentController,
        didReceiveScriptMessage: WKScriptMessage
    ) {
        val message = didReceiveScriptMessage.body as? String ?: return
        onMessage(message)
    }
}

actual suspend fun tokenizarTarjetaDLocal(
    publicKey: String,
    entorno: String,
    tarjeta: DLocalTarjetaTokenizacion
): DLocalTokenizacionResultado = suspendCancellableCoroutine { continuation ->
    val request = crearSolicitudTokenizacion(publicKey, tarjeta)
    val requestLiteral = Json.encodeToString(request)
    val html = htmlBridgeDLocal(scriptDLocal(entorno))

    dispatch_after(
        dispatch_time(DISPATCH_TIME_NOW, 0L),
        dispatch_get_main_queue()
    ) {
        val contentController = WKUserContentController()
        val configuration = WKWebViewConfiguration().apply {
            userContentController = contentController
        }
        val webView = WKWebView(
            frame = CGRectMake(0.0, 0.0, 1.0, 1.0),
            configuration = configuration
        )
        var terminado = false

        fun limpiar() {
            contentController.removeScriptMessageHandlerForName("iosBridge")
            webView.stopLoading()
        }

        val bridge = DLocalIosBridge { raw ->
            if (!terminado && continuation.isActive) {
                terminado = true

                runCatching { parsearRespuestaTokenizacion(raw) }
                    .onSuccess { continuation.resume(it) }
                    .onFailure { continuation.resumeWithException(it) }

                limpiar()
            }
        }

        contentController.addScriptMessageHandler(bridge, name = "iosBridge")

        continuation.invokeOnCancellation {
            dispatch_after(
                dispatch_time(DISPATCH_TIME_NOW, 0L),
                dispatch_get_main_queue()
            ) {
                terminado = true
                limpiar()
            }
        }

        webView.loadHTMLString(html, baseURL = null)

        dispatch_after(
            dispatch_time(DISPATCH_TIME_NOW, 150_000_000L),
            dispatch_get_main_queue()
        ) {
            if (!terminado && continuation.isActive) {
                webView.evaluateJavaScript(
                    "window.handleMessageFromNative($requestLiteral);",
                    completionHandler = { _, error ->
                        if (error != null && !terminado && continuation.isActive) {
                            terminado = true
                            continuation.resumeWithException(
                                IllegalStateException(
                                    error.localizedDescription
                                        ?: "No fue posible ejecutar dLocal Direct"
                                )
                            )
                            limpiar()
                        }
                    }
                )
            }
        }
    }
}
