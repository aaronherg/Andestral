package com.gooservis.andestral.librery

import com.gooservis.andestral.data.repository.customer.voz.TurnoVoz
import com.gooservis.andestral.data.repository.customer.voz.VozRepository
import com.gooservis.andestral.shared.crearAltavoz
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

enum class Reaccion { Escuchar, Interrumpe, Ignorar }

private val LLAMADAS = setOf("oye", "espera", "esperen", "momento", "para", "paren", "alto", "perdon", "callate", "callense", "silencio", "escucha", "escuchen", "disculpa")
private val COLA = 900.milliseconds

class Conversador(private val voz: VozRepository) {
    private val altavoz = crearAltavoz()
    private var dichoPorAgente = emptyList<String>()
    private var activos = 0
    private var ultimoSonido: TimeMark? = null
    private var contaminado = false

    suspend fun hablar(
        miembroId: Int,
        texto: String,
        historial: List<TurnoVoz>,
        conSonido: () -> Boolean,
        frase: (String) -> Unit
    ): String = coroutineScope {
        val audios = Channel<ByteArray>(Channel.UNLIMITED)
        val sonido = launch {
            for (audio in audios) {
                if (!conSonido()) continue
                activos++
                try {
                    altavoz.reproducir(audio)
                } finally {
                    activos--
                    ultimoSonido = TimeSource.Monotonic.markNow()
                }
            }
        }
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

    fun callar() {
        altavoz.detener()
        ultimoSonido = null
    }

    fun oido(texto: String, final: Boolean, nombres: List<String>): Reaccion {
        val suena = activos > 0 || ultimoSonido?.let { it.elapsedNow() < COLA } == true
        if (suena) {
            val claves = LLAMADAS + nombres.flatMap { palabras(it).take(1) }
            if (palabras(texto).any { it in claves && it !in dichoPorAgente }) {
                contaminado = false
                return Reaccion.Interrumpe
            }
            contaminado = !final
            return Reaccion.Ignorar
        }
        if (contaminado) {
            if (final) contaminado = false
            return Reaccion.Ignorar
        }
        return if (esEco(texto)) Reaccion.Ignorar else Reaccion.Escuchar
    }

    fun interrumpidoPorVoz(): Boolean {
        if (activos == 0) return false
        callar()
        contaminado = false
        return true
    }

    fun esEco(texto: String): Boolean {
        val oidas = palabras(texto)
        if (oidas.isEmpty()) return true
        return oidas.count { it in dichoPorAgente } >= oidas.size * 0.6 && dichoPorAgente.isNotEmpty()
    }

    fun olvidar() {
        dichoPorAgente = emptyList()
    }

    private fun palabras(texto: String) = texto.lowercase()
        .replace('á', 'a').replace('é', 'e').replace('í', 'i').replace('ó', 'o').replace('ú', 'u')
        .split(Regex("[^a-z0-9ñ]+")).filter { it.isNotBlank() }
}
