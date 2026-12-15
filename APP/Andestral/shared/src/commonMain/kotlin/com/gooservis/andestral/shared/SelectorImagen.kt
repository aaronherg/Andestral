package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable

data class ImagenSeleccionada(
    val bytes: ByteArray,
    val nombre: String? = null,
    val mimeType: String? = null,
    val dataUrl: String? = null
)

expect class SelectorImagen {
    fun abrir()
}

@Composable
expect fun rememberSelectorImagen(
    onImagenSeleccionada: (ImagenSeleccionada) -> Unit,
    onError: (String) -> Unit = {}
): SelectorImagen
