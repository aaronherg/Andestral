package com.gooservis.andestral.data.repository.customer.equipo

import com.gooservis.andestral.librery.estado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class EquipoRepositoryImpl : EquipoRepository {
    private val _miembros = MutableStateFlow(
        listOf<Miembro>(
            Miembro(1, "Atlas", true, 1, "Claude Opus 5.5", "Planifica y coordina", listOf("Coordinar el equipo")),
            Miembro(2, "Nova", true, 2, "Codex", "Servidor y base de datos", listOf("API y migraciones")),
            Miembro(3, "Lumen", true, 3, "Claude Sonnet 5.5", "Diseño de pantallas", listOf("Estilo a lápiz"), EstadoPalabra.ConPermiso),
            Miembro(4, "Vigía", true, 4, "Codex", "Pruebas y calidad", listOf("Probar cada versión")),
            Miembro(5, "Orión", true, 6, "Claude Opus 5.5", "Arquitectura", listOf("Decisiones técnicas")),
            Miembro(6, "Iris", true, 2, "Claude Sonnet 5.5", "App móvil y escritorio", listOf("Pantallas KMP")),
            Miembro(7, "Sol", true, 7, "Codex", "Despliegues y servidores", emptyList(), EstadoPalabra.Libre, false),
            Miembro(8, "Kai", true, 8, "Claude Haiku 5.5", "Documentación y resúmenes", listOf("Bitácora y notas")),
            Miembro(9, "Teo", true, 4, "Claude Fable 5.2", "Seguridad", listOf("Revisar permisos")),
            Miembro(10, "María Peña", false, 5, especialidad = "Atención a clientes"),
            Miembro(11, "José Ruiz", false, 7, especialidad = "Infraestructura", conectado = false)
        )
    )
    private fun conMotor(m: Miembro): Miembro = when {
        !m.agente -> m
        m.motor.startsWith("Claude") -> m.copy(motorId = "claude", modo = "Edita y pregunta lo delicado", esfuerzo = "Alto")
        else -> m.copy(motorId = "openai", modo = "Escribe en el proyecto", esfuerzo = "Medio")
    }

    private val todas = CatalogoAcciones.flatMap { it.acciones }
    private val comunes = listOf("Escribir en el proyecto", "Leer el repositorio", "Ver la bitácora", "Pedir autorizaciones", "Mover de estado", "Dividir en pasos")
    private val _roles = MutableStateFlow(
        listOf(
            Rol(1, "Project Manager", "Coordina, reparte y autoriza", nivelesDe(todas - setOf("Desplegar al servidor", "Cambiar la base de datos", "Administrar roles"), listOf("Desplegar al servidor", "Cambiar la base de datos"))),
            Rol(2, "Programador", "Construye y corrige", nivelesDe(comunes + listOf("Modificar código", "Compilar y probar", "Hacer commit", "Crear tareas"), listOf("Subir a GitHub", "Cambiar la base de datos", "Llamar al líder"))),
            Rol(3, "Diseñador", "Define cómo se ve y se usa", nivelesDe(comunes + listOf("Crear tareas", "Intervenir sin que le pregunten"), listOf("Modificar código", "Hacer commit"))),
            Rol(4, "Calidad y seguridad", "Prueba antes de entregar", nivelesDe(comunes + listOf("Compilar y probar", "Crear tareas", "Reabrir tareas"), listOf("Cerrar tareas", "Llamar al líder"))),
            Rol(5, "Soporte", "Acompaña a los clientes", nivelesDe(listOf("Escribir en el proyecto", "Ver la bitácora", "Llamar al líder"), listOf("Crear tareas"))),
            Rol(6, "Arquitecto", "Cuida las decisiones técnicas", nivelesDe(comunes + listOf("Crear tareas", "Cambiar prioridad", "Intervenir sin que le pregunten", "Convocar reuniones"), listOf("Modificar código", "Cambiar la base de datos"))),
            Rol(7, "Operaciones", "Servidores e instaladores", nivelesDe(comunes + listOf("Compilar y probar", "Generar instaladores"), listOf("Desplegar al servidor", "Cambiar la base de datos"))),
            Rol(8, "Documentador", "Anota y resume", nivelesDe(listOf("Escribir en el proyecto", "Ver la bitácora", "Resumir acuerdos", "Leer el repositorio"), listOf("Crear tareas")))
        )
    )
    private val _reglas = MutableStateFlow(
        listOf(
            Regla(1, "Escalar al líder humano", "Si nadie por encima puede autorizar, el Project Manager te llama."),
            Regla(2, "Silencio inmediato", "Si un humano dice \"cállate\", el agente deja de hablar."),
            Regla(3, "Turnos en reuniones", "Cada quien expone su idea antes de debatir."),
            Regla(4, "Toda tarea con responsable", "Ninguna tarea queda sin alguien que responda por ella."),
            Regla(5, "No molestar de noche", "Entre 10 p. m. y 7 a. m. solo llamadas urgentes.", false)
        )
    )
    init {
        _miembros.update { lista -> lista.map(::conMotor) }
    }

    override val miembros = _miembros.asStateFlow()
    override val roles = _roles.asStateFlow()
    override val reglas = _reglas.asStateFlow()

    override fun guardarMiembro(miembro: Miembro) = _miembros.update { lista ->
        if (lista.any { it.id == miembro.id }) lista.map { if (it.id == miembro.id) miembro else it }
        else lista + miembro.copy(id = (lista.maxOfOrNull { it.id } ?: 0) + 1)
    }

    override fun eliminarMiembro(id: Int) = _miembros.update { lista -> lista.filterNot { it.id == id } }

    override fun guardarRol(rol: Rol) = _roles.update { lista ->
        if (lista.any { it.id == rol.id }) lista.map { if (it.id == rol.id) rol else it }
        else lista + rol.copy(id = (lista.maxOfOrNull { it.id } ?: 0) + 1)
    }

    override fun guardarRegla(regla: Regla) = _reglas.update { lista ->
        if (lista.any { it.id == regla.id }) lista.map { if (it.id == regla.id) regla else it }
        else lista + regla.copy(id = (lista.maxOfOrNull { it.id } ?: 0) + 1)
    }
}
