package com.gooservis.andestral.data.repository.customer.motores



const val ACCESO_EQUIPO = "Mi plan, en un equipo"
const val ACCESO_API = "API key"

data class Opcion(val nombre: String, val detalle: String)

data class Motor(
    val id: String,
    val nombre: String,
    val empresa: String,
    val programa: String,
    val modelos: List<String>,
    val esfuerzos: List<String>,
    val modos: List<Opcion>,
    val conectado: Boolean = false,
    val acceso: String = ACCESO_EQUIPO,
    val computadoraId: Int = 0,
    val habilitados: Set<String> = emptySet(),
    val pista: String = "",
    val organizacion: String = "",
    val proyecto: String = "",
    val limiteMensual: String = "",
    val gastado: Int = 0
)
