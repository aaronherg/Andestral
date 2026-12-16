package com.gooservis.andestral.shared

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

actual fun crearOido(): Oido = object : Oido {
    override fun escuchar(): Flow<Dicho> = flowOf(Dicho("Las llamadas por voz están disponibles en Android y en escritorio.", aviso = true))
}

actual fun crearAltavoz(): Altavoz = object : Altavoz {
    override suspend fun reproducir(mp3: ByteArray) {}
    override fun detener() {}
}
