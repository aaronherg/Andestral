package com.gooservis.andestral.data.repository.customer.autorizaciones

import androidx.compose.foundation.layout.size
import com.gooservis.andestral.librery.estado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AutorizacionRepositoryImpl : AutorizacionRepository {
    private val _autorizaciones = MutableStateFlow(
        listOf(
            Autorizacion(1, 1, "Publicar la versión 1.0.1", "Las pruebas pasaron y el equipo está listo para publicar.", true, "Hace 10 min", listOf("Nova pidió a Atlas", "Atlas escaló al líder")),
            Autorizacion(2, 2, "Cambiar la base de datos", "Se necesita una columna nueva para guardar las reuniones.", false, "Hace 1 h", listOf("Nova pidió a Atlas", "La regla exige aprobación humana")),
            Autorizacion(3, 3, "Usar una fuente nueva", "La letra actual se lee poco en pantallas pequeñas.", false, "Ayer", listOf("Lumen pidió a Atlas"), EstadoAutorizacion.Aprobada)
        )
    )
    private val _bitacora = MutableStateFlow(
        listOf(
            Registro(3, "Atlas", "escaló \"Publicar la versión 1.0.1\"", "Hoy 2:10 p. m."),
            Registro(2, "Nova", "pidió \"Cambiar la base de datos\"", "Hoy 1:15 p. m."),
            Registro(1, "Aaron", "aprobó \"Usar una fuente nueva\"", "Ayer 5:02 p. m.")
        )
    )
    override val autorizaciones = _autorizaciones.asStateFlow()
    override val bitacora = _bitacora.asStateFlow()

    override fun responder(id: Int, aprobar: Boolean, nota: String) {
        val estado = if (aprobar) EstadoAutorizacion.Aprobada else EstadoAutorizacion.Negada
        val pedido = _autorizaciones.value.firstOrNull { it.id == id } ?: return
        _autorizaciones.update { lista -> lista.map { if (it.id == id) it.copy(estado = estado) else it } }
        val detalle = if (nota.isBlank()) "" else " — $nota"
        _bitacora.update { lista -> listOf(Registro(lista.size + 1, "Aaron", "${if (aprobar) "aprobó" else "negó"} \"${pedido.titulo}\"$detalle", "Ahora")) + lista }
    }
}
