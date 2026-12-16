package com.gooservis.andestral.presentation.screens.customer.permisos

import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.autorizaciones.Autorizacion
import com.gooservis.andestral.data.repository.customer.autorizaciones.AutorizacionRepository
import com.gooservis.andestral.data.repository.customer.autorizaciones.Registro
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.equipo.Regla
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.cargaInicial
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

data class CUSPermisosUiState(
    val cargando: Boolean = true,
    val pestana: String = "Pendientes",
    val pedidos: List<Autorizacion> = emptyList(),
    val reglas: List<Regla> = emptyList(),
    val bitacora: List<Registro> = emptyList(),
    val miembros: List<Miembro> = emptyList(),
    val filtro: Filtro = Filtro()
)

class CUSPermisosViewModel(
    private val autorizacionRepository: AutorizacionRepository,
    private val equipoRepository: EquipoRepository
) : ViewModel() {
    private val pestana = MutableStateFlow("Pendientes" to Filtro())
    private val datos = combine(autorizacionRepository.autorizaciones, equipoRepository.reglas, autorizacionRepository.bitacora) { a, r, b -> Triple(a, r, b) }
    val uiState = estado(
        combine(cargaInicial(), pestana, datos, equipoRepository.miembros) { cargando, (tab, filtro), (pedidos, reglas, bitacora), miembros ->
            CUSPermisosUiState(cargando, tab, pedidos, reglas, bitacora, miembros, filtro)
        },
        CUSPermisosUiState()
    )

    fun pestana(valor: String) {
        pestana.value = valor to Filtro()
    }

    fun filtrar(filtro: Filtro) = pestana.update { it.first to filtro }

    fun responder(id: Int, aprobar: Boolean, nota: String) = accion(if (aprobar) "Aprobando..." else "Negando...") {
        autorizacionRepository.responder(id, aprobar, nota)
        Notificacion(if (aprobar) "Aprobado" else "Negado", "Quedó anotado en el historial.", NotificationType.Exitoso)
    }

    fun alternar(regla: Regla) = equipoRepository.guardarRegla(regla.copy(activa = !regla.activa))

    fun agregar(titulo: String, detalle: String) = accion("Guardando regla...") {
        equipoRepository.guardarRegla(Regla(0, titulo, detalle))
    }
}
