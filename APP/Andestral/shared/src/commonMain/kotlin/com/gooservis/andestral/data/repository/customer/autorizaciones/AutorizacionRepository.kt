package com.gooservis.andestral.data.repository.customer.autorizaciones

import kotlinx.coroutines.flow.StateFlow

interface AutorizacionRepository {
    val autorizaciones: StateFlow<List<Autorizacion>>
    val bitacora: StateFlow<List<Registro>>
    fun responder(id: Int, aprobar: Boolean, nota: String)
}
