package com.gooservis.andestral.data.repository.customer.voz

import kotlinx.coroutines.flow.Flow

data class TurnoVoz(val delAgente: Boolean, val texto: String)

class Trozo(val texto: String = "", val audio: ByteArray = ByteArray(0), val error: String = "")

interface VozRepository {
    fun conversar(miembroId: Int, texto: String, historial: List<TurnoVoz>): Flow<Trozo>
}
