package com.gooservis.andestral.shared

import kotlinx.coroutines.flow.Flow

data class Dicho(val texto: String, val final: Boolean = false, val aviso: Boolean = false, val voz: Boolean = false)

interface Oido {
    fun escuchar(): Flow<Dicho>
}

interface Altavoz {
    suspend fun reproducir(mp3: ByteArray)
    fun detener()
}

expect fun crearOido(): Oido

expect fun crearAltavoz(): Altavoz
