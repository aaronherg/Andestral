package com.gooservis.andestral.presentation.screens.customer.inicio

import androidx.compose.foundation.layout.size
import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.autorizaciones.Autorizacion
import com.gooservis.andestral.data.repository.customer.autorizaciones.AutorizacionRepository
import com.gooservis.andestral.data.repository.customer.autorizaciones.EstadoAutorizacion
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.motores.Motor
import com.gooservis.andestral.data.repository.customer.motores.MotorRepository
import com.gooservis.andestral.data.repository.customer.proyectos.Nota
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.data.repository.customer.proyectos.Tarea
import com.gooservis.andestral.data.repository.customer.reuniones.Reunion
import com.gooservis.andestral.data.repository.customer.reuniones.ReunionRepository
import com.gooservis.andestral.data.repository.customer.sesion.SesionRepository
import com.gooservis.andestral.data.repository.customer.trabajo.Computadora
import com.gooservis.andestral.data.repository.customer.trabajo.Entrega
import com.gooservis.andestral.data.repository.customer.trabajo.TrabajoRepository
import com.gooservis.andestral.librery.cargaInicial
import com.gooservis.andestral.librery.estado
import kotlinx.coroutines.flow.combine

data class AvanceProyecto(val proyecto: Proyecto, val avance: Float)

data class NotaReciente(val tarea: Tarea, val nota: Nota)

data class CUSInicioUiState(
    val cargando: Boolean = true,
    val nombre: String = "",
    val pendientes: List<Autorizacion> = emptyList(),
    val proxima: Reunion? = null,
    val tareas: List<Tarea> = emptyList(),
    val proyectos: List<AvanceProyecto> = emptyList(),
    val miembros: List<Miembro> = emptyList(),
    val entregas: List<Entrega> = emptyList(),
    val estaciones: List<Computadora> = emptyList(),
    val motores: List<Motor> = emptyList(),
    val actividad: List<NotaReciente> = emptyList()
)

class CUSInicioViewModel(
    sesionRepository: SesionRepository,
    equipoRepository: EquipoRepository,
    reunionRepository: ReunionRepository,
    autorizacionRepository: AutorizacionRepository,
    proyectoRepository: ProyectoRepository,
    trabajoRepository: TrabajoRepository,
    motorRepository: MotorRepository
) : ViewModel() {
    private val trabajo = combine(proyectoRepository.proyectos, proyectoRepository.tareas) { proyectos, tareas ->
        tareas to proyectos.map { p ->
            val suyas = tareas.filter { it.proyectoId == p.id }
            AvanceProyecto(p, if (suyas.isEmpty()) 0f else suyas.sumOf { it.avance.toDouble() }.toFloat() / suyas.size)
        }
    }
    private val agenda = combine(reunionRepository.reuniones, autorizacionRepository.autorizaciones) { r, a -> r to a }
    private val lugares = combine(trabajoRepository.entregas, trabajoRepository.computadoras, motorRepository.motores) { e, c, m -> Triple(e, c, m) }
    private val base = combine(cargaInicial(), sesionRepository.estado, equipoRepository.miembros) { c, s, m -> Triple(c, s, m) }
    val uiState = estado(
        combine(base, trabajo, agenda, lugares) { (cargando, sesion, miembros), (tareas, proyectos), (reuniones, pedidos), (entregas, estaciones, motores) ->
            CUSInicioUiState(
                cargando = cargando,
                nombre = sesion.usuario.nombres,
                pendientes = pedidos.filter { it.estado == EstadoAutorizacion.Pendiente },
                proxima = reuniones.firstOrNull { !it.pasada },
                tareas = tareas,
                proyectos = proyectos,
                miembros = miembros,
                entregas = entregas,
                estaciones = estaciones,
                motores = motores,
                actividad = tareas.flatMap { t -> t.notas.map { NotaReciente(t, it) } }.takeLast(5).asReversed()
            )
        },
        CUSInicioUiState()
    )
}
