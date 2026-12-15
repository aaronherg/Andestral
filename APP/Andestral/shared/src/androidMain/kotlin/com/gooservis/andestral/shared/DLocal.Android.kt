package com.gooservis.andestral.shared

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.koin.core.context.GlobalContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@SuppressLint("SetJavaScriptEnabled")
actual suspend fun tokenizarTarjetaDLocal(
    publicKey: String,
    entorno: String,
    tarjeta: DLocalTarjetaTokenizacion
): DLocalTokenizacionResultado = suspendCancellableCoroutine { continuation ->
    val context = GlobalContext.get().get<Context>().applicationContext
    val mainHandler = Handler(Looper.getMainLooper())
    val request = crearSolicitudTokenizacion(publicKey, tarjeta)
    val requestLiteral = Json.encodeToString(request)
    val html = htmlBridgeDLocal(scriptDLocal(entorno))

    mainHandler.post {
        val webView = WebView(context)
        var terminado = false

        fun destruir() {
            mainHandler.post {
                runCatching {
                    webView.removeJavascriptInterface("AndroidBridge")
                    webView.stopLoading()
                    webView.loadUrl("about:blank")
                    webView.destroy()
                }
            }
        }

        fun completar(raw: String) {
            if (terminado || !continuation.isActive) return
            terminado = true

            runCatching { parsearRespuestaTokenizacion(raw) }
                .onSuccess { continuation.resume(it) }
                .onFailure { continuation.resumeWithException(it) }

            destruir()
        }

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = false
        webView.settings.allowContentAccess = false

        webView.addJavascriptInterface(
            object {
                @JavascriptInterface
                fun postMessage(message: String) {
                    completar(message)
                }
            },
            "AndroidBridge"
        )

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                if (!terminado && continuation.isActive) {
                    webView.evaluateJavascript(
                        "window.handleMessageFromNative($requestLiteral);",
                        null
                    )
                }
            }
        }

        continuation.invokeOnCancellation {
            terminado = true
            destruir()
        }

        webView.loadDataWithBaseURL(
            "https://localhost/",
            html,
            "text/html",
            "UTF-8",
            null
        )
    }
}
