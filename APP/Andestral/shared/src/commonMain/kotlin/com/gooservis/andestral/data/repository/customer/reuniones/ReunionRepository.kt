package com.gooservis.andestral.data.repository.customer.reuniones

import kotlinx.coroutines.flow.StateFlow

interface ReunionRepository {
    val reuniones: StateFlow<List<Reunion>>
    fun programar(reunion: Reunion)
    fun cerrar(id: Int)
}
