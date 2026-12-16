package com.gooservis.andestral.presentation.screens.customer.comunicacion

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.reuniones.Reunion
import com.gooservis.andestral.presentation.component.Punto
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.boceto
import com.gooservis.andestral.presentation.component.fecha
import com.gooservis.andestral.presentation.component.fechaDe
import com.gooservis.andestral.presentation.component.hoy
import com.gooservis.andestral.ui.theme.lapiz
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

@Composable
fun SemanaAgenda(reuniones: List<Reunion>, elegido: LocalDate?, onDia: (LocalDate) -> Unit) {
    val nombres = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(10) { i ->
            val fecha = hoy().plus(i, DateTimeUnit.DAY)
            val cantidad = reuniones.count { fechaDe(it.dia, it.pasada) == fecha }
            val marcado = fecha == elegido
            val color = if (marcado) lapiz.azul else if (i == 0) lapiz.grafito else lapiz.tenue
            Column(
                Modifier.width(76.dp)
                    .boceto(color = color, radio = 18.dp, relleno = lapiz.hoja, rayado = if (marcado) lapiz.azul.copy(alpha = 0.25f) else Color.Transparent, grosor = if (marcado || i == 0) 2.dp else 1.2.dp, semilla = i + 970)
                    .clickable { onDia(fecha) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Texto(if (i == 0) "Hoy" else nombres[fecha.dayOfWeek.ordinal], tamano = 13, color = lapiz.suave)
                Titulo("${fecha.day}", tamano = 24)
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.height(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    repeat(cantidad.coerceAtMost(3)) { Punto(lapiz.azul, 6.dp) }
                }
            }
        }
    }
}
