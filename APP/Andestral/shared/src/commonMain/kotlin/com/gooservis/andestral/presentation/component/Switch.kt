package com.gooservis.andestral.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeColor: Color = lapiz.verde,
    inactiveColor: Color = Color.Transparent,
    thumbColor: Color = lapiz.grafito
) {
    val posicion by animateDpAsState(if (checked) 28.dp else 3.dp, spring(dampingRatio = 0.6f, stiffness = 500f))
    Box(
        modifier = modifier
            .size(54.dp, 30.dp)
            .boceto(color = if (enabled) lapiz.grafito else lapiz.tenue, radio = 15.dp, relleno = lapiz.hoja, rayado = if (checked) activeColor.copy(alpha = 0.75f) else inactiveColor, semilla = 21)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
    ) {
        Box(Modifier.offset(x = posicion, y = 4.dp).size(22.dp).boceto(color = thumbColor, radio = 11.dp, relleno = lapiz.hoja, semilla = 22))
    }
}
