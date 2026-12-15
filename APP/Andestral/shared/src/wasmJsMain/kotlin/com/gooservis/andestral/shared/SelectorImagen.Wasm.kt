package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLInputElement
import org.w3c.files.FileReader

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
            val input = document.createElement("input") as HTMLInputElement
            input.type = "file"
            input.accept = "image/png,image/jpeg,image/webp"
            input.style.display = "none"

            input.onchange = {
                val file = input.files?.item(0)
                if (file != null) {
                    val reader = FileReader()
                    reader.onload = {
                        runCatching {
                            val dataUrl = reader.result as? String
                                ?: error("No se pudo leer la imagen seleccionada")
                            val base64 = dataUrl.substringAfter("base64,", "")
                            val binary = window.atob(base64)
                            val bytes = ByteArray(binary.length) { index -> binary[index].code.toByte() }

                            onImagenSeleccionada(
                                ImagenSeleccionada(
                                    bytes = bytes,
                                    nombre = file.name,
                                    mimeType = file.type.ifBlank { "image/*" },
                                    dataUrl = dataUrl
                                )
                            )
                        }.onFailure {
                            onError(it.message ?: "No se pudo seleccionar la imagen")
                        }
                        null
                    }
                    reader.onerror = {
                        onError("No se pudo leer la imagen seleccionada")
                        null
                    }
                    reader.readAsDataURL(file)
                }
                input.remove()
                null
            }

            document.body?.appendChild(input)
            input.click()
        }
    }
}
