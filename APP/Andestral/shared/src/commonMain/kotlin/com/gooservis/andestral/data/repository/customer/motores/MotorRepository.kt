package com.gooservis.andestral.data.repository.customer.motores

import kotlinx.coroutines.flow.StateFlow

interface MotorRepository {
    val motores: StateFlow<List<Motor>>
    fun guardar(motor: Motor, clave: String = "")
    fun desconectar(id: String)
}
