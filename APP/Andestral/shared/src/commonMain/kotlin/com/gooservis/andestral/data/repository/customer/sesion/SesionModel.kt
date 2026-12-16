package com.gooservis.andestral.data.repository.customer.sesion

import kotlinx.serialization.Serializable

@Serializable
data class Usuario(
    val nombres: String = "",
    val apellidos: String = "",
    val correo: String = "",
    val telefono: String = "",
    val prefijo: String = "+1",
    val pais: String = "DO",
    val documento: String = "",
    val whatsapp: Boolean = true,
    val direccion: String = "",
    val miembroDesde: String = "",
    val empresa: String = "",
    val dosFactores: Boolean = false,
    val huella: Boolean = false,
    val fechaCreacion: String = ""
) {
    val completo: String get() = "$nombres $apellidos".trim()
}

data class EstadoSesion(
    val lista: Boolean = false,
    val introduccionVista: Boolean = false,
    val activa: Boolean = false,
    val usuario: Usuario = Usuario()
)

data class Registro(
    val nombres: String,
    val apellidos: String,
    val correo: String,
    val clave: String,
    val empresa: String,
    val pais: String,
    val prefijo: String,
    val telefono: String
)

data class SesionAbierta(val id: Int, val nombre: String, val detalle: String, val computadora: Boolean, val actual: Boolean)

data class AccesoCuenta(val equipo: String, val metodo: String, val lugar: String, val cuando: String, val permitido: Boolean)

data class EstadoSeguridad(val sesiones: List<SesionAbierta> = emptyList(), val accesos: List<AccesoCuenta> = emptyList())
