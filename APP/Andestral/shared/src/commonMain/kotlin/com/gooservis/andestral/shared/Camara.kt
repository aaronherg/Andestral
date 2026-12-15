package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class CameraCaptureMode {
    Normal,
    Rostro,
    Carnet
}

data class CameraGuideRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
}

expect class CameraController {

    fun startCamera()

    fun switchCamera()

    fun configureCapture(
        mode: CameraCaptureMode,
        guide: CameraGuideRect?,
        onDetectionChanged: (Boolean) -> Unit
    )

    fun takePhoto(onResult: (ByteArray) -> Unit)

}

@Composable
expect fun CameraPreview(
    modifier: Modifier = Modifier,
    onControllerReady: (CameraController) -> Unit
)