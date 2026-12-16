package com.gooservis.andestral.shared

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.io.File
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.koin.core.context.GlobalContext

private fun contexto() = GlobalContext.get().get<Context>().applicationContext

actual fun crearOido(): Oido = object : Oido {
    override fun escuchar(): Flow<Dicho> = callbackFlow {
        val app = contexto()
        if (app.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            trySend(Dicho("Da permiso de micrófono a Andestral en los ajustes del teléfono.", aviso = true))
            awaitClose()
            return@callbackFlow
        }
        if (!SpeechRecognizer.isRecognitionAvailable(app)) {
            trySend(Dicho("Este teléfono no tiene reconocimiento de voz.", aviso = true))
            awaitClose()
            return@callbackFlow
        }
        val oyente = SpeechRecognizer.createSpeechRecognizer(app)
        val pedido = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-US")
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)

        fun texto(datos: Bundle?) = datos?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()

        oyente.setRecognitionListener(object : RecognitionListener {
            override fun onPartialResults(parciales: Bundle?) {
                texto(parciales).takeIf { it.isNotBlank() }?.let { trySend(Dicho(it)) }
            }

            override fun onResults(resultados: Bundle?) {
                texto(resultados).takeIf { it.isNotBlank() }?.let { trySend(Dicho(it, final = true)) }
                oyente.startListening(pedido)
            }

            override fun onError(error: Int) {
                launch {
                    delay(300)
                    oyente.cancel()
                    oyente.startListening(pedido)
                }
            }

            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        oyente.startListening(pedido)
        awaitClose { oyente.destroy() }
    }.flowOn(Dispatchers.Main)
}

actual fun crearAltavoz(): Altavoz = object : Altavoz {
    private var actual: MediaPlayer? = null

    override suspend fun reproducir(mp3: ByteArray) {
        val archivo = File.createTempFile("voz", ".mp3", contexto().cacheDir)
        try {
            archivo.writeBytes(mp3)
            suspendCancellableCoroutine { continuacion ->
                val reproductor = MediaPlayer()
                actual = reproductor
                continuacion.invokeOnCancellation { soltar(reproductor) }
                reproductor.setDataSource(archivo.path)
                reproductor.setOnCompletionListener {
                    soltar(reproductor)
                    if (continuacion.isActive) continuacion.resume(Unit)
                }
                reproductor.setOnErrorListener { _, _, _ ->
                    soltar(reproductor)
                    if (continuacion.isActive) continuacion.resume(Unit)
                    true
                }
                reproductor.prepare()
                reproductor.start()
            }
        } finally {
            archivo.delete()
        }
    }

    private fun soltar(reproductor: MediaPlayer) {
        if (actual === reproductor) actual = null
        runCatching { reproductor.release() }
    }

    override fun detener() {
        actual?.let(::soltar)
    }
}
