package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.datetime.LocalDateTime

expect fun logDebug(message: String)

expect fun getPlataforma(): String

expect fun playSound(fileName: String)

expect fun convertirBase64AImageBitmap(base64String: String): ImageBitmap?

expect fun convertirImagenABase64(imagen: Any): String

@Composable
expect fun ImagenUrl(
    modifier: Modifier = Modifier,
    url: String? = null,
    scaleMode: ContentScale = ContentScale.Fit
)

@Composable
expect fun GifImage(
    modifier: Modifier = Modifier,
    url: String? = null,
    drawable: String? = null,
    scaleMode: ContentScale = ContentScale.Fit
)

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect object DateUtils {
    fun now(): LocalDateTime
    fun parse(date: String?): LocalDateTime
}

expect fun abrirNavegador(url: String)

expect fun getDevice(): String

expect fun getModelo(): String

expect fun getVersionSO(): String

expect fun getInstalacion(): String

expect fun getMemoriaCache(): String

expect fun getVersionApp(): String

expect fun getNameApp(): String

expect fun getPackage(): String

expect class DateConverters() {
    fun fromLocalDateTime(value: LocalDateTime?): String?
    fun toLocalDateTime(value: String?): LocalDateTime?
}


