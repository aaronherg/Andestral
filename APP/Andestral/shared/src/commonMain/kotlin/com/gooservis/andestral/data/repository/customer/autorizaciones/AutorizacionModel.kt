package com.gooservis.andestral.data.repository.customer.autorizaciones

import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.librery.estado

enum class EstadoAutorizacion(val texto: String) { Pendiente("Pendiente"), Aprobada("Aprobada"), Negada("Negada") }

data class Autorizacion(
    val id: Int,
    val solicitanteId: Int,
    val titulo: String,
    val motivo: String,
    val urgente: Boolean,
    val cuando: String,
    val cadena: List<String>,
    val estado: EstadoAutorizacion = EstadoAutorizacion.Pendiente
)

data class Registro(val id: Int, val quien: String, val accion: String, val cuando: String)
