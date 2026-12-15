package com.gooservis.andestral.shared

import io.ktor.client.HttpClient

private const val DOCUMENTO_VISUAL_HEADER = "POSOREON_VISUAL_CARD_RECEIPT_V1"

sealed class DocumentoResultado {
    data class Exitoso(val imagen: ByteArray) : DocumentoResultado()
    data class Error(val mensaje: String) : DocumentoResultado()
}

enum class DocumentoTipo {
    POS_ESC_POS,
    VISUAL
}

sealed class Papel(val anchoPx: Int) {
    object Papel58mm  : Papel(384)
    object Papel80mm  : Papel(576)
    object PapelCarta : Papel(1275)
    object PapelA4    : Papel(1240)
    object PapelLegal : Papel(1275)
    data class Personalizado(val ancho: Int) : Papel(ancho)
}

expect suspend fun obtenerImagenBytesParaDescarga(
    origen: String,
    httpClient: HttpClient,
    resolverUrl: (String) -> String = { it }
): ByteArray?

expect class DocumentoController() {
    fun generarImagen(doc: ByteArray, papel: Papel, onResult: (DocumentoResultado) -> Unit)
    fun descargarImagen(imagen: ByteArray, nombre: String, onResult: (Boolean) -> Unit)
    fun compartirImagen(imagen: ByteArray, nombre: String, onResult: (Boolean) -> Unit)
}

fun DocumentoController.generarImagen(
    doc: ByteArray,
    papel: Papel,
    tipo: DocumentoTipo,
    onResult: (DocumentoResultado) -> Unit
) {
    val payload = when (tipo) {
        DocumentoTipo.POS_ESC_POS -> doc
        DocumentoTipo.VISUAL -> {
            val contenido = doc.decodeToString()
            if (contenido.startsWith(DOCUMENTO_VISUAL_HEADER)) {
                doc
            } else {
                "$DOCUMENTO_VISUAL_HEADER\n$contenido".encodeToByteArray()
            }
        }
    }

    generarImagen(payload, papel, onResult)
}
