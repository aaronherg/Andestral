package com.gooservis.andestral.data.repository.customer.motores

import com.gooservis.andestral.data.repository.general.conexion.Conexion
import io.ktor.http.HttpMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class MotorDto(
    val codigo: String = "",
    val acceso: String = "Equipo",
    val estacionId: Int? = null,
    val pista: String = "",
    val organizacion: String = "",
    val proyectoExterno: String = "",
    val limiteMensual: Double? = null,
    val gastado: Double = 0.0,
    val conectado: Boolean = false,
    val habilitados: List<String> = emptyList(),
    val nombre: String = "",
    val empresa: String = "",
    val programa: String = "",
    val modelos: List<String> = emptyList(),
    val esfuerzos: List<String> = emptyList(),
    val modos: List<List<String>> = emptyList()
)

private const val MOTORES = "/api/motores"
private const val MODULO = "motores"

class MotorRepositoryImpl(private val conexion: Conexion) : MotorRepository {
    private val _motores = MutableStateFlow<List<Motor>>(emptyList())
    override val motores = _motores.asStateFlow()

    init {
        conexion.observar(setOf(MODULO), ::refrescar) { _motores.value = emptyList() }
    }

    private suspend fun refrescar() {
        conexion.lista<MotorDto>("$MOTORES/getAll")?.let { lista ->
            _motores.value = lista.map { dto ->
                Motor(
                    id = dto.codigo,
                    nombre = dto.nombre,
                    empresa = dto.empresa,
                    programa = dto.programa,
                    modelos = dto.modelos,
                    esfuerzos = dto.esfuerzos,
                    modos = dto.modos.map { Opcion(it.getOrElse(0) { "" }, it.getOrElse(1) { "" }) },
                    conectado = dto.conectado,
                    acceso = if (dto.acceso == "API") ACCESO_API else ACCESO_EQUIPO,
                    computadoraId = dto.estacionId ?: 0,
                    habilitados = dto.habilitados.toSet(),
                    pista = dto.pista,
                    organizacion = dto.organizacion,
                    proyecto = dto.proyectoExterno,
                    limiteMensual = dto.limiteMensual?.toLong()?.toString().orEmpty(),
                    gastado = dto.gastado.toInt()
                )
            }
        }
    }

    override fun guardar(motor: Motor, clave: String) {
        conexion.enviar(HttpMethod.Put, "$MOTORES/update", buildJsonObject {
            put("codigo", motor.id)
            put("acceso", if (motor.acceso == ACCESO_API) "API" else "Equipo")
            if (motor.computadoraId > 0) put("estacionId", motor.computadoraId)
            put("clave", clave)
            put("organizacion", motor.organizacion)
            put("proyectoExterno", motor.proyecto)
            motor.limiteMensual.replace(",", ".").toDoubleOrNull()?.let { put("limiteMensual", it) }
            put("habilitados", JsonArray(motor.habilitados.map { JsonPrimitive(it) }))
        }, MODULO)
    }

    override fun desconectar(id: String) {
        conexion.enviar(HttpMethod.Delete, "$MOTORES/delete", buildJsonObject { put("codigo", id) }, MODULO)
    }
}
