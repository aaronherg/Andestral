package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.DefaultAlpha
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import io.kamel.image.KamelImage
import io.kamel.image.asyncPainterResource
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.datetime.LocalDateTime
import org.jetbrains.skia.Image
import org.w3c.dom.Audio
import org.w3c.dom.HTMLImageElement
import kotlin.js.Date


actual fun logDebug(message: String) {
    console.log("JS: $message")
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

    actual fun now(): LocalDateTime {
        val d = Date()
        return LocalDateTime(
            year = d.getFullYear(),
            monthNumber = d.getMonth() + 1,
            dayOfMonth = d.getDate(),
            hour = d.getHours(),
            minute = d.getMinutes(),
            second = d.getSeconds(),
            nanosecond = d.getMilliseconds() * 1_000_000
        )
    }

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

    LaunchedEffect(src) {
        val img = document.createElement("img")
        img.asDynamic().src = src
        img.asDynamic().style.cssText = "width:100%;height:100%;object-fit:${scaleMode.toObjectFit()};"
        document.body?.appendChild(img)
    }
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
            "$url${separator}appWeb=${Date().getTime().toLong()}"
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

private fun ContentScale.toObjectFit(): String = when (this) {
    ContentScale.Crop -> "cover"
    ContentScale.Fit -> "contain"
    ContentScale.FillBounds -> "fill"
    ContentScale.Inside -> "scale-down"
    ContentScale.None -> "none"
    else -> "contain"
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

actual fun convertirImagenABase64(imagen: Any): String {
    return try {
        val bytes = imagen as? ByteArray ?: return ""

        val canvas = document.createElement("canvas").asDynamic()
        val img = document.createElement("img") as HTMLImageElement

        val blob = js("new Blob([bytes], {type: 'image/jpeg'})")
        val url = js("URL.createObjectURL(blob)") as String

        img.src = url

        val maxDimension = 800
        val ratio = minOf(
            maxDimension.toDouble() / (img.naturalWidth.takeIf { it > 0 } ?: maxDimension),
            maxDimension.toDouble() / (img.naturalHeight.takeIf { it > 0 } ?: maxDimension)
        )
        val width = if (ratio < 1.0) (img.naturalWidth * ratio).toInt() else img.naturalWidth
        val height = if (ratio < 1.0) (img.naturalHeight * ratio).toInt() else img.naturalHeight

        canvas.width = width.takeIf { it > 0 } ?: maxDimension
        canvas.height = height.takeIf { it > 0 } ?: maxDimension

        val ctx = canvas.getContext("2d")
        ctx.drawImage(img, 0, 0, canvas.width, canvas.height)

        js("URL.revokeObjectURL(url)")

        val dataUrl = canvas.toDataURL("image/jpeg", 0.5) as String
        dataUrl
    } catch (_: Exception) {
        ""
    }
}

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

actual fun getMemoriaCache(): String {
    return try {
        val memory = js("window.performance && window.performance.memory ? window.performance.memory : null")
        if (memory != null) {
            val used = (memory.usedJSHeapSize as? Double)?.let { it / (1024 * 1024) }?.toInt()
            "$used MB"
        } else "N/A"
    } catch (_: Exception) {
        "N/A"
    }
}

actual fun getVersionApp(): String = "1.0.1"

actual fun getNameApp(): String = document.title.ifBlank { "Andestral" }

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