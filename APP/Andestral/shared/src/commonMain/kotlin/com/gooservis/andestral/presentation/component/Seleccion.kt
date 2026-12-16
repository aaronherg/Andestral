package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun Marca(activa: Boolean, onCambio: () -> Unit, modifier: Modifier = Modifier, color: Color = lapiz.verde) {
    Box(
        modifier.size(30.dp).boceto(color = if (activa) color else lapiz.tenue, radio = 15.dp, rayado = if (activa) color.copy(alpha = 0.3f) else Color.Transparent, semilla = 31).clickable(onClick = onCambio),
        contentAlignment = Alignment.Center
    ) {
        if (activa) IconoLapiz(Icono.Check, color = color, tamano = 18.dp)
    }
}

@Composable
fun Chip(texto: String, activo: Boolean, onClick: () -> Unit, color: Color = lapiz.grafito, icono: Icono? = null) {
    val tinta = if (activo) color else lapiz.suave
    Row(
        Modifier
            .boceto(color = if (activo) color else lapiz.tenue.copy(alpha = 0.7f), radio = 18.dp, rayado = if (activo) color.copy(alpha = 0.14f) else Color.Transparent, semilla = texto.hashCode())
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icono != null) {
            IconoLapiz(icono, color = tinta, tamano = 15.dp)
            Spacer(Modifier.width(6.dp))
        }
        Texto(texto, tamano = 14, color = tinta, lineas = 1)
    }
}
