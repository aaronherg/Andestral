package com.gooservis.andestral.presentation.screens.customer.estaciones

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.motores.Motor
import com.gooservis.andestral.data.repository.customer.motores.MotorRepository
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.data.repository.customer.trabajo.Computadora
import com.gooservis.andestral.data.repository.customer.trabajo.EspacioTrabajo
import com.gooservis.andestral.data.repository.customer.trabajo.TrabajoRepository
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.cargaInicial
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

data class CUSEstacionesUiState(
    val cargando: Boolean = true,
    val filtro: Filtro = Filtro(),
    val estaciones: List<Computadora> = emptyList(),
    val espacios: List<EspacioTrabajo> = emptyList(),
    val proyectos: List<Proyecto> = emptyList(),
    val motores: List<Motor> = emptyList()
)

class CUSEstacionesViewModel(
    private val trabajoRepository: TrabajoRepository,
    proyectoRepository: ProyectoRepository,
    motorRepository: MotorRepository
) : ViewModel() {
    private val filtro = MutableStateFlow(Filtro())
    private val trabajo = combine(trabajoRepository.computadoras, trabajoRepository.espacios) { c, e -> c to e }
    val uiState = estado(
        combine(cargaInicial(), filtro, trabajo, proyectoRepository.proyectos, motorRepository.motores) { cargando, f, (estaciones, espacios), proyectos, motores ->
            CUSEstacionesUiState(cargando, f, estaciones, espacios, proyectos, motores)
        },
        CUSEstacionesUiState()
    )

    fun filtrar(valor: Filtro) {
        filtro.value = valor
    }

    private val _codigo = MutableStateFlow("")
    val codigo = _codigo.asStateFlow()

    fun pedirCodigo() {
        _codigo.value = ""
        viewModelScope.launch { _codigo.value = trabajoRepository.codigoVinculo() }
    }

    fun guardar(estacion: Computadora, proyectos: Set<Int>) = accion("Guardando...") {
        trabajoRepository.guardarComputadora(estacion)
        trabajoRepository.asignar(estacion.id, proyectos)
        Notificacion("Guardado", estacion.nombre, NotificationType.Exitoso)
    }

    fun quitar(estacion: Computadora) = accion("Desvinculando...") { trabajoRepository.quitarComputadora(estacion.id) }
}
