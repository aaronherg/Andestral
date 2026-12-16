package com.gooservis.andestral.data.repository.customer.llamadas

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LlamadaRepositoryImpl : LlamadaRepository {
    private val _llamadas = MutableStateFlow(
        listOf(
            Llamada(1, 1, "Autorización para publicar", "Hoy 11:20 a. m.", "3 min", TipoLlamada.Entrante, "Atlas pidió permiso para subir la versión de prueba. Quedó aprobada."),
            Llamada(2, 2, "Estado del proyecto", "Hoy 9:05 a. m.", "6 min", TipoLlamada.Saliente, "Nova explicó el avance: falta la pantalla de reuniones."),
            Llamada(3, 3, "Duda sobre el color", "Ayer 4:40 p. m.", "—", TipoLlamada.Perdida, "Lumen quería confirmar el color de las alertas."),
            Llamada(4, 5, "Cliente esperando respuesta", "Lunes 2:15 p. m.", "2 min", TipoLlamada.Entrante, "María pidió apoyo con un cliente.")
        )
    )
    override val llamadas = _llamadas.asStateFlow()

    override fun conversacion(miembroId: Int) = listOf(
        Frase(true, "Hola, líder. Te llamo porque necesito tu visto bueno."),
        Frase(false, "Cuéntame, ¿qué necesitas?"),
        Frase(true, "La versión de prueba está lista y todas las revisiones pasaron."),
        Frase(false, "¿Queda algo pendiente?"),
        Frase(true, "Solo publicar. Si me autorizas, lo hago ahora y te aviso al terminar."),
        Frase(false, "Adelante.")
    )

    override fun registrar(llamada: Llamada) = _llamadas.update { lista -> listOf(llamada.copy(id = lista.maxOf { it.id } + 1)) + lista }
}
