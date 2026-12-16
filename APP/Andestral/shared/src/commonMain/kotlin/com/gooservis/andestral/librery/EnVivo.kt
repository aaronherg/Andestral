package com.gooservis.andestral.librery

import com.gooservis.andestral.data.repository.general.conexion.Conexion
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.serialization.Serializable

@Serializable
data class LineaViva(val autor: String, val texto: String, val delAgente: Boolean)

@Serializable
data class SesionViva(
    val tipo: String,
    val id: Int,
    val lineas: List<LineaViva> = emptyList(),
    val acuerdos: List<String> = emptyList(),
    val segundos: Int = 0,
    val tema: Int = 0,
    val cuando: Long = 0
)

const val LLAMADA_VIVA = "llamada"
const val REUNION_VIVA = "reunion"

@OptIn(ExperimentalTime::class)
class EnVivo(private val conexion: Conexion) {
    fun guardar(sesion: SesionViva) {
        val texto = conexion.json.encodeToString(SesionViva.serializer(), sesion.copy(cuando = Clock.System.now().toEpochMilliseconds()))
        conexion.cambiar { it.copy(vivo = texto) }
    }

    fun leer(): SesionViva? {
        val texto = conexion.guardado.value?.vivo.orEmpty()
        if (texto.isEmpty()) return null
        val sesion = runCatching { conexion.json.decodeFromString(SesionViva.serializer(), texto) }.getOrNull() ?: return null
        return sesion.takeIf { Clock.System.now().toEpochMilliseconds() - it.cuando < 7_200_000 }
    }

    suspend fun esperar(): SesionViva? {
        conexion.guardado.filterNotNull().first()
        return leer()
    }

    fun borrar() {
        if (conexion.guardado.value?.vivo.orEmpty().isNotEmpty()) conexion.cambiar { it.copy(vivo = "") }
    }
}
