package com.gooservis.andestral.shared

import java.io.ByteArrayInputStream
import java.io.File
import java.net.URI
import java.util.zip.ZipInputStream
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.SourceDataLine
import javazoom.jl.decoder.Bitstream
import javazoom.jl.decoder.Decoder
import javazoom.jl.decoder.SampleBuffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.vosk.LibVosk
import org.vosk.LogLevel
import org.vosk.Model
import org.vosk.Recognizer
import kotlin.concurrent.thread
import kotlin.math.sqrt
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource
import kotlin.coroutines.resume

private val PAUSA = 650.milliseconds
private const val NOMBRE_MODELO = "vosk-model-small-es-0.42"

private object ModeloVoz {
    private var modelo: Model? = null

    fun carpeta() = File(System.getProperty("user.home"), ".andestral/voz/$NOMBRE_MODELO")

    @Synchronized
    fun obtener(): Model = modelo ?: run {
        LibVosk.setLogLevel(LogLevel.WARNINGS)
        if (!File(carpeta(), "am").isDirectory) descargar()
        Model(carpeta().absolutePath).also { modelo = it }
    }

    private fun descargar() {
        val destino = carpeta().parentFile.apply { mkdirs() }
        val temporal = File(destino, "descarga").apply { deleteRecursively(); mkdirs() }
        ZipInputStream(URI("https://alphacephei.com/vosk/models/$NOMBRE_MODELO.zip").toURL().openStream()).use { zip ->
            while (true) {
                val entrada = zip.nextEntry ?: break
                val archivo = File(temporal, entrada.name)
                require(archivo.canonicalPath.startsWith(temporal.canonicalPath))
                if (entrada.isDirectory) archivo.mkdirs()
                else {
                    archivo.parentFile.mkdirs()
                    archivo.outputStream().use { zip.copyTo(it) }
                }
            }
        }
        check(File(temporal, NOMBRE_MODELO).renameTo(carpeta())) { "No fue posible instalar el reconocimiento de voz." }
        temporal.deleteRecursively()
    }
}

private fun campo(json: String, nombre: String) =
    Json.parseToJsonElement(json).jsonObject[nombre]?.jsonPrimitive?.content.orEmpty()

private class DetectorDeVoz {
    private var eco = 0.0
    private var muestras = 0
    private var seguidas = 0
    private var silencios = 0
    private var avisado = false

    fun hablaEncima(trozo: ByteArray, leidos: Int, sonando: Boolean): Boolean {
        var suma = 0.0
        var i = 0
        while (i + 1 < leidos) {
            val valor = ((trozo[i + 1].toInt() shl 8) or (trozo[i].toInt() and 0xFF)).toDouble()
            suma += valor * valor
            i += 2
        }
        val nivel = sqrt(suma / (leidos / 2))
        if (!sonando) {
            silencios++
            seguidas = 0
            if (silencios > 12) {
                eco = 0.0
                muestras = 0
                avisado = false
            }
            return false
        }
        silencios = 0
        muestras++
        val alto = muestras > 6 && nivel > maxOf(eco * 1.9, 900.0)
        if (alto) seguidas++ else {
            seguidas = 0
            eco = maxOf(nivel, eco * 0.96)
        }
        if (seguidas < 3 || avisado) return false
        avisado = true
        return true
    }
}

actual fun crearOido(): Oido = object : Oido {
    override fun escuchar(): Flow<Dicho> = flow {
        if (!ModeloVoz.carpeta().isDirectory) emit(Dicho("Descargando el reconocimiento de voz (39 MB), solo la primera vez…", aviso = true))
        val modelo = ModeloVoz.obtener()
        val formato = AudioFormat(16000f, 16, 1, true, false)
        val linea = AudioSystem.getTargetDataLine(formato)
        linea.open(formato, 6400)
        linea.start()
        emit(Dicho("", aviso = true))
        try {
            Recognizer(modelo, 16000f).use { oyente ->
                val trozo = ByteArray(3200)
                var anterior = ""
                var cambio = TimeSource.Monotonic.markNow()
                val detector = DetectorDeVoz()
                while (currentCoroutineContext().isActive) {
                    val leidos = linea.read(trozo, 0, trozo.size)
                    if (leidos <= 0) continue
                    if (detector.hablaEncima(trozo, leidos, Salida.sonando)) {
                        oyente.reset()
                        anterior = ""
                        emit(Dicho("", voz = true))
                    }
                    if (oyente.acceptWaveForm(trozo, leidos)) {
                        val texto = campo(oyente.result, "text")
                        anterior = ""
                        if (texto.isNotBlank()) emit(Dicho(texto, final = true))
                    } else {
                        val parcial = campo(oyente.partialResult, "partial")
                        if (parcial.isNotBlank() && parcial != anterior) {
                            anterior = parcial
                            cambio = TimeSource.Monotonic.markNow()
                            emit(Dicho(parcial))
                        } else if (parcial.isNotBlank() && cambio.elapsedNow() > PAUSA) {
                            oyente.reset()
                            anterior = ""
                            emit(Dicho(parcial, final = true))
                        }
                    }
                }
            }
        } finally {
            linea.stop()
            linea.close()
        }
    }.flowOn(Dispatchers.IO)
}

private object Salida {
    private var linea: SourceDataLine? = null
    private var formatoActual: AudioFormat? = null

    @Volatile
    var sonando = false

    @Synchronized
    fun abrir(formato: AudioFormat): SourceDataLine {
        linea?.takeIf { it.isOpen && formato.matches(formatoActual) }?.let { return it }
        linea?.close()
        return AudioSystem.getSourceDataLine(formato).also {
            it.open(formato, formato.frameSize * formato.sampleRate.toInt() / 4)
            it.start()
            val silencio = ByteArray(formato.frameSize * formato.sampleRate.toInt() / 8)
            it.write(silencio, 0, silencio.size)
            linea = it
            formatoActual = formato
        }
    }

    fun vaciar() {
        linea?.flush()
    }
}

actual fun crearAltavoz(): Altavoz = object : Altavoz {
    @Volatile
    private var turno = 0

    override suspend fun reproducir(mp3: ByteArray) = suspendCancellableCoroutine { continuacion ->
        val mio = turno
        val activo = { continuacion.isActive && mio == turno }
        continuacion.invokeOnCancellation { Salida.vaciar() }
        thread(isDaemon = true) {
            Salida.sonando = true
            runCatching { sonar(mp3, activo) }
            Salida.sonando = false
            if (continuacion.isActive) continuacion.resume(Unit)
        }
        Unit
    }

    private fun sonar(mp3: ByteArray, activo: () -> Boolean) {
        val flujo = Bitstream(ByteArrayInputStream(mp3))
        val decodificador = Decoder()
        var linea: SourceDataLine? = null
        try {
            while (activo()) {
                val cabecera = flujo.readFrame() ?: break
                val bufer = decodificador.decodeFrame(cabecera, flujo) as SampleBuffer
                val muestras = bufer.bufferLength
                val bytes = ByteArray(muestras * 2)
                for (i in 0 until muestras) {
                    val valor = bufer.buffer[i].toInt()
                    bytes[i * 2] = valor.toByte()
                    bytes[i * 2 + 1] = (valor shr 8).toByte()
                }
                val salida = linea ?: Salida.abrir(AudioFormat(bufer.sampleFrequency.toFloat(), 16, bufer.channelCount, true, false)).also { linea = it }
                salida.write(bytes, 0, bytes.size)
                flujo.closeFrame()
            }
            if (activo()) linea?.drain()
        } finally {
            flujo.close()
        }
    }

    override fun detener() {
        turno++
        Salida.vaciar()
    }
}
