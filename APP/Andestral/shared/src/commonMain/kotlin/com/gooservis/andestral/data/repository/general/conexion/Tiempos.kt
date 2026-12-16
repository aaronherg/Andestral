package com.gooservis.andestral.data.repository.general.conexion

import com.gooservis.andestral.presentation.component.fechaCorta
import com.gooservis.andestral.presentation.component.fechaDe
import com.gooservis.andestral.presentation.component.hoy
import com.gooservis.andestral.presentation.component.leerFecha
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

fun diaTexto(iso: String?): String {
    val fecha = iso?.take(10)?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return ""
    return when (fecha) {
        hoy() -> "Hoy"
        hoy().minus(1, DateTimeUnit.DAY) -> "Ayer"
        else -> fechaCorta(fecha)
    }
}

fun horaTexto(hora: String?): String {
    val partes = hora?.split(":") ?: return ""
    val h = partes.getOrNull(0)?.toIntOrNull() ?: return ""
    val m = partes.getOrNull(1)?.take(2) ?: "00"
    val doce = if (h % 12 == 0) 12 else h % 12
    return "$doce:$m ${if (h < 12) "a. m." else "p. m."}"
}

fun cuandoTexto(iso: String?): String {
    if (iso == null || iso.length < 16) return ""
    val dia = diaTexto(iso)
    return if (dia == "Hoy" || dia == "Ayer") "$dia ${horaTexto(iso.substring(11, 16))}" else dia
}

fun fechaServidor(texto: String): String? = leerFecha(texto)?.toString()

fun diaServidor(texto: String): String = fechaDe(texto, false).toString()

fun horaServidor(texto: String): String {
    val partes = texto.trim().split(" ", limit = 2)
    val tiempo = partes[0].split(":")
    var h = tiempo.getOrNull(0)?.toIntOrNull() ?: 9
    val m = tiempo.getOrNull(1)?.toIntOrNull() ?: 0
    val sufijo = partes.getOrNull(1).orEmpty().lowercase()
    if (sufijo.startsWith("p") && h < 12) h += 12
    if (sufijo.startsWith("a") && h == 12) h = 0
    return "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
}
