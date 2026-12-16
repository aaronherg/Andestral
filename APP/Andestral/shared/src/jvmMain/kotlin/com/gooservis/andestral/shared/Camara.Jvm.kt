package com.gooservis.andestral.shared

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import org.jetbrains.skia.Image
import java.awt.Rectangle
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

actual class CameraController {

    private var process: Process? = null
    private var streaming = false
    private var cameraIndex = 0
    private val frameChannel = Channel<ImageBitmap>(Channel.CONFLATED)
    private val lastFrameBytes = AtomicReference<ByteArray?>(null)
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var availableCameras: List<Int> = emptyList()
    private var captureMode = CameraCaptureMode.Normal
    private var guide: CameraGuideRect? = null
    private var detectionCallback: (Boolean) -> Unit = {}
    private var lastDetection = false
    private var previewWidth = 0
    private var previewHeight = 0
    private var frameCounter = 0
    private val analyzing = AtomicBoolean(false)

    fun updatePreviewSize(width: Int, height: Int) {
        previewWidth = width
        previewHeight = height
    }

    private fun getFfmpegPath(): String {
        val os = System.getProperty("os.name").lowercase()

        val resourcesDir = System.getProperty("compose.application.resources.dir")
        if (resourcesDir != null) {
            val ffmpeg = when {
                os.contains("mac") -> File(resourcesDir, "ffmpeg/macos/ffmpeg")
                os.contains("win") -> File(resourcesDir, "ffmpeg/windows/ffmpeg.exe")
                else -> File(resourcesDir, "ffmpeg/linux/ffmpeg")
            }
            if (ffmpeg.exists()) {
                ffmpeg.setExecutable(true)
                return ffmpeg.absolutePath
            }
        }

        val jarDir = try {
            File(
                object {}.javaClass.protectionDomain?.codeSource?.location?.toURI()
                    ?: return "ffmpeg"
            ).parentFile
        } catch (e: Exception) { null }

        if (jarDir != null) {
            val candidatos = listOf(
                File(jarDir, "../../app/ffmpeg/windows/ffmpeg.exe"),
                File(jarDir, "../ffmpeg/windows/ffmpeg.exe"),
                File(jarDir, "ffmpeg/windows/ffmpeg.exe"),
                File(jarDir, "../../app/ffmpeg/macos/ffmpeg"),
                File(jarDir, "../ffmpeg/macos/ffmpeg"),
                File(jarDir, "ffmpeg/macos/ffmpeg"),
                File(jarDir, "../../app/ffmpeg/linux/ffmpeg"),
                File(jarDir, "../ffmpeg/linux/ffmpeg"),
                File(jarDir, "ffmpeg/linux/ffmpeg")
            )
            val ffmpeg = candidatos.firstOrNull { it.exists() && it.canonicalFile.exists() }
            if (ffmpeg != null) {
                ffmpeg.setExecutable(true)
                return ffmpeg.absolutePath
            }
        }

        val resourcePath = when {
            os.contains("mac") -> "/ffmpeg/macos/ffmpeg"
            os.contains("win") -> "/ffmpeg/windows/ffmpeg.exe"
            else -> "/ffmpeg/linux/ffmpeg"
        }

        val stream = object {}.javaClass.getResourceAsStream(resourcePath)
        if (stream != null) {
            val ext = if (os.contains("win")) ".exe" else ""
            val tempFile = File(System.getProperty("java.io.tmpdir"), "ffmpeg_cafeteria$ext")
            if (!tempFile.exists()) tempFile.outputStream().use { out -> stream.copyTo(out) }
            tempFile.setExecutable(true)
            return tempFile.absolutePath
        }

        return "ffmpeg"
    }

    private fun detectWindowsCameraName(ffmpeg: String): String? = try {
        val proc = ProcessBuilder(ffmpeg, "-f", "dshow", "-list_devices", "true", "-i", "")
            .redirectErrorStream(true).start()
        val output = proc.inputStream.bufferedReader().readText()
        proc.waitFor()
        Regex(""""([^"]+)" \(video\)""").findAll(output).toList()
            .getOrNull(cameraIndex)?.groupValues?.get(1)
    } catch (e: Exception) { null }

    private fun detectRealCamerasMac(): List<Int> = try {
        val ffmpeg = getFfmpegPath()
        val proc = ProcessBuilder(ffmpeg, "-f", "avfoundation", "-list_devices", "true", "-i", "")
            .redirectErrorStream(true).start()
        val output = proc.inputStream.bufferedReader().readText()
        proc.waitFor()
        val cameras = mutableListOf<Int>()
        var index = 0
        var inVideoSection = true
        output.lines().forEach { line ->
            if (line.contains("AVFoundation video devices")) inVideoSection = true
            if (line.contains("AVFoundation audio devices")) inVideoSection = false
            if (inVideoSection && line.contains("] [")) {
                val isScreen = line.lowercase().contains("capture screen") ||
                    line.lowercase().contains("screen") || line.lowercase().contains("display")
                if (!isScreen) cameras.add(index)
                index++
            }
        }
        cameras
    } catch (e: Exception) { listOf(0) }

    actual fun startCamera() {
        val prevProcess = process
        streaming = false
        process = null
        lastFrameBytes.set(null)

        scope.launch {
            delay(100)
            prevProcess?.destroy()
            try {
                val ffmpeg = getFfmpegPath()
                val os = System.getProperty("os.name").lowercase()
                if (os.contains("mac") && availableCameras.isEmpty()) availableCameras = detectRealCamerasMac()
                val realIndex = if (os.contains("mac") && availableCameras.isNotEmpty()) {
                    availableCameras.getOrElse(cameraIndex) { availableCameras.first() }
                } else cameraIndex
                val winCameraName = if (os.contains("win")) detectWindowsCameraName(ffmpeg) else null

                val cmd = when {
                    os.contains("mac") -> listOf(
                        ffmpeg, "-f", "avfoundation", "-framerate", "30", "-video_size", "640x480",
                        "-i", "$realIndex", "-vf", "hflip", "-f", "image2pipe", "-vcodec", "mjpeg",
                        "-q:v", "2", "-huffman", "optimal", "pipe:1"
                    )
                    os.contains("win") -> {
                        val deviceInput = if (winCameraName != null) "video=$winCameraName" else "video=$realIndex"
                        listOf(
                            ffmpeg, "-f", "dshow", "-framerate", "30", "-video_size", "640x480",
                            "-i", deviceInput, "-vf", "hflip", "-f", "image2pipe", "-vcodec", "mjpeg",
                            "-q:v", "2", "-huffman", "optimal", "pipe:1"
                        )
                    }
                    else -> listOf(
                        ffmpeg, "-f", "v4l2", "-framerate", "30", "-video_size", "640x480",
                        "-i", "/dev/video$cameraIndex", "-vf", "hflip", "-f", "image2pipe",
                        "-vcodec", "mjpeg", "-q:v", "2", "-huffman", "optimal", "pipe:1"
                    )
                }

                val proc = ProcessBuilder(cmd).redirectErrorStream(false).start()
                process = proc
                streaming = true
                scope.launch { runCatching { proc.errorStream.bufferedReader().forEachLine { } } }

                val inputStream = proc.inputStream.buffered(1024 * 1024)
                val frameBuffer = ByteArrayOutputStream(131072)

                while (streaming && proc.isAlive) {
                    val byte1 = runCatching { inputStream.read() }.getOrElse { break }
                    val byte2 = runCatching { inputStream.read() }.getOrElse { break }
                    if (byte1 == -1 || byte2 == -1) break

                    if (byte1 == 0xFF && byte2 == 0xD8) {
                        frameBuffer.reset()
                        frameBuffer.write(byte1)
                        frameBuffer.write(byte2)
                        var prevByte = -1
                        var currByte = runCatching { inputStream.read() }.getOrElse { break }
                        while (currByte != -1) {
                            frameBuffer.write(currByte)
                            if (prevByte == 0xFF && currByte == 0xD9) break
                            prevByte = currByte
                            currByte = runCatching { inputStream.read() }.getOrElse { -1 }
                        }

                        val jpegBytes = frameBuffer.toByteArray()
                        if (jpegBytes.size > 100) {
                            lastFrameBytes.set(jpegBytes.copyOf())
                            runCatching {
                                frameChannel.trySend(Image.makeFromEncoded(jpegBytes).toComposeImageBitmap())
                            }
                            if (captureMode != CameraCaptureMode.Normal && ++frameCounter % 10 == 0 && analyzing.compareAndSet(false, true)) {
                                val analysisBytes = jpegBytes.copyOf()
                                scope.launch {
                                    try { analyzeGuidedFrame(analysisBytes) } finally { analyzing.set(false) }
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                if (streaming) e.printStackTrace()
            }
        }
    }

    actual fun switchCamera() {
        if (availableCameras.size <= 1) return
        cameraIndex = if (cameraIndex == 0) 1 else 0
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
    }

    actual fun takePhoto(onResult: (ByteArray) -> Unit) {
        scope.launch {
            val bytes = lastFrameBytes.get() ?: return@launch
            val result = if (captureMode == CameraCaptureMode.Normal) bytes else cropGuided(bytes) ?: return@launch
            withContext(Dispatchers.Main) { onResult(result) }
        }
    }

    private fun analyzeGuidedFrame(bytes: ByteArray) {
        val image = runCatching { ImageIO.read(ByteArrayInputStream(bytes)) }.getOrNull() ?: return
        val rect = sourceGuideRect(image.width, image.height) ?: return
        val ready = when (captureMode) {
            CameraCaptureMode.Normal -> true
            CameraCaptureMode.Rostro -> detectFaceSignal(image.getSubimage(rect.x, rect.y, rect.width, rect.height))
            CameraCaptureMode.Carnet -> detectDocumentSignal(image, rect)
        }
        publishDetection(ready)
    }

    private fun publishDetection(value: Boolean) {
        if (lastDetection == value) return
        lastDetection = value
        scope.launch(Dispatchers.Main) { detectionCallback(value) }
    }

    private fun cropGuided(bytes: ByteArray): ByteArray? {
        val image = ImageIO.read(ByteArrayInputStream(bytes)) ?: return null
        val rect = sourceGuideRect(image.width, image.height) ?: return null
        val cropped = image.getSubimage(rect.x, rect.y, rect.width, rect.height)
        val output = ByteArrayOutputStream()
        ImageIO.write(cropped, "jpg", output)
        return output.toByteArray()
    }

    private fun sourceGuideRect(imageWidth: Int, imageHeight: Int): Rectangle? {
        val g = guide ?: return null
        val vw = previewWidth.takeIf { it > 0 } ?: imageWidth
        val vh = previewHeight.takeIf { it > 0 } ?: imageHeight
        val scale = max(vw.toDouble() / imageWidth, vh.toDouble() / imageHeight)
        val displayedWidth = imageWidth * scale
        val displayedHeight = imageHeight * scale
        val offsetX = (displayedWidth - vw) / 2.0
        val offsetY = (displayedHeight - vh) / 2.0

        val left = ((g.left * vw + offsetX) / scale).roundToInt().coerceIn(0, imageWidth - 1)
        val top = ((g.top * vh + offsetY) / scale).roundToInt().coerceIn(0, imageHeight - 1)
        val right = ((g.right * vw + offsetX) / scale).roundToInt().coerceIn(left + 1, imageWidth)
        val bottom = ((g.bottom * vh + offsetY) / scale).roundToInt().coerceIn(top + 1, imageHeight)
        return Rectangle(left, top, right - left, bottom - top)
    }

    private fun detectDocumentSignal(image: BufferedImage, rect: Rectangle): Boolean {
        val offset = max(2, min(image.width, image.height) / 180)
        val stepX = max(1, rect.width / 24)
        val stepY = max(1, rect.height / 16)

        fun lum(x: Int, y: Int): Int {
            val rgb = image.getRGB(x.coerceIn(0, image.width - 1), y.coerceIn(0, image.height - 1))
            val r = rgb shr 16 and 0xFF
            val g = rgb shr 8 and 0xFF
            val b = rgb and 0xFF
            return (r * 299 + g * 587 + b * 114) / 1000
        }
        fun vertical(x: Int): Double {
            var total = 0.0; var count = 0; var y = rect.y
            while (y < rect.y + rect.height) {
                total += abs(lum(x - offset, y) - lum(x + offset, y)); count++; y += stepY
            }
            return if (count == 0) 0.0 else total / count
        }
        fun horizontal(y: Int): Double {
            var total = 0.0; var count = 0; var x = rect.x
            while (x < rect.x + rect.width) {
                total += abs(lum(x, y - offset) - lum(x, y + offset)); count++; x += stepX
            }
            return if (count == 0) 0.0 else total / count
        }

        val left = rect.x.coerceAtLeast(offset)
        val right = (rect.x + rect.width - 1).coerceAtMost(image.width - 1 - offset)
        val top = rect.y.coerceAtLeast(offset)
        val bottom = (rect.y + rect.height - 1).coerceAtMost(image.height - 1 - offset)
        val edges = listOf(vertical(left), vertical(right), horizontal(top), horizontal(bottom))
        return edges.count { it >= 18.0 } >= 3 && edges.average() >= 20.0
    }

    private fun detectFaceSignal(face: BufferedImage): Boolean {
        if (face.width < 40 || face.height < 50) return false
        val step = max(2, min(face.width, face.height) / 55)
        var textured = 0
        var samples = 0
        var symmetryTotal = 0.0
        var symmetrySamples = 0

        fun lum(rgb: Int): Int {
            val r = rgb shr 16 and 0xFF
            val g = rgb shr 8 and 0xFF
            val b = rgb and 0xFF
            return (r * 299 + g * 587 + b * 114) / 1000
        }

        var y = step
        while (y < face.height - step) {
            var x = step
            while (x < face.width - step) {
                val c = lum(face.getRGB(x, y))
                val dx = abs(c - lum(face.getRGB(x + step, y)))
                val dy = abs(c - lum(face.getRGB(x, y + step)))
                if (dx + dy > 28) textured++
                samples++
                x += step
            }
            y += step
        }

        y = face.height / 5
        while (y < face.height * 4 / 5) {
            var x = face.width / 8
            while (x < face.width / 2) {
                val mirrorX = face.width - 1 - x
                symmetryTotal += abs(lum(face.getRGB(x, y)) - lum(face.getRGB(mirrorX, y)))
                symmetrySamples++
                x += step
            }
            y += step
        }

        val textureRatio = if (samples == 0) 0.0 else textured.toDouble() / samples
        val symmetry = if (symmetrySamples == 0) 255.0 else symmetryTotal / symmetrySamples
        return textureRatio in .10..0.72 && symmetry < 52.0
    }

    fun getFrameChannel(): Channel<ImageBitmap> = frameChannel

    fun stopCamera() {
        streaming = false
        process?.destroy()
        process = null
        lastFrameBytes.set(null)
        publishDetection(false)
    }
}

@Composable
actual fun CameraPreview(
    modifier: Modifier,
    onControllerReady: (CameraController) -> Unit
) {
    val controller = remember { CameraController() }
    var imageBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(Unit) {
        onControllerReady(controller)
        controller.startCamera()
        for (frame in controller.getFrameChannel()) imageBitmap = frame
    }

    DisposableEffect(Unit) {
        onDispose { controller.stopCamera() }
    }

    Box(modifier = modifier.onSizeChanged { controller.updatePreviewSize(it.width, it.height) }) {
        val bitmap = imageBitmap
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Iniciando cámara...")
            }
        }
    }
}