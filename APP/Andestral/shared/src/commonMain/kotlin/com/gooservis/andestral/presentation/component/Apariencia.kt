package com.gooservis.andestral.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.TemaApp
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun ControlesApariencia() {
    val giro by animateFloatAsState(if (TemaApp.oscuro) 360f else 0f, spring(dampingRatio = .6f, stiffness = 200f))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(50.dp)
                .boceto(color = if (TemaApp.oscuro) lapiz.azul else lapiz.naranja, radio = 25.dp, relleno = lapiz.hoja, rayado = (if (TemaApp.oscuro) lapiz.azul else lapiz.naranja).copy(alpha = 0.25f), grosor = 2.dp, semilla = 850)
                .clickable { TemaApp.oscuro = !TemaApp.oscuro },
            contentAlignment = Alignment.Center
        ) {
            IconoLapiz(if (TemaApp.oscuro) Icono.Luna else Icono.Sol, Modifier.graphicsLayer { rotationZ = giro }, tamano = 28.dp, descripcion = "Cambiar tema")
        }
        Row(
            Modifier.weight(1f)
                .boceto(color = if (TemaApp.movimiento) lapiz.verde else lapiz.tenue, radio = 25.dp, relleno = lapiz.hoja, rayado = if (TemaApp.movimiento) lapiz.verde.copy(alpha = 0.18f) else Color.Transparent, semilla = 851, vivo = TemaApp.movimiento)
                .clickable { TemaApp.movimiento = !TemaApp.movimiento }
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconoLapiz(Icono.Editar, color = if (TemaApp.movimiento) lapiz.verde else lapiz.suave, tamano = 18.dp)
            Spacer(Modifier.width(8.dp))
            Texto("Trazo con vida", tamano = 13, lineas = 1)
        }
    }
}
