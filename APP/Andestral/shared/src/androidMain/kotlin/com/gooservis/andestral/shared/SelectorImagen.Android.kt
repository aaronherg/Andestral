package com.gooservis.andestral.shared

import android.provider.OpenableColumns
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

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
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult

        runCatching {
            val mimeType = context.contentResolver.getType(uri) ?: "image/*"
            val nombre = context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
            }

            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("No se pudo leer la imagen seleccionada")

            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            ImagenSeleccionada(
                bytes = bytes,
                nombre = nombre,
                mimeType = mimeType,
                dataUrl = "data:$mimeType;base64,$base64"
            )
        }.onSuccess(onImagenSeleccionada)
            .onFailure { onError(it.message ?: "No se pudo seleccionar la imagen") }
    }

    return remember(launcher) {
        SelectorImagen {
            launcher.launch("image/*")
        }
    }
}
