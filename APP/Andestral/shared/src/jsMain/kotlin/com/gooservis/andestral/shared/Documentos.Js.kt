package com.gooservis.andestral.shared

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.isSuccess
import js.array.jsArrayOf
import js.typedarrays.toUint8Array
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLImageElement
import web.blob.BlobPart
import web.file.File
import web.file.FilePropertyBag
import web.navigator.navigator
import web.navigator.share
import web.share.ShareData
import kotlin.io.encoding.Base64

actual suspend fun obtenerImagenBytesParaDescarga(
    origen: String,
    httpClient: HttpClient,
    resolverUrl: (String) -> String
): ByteArray? = obtenerBytesDocumento(origen, httpClient, resolverUrl)

actual fun compartirDocumentoDisponible(): Boolean = runCatching {
    val archivo = File(
        fileBits = jsArrayOf<BlobPart>(),
        fileName = "app.png",
        options = FilePropertyBag(type = "image/png")
    )
    navigator.canShare(
        ShareData(files = jsArrayOf(archivo))
    )
}.getOrDefault(false)

actual class DocumentoController actual constructor() {

    actual fun generarImagen(doc: ByteArray, papel: Papel, onResult: (DocumentoResultado) -> Unit) {
        val recursos = runCatching { DocumentoWebRenderer.recursos(doc) }.getOrElse { error ->
            onResult(DocumentoResultado.Error(error.message ?: "No se pudo generar el comprobante"))
            return
        }

        if (recursos == null) {
            generarYRasterizar(doc, null, null, onResult)
            return
        }

        cargarRecursoComoDataUrl(recursos.fondo) { fondo ->
            cargarRecursoComoDataUrl(recursos.logo) { logo ->
                generarYRasterizar(doc, fondo, logo, onResult)
            }
        }
    }

    actual fun descargarImagen(imagen: ByteArray, nombre: String, onResult: (Boolean) -> Unit) {
        val exitoso = runCatching {
            val formato = DocumentoWebRenderer.formato(imagen)
            val enlace = document.createElement("a") as HTMLAnchorElement
            enlace.href = imagen.toDataUrl(formato.mime)
            enlace.download = nombre.nombreArchivo(formato.extension)
            enlace.style.display = "none"
            document.body?.appendChild(enlace)
            enlace.click()
            enlace.remove()
            true
        }.getOrDefault(false)

        onResult(exitoso)
    }

    actual fun compartirImagen(imagen: ByteArray, nombre: String, onResult: (Boolean) -> Unit) {
        val formato = DocumentoWebRenderer.formato(imagen)
        val data = runCatching {
            val archivo = File(
                fileBits = jsArrayOf<BlobPart>(imagen.toUint8Array()),
                fileName = nombre.nombreArchivo(formato.extension),
                options = FilePropertyBag(type = formato.mime)
            )
            ShareData(
                title = "Comprobante Andestral",
                text = "Comprobante generado por Andestral",
                files = jsArrayOf(archivo)
            )
        }.getOrElse {
            onResult(false)
            return
        }

        if (!runCatching { navigator.canShare(data) }.getOrDefault(false)) {
            onResult(false)
            return
        }

        MainScope().launch(start = CoroutineStart.UNDISPATCHED) {
            val exitoso = runCatching {
                navigator.share(data)
                true
            }.getOrDefault(false)
            onResult(exitoso)
        }
    }
}

private suspend fun obtenerBytesDocumento(
    origen: String,
    httpClient: HttpClient,
    resolverUrl: (String) -> String
): ByteArray? {
    val fuente = origen.trim()
    if (fuente.isBlank()) return null

    if (esBase64Documento(fuente)) return decodificarBase64Documento(fuente)

    return runCatching {
        val url = if (fuente.startsWith("http://", true) || fuente.startsWith("https://", true)) {
            fuente
        } else {
            resolverUrl(fuente)
        }
        val response = httpClient.get(url)
        if (!response.status.isSuccess()) return@runCatching null
        response.body<ByteArray>()
    }.getOrNull()
}

