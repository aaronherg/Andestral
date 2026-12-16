package com.gooservis.andestral.data.repository.customer.voz

import kotlinx.coroutines.flow.Flow

data class TurnoVoz(val delAgente: Boolean, val texto: String)

class Trozo(val texto: String = "", val audio: ByteArray = ByteArray(0), val error: String = "")

data class VozDisponible(val id: String = "", val nombre: String = "", val genero: String = "", val acento: String = "")

interface VozRepository {
    suspend fun voces(): List<VozDisponible>
    suspend fun muestra(voz: String, texto: String): ByteArray
    fun conversar(miembroId: Int, texto: String, historial: List<TurnoVoz>): Flow<Trozo>
}
