package com.gooservis.andestral.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.min

@Composable
fun Select(
    selectedOption: String,
    onOptionChange: (String) -> Unit,
    titulo: String,
    options: List<Pair<String, String>>,
    borderRadius: Int = 12,
    borderColor: Brush? = null,
    borderSize: Int = 1,
    textSize: Int = 17,
    iconSize: Int = 20,
    verticalPadding: Int = 13,
    modifier: Modifier = Modifier,
    isDisabled: Boolean = false
) {
    var abierto by remember { mutableStateOf(false) }
    val c = lapiz
    Box(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .boceto(color = c.suave.copy(alpha = 0.7f), radio = borderRadius.dp, relleno = c.hoja, semilla = titulo.hashCode())
                .clickable(enabled = !isDisabled) { abierto = true }
                .padding(horizontal = 16.dp, vertical = verticalPadding.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val elegida = options.firstOrNull { it.first == selectedOption }?.second
            Texto(elegida ?: titulo, Modifier.weight(1f), tamano = textSize, color = if (elegida == null) c.suave else c.grafito)
            IconoLapiz(if (isDisabled) Icono.Candado else Icono.Abajo, color = c.suave, tamano = iconSize.dp)
        }
        DropdownMenu(abierto && !isDisabled, { abierto = false }, containerColor = c.hoja, modifier = Modifier.widthIn(min = 240.dp).boceto(radio = 8.dp, semilla = 5)) {
            options.forEach { (valor, texto) ->
                DropdownMenuItem(text = { Texto(texto, tamano = textSize) }, onClick = { onOptionChange(valor); abierto = false })
            }
        }
    }
}
