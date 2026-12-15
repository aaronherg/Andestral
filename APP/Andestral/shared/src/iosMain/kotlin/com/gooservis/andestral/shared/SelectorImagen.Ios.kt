package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.refTo
import platform.Foundation.NSData
import platform.Foundation.base64EncodedStringWithOptions
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.darwin.NSObject
import platform.posix.memcpy

actual class SelectorImagen internal constructor(
    private val abrirSelector: () -> Unit
) {
    actual fun abrir() = abrirSelector()
}

@OptIn(ExperimentalForeignApi::class)
private class SelectorImagenDelegate(
    private val onImagenSeleccionada: (ImagenSeleccionada) -> Unit,
    private val onError: (String) -> Unit
) : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>
    ) {
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
        if (image == null) {
            picker.dismissViewControllerAnimated(true, null)
            onError("No se pudo leer la imagen seleccionada")
            return
        }

        val data: NSData? = UIImageJPEGRepresentation(image, 0.85)
        if (data == null) {
            picker.dismissViewControllerAnimated(true, null)
            onError("No se pudo procesar la imagen seleccionada")
            return
        }

        val bytes = ByteArray(data.length.toInt())
        if (bytes.isNotEmpty()) {
            memcpy(bytes.refTo(0), data.bytes, data.length)
        }
        val base64 = data.base64EncodedStringWithOptions(0u)

        picker.dismissViewControllerAnimated(true, null)
        onImagenSeleccionada(
            ImagenSeleccionada(
                bytes = bytes,
                nombre = "imagen.jpg",
                mimeType = "image/jpeg",
                dataUrl = "data:image/jpeg;base64,$base64"
            )
        )
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true, null)
    }
}

@Composable
actual fun rememberSelectorImagen(
    onImagenSeleccionada: (ImagenSeleccionada) -> Unit,
    onError: (String) -> Unit
): SelectorImagen {
    val delegate = remember(onImagenSeleccionada, onError) {
        SelectorImagenDelegate(onImagenSeleccionada, onError)
    }

    return remember(delegate) {
        SelectorImagen {
            val picker = UIImagePickerController().apply {
                sourceType =
                    UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary
                this.delegate = delegate
                allowsEditing = false
            }

            var controller = UIApplication.sharedApplication.keyWindow?.rootViewController
            while (controller?.presentedViewController != null) {
                controller = controller.presentedViewController
            }

            if (controller == null) {
                onError("No se pudo abrir el selector de imágenes")
            } else {
                controller.presentViewController(picker, animated = true, completion = null)
            }
        }
    }
}
