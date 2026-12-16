package com.gooservis.andestral.data.repository.customer.trabajo

import kotlinx.coroutines.flow.StateFlow

interface TrabajoRepository {
    val computadoras: StateFlow<List<Computadora>>
    val espacios: StateFlow<List<EspacioTrabajo>>
    val entregas: StateFlow<List<Entrega>>
    suspend fun codigoVinculo(): String
    fun guardarComputadora(computadora: Computadora)
    fun quitarComputadora(id: Int)
    fun asignar(computadoraId: Int, proyectos: Set<Int>)
    fun conectar(espacio: EspacioTrabajo)
    fun desconectar(proyectoId: Int)
    fun guardarEntrega(entrega: Entrega)
}
