package com.gooservis.andestral.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderRadius: Int = 14,
    borderSize: Int = 1,
    verticalPadding: Int = 12,
    borderColor: Brush? = null,
    textSize: Int = 17,
    enabled: Boolean = true,
    principal: Boolean = true,
    peligro: Boolean = false,
    icono: Icono? = null
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(if (presionado) 0.96f else 1f, spring(dampingRatio = 0.5f, stiffness = 600f))
    val base = if (peligro) lapiz.rojo else lapiz.grafito
    val color = if (enabled) base else lapiz.tenue
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .graphicsLayer { scaleX = escala; scaleY = escala }
            .boceto(color = color, radio = borderRadius.dp, rayado = if (principal) color.copy(alpha = if (presionado) 0.34f else 0.18f) else Color.Transparent, grosor = (borderSize + 0.7f).dp, semilla = text.hashCode())
            .clickable(interactionSource = interaccion, indication = null, enabled = enabled, onClick = onClick)
            .padding(vertical = verticalPadding.dp, horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icono != null) {
            IconoLapiz(icono, color = color, tamano = 20.dp)
            Spacer(Modifier.width(8.dp))
        }
        Titulo(text, tamano = textSize, color = color, alineacion = TextAlign.Center)
    }
}
