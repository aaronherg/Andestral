package com.gooservis.andestral.data.repository.customer.sesion



data class Usuario(
    val nombres: String = "Aaron",
    val apellidos: String = "Hernandez",
    val correo: String = "lider@andestral.demo",
    val telefono: String = "809 555 0101",
    val prefijo: String = "+1",
    val pais: String = "DO",
    val documento: String = "",
    val whatsapp: Boolean = true,
    val direccion: String = "",
    val miembroDesde: String = "dic 2026",
    val empresa: String = "GooServis",
    val dosFactores: Boolean = true,
    val huella: Boolean = true
) {
    val completo: String get() = "$nombres $apellidos".trim()
}

data class EstadoSesion(
    val introduccionVista: Boolean = false,
    val activa: Boolean = false,
    val usuario: Usuario = Usuario()
)
