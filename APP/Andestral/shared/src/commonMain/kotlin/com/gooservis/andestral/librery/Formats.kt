package com.gooservis.andestral.librery

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime

fun formatearTelefono(telefono: String?): String {
    if (telefono.isNullOrBlank()) return ""

    val numeros = telefono.filter { it.isDigit() }
    if (numeros.length < 10) return telefono

    val local = numeros.takeLast(10)
    val formateadoLocal =
        "(${local.substring(0, 3)}) - ${local.substring(3, 6)} - ${local.substring(6, 10)}"

    return when (numeros.length) {
        10 -> formateadoLocal
        11 -> "+${numeros.take(1)} $formateadoLocal"
        12 -> "+${numeros.take(2)} $formateadoLocal"
        13 -> "+${numeros.take(3)} $formateadoLocal"
        else -> {
            val prefijo = numeros.dropLast(10)
            "+$prefijo $formateadoLocal"
        }
    }
}

fun formatearMoneda(valor: Double): String {
    if (valor == 0.0) return "0.00"

    val esNegativo = valor < 0
    val absoluto = if (esNegativo) -valor else valor

    val enteroLong = absoluto.toLong()
    val decimal = ((absoluto - enteroLong) * 100).toLong()

    val enteroStr = enteroLong.toString()
    val decimalStr = if (decimal < 10) "0$decimal" else "$decimal"

    val enteroFormateado = enteroStr
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()

    return if (esNegativo) {
        "-$enteroFormateado.$decimalStr"
    } else {
        "$enteroFormateado.$decimalStr"
    }
}

fun formatFecha(
    tipo: String,
    fecha: String?
): String {
    if (fecha.isNullOrBlank()) return ""

    val date = try {
        LocalDateTime.parse(fecha)
    } catch (e: Exception) {
        try {
            LocalDateTime.parse(fecha.replace(" ", "T"))
        } catch (e: Exception) {
            return ""
        }
    }

    return when (tipo.lowercase()) {
        "larga" -> {
            val diaSemana = when (date.dayOfWeek) {
                DayOfWeek.MONDAY -> "Lunes"
                DayOfWeek.TUESDAY -> "Martes"
                DayOfWeek.WEDNESDAY -> "Miercoles"
                DayOfWeek.THURSDAY -> "Jueves"
                DayOfWeek.FRIDAY -> "Viernes"
                DayOfWeek.SATURDAY -> "Sabado"
                DayOfWeek.SUNDAY -> "Domingo"
            }

            val mes = when (date.monthNumber) {
                1 -> "Enero"
                2 -> "Febrero"
                3 -> "Marzo"
                4 -> "Abril"
                5 -> "Mayo"
                6 -> "Junio"
                7 -> "Julio"
                8 -> "Agosto"
                9 -> "Septiembre"
                10 -> "Octubre"
                11 -> "Noviembre"
                12 -> "Diciembre"
                else -> ""
            }

            val dia = if (date.dayOfMonth < 10) {
                "0${date.dayOfMonth}"
            } else {
                "${date.dayOfMonth}"
            }

            "$diaSemana, $dia de $mes de ${date.year}"
        }

        "corta" -> {
            val dia = if (date.dayOfMonth < 10) {
                "0${date.dayOfMonth}"
            } else {
                "${date.dayOfMonth}"
            }

            val mes = if (date.monthNumber < 10) {
                "0${date.monthNumber}"
            } else {
                "${date.monthNumber}"
            }

            "$dia/$mes/${date.year}"
        }

        else -> ""
    }
}

fun formatHora(
    tipo: String,
    fecha: String?
): String {
    if (fecha.isNullOrBlank()) return ""

    val date = try {
        LocalDateTime.parse(fecha)
    } catch (e: Exception) {
        try {
            LocalDateTime.parse(fecha.replace(" ", "T"))
        } catch (e: Exception) {
            return ""
        }
    }

    return when (tipo.lowercase()) {
        "24h" -> {
            val h = if (date.hour < 10) "0${date.hour}" else "${date.hour}"
            val m = if (date.minute < 10) "0${date.minute}" else "${date.minute}"

            "$h:$m"
        }

        "12h" -> {
            val hora = when {
                date.hour == 0 -> 12
                date.hour > 12 -> date.hour - 12
                else -> date.hour
            }

            val h = if (hora < 10) "0$hora" else "$hora"
            val m = if (date.minute < 10) "0${date.minute}" else "${date.minute}"
            val periodo = if (date.hour < 12) "a. m." else "p. m."

            "$h:$m $periodo"
        }

        else -> ""
    }
}
