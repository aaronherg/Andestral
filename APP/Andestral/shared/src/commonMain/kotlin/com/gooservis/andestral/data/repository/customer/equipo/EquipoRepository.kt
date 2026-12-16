package com.gooservis.andestral.data.repository.customer.equipo

import kotlinx.coroutines.flow.StateFlow

interface EquipoRepository {
    val miembros: StateFlow<List<Miembro>>
    val roles: StateFlow<List<Rol>>
    val reglas: StateFlow<List<Regla>>
    fun guardarMiembro(miembro: Miembro)
    fun eliminarMiembro(id: Int)
    fun guardarRol(rol: Rol)
    fun guardarRegla(regla: Regla)
}
