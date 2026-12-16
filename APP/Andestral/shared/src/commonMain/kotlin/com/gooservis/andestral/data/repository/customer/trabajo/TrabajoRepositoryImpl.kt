package com.gooservis.andestral.data.repository.customer.trabajo

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TrabajoRepositoryImpl : TrabajoRepository {
    private val _computadoras = MutableStateFlow(
        listOf(
            Computadora(1, "PC de Aaron", "Windows", true, listOf("Claude Code", "Codex")),
            Computadora(2, "Servidor de pruebas", "Linux", false, listOf("Codex"))
        )
    )
    private val _espacios = MutableStateFlow(listOf(EspacioTrabajo(1, 1)))
    private val _entregas = MutableStateFlow(
        listOf(
            Entrega(1, 1, 2, 6, "tarea/pantallas-del-cliente", "Inicio con gráficos y tablero de proyectos.", listOf("CUSInicioScreen.kt", "Graficos.kt", "Tablero.kt"), 412, 87, EstadoEntrega.EnRevision),
            Entrega(2, 1, 1, 3, "tarea/motor-de-trazo", "Cajas, rayado e iconos a lápiz.", listOf("Trazo.kt", "Icono.kt"), 260, 12, EstadoEntrega.Integrada)
        )
    )
    override val computadoras = _computadoras.asStateFlow()
    override val espacios = _espacios.asStateFlow()
    override val entregas = _entregas.asStateFlow()

    override fun vincular(nombre: String) = _computadoras.update { lista ->
        lista + Computadora((lista.maxOfOrNull { it.id } ?: 0) + 1, nombre, "Recién vinculado", true, listOf("Claude Code"))
    }

    override fun guardarComputadora(computadora: Computadora) = _computadoras.update { lista -> lista.map { if (it.id == computadora.id) computadora else it } }

    override fun quitarComputadora(id: Int) {
        _computadoras.update { lista -> lista.filterNot { it.id == id } }
        _espacios.update { lista -> lista.filterNot { it.computadoraId == id } }
    }

    override fun asignar(computadoraId: Int, proyectos: Set<Int>) = _espacios.update { lista ->
        val previos = lista.associateBy { it.proyectoId }
        lista.filterNot { it.computadoraId == computadoraId || it.proyectoId in proyectos } +
            proyectos.map { EspacioTrabajo(it, computadoraId, previos[it]?.revisionObligatoria ?: true) }
    }

    override fun conectar(espacio: EspacioTrabajo) = _espacios.update { lista -> lista.filterNot { it.proyectoId == espacio.proyectoId } + espacio }

    override fun desconectar(proyectoId: Int) = _espacios.update { lista -> lista.filterNot { it.proyectoId == proyectoId } }

    override fun crearEntrega(entrega: Entrega): Int {
        val id = (_entregas.value.maxOfOrNull { it.id } ?: 0) + 1
        _entregas.update { listOf(entrega.copy(id = id)) + it }
        return id
    }

    override fun guardarEntrega(entrega: Entrega) = _entregas.update { lista -> lista.map { if (it.id == entrega.id) entrega else it } }
}
