package com.gooservis.andestral.data.repository.customer.proyectos

import kotlinx.coroutines.flow.StateFlow

interface ProyectoRepository {
    val proyectos: StateFlow<List<Proyecto>>
    val tareas: StateFlow<List<Tarea>>
    fun crearProyecto(nombre: String, objetivo: String, integrantes: List<Int>): Int
    fun guardarProyecto(proyecto: Proyecto)
    fun crearTarea(tarea: Tarea): Int
    fun guardarTarea(tarea: Tarea)
    fun eliminarTarea(id: Int)
    fun publicar(proyectoId: Int, mensaje: Mensaje)
}
