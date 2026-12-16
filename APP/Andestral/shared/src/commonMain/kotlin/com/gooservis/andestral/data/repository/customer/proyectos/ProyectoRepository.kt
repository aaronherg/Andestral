package com.gooservis.andestral.data.repository.customer.proyectos

import kotlinx.coroutines.flow.StateFlow

interface ProyectoRepository {
    val proyectos: StateFlow<List<Proyecto>>
    val tareas: StateFlow<List<Tarea>>
    suspend fun crearProyecto(nombre: String, objetivo: String, integrantes: List<Int>, inicio: String, entrega: String): Int
    fun guardarProyecto(proyecto: Proyecto)
    suspend fun crearTarea(tarea: Tarea): Int
    fun guardarTarea(tarea: Tarea)
    suspend fun trabajar(tareaId: Int): String
    fun eliminarTarea(id: Int)
    fun publicar(proyectoId: Int, mensaje: Mensaje)
}
