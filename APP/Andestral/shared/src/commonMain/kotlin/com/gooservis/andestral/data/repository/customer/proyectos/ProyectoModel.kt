package com.gooservis.andestral.data.repository.customer.proyectos

import androidx.compose.foundation.layout.size
import com.gooservis.andestral.librery.estado

enum class EstadoTarea(val texto: String) { PorHacer("Por hacer"), EnCurso("En curso"), EnRevision("En revisión"), Hecha("Hecha") }

enum class Prioridad(val texto: String) { Alta("Alta"), Media("Media"), Baja("Baja") }

const val LIDER = 0

data class Paso(val texto: String, val hecho: Boolean = false, val id: Int = 0)

data class Nota(val autorId: Int, val texto: String, val cuando: String, val cambio: Boolean = false)

data class Tarea(
    val id: Int,
    val proyectoId: Int,
    val titulo: String,
    val descripcion: String = "",
    val estado: EstadoTarea = EstadoTarea.PorHacer,
    val prioridad: Prioridad = Prioridad.Media,
    val responsables: List<Int> = emptyList(),
    val creadaPor: Int = LIDER,
    val inicio: String = "",
    val fin: String = "",
    val pasos: List<Paso> = emptyList(),
    val notas: List<Nota> = emptyList()
) {
    val avance: Float
        get() = when {
            estado == EstadoTarea.Hecha -> 1f
            pasos.isNotEmpty() -> pasos.count { it.hecho }.toFloat() / pasos.size
            estado == EstadoTarea.EnRevision -> 0.8f
            estado == EstadoTarea.EnCurso -> 0.4f
            else -> 0f
        }
}

data class Mensaje(val autorId: Int, val texto: String, val cuando: String, val tareas: List<Int> = emptyList())

data class Proyecto(
    val id: Int,
    val nombre: String,
    val objetivo: String,
    val integrantes: List<Int>,
    val inicio: String,
    val entrega: String,
    val mensajes: List<Mensaje> = emptyList(),
    val autonomo: Boolean = true,
    val actividad: List<String> = emptyList()
)
