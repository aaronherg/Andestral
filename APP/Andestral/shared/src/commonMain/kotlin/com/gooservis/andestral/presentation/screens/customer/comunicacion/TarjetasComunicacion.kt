package com.gooservis.andestral.presentation.screens.customer.comunicacion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.reuniones.Reunion
import com.gooservis.andestral.presentation.component.Avatares
import com.gooservis.andestral.presentation.component.Etiqueta
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun TarjetaReunion(reunion: Reunion, miembros: List<Miembro>, abierta: Boolean, onClick: () -> Unit) {
    val color = if (reunion.pasada) lapiz.grafito else lapiz.azul
    Tarjeta(semilla = reunion.id + 20, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(72.dp)) {
                Titulo(reunion.hora.substringBefore(" "), tamano = 20, color = color)
                Texto(reunion.dia, tamano = 12, color = lapiz.suave, lineas = 1)
            }
            Box(Modifier.width(3.dp).height(54.dp).background(color.copy(alpha = 0.6f)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Titulo(reunion.titulo, tamano = 16)
                Spacer(Modifier.height(4.dp))
                Avatares(miembros.filter { it.id in reunion.participantes })
            }
            Etiqueta(if (reunion.pasada) "Acuerdos" else "Entrar", if (reunion.pasada) lapiz.azul else lapiz.verde)
        }
        AnimatedVisibility(abierta) {
            Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                reunion.acuerdos.forEach { a ->
                    Texto("• ${a.texto} — ${miembros.firstOrNull { it.id == a.responsableId }?.nombre ?: "Sin asignar"}", tamano = 14)
                }
            }
        }
    }
}
