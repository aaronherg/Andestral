package com.gooservis.andestral.presentation.screens.customer.perfil.ajustes

import androidx.lifecycle.ViewModel
import com.gooservis.andestral.presentation.component.Icono
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class Aviso(val titulo: String, val detalle: String, val icono: Icono, val canales: Set<String>)

data class CUSPerfilAjustesUiState(
    val pestana: String = "Avisos",
    val avisos: List<Aviso> = listOf(
        Aviso("Llamadas de agentes", "Timbrar aunque la app esté en segundo plano.", Icono.Telefono, setOf("En la app")),
        Aviso("Pedidos de permiso", "Cuando algo espere tu decisión.", Icono.Escudo, setOf("En la app", "Correo")),
        Aviso("Entregas para revisar", "Cuando un agente termine una tarea.", Icono.Check, setOf("En la app")),
        Aviso("Reuniones", "Recordatorio antes de empezar.", Icono.Calendario, setOf("En la app", "WhatsApp")),
        Aviso("Resumen diario", "Lo que hizo el equipo al final del día.", Icono.Libro, emptySet())
    ),
    val silencio: Boolean = true,
    val desde: String = "10:00 p. m.",
    val hasta: String = "7:00 a. m.",
    val soloUrgentes: Boolean = true,
    val microApagado: Boolean = false,
    val subtitulos: Boolean = true,
    val minutosAntes: String = "10",
    val idioma: String = "es"
)

class CUSPerfilAjustesViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CUSPerfilAjustesUiState())
    val uiState = _uiState.asStateFlow()

    fun cambiar(cambio: (CUSPerfilAjustesUiState) -> CUSPerfilAjustesUiState) = _uiState.update(cambio)

    fun canal(aviso: Aviso, canal: String) = cambiar { s ->
        s.copy(avisos = s.avisos.map { if (it.titulo != aviso.titulo) it else it.copy(canales = if (canal in it.canales) it.canales - canal else it.canales + canal) })
    }
}
