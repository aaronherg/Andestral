package com.gooservis.andestral.presentation.screens.customer.perfil.ajustes

import com.gooservis.andestral.data.repository.customer.sesion.SesionRepository
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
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

@Serializable
private data class AjustesGuardados(
    val canales: Map<String, Set<String>> = emptyMap(),
    val silencio: Boolean = true,
    val desde: String = "10:00 p. m.",
    val hasta: String = "7:00 a. m.",
    val soloUrgentes: Boolean = true,
    val microApagado: Boolean = false,
    val subtitulos: Boolean = true,
    val minutosAntes: String = "10",
    val idioma: String = "es"
)

class CUSPerfilAjustesViewModel(private val sesionRepository: SesionRepository) : ViewModel() {
    private val json = Json { ignoreUnknownKeys = true }
    private val _uiState = MutableStateFlow(CUSPerfilAjustesUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sesionRepository.ajustes.collect { texto ->
                val g = runCatching { json.decodeFromString<AjustesGuardados>(texto) }.getOrNull() ?: return@collect
                _uiState.update { s ->
                    s.copy(
                        avisos = s.avisos.map { it.copy(canales = g.canales[it.titulo] ?: it.canales) },
                        silencio = g.silencio,
                        desde = g.desde,
                        hasta = g.hasta,
                        soloUrgentes = g.soloUrgentes,
                        microApagado = g.microApagado,
                        subtitulos = g.subtitulos,
                        minutosAntes = g.minutosAntes,
                        idioma = g.idioma
                    )
                }
            }
        }
    }

    fun cambiar(cambio: (CUSPerfilAjustesUiState) -> CUSPerfilAjustesUiState) {
        val antes = _uiState.value
        _uiState.update(cambio)
        val s = _uiState.value
        if (antes.copy(pestana = s.pestana) == s) return
        val guardado = AjustesGuardados(s.avisos.associate { it.titulo to it.canales }, s.silencio, s.desde, s.hasta, s.soloUrgentes, s.microApagado, s.subtitulos, s.minutosAntes, s.idioma)
        sesionRepository.guardarAjustes(json.encodeToString(AjustesGuardados.serializer(), guardado))
    }

    fun canal(aviso: Aviso, canal: String) = cambiar { s ->
        s.copy(avisos = s.avisos.map { if (it.titulo != aviso.titulo) it else it.copy(canales = if (canal in it.canales) it.canales - canal else it.canales + canal) })
    }
}
