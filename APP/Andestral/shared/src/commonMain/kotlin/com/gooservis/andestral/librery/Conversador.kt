package com.gooservis.andestral.librery

import com.gooservis.andestral.data.repository.customer.voz.TurnoVoz
import com.gooservis.andestral.data.repository.customer.voz.VozRepository
import com.gooservis.andestral.shared.crearAltavoz
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class Conversador(private val voz: VozRepository) {
    private val altavoz = crearAltavoz()
    private var dichoPorAgente = emptyList<String>()

    suspend fun hablar(
        miembroId: Int,
        texto: String,
        historial: List<TurnoVoz>,
        conSonido: () -> Boolean,
        frase: (String) -> Unit
    ): String = coroutineScope {
        val audios = Channel<ByteArray>(Channel.UNLIMITED)
        val sonido = launch { for (audio in audios) if (conSonido()) altavoz.reproducir(audio) }
        var fallo = ""
        try {
            voz.conversar(miembroId, texto, historial).collect { trozo ->
                if (trozo.error.isNotEmpty()) fallo = trozo.error
                else if (trozo.texto.trim().trimEnd('.', '!').uppercase() != "PASO") {
                    dichoPorAgente = (dichoPorAgente + palabras(trozo.texto)).takeLast(120)
                    frase(trozo.texto)
                    if (trozo.audio.isNotEmpty()) audios.send(trozo.audio)
                }
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            fallo = "No fue posible conectar con el servidor."
        }
        audios.close()
        sonido.join()
        fallo
    }

    fun callar() = altavoz.detener()

    fun esEco(texto: String): Boolean {
        val oidas = palabras(texto)
        if (oidas.isEmpty()) return true
        return oidas.count { it in dichoPorAgente } >= oidas.size * 0.6
    }

    fun olvidar() {
        dichoPorAgente = emptyList()
    }

    private fun palabras(texto: String) = texto.lowercase()
        .replace('á', 'a').replace('é', 'e').replace('í', 'i').replace('ó', 'o').replace('ú', 'u')
        .split(Regex("[^a-z0-9ñ]+")).filter { it.isNotBlank() }
}
