package com.gooservis.andestral.presentation.screens.customer.comunicacion

import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.llamadas.Llamada
import com.gooservis.andestral.data.repository.customer.llamadas.LlamadaRepository
import com.gooservis.andestral.data.repository.customer.reuniones.Reunion
import com.gooservis.andestral.data.repository.customer.reuniones.ReunionRepository
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.cargaInicial
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

const val OPERATIVO = "Operativo"
const val HISTORIAL = "Historial de llamadas"

data class CUSComunicacionUiState(
    val cargando: Boolean = true,
    val pestana: String = OPERATIVO,
    val dia: LocalDate? = null,
    val abierta: Int = -1,
    val filtro: Filtro = Filtro(),
    val llamadas: List<Llamada> = emptyList(),
    val reuniones: List<Reunion> = emptyList(),
    val miembros: List<Miembro> = emptyList()
)

class CUSComunicacionViewModel(
    llamadaRepository: LlamadaRepository,
    private val reunionRepository: ReunionRepository,
    equipoRepository: EquipoRepository
) : ViewModel() {
    private val vista = MutableStateFlow(Triple(null as LocalDate?, -1, Filtro()))
    private val pestana = MutableStateFlow(OPERATIVO)
    private val base = estado(
        combine(cargaInicial(), vista, llamadaRepository.llamadas, reunionRepository.reuniones, equipoRepository.miembros) { cargando, (dia, abierta, filtro), llamadas, reuniones, miembros ->
            CUSComunicacionUiState(cargando, dia, abierta, filtro, llamadas, reuniones, miembros)
        },
        CUSComunicacionUiState()
    )
    val uiState = estado(combine(base, pestana) { actual, p -> actual.copy(pestana = p) }, CUSComunicacionUiState())

    fun agendar(titulo: String, dia: String, hora: String, temas: String, elegidos: Set<Int>) = accion("Agendando...") {
        reunionRepository.programar(Reunion(0, titulo, dia, hora, elegidos.toList(), temas.lines().filter { it.isNotBlank() }.ifEmpty { listOf(titulo) }))
        Notificacion("Reunión agendada", titulo, NotificationType.Exitoso)
    }

    fun pestana(valor: String) {
        pestana.value = valor
    }

    fun elegirDia(dia: LocalDate) = vista.update { it.copy(first = if (it.first == dia) null else dia) }
    fun filtrar(filtro: Filtro) = vista.update { it.copy(third = filtro) }
    fun abrir(id: Int) = vista.update { it.copy(second = if (it.second == id) -1 else id) }
}
