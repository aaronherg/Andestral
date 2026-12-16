package com.gooservis.andestral.data.repository.customer.autorizaciones

import com.gooservis.andestral.data.repository.general.conexion.Conexion
import com.gooservis.andestral.data.repository.general.conexion.cuandoTexto
import com.gooservis.andestral.presentation.component.NotificationType
import com.gooservis.andestral.presentation.component.Notificacion
import io.ktor.http.HttpMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class AutorizacionDto(
    val autorizacionId: Int = 0,
    val miembroId: Int = 0,
    val titulo: String = "",
    val motivo: String = "",
    val urgente: Boolean = false,
    val cadena: List<String> = emptyList(),
    val estadoAutorizacion: String = "Pendiente",
    val fechaCreacion: String = ""
)

@Serializable
private data class RegistroDto(val registroId: Int = 0, val quien: String = "", val accion: String = "", val fechaCreacion: String = "")

private const val MODULO = "permisos"

class AutorizacionRepositoryImpl(private val conexion: Conexion) : AutorizacionRepository {
    private val _autorizaciones = MutableStateFlow<List<Autorizacion>>(emptyList())
    private val _bitacora = MutableStateFlow<List<Registro>>(emptyList())
    override val autorizaciones = _autorizaciones.asStateFlow()
    override val bitacora = _bitacora.asStateFlow()
    private var vistos = emptySet<Int>()

    init {
        conexion.observar(setOf(MODULO, "comunicaciones"), ::refrescar) {
            _autorizaciones.value = emptyList()
            _bitacora.value = emptyList()
        }
    }

    private suspend fun refrescar() {
        conexion.lista<AutorizacionDto>("/api/permisos/autorizaciones/getAll")?.let { lista ->
            val nuevos = lista.filter { it.estadoAutorizacion == "Pendiente" && it.autorizacionId !in vistos }
            nuevos.forEach { Notificacion("Te piden permiso", "${it.titulo}. Respóndelo en Permisos.", NotificationType.Advertencia) }
            vistos = vistos + nuevos.map { it.autorizacionId }
            _autorizaciones.value = lista.sortedByDescending { it.autorizacionId }.map {
                Autorizacion(
                    it.autorizacionId,
                    it.miembroId,
                    it.titulo,
                    it.motivo,
                    it.urgente,
                    cuandoTexto(it.fechaCreacion),
                    it.cadena,
                    EstadoAutorizacion.entries.firstOrNull { estado -> estado.name == it.estadoAutorizacion } ?: EstadoAutorizacion.Pendiente
                )
            }
        }
        conexion.lista<RegistroDto>("/api/permisos/registros/getAll")?.let { lista ->
            _bitacora.value = lista.sortedByDescending { it.registroId }.map { Registro(it.registroId, it.quien, it.accion, cuandoTexto(it.fechaCreacion)) }
        }
    }

    override fun responder(id: Int, aprobar: Boolean, nota: String) {
        val estado = if (aprobar) EstadoAutorizacion.Aprobada else EstadoAutorizacion.Negada
        _autorizaciones.update { lista -> lista.map { if (it.id == id) it.copy(estado = estado) else it } }
        conexion.enviar(HttpMethod.Put, "/api/permisos/autorizaciones/responder", buildJsonObject { put("autorizacionId", id); put("aprobar", aprobar); put("nota", nota) }, MODULO)
    }
}
