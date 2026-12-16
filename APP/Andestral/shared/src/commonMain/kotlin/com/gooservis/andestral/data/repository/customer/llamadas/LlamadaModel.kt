package com.gooservis.andestral.data.repository.customer.llamadas



enum class TipoLlamada(val texto: String) { Entrante("Entrante"), Saliente("Saliente"), Perdida("Perdida") }

data class Llamada(
    val id: Int,
    val miembroId: Int,
    val motivo: String,
    val cuando: String,
    val duracion: String,
    val tipo: TipoLlamada,
    val resumen: String
)

data class Frase(val delAgente: Boolean, val texto: String)
