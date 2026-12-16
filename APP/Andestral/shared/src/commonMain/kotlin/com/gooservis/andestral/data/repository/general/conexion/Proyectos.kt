package com.gooservis.andestral.data.repository.general.conexion

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
data class ProyectoDto(
    val proyectoId: Int = 0,
    val nombre: String = "",
    val objetivo: String = "",
    val fechaInicio: String? = null,
    val fechaEntrega: String? = null,
    val estacionId: Int? = null,
    val revisionObligatoria: Boolean = false,
    val autonomo: Boolean = true,
    val integrantes: List<Int> = emptyList()
)

fun ProyectoDto.cuerpo(): JsonObject = buildJsonObject {
    if (proyectoId > 0) put("proyectoId", proyectoId)
    put("nombre", nombre)
    put("objetivo", objetivo)
    fechaInicio?.let { put("fechaInicio", it) }
    fechaEntrega?.let { put("fechaEntrega", it) }
    estacionId?.let { put("estacionId", it) }
    put("revisionObligatoria", revisionObligatoria)
    put("autonomo", autonomo)
    put("integrantes", JsonArray(integrantes.map { JsonPrimitive(it) }))
}
