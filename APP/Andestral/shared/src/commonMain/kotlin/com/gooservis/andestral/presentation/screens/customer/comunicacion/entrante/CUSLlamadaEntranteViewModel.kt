package com.gooservis.andestral.presentation.screens.customer.comunicacion.entrante

import androidx.lifecycle.ViewModel
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.llamadas.Llamada
import com.gooservis.andestral.data.repository.customer.llamadas.LlamadaRepository
import com.gooservis.andestral.data.repository.customer.llamadas.TipoLlamada

class CUSLlamadaEntranteViewModel(
    private val equipoRepository: EquipoRepository,
    private val llamadaRepository: LlamadaRepository
) : ViewModel() {
    val miembros = equipoRepository.miembros

    fun rechazar(miembroId: Int) = llamadaRepository.registrar(Llamada(0, miembroId, "Llamada rechazada", "Ahora", "—", TipoLlamada.Perdida, "No se contestó la llamada."))
}
