package com.gooservis.andestral.data.repository.customer.sesion

import com.gooservis.andestral.librery.estado
import kotlinx.coroutines.flow.StateFlow

interface SesionRepository {
    val estado: StateFlow<EstadoSesion>
    fun completarIntroduccion()
    fun iniciar(usuario: Usuario? = null)
    fun cerrar()
    fun actualizar(usuario: Usuario)
}
