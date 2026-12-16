package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun InputCode(
    value: String,
    onValueChange: (String) -> Unit,
    borderRadius: Int = 12,
    borderColor: Brush? = null,
    borderSize: Int = 1,
    textSize: Int = 24,
    verticalPadding: Int = 10,
    type: String = "Number",
    isDisabled: Boolean = false,
    cantidad: Int = 6,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val total = cantidad.coerceAtLeast(1)
    val foco = remember { FocusRequester() }
    val c = lapiz
    LaunchedEffect(Unit) { foco.requestFocus() }
    BasicTextField(
        value = value,
        onValueChange = { nuevo ->
            if (!isDisabled && (type != "Number" || nuevo.all(Char::isDigit))) onValueChange(nuevo.take(total).uppercase())
        },
        enabled = !isDisabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (type == "Number") KeyboardType.Number else KeyboardType.Text),
        modifier = modifier.focusRequester(foco),
        decorationBox = {
            BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                val celda = minOf(52.dp, (maxWidth - 8.dp * (total - 1)) / total)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(total) { i ->
                        val activa = i == value.length
                        Box(
                            Modifier.size(celda, celda * 1.18f).boceto(color = if (activa) c.grafito else c.suave.copy(alpha = 0.6f), radio = borderRadius.dp, relleno = c.hoja, grosor = if (activa) 2.2.dp else 1.3.dp, semilla = i + 40, vivo = activa),
                            contentAlignment = Alignment.Center
                        ) { Titulo(value.getOrNull(i)?.toString().orEmpty(), tamano = textSize) }
                    }
                }
            }
        }
    )
}
