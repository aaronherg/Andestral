package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

actual class CameraController {
    actual fun startCamera() {
    }

    actual fun switchCamera() {
    }

    actual fun configureCapture(
        mode: CameraCaptureMode,
        guide: CameraGuideRect?,
        onDetectionChanged: (Boolean) -> Unit
    ) {
        onDetectionChanged(mode == CameraCaptureMode.Normal)
    }

    actual fun takePhoto(onResult: (ByteArray) -> Unit) {
    }
}

@Composable
actual fun CameraPreview(
    modifier: Modifier,
    onControllerReady: (CameraController) -> Unit
) {
}