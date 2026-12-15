package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.util.Base64

actual class SelectorImagen internal constructor(
    private val abrirSelector: () -> Unit
) {
    actual fun abrir() = abrirSelector()
}

@Composable
actual fun rememberSelectorImagen(
    onImagenSeleccionada: (ImagenSeleccionada) -> Unit,
    onError: (String) -> Unit
): SelectorImagen {
    return remember(onImagenSeleccionada, onError) {
        SelectorImagen {
            runCatching {
                val dialog = FileDialog(null as Frame?, "Seleccionar imagen", FileDialog.LOAD).apply {
                    filenameFilter = java.io.FilenameFilter { _, name ->
                        name.substringAfterLast('.', "").lowercase() in setOf("jpg", "jpeg", "png", "webp")
                    }
                    isVisible = true
                }

                val nombre = dialog.file
                val directorio = dialog.directory
                if (nombre != null && directorio != null) {
                    val file = File(directorio, nombre)
                    val bytes = file.readBytes()
                    val mimeType = when (file.extension.lowercase()) {
                        "png" -> "image/png"
                        "webp" -> "image/webp"
                        else -> "image/jpeg"
                    }
                    val base64 = Base64.getEncoder().encodeToString(bytes)

                    onImagenSeleccionada(
                        ImagenSeleccionada(
                            bytes = bytes,
                            nombre = file.name,
                            mimeType = mimeType,
                            dataUrl = "data:$mimeType;base64,$base64"
                        )
                    )
                }
            }.onFailure {
                onError(it.message ?: "No se pudo seleccionar la imagen")
            }
        }
    }
}
