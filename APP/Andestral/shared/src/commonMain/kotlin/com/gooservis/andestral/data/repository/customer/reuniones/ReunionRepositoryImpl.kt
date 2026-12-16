package com.gooservis.andestral.data.repository.customer.reuniones

import androidx.compose.foundation.layout.size
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ReunionRepositoryImpl : ReunionRepository {
    private val _reuniones = MutableStateFlow(
        listOf(
            Reunion(1, "Plan de la semana", "Hoy", "3:00 p. m.", listOf(1, 2, 3), listOf("Prioridades", "Quién hace qué")),
            Reunion(2, "Revisión del diseño", "Mañana", "10:00 a. m.", listOf(1, 3, 5), listOf("Pantallas nuevas", "Colores de los estados")),
            Reunion(3, "Pruebas de la versión 1.0", "Viernes", "9:00 a. m.", listOf(1, 2, 4), listOf("Errores abiertos")),
            Reunion(4, "Arranque del proyecto", "Lunes pasado", "9:00 a. m.", listOf(1, 2, 3, 5), listOf("Alcance"), true, listOf(Acuerdo("Primero se hace el diseño", 3), Acuerdo("La app usará datos de prueba", 2), Acuerdo("Atlas resume cada viernes", 1)))
        )
    )
    override val reuniones = _reuniones.asStateFlow()

    override fun programar(reunion: Reunion) = _reuniones.update { lista -> lista + reunion.copy(id = lista.maxOf { it.id } + 1) }

    override fun cerrar(id: Int) = _reuniones.update { lista ->
        lista.map { r ->
            if (r.id != id) r
            else r.copy(pasada = true, acuerdos = r.acuerdos.ifEmpty { r.temas.mapIndexed { i, tema -> Acuerdo("Avanzar en: $tema", r.participantes[i % r.participantes.size]) } })
        }
    }
}
