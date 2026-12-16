package com.gooservis.andestral.data.repository.customer.llamadas

import kotlinx.coroutines.flow.StateFlow

interface LlamadaRepository {
    val llamadas: StateFlow<List<Llamada>>
    fun conversacion(miembroId: Int): List<Frase>
    fun registrar(llamada: Llamada)
}
