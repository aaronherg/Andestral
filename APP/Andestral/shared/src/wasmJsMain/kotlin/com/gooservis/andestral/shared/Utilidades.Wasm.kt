package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.DefaultAlpha
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import io.kamel.image.KamelImage
import io.kamel.image.asyncPainterResource
import kotlinx.browser.window
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.skia.Image
import org.w3c.dom.Audio


actual fun logDebug(message: String) {
    println("WASM: $message")
}

actual fun getPlataforma(): String {
    return "WEB"
}

actual fun playSound(fileName: String) {
    try {
        val audio = Audio("sounds/$fileName.mp3")
        audio.play()
    } catch (_: Exception) { }
}

actual object DateUtils {

    actual fun now(): LocalDateTime =
        Instant.fromEpochMilliseconds(kotlin.time.Clock.System.now().toEpochMilliseconds())
            .toLocalDateTime(TimeZone.currentSystemDefault())

    actual fun parse(date: String?): LocalDateTime {
        return try {
            if (date.isNullOrBlank()) return now()
            LocalDateTime.parse(date)
        } catch (_: Exception) {
            now()
        }
    }
}

@Composable
actual fun GifImage(
    modifier: Modifier,
    url: String?,
    drawable: String?,
    scaleMode: ContentScale
) {
    val src = url ?: drawable?.let { "drawable/$it.gif" } ?: return
    ImagenUrl(modifier, src, scaleMode)
}

@Composable
actual fun ImagenUrl(
    modifier: Modifier,
    url: String?,
    scaleMode: ContentScale
) {
    if (url.isNullOrBlank()) return

    val resolvedUrl = remember(url) {
        if (url.startsWith("data:", ignoreCase = true)) {
            url
        } else {
            val separator = if (url.contains('?')) "&" else "?"
            "$url${separator}appWeb=${kotlin.time.Clock.System.now().toEpochMilliseconds()}"
        }
    }

    KamelImage({ asyncPainterResource(resolvedUrl) },
        contentDescription = null,
        modifier = modifier,
        alignment = Alignment.Center,
        contentScale = scaleMode,
        alpha = DefaultAlpha,
        colorFilter = null,
        onLoading = null,
        onFailure = null,
        contentAlignment = Alignment.Center,
        animationSpec = null
    )
}

actual fun convertirBase64AImageBitmap(base64String: String): ImageBitmap? {
    return try {
        val clean = base64String
            .substringAfter("base64,", base64String)
            .trim()

        val binary = window.atob(clean)
        val bytes = ByteArray(binary.length) { binary[it].code.toByte() }
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    } catch (_: Exception) {
        null
    }
}

actual fun convertirImagenABase64(imagen: Any): String = ""

actual fun abrirNavegador(url: String) {
    if (url.isBlank()) return
    window.open(url, "_blank")
}

actual fun getDevice(): String =
    window.navigator.userAgent

actual fun getModelo(): String =
    window.navigator.platform

actual fun getVersionSO(): String =
    window.navigator.appVersion

actual fun getInstalacion(): String =
    window.navigator.appName

actual fun getMemoriaCache(): String = "N/A"

actual fun getVersionApp(): String = "1.0.1"

actual fun getNameApp(): String = "Andestral"

actual fun getPackage(): String = window.location.hostname

actual class DateConverters {
    actual fun fromLocalDateTime(value: LocalDateTime?): String? =
        value?.toString() ?: "1970-01-01T00:00:00"

    actual fun toLocalDateTime(value: String?): LocalDateTime? =
        try {
            value?.let { LocalDateTime.parse(it) } ?: LocalDateTime(1970, 1, 1, 0, 0, 0)
        } catch (_: Exception) {
            LocalDateTime(1970, 1, 1, 0, 0, 0)
        }
}