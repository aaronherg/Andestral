package com.gooservis.andestral.data.repository.customer.trabajo

import com.gooservis.andestral.librery.estado

data class Computadora(val id: Int, val nombre: String, val sistema: String, val conectada: Boolean, val motores: List<String>)

data class EspacioTrabajo(
    val proyectoId: Int,
    val computadoraId: Int,
    val revisionObligatoria: Boolean = true
)

enum class EstadoEntrega(val texto: String) { Trabajando("Trabajando"), EnRevision("Espera tu revisión"), Integrada("Integrada"), Devuelta("Devuelta") }

data class Entrega(
    val id: Int,
    val proyectoId: Int,
    val tareaId: Int,
    val autorId: Int,
    val rama: String,
    val resumen: String,
    val archivos: List<String> = emptyList(),
    val agregadas: Int = 0,
    val quitadas: Int = 0,
    val estado: EstadoEntrega = EstadoEntrega.Trabajando,
    val motivo: String = ""
)
