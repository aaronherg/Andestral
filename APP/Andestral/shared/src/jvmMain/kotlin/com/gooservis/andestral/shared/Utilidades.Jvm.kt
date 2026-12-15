package com.gooservis.andestral.shared

import androidx.compose.foundation.Image
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.room.TypeConverter
import kotlinx.datetime.LocalDateTime
import org.jetbrains.skia.Image
import java.awt.Desktop
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.URI
import java.util.Base64
import javax.imageio.ImageIO
import javax.sound.sampled.*
import kotlin.math.min
import java.lang.management.ManagementFactory
import java.net.URL
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


actual fun logDebug(message: String) {
    println("Informacion: $message")
}

actual fun getPlataforma(): String = "DESKTOP"

actual fun playSound(fileName: String) {
    try {
        val url: URL? = Thread.currentThread().contextClassLoader?.getResource("wav/$fileName.wav")
            ?: Thread.currentThread().contextClassLoader?.getResource("wav/$fileName.mp3")
        if (url == null) return
        val audioIn: AudioInputStream = AudioSystem.getAudioInputStream(url)
        val clip: Clip = AudioSystem.getClip()
        clip.open(audioIn)
        clip.addLineListener { event ->
            if (event.type == LineEvent.Type.STOP) clip.close()
        }
        clip.start()
    } catch (_: Exception) {}
}

actual object DateUtils {

    actual fun now(): LocalDateTime {
        val now = java.time.LocalDateTime.now()
        return LocalDateTime(
            now.year, now.monthValue, now.dayOfMonth,
            now.hour, now.minute, now.second, now.nano
        )
    }

    actual fun parse(date: String?): LocalDateTime {
        return try {
            val parsed = java.time.LocalDateTime.parse(date ?: "")
            LocalDateTime(
                parsed.year, parsed.monthValue, parsed.dayOfMonth,
                parsed.hour, parsed.minute, parsed.second, parsed.nano
            )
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
    val imageBitmap = remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(url, drawable) {
        withContext(Dispatchers.IO) {
            try {
                val bytes = when {
                    url != null -> URL(url).readBytes()
                    drawable != null -> Thread.currentThread().contextClassLoader
                        ?.getResourceAsStream(drawable)?.readBytes()
                    else -> null
                }
                if (bytes != null) {
                    imageBitmap.value = Image.makeFromEncoded(bytes).toComposeImageBitmap()
                }
            } catch (_: Exception) {}
        }
    }

    imageBitmap.value?.let {
        Image(
            bitmap = it,
            contentDescription = null,
            modifier = modifier,
            contentScale = scaleMode
        )
    }
}

@Composable
actual fun ImagenUrl(
    modifier: Modifier,
    url: String?,
    scaleMode: ContentScale
) {
    val imageBitmap = remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(url) {
        withContext(Dispatchers.IO) {
            try {
                if (url != null) {
                    val bytes = URL(url).readBytes()
                    imageBitmap.value = Image.makeFromEncoded(bytes).toComposeImageBitmap()
                }
            } catch (_: Exception) {}
        }
    }

    imageBitmap.value?.let {
        Image(
            bitmap = it,
            contentDescription = null,
            modifier = modifier,
            contentScale = scaleMode
        )
    }
}

actual fun convertirBase64AImageBitmap(base64String: String): ImageBitmap? {
    return try {
        val cleanBase64 = base64String
            .substringAfter("base64,", base64String)
            .trim()
        val decodedBytes = Base64.getDecoder().decode(cleanBase64)
        Image.makeFromEncoded(decodedBytes).toComposeImageBitmap()
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

actual fun convertirImagenABase64(imagen: Any): String {
    return try {
        val bytes = imagen as? ByteArray ?: return ""
        val originalImage: BufferedImage = ImageIO.read(ByteArrayInputStream(bytes)) ?: return ""

        val maxDimension = 800
        val ratio = min(
            maxDimension.toFloat() / originalImage.width,
            maxDimension.toFloat() / originalImage.height
        )
        val scaled = if (ratio < 1f) {
            val newWidth = (originalImage.width * ratio).toInt()
            val newHeight = (originalImage.height * ratio).toInt()
            val scaledImage = BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB)
            val g = scaledImage.createGraphics()
            g.drawImage(originalImage.getScaledInstance(newWidth, newHeight, java.awt.Image.SCALE_SMOOTH), 0, 0, null)
            g.dispose()
            scaledImage
        } else originalImage

        val outputStream = ByteArrayOutputStream()
        ImageIO.write(scaled, "jpg", outputStream)
        val base64 = Base64.getEncoder().encodeToString(outputStream.toByteArray())

        "data:image/jpeg;base64,$base64"
    } catch (e: Exception) {
        e.printStackTrace()
        ""
    }
}

actual fun abrirNavegador(url: String) {
    if (url.isBlank()) return
    try {
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(URI(url))
        }
    } catch (_: Exception) {}
}

actual fun getDevice(): String =
    System.getProperty("os.name") ?: "Desktop"

actual fun getModelo(): String =
    "${System.getProperty("os.name")} ${System.getProperty("os.arch")}"

actual fun getVersionSO(): String =
    "Desktop ${System.getProperty("os.name")} ${System.getProperty("os.version")}"

actual fun getInstalacion(): String =
    System.getProperty("user.name") ?: "unknown"

actual fun getMemoriaCache(): String {
    val memBean = ManagementFactory.getMemoryMXBean()
    val used = memBean.heapMemoryUsage.used / (1024 * 1024)
    return "$used MB"
}

actual fun getVersionApp(): String =
    System.getProperty("app.version") ?: "0.0.0"

actual fun getNameApp(): String =
    System.getProperty("app.name") ?: "Andestral"

actual fun getPackage(): String =
    System.getProperty("app.name") ?: "unknown.package"


actual class DateConverters {

    @TypeConverter
    actual fun fromLocalDateTime(value: LocalDateTime?): String? {
        return value?.toString()
    }

    @TypeConverter
    actual fun toLocalDateTime(value: String?): LocalDateTime? {
        return try {
            value?.let { LocalDateTime.parse(it) }
        } catch (e: Exception) {
            null
        }
    }
}