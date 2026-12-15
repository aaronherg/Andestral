package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import kotlinx.cinterop.CValue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.refTo
import kotlinx.cinterop.useContents
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import platform.AVFoundation.*
import platform.CoreGraphics.CGImageCreateWithImageInRect
import platform.CoreGraphics.CGImageGetHeight
import platform.CoreGraphics.CGImageGetWidth
import platform.CoreGraphics.CGRect
import platform.CoreGraphics.CGRectMake
import platform.CoreImage.CIDetector
import platform.CoreImage.CIDetectorTypeFace
import platform.CoreImage.CIDetectorTypeRectangle
import platform.CoreImage.CIFeature
import platform.CoreImage.CIImage
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.QuartzCore.CATransaction
import platform.QuartzCore.kCATransactionDisableActions
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIGraphicsBeginImageContextWithOptions
import platform.UIKit.UIGraphicsEndImageContext
import platform.UIKit.UIGraphicsGetImageFromCurrentImageContext
import platform.UIKit.UIView
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy
import platform.posix.size_t
import kotlin.math.max

actual class CameraController {

    private val session = AVCaptureSession()
    private var currentPosition = AVCaptureDevicePositionBack
    private var photoOutput: AVCapturePhotoOutput? = null
    private var previewLayer: AVCaptureVideoPreviewLayer? = null
    private var captureMode = CameraCaptureMode.Normal
    private var guide: CameraGuideRect? = null
    private var detectionCallback: (Boolean) -> Unit = {}
    private var lastDetection = false
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var detectionJob: Job? = null
    private var analysisInFlight = false

    @OptIn(ExperimentalForeignApi::class)
    fun attachPreview(view: UIView) {
        val layer = AVCaptureVideoPreviewLayer.layerWithSession(session).apply {
            videoGravity = AVLayerVideoGravityResizeAspectFill
        }
        view.layer.addSublayer(layer)
        previewLayer = layer
    }

    @OptIn(ExperimentalForeignApi::class)
    actual fun startCamera() {
        session.beginConfiguration()

        val device = getCameraDevice(currentPosition) ?: return
        val input = AVCaptureDeviceInput.deviceInputWithDevice(device, null)

        session.inputs.forEach { session.removeInput(it as AVCaptureInput) }
        session.outputs.forEach { session.removeOutput(it as AVCaptureOutput) }

        if (input != null && session.canAddInput(input)) {
            session.addInput(input)
        }

        val output = AVCapturePhotoOutput()
        photoOutput = output
        if (session.canAddOutput(output)) {
            session.addOutput(output)
        }

        session.commitConfiguration()

        dispatch_async(dispatch_get_main_queue()) {
            session.startRunning()
            restartDetection()
        }
    }

    actual fun switchCamera() {
        currentPosition =
            if (currentPosition == AVCaptureDevicePositionBack)
                AVCaptureDevicePositionFront
            else
                AVCaptureDevicePositionBack

        publishDetection(false)
        session.stopRunning()
        startCamera()
    }

    actual fun configureCapture(
        mode: CameraCaptureMode,
        guide: CameraGuideRect?,
        onDetectionChanged: (Boolean) -> Unit
    ) {
        captureMode = mode
        this.guide = guide
        detectionCallback = onDetectionChanged
        lastDetection = mode == CameraCaptureMode.Normal
        onDetectionChanged(lastDetection)
        restartDetection()
    }

    @OptIn(ExperimentalForeignApi::class)
    actual fun takePhoto(onResult: (ByteArray) -> Unit) {
        val output = photoOutput ?: return
        detectionJob?.cancel()
        output.capturePhotoWithSettings(
            AVCapturePhotoSettings(),
            object : NSObject(), AVCapturePhotoCaptureDelegateProtocol {
                override fun captureOutput(
                    output: AVCapturePhotoOutput,
                    didFinishProcessingPhoto: AVCapturePhoto,
                    error: NSError?
                ) {
                    if (error != null) return
                    val data = didFinishProcessingPhoto.fileDataRepresentation() ?: return
                    val result = if (captureMode == CameraCaptureMode.Normal) {
                        data
                    } else {
                        cropGuided(data) ?: return
                    }
                    onResult(result.toByteArray())
                }
            }
        )
    }

    private fun restartDetection() {
        detectionJob?.cancel()
        if (captureMode == CameraCaptureMode.Normal) return
        detectionJob = scope.launch {
            while (isActive) {
                requestDetectionFrame()
                delay(400L)
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun requestDetectionFrame() {
        if (analysisInFlight) return
        val output = photoOutput ?: return
        analysisInFlight = true
        output.capturePhotoWithSettings(
            AVCapturePhotoSettings(),
            object : NSObject(), AVCapturePhotoCaptureDelegateProtocol {
                override fun captureOutput(
                    output: AVCapturePhotoOutput,
                    didFinishProcessingPhoto: AVCapturePhoto,
                    error: NSError?
                ) {
                    try {
                        if (error != null) {
                            publishDetection(false)
                            return
                        }
                        val data = didFinishProcessingPhoto.fileDataRepresentation() ?: run {
                            publishDetection(false)
                            return
                        }
                        publishDetection(detectGuided(data))
                    } finally {
                        analysisInFlight = false
                    }
                }
            }
        )
    }

    private fun broadDetectionArea(): CameraGuideRect = CameraGuideRect(
        left = .05f,
        top = .05f,
        right = .95f,
        bottom = .95f
    )

    private fun intersects(
        left: Double,
        top: Double,
        right: Double,
        bottom: Double,
        area: CameraGuideRect
    ): Boolean {
        return right > area.left && left < area.right && bottom > area.top && top < area.bottom
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun detectGuided(data: NSData): Boolean {
        val normalized = normalizedImage(data) ?: return false
        val cgImage = normalized.CGImage ?: return false
        val ciImage = CIImage.imageWithCGImage(cgImage)
        val detectorType = when (captureMode) {
            CameraCaptureMode.Rostro -> CIDetectorTypeFace
            CameraCaptureMode.Carnet -> CIDetectorTypeRectangle
            CameraCaptureMode.Normal -> return true
        }
        val detector = CIDetector.detectorOfType(detectorType, null, null) ?: return false
        val features = detector.featuresInImage(ciImage).filterIsInstance<CIFeature>()
        if (features.isEmpty()) return false

        val detectionArea = broadDetectionArea()
        val imageWidth = CGImageGetWidth(cgImage).toDouble()
        val imageHeight = CGImageGetHeight(cgImage).toDouble()
        if (imageWidth <= 0.0 || imageHeight <= 0.0) return false

        return features.any { feature ->
            feature.bounds.useContents {
                val left = origin.x / imageWidth
                val right = (origin.x + size.width) / imageWidth
                val top = 1.0 - ((origin.y + size.height) / imageHeight)
                val bottom = 1.0 - (origin.y / imageHeight)
                val width = size.width / imageWidth
                val height = size.height / imageHeight

                width >= .035 && height >= .035 &&
                    intersects(left, top, right, bottom, detectionArea)
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun cropGuided(data: NSData): NSData? {
        val g = guide ?: return data
        val image = normalizedImage(data) ?: return null
        val cgImage = image.CGImage ?: return null
        val layer = previewLayer ?: return null

        val imageWidth = CGImageGetWidth(cgImage).toDouble()
        val imageHeight = CGImageGetHeight(cgImage).toDouble()
        val bounds = layer.bounds
        var viewWidth = 0.0
        var viewHeight = 0.0
        bounds.useContents {
            viewWidth = size.width
            viewHeight = size.height
        }
        if (viewWidth <= 0.0 || viewHeight <= 0.0) return null

        val scale = max(viewWidth / imageWidth, viewHeight / imageHeight)
        val displayedWidth = imageWidth * scale
        val displayedHeight = imageHeight * scale
        val offsetX = (displayedWidth - viewWidth) / 2.0
        val offsetY = (displayedHeight - viewHeight) / 2.0

        val left = ((g.left * viewWidth + offsetX) / scale).coerceIn(0.0, imageWidth - 1.0)
        val top = ((g.top * viewHeight + offsetY) / scale).coerceIn(0.0, imageHeight - 1.0)
        val right = ((g.right * viewWidth + offsetX) / scale).coerceIn(left + 1.0, imageWidth)
        val bottom = ((g.bottom * viewHeight + offsetY) / scale).coerceIn(top + 1.0, imageHeight)

        val croppedCg = CGImageCreateWithImageInRect(
            cgImage,
            CGRectMake(left, top, right - left, bottom - top)
        ) ?: return null
        val cropped = UIImage(croppedCg)
        return UIImageJPEGRepresentation(cropped, .95)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun normalizedImage(data: NSData): UIImage? {
        val source = UIImage.imageWithData(data) ?: return null
        var width = 0.0
        var height = 0.0
        source.size.useContents {
            width = this.width
            height = this.height
        }
        if (width <= 0.0 || height <= 0.0) return source
        UIGraphicsBeginImageContextWithOptions(source.size, false, 1.0)
        source.drawInRect(CGRectMake(0.0, 0.0, width, height))
        val normalized = UIGraphicsGetImageFromCurrentImageContext()
        UIGraphicsEndImageContext()
        return normalized ?: source
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun NSData.toByteArray(): ByteArray {
        val bytes = ByteArray(length.toInt())
        if (bytes.isNotEmpty()) memcpy(bytes.refTo(0), this.bytes, length as size_t)
        return bytes
    }

    private fun publishDetection(value: Boolean) {
        if (lastDetection == value) return
        lastDetection = value
        detectionCallback(value)
    }

    private fun getCameraDevice(position: AVCaptureDevicePosition): AVCaptureDevice? {
        val devices = AVCaptureDevice.devicesWithMediaType(AVMediaTypeVideo)
        return devices.filterIsInstance<AVCaptureDevice>().firstOrNull { it.position == position }
    }
}

@Suppress("MISSING_DEPENDENCY_SUPERCLASS_WARNING")
@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun CameraPreview(
    modifier: Modifier,
    onControllerReady: (CameraController) -> Unit
) {
    val controller = remember { CameraController() }

    UIKitView(
        modifier = modifier,
        factory = {
            val view = UIView()
            controller.attachPreview(view)
            onControllerReady(controller)
            controller.startCamera()
            view
        },
        onResize = { view: UIView, rect: CValue<CGRect> ->
            CATransaction.begin()
            CATransaction.setValue(true, kCATransactionDisableActions)
            view.layer.setFrame(rect)
            view.layer.sublayers
                ?.filterIsInstance<AVCaptureVideoPreviewLayer>()
                ?.forEach { it.setFrame(rect) }
            CATransaction.commit()
        }
    )
}