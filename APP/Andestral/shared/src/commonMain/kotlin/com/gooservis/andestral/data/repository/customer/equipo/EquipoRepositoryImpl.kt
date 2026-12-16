package com.gooservis.andestral.data.repository.customer.equipo

import com.gooservis.andestral.data.repository.general.conexion.Conexion
import io.ktor.http.HttpMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class MiembroDto(
    val miembroId: Int = 0,
    val nombre: String = "",
    val agente: Boolean = true,
    val rolId: Int = 0,
    val especialidad: String = "",
    val motorCodigo: String = "",
    val modelo: String = "",
    val modo: String = "",
    val esfuerzo: String = "",
    val instrucciones: String = "",
    val busquedaWeb: Boolean = false,
    val limiteTarea: Double? = null,
    val palabra: String = "Libre",
    val conectado: Boolean = true,
    val voz: String = ""
)

@Serializable
private data class RolDto(
    val rolId: Int = 0,
    val nombre: String = "",
    val descripcion: String = "",
    val acciones: Map<String, String> = emptyMap()
)

@Serializable
private data class ReglaDto(
    val reglaId: Int = 0,
    val titulo: String = "",
    val detalle: String = "",
    val activa: Boolean = true
)

@Serializable
private data class OcupacionDto(
    val titulo: String = "",
    val estadoTarea: String = "",
    val responsables: List<Int> = emptyList()
)

private const val MIEMBROS = "/api/equipo/miembros"
private const val ROLES = "/api/equipo/roles"
private const val REGLAS = "/api/equipo/reglas"
private const val MODULO = "equipo"

class EquipoRepositoryImpl(private val conexion: Conexion) : EquipoRepository {
    private val _miembros = MutableStateFlow<List<Miembro>>(emptyList())
    private val _roles = MutableStateFlow<List<Rol>>(emptyList())
    private val _reglas = MutableStateFlow<List<Regla>>(emptyList())
    override val miembros = _miembros.asStateFlow()
    override val roles = _roles.asStateFlow()
    override val reglas = _reglas.asStateFlow()

    init {
        conexion.observar(setOf(MODULO, "proyectos"), ::refrescar) {
            _miembros.value = emptyList()
            _roles.value = emptyList()
            _reglas.value = emptyList()
        }
    }

    private suspend fun refrescar() {
        conexion.lista<RolDto>("$ROLES/getAll")?.let { lista ->
            _roles.value = lista.sortedBy { it.rolId }.map { dto ->
                Rol(dto.rolId, dto.nombre, dto.descripcion, dto.acciones.mapValues { entrada -> Nivel.entries.firstOrNull { it.name == entrada.value } ?: Nivel.No })
            }
        }
        val tareas = conexion.lista<OcupacionDto>("/api/proyectos/tareas/getAll").orEmpty().filter { it.estadoTarea != "Hecha" }
        conexion.lista<MiembroDto>("$MIEMBROS/getAll")?.let { lista ->
            _miembros.value = lista.sortedBy { it.miembroId }.map { dto ->
                Miembro(
                    id = dto.miembroId,
                    nombre = dto.nombre,
                    agente = dto.agente,
                    rolId = dto.rolId,
                    motor = dto.modelo,
                    especialidad = dto.especialidad,
                    tareas = tareas.filter { dto.miembroId in it.responsables }.map { it.titulo },
                    palabra = EstadoPalabra.entries.firstOrNull { it.name == dto.palabra } ?: EstadoPalabra.Libre,
                    conectado = dto.conectado,
                    motorId = dto.motorCodigo,
                    modo = dto.modo,
                    esfuerzo = dto.esfuerzo,
                    instrucciones = dto.instrucciones,
                    busquedaWeb = dto.busquedaWeb,
                    limiteTarea = dto.limiteTarea?.let { if (it == it.toLong().toDouble()) it.toLong().toString() else it.toString() }.orEmpty(),
                    voz = dto.voz
                )
            }
        }
        conexion.lista<ReglaDto>("$REGLAS/getAll")?.let { lista ->
            _reglas.value = lista.sortedBy { it.reglaId }.map { Regla(it.reglaId, it.titulo, it.detalle, it.activa) }
        }
    }

    private fun guardar(base: String, campoId: String, id: Int, cuerpo: JsonObject) {
        if (id > 0) conexion.enviar(HttpMethod.Put, "$base/update", JsonObject(cuerpo + (campoId to JsonPrimitive(id))), MODULO)
        else conexion.enviar(HttpMethod.Post, "$base/add", cuerpo, MODULO)
    }

    override fun guardarMiembro(miembro: Miembro) {
        _miembros.update { lista -> lista.map { if (it.id == miembro.id) miembro else it } }
        guardar(MIEMBROS, "miembroId", miembro.id, buildJsonObject {
            put("nombre", miembro.nombre)
            put("agente", miembro.agente)
            put("rolId", miembro.rolId)
            put("especialidad", miembro.especialidad)
            put("motorCodigo", miembro.motorId)
            put("modelo", miembro.motor)
            put("modo", miembro.modo)
            put("esfuerzo", miembro.esfuerzo)
            put("instrucciones", miembro.instrucciones)
            put("busquedaWeb", miembro.busquedaWeb)
            miembro.limiteTarea.replace(",", ".").toDoubleOrNull()?.let { put("limiteTarea", it) }
            put("palabra", miembro.palabra.name)
            put("conectado", miembro.conectado)
            put("voz", miembro.voz)
        })
    }

    override fun eliminarMiembro(id: Int) {
        _miembros.update { lista -> lista.filterNot { it.id == id } }
        conexion.enviar(HttpMethod.Delete, "$MIEMBROS/delete", buildJsonObject { put("miembroId", id) }, MODULO)
    }

    override fun guardarRol(rol: Rol) {
        _roles.update { lista -> lista.map { if (it.id == rol.id) rol else it } }
        guardar(ROLES, "rolId", rol.id, buildJsonObject {
            put("nombre", rol.nombre)
            put("descripcion", rol.descripcion)
            put("acciones", JsonObject(rol.acciones.mapValues { JsonPrimitive(it.value.name) }))
        })
    }

    override fun guardarRegla(regla: Regla) {
        _reglas.update { lista -> lista.map { if (it.id == regla.id) regla else it } }
        guardar(REGLAS, "reglaId", regla.id, buildJsonObject {
            put("titulo", regla.titulo)
            put("detalle", regla.detalle)
            put("activa", regla.activa)
        })
    }
}
