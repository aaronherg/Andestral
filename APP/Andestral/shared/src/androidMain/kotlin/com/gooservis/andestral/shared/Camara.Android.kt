package com.gooservis.andestral.shared

import androidx.compose.runtime.getValue
import android.content.Context
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.io.ByteArrayOutputStream
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

actual class CameraController {

    private lateinit var context: Context
    private lateinit var previewView: PreviewView
    private lateinit var lifecycleOwner: LifecycleOwner

    private var cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
    private var imageCapture: ImageCapture? = null
    private var captureMode = CameraCaptureMode.Normal
    private var guide: CameraGuideRect? = null
    private var detectionCallback: (Boolean) -> Unit = {}
    private var lastDetection = false
    private val detectionHandler = Handler(Looper.getMainLooper())
    private var detectionRunning = false
    private var faceDetectionInFlight = false

    private val faceDetector by lazy {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .setMinFaceSize(0.08f)
            .enableTracking()
            .build()
        FaceDetection.getClient(options)
    }

    private val detectionRunnable = object : Runnable {
        override fun run() {
            if (!detectionRunning || !::previewView.isInitialized) return

            when (captureMode) {
                CameraCaptureMode.Normal -> publishDetection(true)
                CameraCaptureMode.Rostro -> detectFaceInGuide(previewView.bitmap)
                CameraCaptureMode.Carnet -> publishDetection(
                    previewView.bitmap?.let(::detectDocumentInGuide) == true
                )
            }

            if (detectionRunning && previewView.isAttachedToWindow) {
                detectionHandler.postDelayed(this, 300L)
            }
        }
    }

    fun init(
        context: Context,
        previewView: PreviewView,
        lifecycleOwner: LifecycleOwner
    ) {
        this.context = context
        this.previewView = previewView
        this.lifecycleOwner = lifecycleOwner
    }

    actual fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }

            imageCapture = ImageCapture.Builder().build()

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )
                restartDetection()
            } catch (e: Exception) {
                e.printStackTrace()
            }

        }, ContextCompat.getMainExecutor(context))
    }

    actual fun switchCamera() {
        cameraSelector =
            if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA)
                CameraSelector.DEFAULT_FRONT_CAMERA
            else
                CameraSelector.DEFAULT_BACK_CAMERA

        publishDetection(false)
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

    actual fun takePhoto(onResult: (ByteArray) -> Unit) {
        if (captureMode != CameraCaptureMode.Normal) {
            val bitmap = previewView.bitmap ?: return
            val cropped = cropGuide(bitmap, guide) ?: return
            val output = ByteArrayOutputStream()
            cropped.compress(Bitmap.CompressFormat.JPEG, 95, output)
            if (cropped !== bitmap) cropped.recycle()
            onResult(output.toByteArray())
            return
        }

        val imageCapture = imageCapture ?: return
        imageCapture.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val buffer = image.planes[0].buffer
                    val bytes = ByteArray(buffer.remaining())
                    buffer.get(bytes)
                    image.close()
                    onResult(bytes)
                }

                override fun onError(exception: ImageCaptureException) {
                    exception.printStackTrace()
                }
            }
        )
    }

    private fun restartDetection() {
        detectionHandler.removeCallbacks(detectionRunnable)
        detectionRunning = captureMode != CameraCaptureMode.Normal
        faceDetectionInFlight = false
        if (detectionRunning && ::previewView.isInitialized) {
            detectionHandler.post(detectionRunnable)
        }
    }

    private fun publishDetection(value: Boolean) {
        if (lastDetection == value) return
        lastDetection = value
        detectionCallback(value)
    }

    private fun cropGuide(bitmap: Bitmap, guide: CameraGuideRect?): Bitmap? {
        val g = guide ?: return bitmap
        val left = (g.left.coerceIn(0f, 1f) * bitmap.width).toInt()
            .coerceIn(0, bitmap.width - 1)
        val top = (g.top.coerceIn(0f, 1f) * bitmap.height).toInt()
            .coerceIn(0, bitmap.height - 1)
        val right = (g.right.coerceIn(0f, 1f) * bitmap.width).toInt()
            .coerceIn(left + 1, bitmap.width)
        val bottom = (g.bottom.coerceIn(0f, 1f) * bitmap.height).toInt()
            .coerceIn(top + 1, bitmap.height)
        return runCatching {
            Bitmap.createBitmap(bitmap, left, top, right - left, bottom - top)
        }.getOrNull()
    }

    private fun broadDetectionArea(): CameraGuideRect = CameraGuideRect(
        left = 0.05f,
        top = 0.05f,
        right = 0.95f,
        bottom = 0.95f
    )

    private fun intersects(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        area: CameraGuideRect
    ): Boolean {
        return right > area.left && left < area.right && bottom > area.top && top < area.bottom
    }

    private fun detectFaceInGuide(bitmap: Bitmap?) {
        val source = bitmap
        if (source == null || faceDetectionInFlight) {
            if (source == null) publishDetection(false)
            return
        }

        val detectionArea = broadDetectionArea()
        faceDetectionInFlight = true
        faceDetector.process(InputImage.fromBitmap(source, 0))
            .addOnSuccessListener { faces ->
                val bitmapWidth = source.width.toFloat().coerceAtLeast(1f)
                val bitmapHeight = source.height.toFloat().coerceAtLeast(1f)

                val detected = faces.any { face ->
                    val bounds = face.boundingBox
                    val left = bounds.left / bitmapWidth
                    val top = bounds.top / bitmapHeight
                    val right = bounds.right / bitmapWidth
                    val bottom = bounds.bottom / bitmapHeight
                    val faceWidth = bounds.width().toFloat() / bitmapWidth
                    val faceHeight = bounds.height().toFloat() / bitmapHeight

                    faceWidth >= 0.04f &&
                        faceHeight >= 0.05f &&
                        intersects(left, top, right, bottom, detectionArea)
                }
                publishDetection(detected)
            }
            .addOnFailureListener { publishDetection(false) }
            .addOnCompleteListener { faceDetectionInFlight = false }
    }

    private fun detectDocumentInGuide(bitmap: Bitmap): Boolean {
        if (bitmap.width < 40 || bitmap.height < 40) return false
        val g = broadDetectionArea()

        val left = (g.left * bitmap.width).toInt().coerceIn(2, bitmap.width - 3)
        val right = (g.right * bitmap.width).toInt().coerceIn(left + 2, bitmap.width - 3)
        val top = (g.top * bitmap.height).toInt().coerceIn(2, bitmap.height - 3)
        val bottom = (g.bottom * bitmap.height).toInt().coerceIn(top + 2, bitmap.height - 3)
        val offset = max(2, min(bitmap.width, bitmap.height) / 220)
        val stepY = max(1, (bottom - top) / 20)
        val stepX = max(1, (right - left) / 30)

        fun luminance(x: Int, y: Int): Int {
            val color = bitmap.getPixel(
                x.coerceIn(0, bitmap.width - 1),
                y.coerceIn(0, bitmap.height - 1)
            )
            return (
                android.graphics.Color.red(color) * 299 +
                    android.graphics.Color.green(color) * 587 +
                    android.graphics.Color.blue(color) * 114
                ) / 1000
        }

        fun verticalEdge(x: Int): Float {
            var total = 0f
            var count = 0
            var y = top
            while (y <= bottom) {
                total += abs(luminance(x - offset, y) - luminance(x + offset, y))
                count++
                y += stepY
            }
            return if (count == 0) 0f else total / count.toFloat()
        }

        fun horizontalEdge(y: Int): Float {
            var total = 0f
            var count = 0
            var x = left
            while (x <= right) {
                total += abs(luminance(x, y - offset) - luminance(x, y + offset))
                count++
                x += stepX
            }
            return if (count == 0) 0f else total / count.toFloat()
        }

        var strongestVertical = 0f
        var x = left + offset
        val scanStepX = max(2, (right - left) / 24)
        while (x < right - offset) {
            strongestVertical = max(strongestVertical, verticalEdge(x))
            x += scanStepX
        }

        var strongestHorizontal = 0f
        var y = top + offset
        val scanStepY = max(2, (bottom - top) / 16)
        while (y < bottom - offset) {
            strongestHorizontal = max(strongestHorizontal, horizontalEdge(y))
            y += scanStepY
        }

        return strongestVertical >= 7f && strongestHorizontal >= 7f
    }
}

@Composable
actual fun CameraPreview(
    modifier: Modifier,
    onControllerReady: (CameraController) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    AndroidView(
        modifier = modifier,
        factory = {
            val previewView = PreviewView(context).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }

            val controller = CameraController().apply {
                init(context, previewView, lifecycleOwner)
            }

            onControllerReady(controller)
            controller.startCamera()
            previewView
        }
    )
}