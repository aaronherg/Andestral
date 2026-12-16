package com.gooservis.andestral.presentation.screens.general.introduction

import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.sesion.SesionRepository
import com.gooservis.andestral.presentation.component.Icono
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class IntroPagina(val titulo: String, val descripcion: String, val detalles: List<String>, val icono: Icono)

class IntroductionViewModel(private val sesionRepository: SesionRepository) : ViewModel() {
    val paginas = listOf(
        IntroPagina("Bienvenido a Andestral", "Tu equipo de personas y agentes de IA, en una sola mesa de trabajo.", listOf("Agentes con nombre y rol", "Humanos y agentes juntos", "Tú diriges"), Icono.Equipo),
        IntroPagina("Llamadas y reuniones", "Tus agentes te llaman cuando te necesitan y tú los llamas cuando quieras.", listOf("Llamadas al instante", "Reuniones agendadas", "Silencio cuando lo pidas"), Icono.Telefono),
        IntroPagina("Nada sin permiso", "Cada empresa define sus reglas y cada pedido queda anotado.", listOf("Autorizaciones por rol", "Escalamiento hasta ti", "Bitácora de todo"), Icono.Escudo)
    )
    private val _pagina = MutableStateFlow(0)
    val pagina = _pagina.asStateFlow()

    fun siguiente() {
        if (_pagina.value == paginas.lastIndex) sesionRepository.completarIntroduccion() else _pagina.value++
    }
}
