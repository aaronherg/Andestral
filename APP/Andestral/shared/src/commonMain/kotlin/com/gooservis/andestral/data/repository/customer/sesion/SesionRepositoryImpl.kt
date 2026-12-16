package com.gooservis.andestral.data.repository.customer.sesion

import com.gooservis.andestral.librery.estado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SesionRepositoryImpl : SesionRepository {
    private val _estado = MutableStateFlow(EstadoSesion())
    override val estado = _estado.asStateFlow()
    override fun completarIntroduccion() = _estado.update { it.copy(introduccionVista = true) }
    override fun iniciar(usuario: Usuario?) = _estado.update { it.copy(activa = true, usuario = usuario ?: it.usuario) }
    override fun cerrar() = _estado.update { it.copy(activa = false) }
    override fun actualizar(usuario: Usuario) = _estado.update { it.copy(usuario = usuario) }
}
