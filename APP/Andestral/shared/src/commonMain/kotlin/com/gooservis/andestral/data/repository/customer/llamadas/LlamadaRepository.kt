package com.gooservis.andestral.data.repository.customer.llamadas

import kotlinx.coroutines.flow.StateFlow

interface LlamadaRepository {
    val llamadas: StateFlow<List<Llamada>>
    fun registrar(llamada: Llamada)
    suspend fun entrante(): Int
    fun atender()
}