private fun esBase64Documento(origen: String): Boolean {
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

private fun decodificarBase64Documento(origen: String): ByteArray? {
    val contenido = origen.trim()
        .substringAfter(";base64,", origen.trim())
        .filterNot { it.isWhitespace() }
    return runCatching { Base64.Default.decode(contenido) }
        .recoverCatching { Base64.UrlSafe.decode(contenido) }
        .getOrNull()
}

private fun generarYRasterizar(
    doc: ByteArray,
    fondoDataUrl: String?,
    logoDataUrl: String?,
    onResult: (DocumentoResultado) -> Unit
) {
    val svg = runCatching {
        DocumentoWebRenderer.generarSvg(doc, fondoDataUrl, logoDataUrl)
    }.getOrElse { error ->
        onResult(DocumentoResultado.Error(error.message ?: "No se pudo generar el comprobante"))
        return
    }
    rasterizarSvg(svg, onResult)
}

private fun cargarRecursoComoDataUrl(nombre: String, onResult: (String?) -> Unit) {
    val base = document.baseURI.substringBefore('#').substringBefore('?')
    val baseDir = if (base.endsWith('/')) base else base.substringBeforeLast('/', base) + "/"
    val rutas = listOf(
        "composeResources/andestral.shared.generated.resources/drawable/$nombre",
        "composeResources/app/shared/generated/resources/drawable/$nombre",
        "composeResources/drawable/$nombre",
        "drawable/$nombre",
        nombre
    )
    val candidatos = buildList {
        rutas.forEach { ruta ->
            add(baseDir + ruta)
            add("/$ruta")
            add(ruta)
        }
    }.distinct()

    fun intentar(index: Int) {
        if (index >= candidatos.size) {
            onResult(null)
            return
        }

        val imagen = document.createElement("img") as HTMLImageElement
        imagen.onload = {
            val dataUrl = runCatching {
                val width = imagen.naturalWidth.takeIf { it > 0 } ?: imagen.width
                val height = imagen.naturalHeight.takeIf { it > 0 } ?: imagen.height
                require(width > 0 && height > 0)
                val canvas = document.createElement("canvas") as HTMLCanvasElement
                canvas.width = width
                canvas.height = height
                val contexto = canvas.getContext("2d") as? CanvasRenderingContext2D
                    ?: error("No se pudo leer el recurso del comprobante")
                contexto.drawImage(imagen, 0.0, 0.0, width.toDouble(), height.toDouble())
                canvas.toDataURL("image/png")
            }.getOrNull()

            if (dataUrl != null) onResult(dataUrl) else intentar(index + 1)
            null
        }
        imagen.onerror = { _, _, _, _, _ ->
            intentar(index + 1)
            null
        }
        imagen.src = candidatos[index]
    }

    intentar(0)
}

private fun rasterizarSvg(
    documento: DocumentoWebSvg,
    onResult: (DocumentoResultado) -> Unit
) {
    val imagenSvg = document.createElement("img") as HTMLImageElement

    imagenSvg.onload = {
        runCatching {
            val canvas = document.createElement("canvas") as HTMLCanvasElement
            canvas.width = documento.ancho
            canvas.height = documento.alto
            val contexto = canvas.getContext("2d") as? CanvasRenderingContext2D
                ?: error("No se pudo crear el lienzo del comprobante")

            contexto.drawImage(
                imagenSvg,
                0.0,
                0.0,
                documento.ancho.toDouble(),
                documento.alto.toDouble()
            )

            val png = canvas.toDataURL("image/png").dataUrlToBytes()
            onResult(DocumentoResultado.Exitoso(png))
        }.onFailure { error ->
            onResult(DocumentoResultado.Error(error.message ?: "No se pudo generar el comprobante PNG"))
        }
        null
    }

    imagenSvg.onerror = { _, _, _, _, _ ->
        onResult(DocumentoResultado.Error("No se pudo renderizar el comprobante"))
        null
    }

    imagenSvg.src = documento.contenido.encodeToByteArray().toDataUrl("image/svg+xml")
}

private fun ByteArray.toDataUrl(mime: String): String {
    val binario = buildString {
        this@toDataUrl.forEach { byte ->
            append((byte.toInt() and 0xFF).toChar())
        }
    }
    return "data:$mime;base64,${window.btoa(binario)}"
}

private fun String.dataUrlToBytes(): ByteArray {
    val base64 = substringAfter(',', "")
    require(base64.isNotBlank()) { "PNG vacío" }
    val binario = window.atob(base64)
    return ByteArray(binario.length) { index -> binario[index].code.toByte() }
}

private fun String.nombreArchivo(extension: String): String {
    val base = trim()
        .ifBlank { "comprobante_app" }
        .replace(Regex("[^A-Za-z0-9._-]"), "_")
    return if (base.endsWith(".$extension", ignoreCase = true)) base else "$base.$extension"
}
