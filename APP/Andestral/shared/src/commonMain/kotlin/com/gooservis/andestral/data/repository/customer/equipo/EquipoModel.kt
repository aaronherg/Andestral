package com.gooservis.andestral.data.repository.customer.equipo

import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.librery.accion

enum class EstadoPalabra(val texto: String) { Libre("Habla libre"), ConPermiso("Solo con permiso"), Silencio("En silencio") }

enum class Nivel(val texto: String) { No("No puede"), Permiso("Pide permiso"), Libre("Puede") }

data class Miembro(
    val id: Int,
    val nombre: String,
    val agente: Boolean,
    val rolId: Int,
    val motor: String = "",
    val especialidad: String = "",
    val tareas: List<String> = emptyList(),
    val palabra: EstadoPalabra = EstadoPalabra.Libre,
    val conectado: Boolean = true,
    val motorId: String = "",
    val modo: String = "",
    val esfuerzo: String = "",
    val instrucciones: String = "",
    val busquedaWeb: Boolean = false,
    val limiteTarea: String = "",
    val voz: String = ""
)

data class Rol(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val acciones: Map<String, Nivel> = emptyMap()
) {
    fun nivel(accion: String) = acciones[accion] ?: Nivel.No
}

data class Regla(
    val id: Int,
    val titulo: String,
    val detalle: String,
    val activa: Boolean = true
)

data class GrupoAcciones(val nombre: String, val acciones: List<String>)

val CatalogoAcciones = listOf(
    GrupoAcciones("Proyectos", listOf("Crear proyectos", "Editar objetivo y fechas", "Sumar integrantes", "Quitar integrantes", "Archivar proyectos", "Ver presupuesto")),
    GrupoAcciones("Tareas", listOf("Crear tareas", "Repartir responsables", "Cambiar prioridad", "Poner fechas", "Mover de estado", "Dividir en pasos", "Cerrar tareas", "Reabrir tareas", "Eliminar tareas")),
    GrupoAcciones("Conversación", listOf("Escribir en el proyecto", "Intervenir sin que le pregunten", "Llamar al líder", "Llamar a otros agentes", "Convocar reuniones", "Dar y quitar la palabra", "Resumir acuerdos")),
    GrupoAcciones("Código y entregas", listOf("Leer el repositorio", "Modificar código", "Hacer commit", "Subir a GitHub", "Compilar y probar", "Generar instaladores", "Desplegar al servidor", "Cambiar la base de datos")),
    GrupoAcciones("Permisos y control", listOf("Aprobar solicitudes", "Pedir autorizaciones", "Ver la bitácora", "Cambiar reglas", "Administrar roles", "Gastar en modelos de IA"))
)

fun nivelesDe(libres: List<String>, conPermiso: List<String> = emptyList()): Map<String, Nivel> =
    conPermiso.associateWith { Nivel.Permiso } + libres.associateWith { Nivel.Libre }
