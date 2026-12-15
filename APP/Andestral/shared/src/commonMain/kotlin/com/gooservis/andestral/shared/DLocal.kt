package com.gooservis.andestral.shared

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class DLocalTarjetaTokenizacion(
    val nombre: String,
    val numero: String,
    val mesExpiracion: String,
    val anioExpiracion: String,
    val cvv: String,
    val pais: String
)

data class DLocalTokenizacionResultado(
    val token: String? = null,
    val cardId: String? = null,
    val marca: String? = null,
    val ultimos4: String? = null
)

expect suspend fun tokenizarTarjetaDLocal(
    publicKey: String,
    entorno: String,
    tarjeta: DLocalTarjetaTokenizacion
): DLocalTokenizacionResultado

@Serializable
internal data class DLocalBridgeRequest(
    val action: String = "createToken",
    val key: String,
    val payload: DLocalBridgePayload
)

@Serializable
internal data class DLocalBridgePayload(
    val name: String,
    val cvv: String,
    val expirationMonth: String,
    val expirationYear: String,
    val pan: String,
    val country: String
)

@Serializable
private data class DLocalBridgeResponse(
    val type: String,
    val payload: DLocalBridgeResponsePayload? = null
)

@Serializable
private data class DLocalBridgeResponsePayload(
    val message: String? = null,
    val code: String? = null,
    val result: DLocalBridgeResult? = null
)

@Serializable
private data class DLocalBridgeResult(
    val token: String? = null,
    val brand: String? = null,
    val last4: String? = null,
    @SerialName("card_id")
    val cardId: String? = null
)

private val bridgeJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

internal fun crearSolicitudTokenizacion(
    publicKey: String,
    tarjeta: DLocalTarjetaTokenizacion
): String {
    require(publicKey.isNotBlank()) { "dLocal no devolvió una SmartFields API Key válida" }
    require(tarjeta.nombre.isNotBlank()) { "El titular de la tarjeta es requerido" }
    require(tarjeta.numero.length in 12..19 && tarjeta.numero.all(Char::isDigit)) {
        "El número de tarjeta no es válido"
    }
    require(tarjeta.mesExpiracion.length == 2 && tarjeta.mesExpiracion.toIntOrNull() in 1..12) {
        "El mes de vencimiento no es válido"
    }
    require(tarjeta.anioExpiracion.length in 2..4 && tarjeta.anioExpiracion.all(Char::isDigit)) {
        "El año de vencimiento no es válido"
    }
    require(tarjeta.cvv.length in 3..4 && tarjeta.cvv.all(Char::isDigit)) {
        "El CVV no es válido"
    }
    require(tarjeta.pais.length == 2) { "El país de procesamiento no es válido" }

    return bridgeJson.encodeToString(
        DLocalBridgeRequest(
            key = publicKey,
            payload = DLocalBridgePayload(
                name = tarjeta.nombre.trim(),
                cvv = tarjeta.cvv,
                expirationMonth = tarjeta.mesExpiracion,
                expirationYear = tarjeta.anioExpiracion,
                pan = tarjeta.numero,
                country = tarjeta.pais.uppercase()
            )
        )
    )
}

internal fun parsearRespuestaTokenizacion(raw: String): DLocalTokenizacionResultado {
    val respuesta = runCatching {
        bridgeJson.decodeFromString<DLocalBridgeResponse>(raw)
    }.getOrElse {
        throw IllegalStateException("dLocal devolvió una respuesta de tokenización no válida")
    }

    if (!respuesta.type.equals("success", ignoreCase = true)) {
        val mensaje = respuesta.payload?.message
            ?: respuesta.payload?.code
            ?: "dLocal rechazó la tokenización de la tarjeta"
        throw IllegalStateException(mensaje)
    }

    val resultado = respuesta.payload?.result
        ?: throw IllegalStateException("dLocal no devolvió el resultado de tokenización")

    val token = resultado.token?.takeIf { it.isNotBlank() }
    val cardId = resultado.cardId?.takeIf { it.isNotBlank() }

    if (token == null && cardId == null) {
        throw IllegalStateException("dLocal no devolvió una credencial de tarjeta válida")
    }

    return DLocalTokenizacionResultado(
        token = token,
        cardId = cardId,
        marca = resultado.brand,
        ultimos4 = resultado.last4
    )
}

internal fun scriptDLocal(entorno: String): String =
    if (entorno.equals("Prueba", ignoreCase = true)) {
        "https://js-sandbox.dlocal.com/direct"
    } else {
        "https://js.dlocal.com/direct"
    }

internal fun htmlBridgeDLocal(scriptUrl: String): String = """
<!doctype html>
<html>
<head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1" />
    <script>
        function emitirDLocal(message) {
            window.__dlocalBridgeResult = message;

            if (window.AndroidBridge && window.AndroidBridge.postMessage) {
                window.AndroidBridge.postMessage(message);
                return;
            }
            if (window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.iosBridge) {
                window.webkit.messageHandlers.iosBridge.postMessage(message);
                return;
            }
            if (window.javaBridge && window.javaBridge.postMessage) {
                window.javaBridge.postMessage(message);
            }
        }

        async function esperarDLocal() {
            for (let i = 0; i < 150; i++) {
                if (typeof window.dlocal === 'function') return;
                await new Promise(resolve => setTimeout(resolve, 100));
            }
            throw new Error('No fue posible cargar dLocal Direct');
        }

        window.handleMessageFromNative = async function(raw) {
            try {
                window.__dlocalBridgeResult = null;
                await esperarDLocal();
                const request = typeof raw === 'string' ? JSON.parse(raw) : raw;
                const direct = window.dlocal(request.key);
                const result = await direct.createToken(request.payload);
                emitirDLocal(JSON.stringify({
                    type: 'success',
                    payload: { action: 'createToken', result: result }
                }));
            } catch (error) {
                emitirDLocal(JSON.stringify({
                    type: 'error',
                    payload: {
                        message: error && error.message ? error.message : 'No fue posible tokenizar la tarjeta',
                        code: error && error.code ? String(error.code) : null,
                        status: error && error.status ? error.status : null
                    }
                }));
            }
        };
    </script>
    <script src="$scriptUrl"></script>
</head>
<body></body>
</html>
""".trimIndent()
