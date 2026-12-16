package com.gooservis.andestral.data.repository.customer.llamadas

import kotlinx.serialization.json.JsonObject
import com.gooservis.andestral.data.repository.general.conexion.Conexion
import com.gooservis.andestral.data.repository.general.conexion.cuandoTexto
import io.ktor.http.HttpMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class LlamadaDto(
    val llamadaId: Int = 0,
    val miembroId: Int = 0,
    val motivo: String = "",
    val tipo: String = "Saliente",
    val segundos: Int = 0,
    val resumen: String = "",
    val fechaCreacion: String = ""
)

@Serializable
private data class EntranteDto(val miembroId: Int = 0, val motivo: String = "")

private const val LLAMADAS = "/api/comunicaciones/llamadas"
private const val MODULO = "comunicaciones"

class LlamadaRepositoryImpl(private val conexion: Conexion) : LlamadaRepository {
    private val _llamadas = MutableStateFlow<List<Llamada>>(emptyList())
    override val llamadas = _llamadas.asStateFlow()

    init {
        conexion.observar(setOf(MODULO), ::refrescar) { _llamadas.value = emptyList() }
    }

    private suspend fun refrescar() {
        conexion.lista<LlamadaDto>("$LLAMADAS/getAll")?.let { lista ->
            _llamadas.value = lista.sortedByDescending { it.llamadaId }.map {
                Llamada(
                    it.llamadaId,
                    it.miembroId,
                    it.motivo,
                    cuandoTexto(it.fechaCreacion),
                    if (it.segundos == 0) "—" else "${it.segundos / 60} min ${it.segundos % 60} s",
                    TipoLlamada.entries.firstOrNull { tipo -> tipo.name == it.tipo } ?: TipoLlamada.Saliente,
                    it.resumen
                )
            }
        }
    }

    override suspend fun entrante(): Int =
        conexion.uno<EntranteDto>("$LLAMADAS/entrante")?.miembroId ?: 0

    override fun atender() {
        conexion.enviar(HttpMethod.Post, "$LLAMADAS/atender", JsonObject(emptyMap()), MODULO)
    }

    override fun registrar(llamada: Llamada) {
        val numeros = llamada.duracion.split(" ").mapNotNull { it.toIntOrNull() }
        conexion.enviar(HttpMethod.Post, "$LLAMADAS/add", buildJsonObject {
            put("miembroId", llamada.miembroId)
            put("motivo", llamada.motivo)
            put("tipo", llamada.tipo.name)
            put("segundos", if (numeros.size == 2) numeros[0] * 60 + numeros[1] else 0)
            put("resumen", llamada.resumen)
        }, MODULO)
    }
}
