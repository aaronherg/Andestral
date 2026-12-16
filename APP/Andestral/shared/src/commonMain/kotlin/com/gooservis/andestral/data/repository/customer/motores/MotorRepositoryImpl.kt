package com.gooservis.andestral.data.repository.customer.motores

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MotorRepositoryImpl : MotorRepository {
    private val claude = listOf("Claude Fable 5.2", "Claude Opus 5.5", "Claude Sonnet 5.5", "Claude Haiku 5.5")
    private val openai = listOf("Codex", "GPT-6 Luna")
    private val _motores = MutableStateFlow(
        listOf(
            Motor(
                "claude", "Claude", "Anthropic", "Claude Code", claude,
                listOf("Bajo", "Medio", "Alto", "Muy alto", "Máximo"),
                listOf(
                    Opcion("Solo planifica", "Lee y propone; no cambia nada."),
                    Opcion("Pregunta antes de cambiar", "Pide permiso en cada cambio."),
                    Opcion("Edita y pregunta lo delicado", "Cambia archivos; consulta comandos y entregas."),
                    Opcion("Autónomo", "Trabaja solo y entrega para revisión.")
                ),
                conectado = true, computadoraId = 1, habilitados = claude.toSet(), limiteMensual = "100", gastado = 42
            ),
            Motor(
                "openai", "OpenAI", "OpenAI", "Codex", openai,
                listOf("Bajo", "Medio", "Alto", "Muy alto"),
                listOf(
                    Opcion("Solo lectura", "Revisa y responde; no escribe."),
                    Opcion("Escribe en el proyecto", "Cambia archivos de la carpeta del proyecto."),
                    Opcion("Acceso completo", "Puede ejecutar y usar la red sin preguntar.")
                ),
                conectado = true, computadoraId = 1, habilitados = setOf("Codex"), limiteMensual = "50", gastado = 18
            )
        )
    )
    override val motores = _motores.asStateFlow()

    override fun guardar(motor: Motor) = _motores.update { lista -> lista.map { if (it.id == motor.id) motor.copy(conectado = true) else it } }

    override fun desconectar(id: String) = _motores.update { lista ->
        lista.map { if (it.id == id) it.copy(conectado = false, habilitados = emptySet(), pista = "", computadoraId = 0) else it }
    }
}
