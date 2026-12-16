package com.gooservis.andestral.data.repository.customer.proyectos

import com.gooservis.andestral.data.repository.customer.proyectos.LIDER
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProyectoRepositoryImpl : ProyectoRepository {
    private val _proyectos = MutableStateFlow(
        listOf(
            Proyecto(
                1, "Andestral", "Llamadas y reuniones entre personas y agentes de IA.", listOf(1, 2, 3, 4, 6, 8), "1 dic", "15 ene",
                listOf(
                    Mensaje(LIDER, "Quiero el diseño como si fuera dibujado a lápiz.", "10:02"),
                    Mensaje(1, "Entendido. Creé las tareas del estilo y las repartí entre Lumen e Iris.", "10:03", listOf(1, 2)),
                    Mensaje(3, "Ya tengo el motor de trazo. ¿Quieres verlo antes de seguir?", "11:40")
                )
            ),
            Proyecto(2, "SisnegPRO Web", "Facturación multiempresa con comprobantes electrónicos.", listOf(1, 2, 4, 7, 10), "20 nov", "20 dic"),
            Proyecto(3, "Portal GooServis", "Página principal de la empresa.", listOf(3, 6, 8), "5 dic", "30 dic")
        )
    )
    private val _tareas = MutableStateFlow(
        listOf(
            Tarea(
                1, 1, "Motor de trazo a lápiz", "Líneas, cajas e iconos que parezcan dibujados a mano.", EstadoTarea.Hecha, Prioridad.Alta, listOf(3), 1, "2 dic", "6 dic",
                listOf(Paso("Cajas con temblor", true), Paso("Iconos propios", true), Paso("Textura de papel", true)),
                listOf(Nota(1, "creó la tarea y la asignó a Lumen", "2 dic", true), Nota(3, "Probé dos grosores; el fino se lee mejor.", "4 dic"), Nota(4, "aprobó la prueba en teléfono", "6 dic", true))
            ),
            Tarea(
                2, 1, "Pantallas del cliente", "Inicio, proyectos, equipo, comunicación y permisos.", EstadoTarea.EnCurso, Prioridad.Alta, listOf(6, 3), 1, "7 dic", "",
                listOf(Paso("Inicio con gráficos", true), Paso("Proyectos y tareas", false), Paso("Equipo y roles", false), Paso("Comunicación", true)),
                listOf(Nota(6, "Empecé por la navegación.", "7 dic"), Nota(LIDER, "Que no se vea saturado.", "15 dic"))
            ),
            Tarea(3, 1, "Voz a texto y texto a voz", "Para hablar con los agentes en una llamada.", EstadoTarea.PorHacer, Prioridad.Media, listOf(2), 1, "", "", listOf(Paso("Elegir motor"), Paso("Prototipo en Android"))),
            Tarea(4, 1, "Probar en pantallas pequeñas", "", EstadoTarea.EnRevision, Prioridad.Media, listOf(4), 4, "14 dic", ""),
            Tarea(5, 1, "Escribir la guía de uso", "", EstadoTarea.PorHacer, Prioridad.Baja, listOf(8), 1),
            Tarea(6, 2, "Teléfonos con prefijo", "", EstadoTarea.Hecha, Prioridad.Alta, listOf(2), 1, "14 dic", "15 dic"),
            Tarea(7, 2, "Publicar versión 1.0.1", "", EstadoTarea.EnRevision, Prioridad.Alta, listOf(7, 4), 1, "15 dic", ""),
            Tarea(8, 2, "Manual para el cliente", "", EstadoTarea.PorHacer, Prioridad.Baja, listOf(10), 10),
            Tarea(9, 3, "Nueva portada", "", EstadoTarea.EnCurso, Prioridad.Media, listOf(3), 1, "10 dic", "", listOf(Paso("Boceto", true), Paso("Versión móvil")))
        )
    )
    override val proyectos = _proyectos.asStateFlow()
    override val tareas = _tareas.asStateFlow()

    override fun crearProyecto(nombre: String, objetivo: String, integrantes: List<Int>): Int {
        val id = (_proyectos.value.maxOfOrNull { it.id } ?: 0) + 1
        _proyectos.update { it + Proyecto(id, nombre, objetivo, integrantes, "Hoy", "Sin fecha") }
        return id
    }

    override fun guardarProyecto(proyecto: Proyecto) = _proyectos.update { lista -> lista.map { if (it.id == proyecto.id) proyecto else it } }

    override fun crearTarea(tarea: Tarea): Int {
        val id = (_tareas.value.maxOfOrNull { it.id } ?: 0) + 1
        _tareas.update { it + tarea.copy(id = id) }
        return id
    }

    override fun guardarTarea(tarea: Tarea) = _tareas.update { lista -> lista.map { if (it.id == tarea.id) tarea else it } }

    override fun eliminarTarea(id: Int) = _tareas.update { lista -> lista.filterNot { it.id == id } }

    override fun publicar(proyectoId: Int, mensaje: Mensaje) = _proyectos.update { lista ->
        lista.map { if (it.id == proyectoId) it.copy(mensajes = it.mensajes + mensaje) else it }
    }
}
