package com.gooservis.andestral.shared

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.js.ExperimentalWasmJsInterop

actual suspend fun tokenizarTarjetaDLocal(
    publicKey: String,
    entorno: String,
    tarjeta: DLocalTarjetaTokenizacion
): DLocalTokenizacionResultado = suspendCancellableCoroutine { continuation ->
    val payload = crearSolicitudTokenizacion(publicKey, tarjeta)
    val scriptUrl = scriptDLocal(entorno)

    ejecutarDLocalWeb(scriptUrl, payload) { raw ->
        if (continuation.isActive) {
            runCatching { parsearRespuestaTokenizacion(raw) }
                .onSuccess { continuation.resume(it) }
                .onFailure { continuation.resumeWithException(it) }
        }
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun ejecutarDLocalWeb(
    scriptUrl: String,
    requestJson: String,
    callback: (String) -> Unit
): Unit = js("""
    (() => {
        const emitirError = (error) => callback(JSON.stringify({
            type: 'error',
            payload: {
                message: error && error.message ? error.message : 'No fue posible tokenizar la tarjeta',
                code: error && error.code ? String(error.code) : null,
                status: error && error.status ? error.status : null
            }
        }));

        const ejecutar = () => {
            try {
                const request = JSON.parse(requestJson);
                const direct = window.dlocal(request.key);
                direct.createToken(request.payload)
                    .then(result => callback(JSON.stringify({
                        type: 'success',
                        payload: { action: 'createToken', result: result }
                    })))
                    .catch(emitirError);
            } catch (error) {
                emitirError(error);
            }
        };

        if (typeof window.dlocal === 'function') {
            ejecutar();
            return;
        }

        let script = document.querySelector('script[data-app-dlocal="' + scriptUrl + '"]');
        if (!script) {
            script = document.createElement('script');
            script.src = scriptUrl;
            script.async = true;
            script.setAttribute('data-app-dlocal', scriptUrl);
            document.head.appendChild(script);
        }

        script.addEventListener('load', ejecutar, { once: true });
        script.addEventListener('error', () => emitirError(new Error('No fue posible cargar dLocal Direct')), { once: true });
    })();
""")
