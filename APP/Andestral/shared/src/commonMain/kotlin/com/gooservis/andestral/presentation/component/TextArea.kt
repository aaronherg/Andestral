package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gooservis.andestral.ui.theme.lapiz
import com.gooservis.andestral.ui.theme.letraTexto
import kotlin.math.min

@Composable
fun TextArea(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    borderRadius: Int = 12,
    borderColor: Brush? = null,
    borderSize: Int = 1,
    textSize: Int = 17,
    horizontalPadding: Int = 16,
    verticalPadding: Int = 14,
    minHeight: Int = 110,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val c = lapiz
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(color = c.grafito, fontSize = textSize.sp, fontFamily = letraTexto(), lineHeight = (textSize * 1.4f).sp),
        cursorBrush = SolidColor(c.grafito),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight.dp)
            .boceto(color = c.suave.copy(alpha = 0.7f), radio = borderRadius.dp, relleno = c.hoja, semilla = label.hashCode())
            .padding(horizontal = horizontalPadding.dp, vertical = verticalPadding.dp),
        decorationBox = { campo ->
            Box {
                if (value.isEmpty()) Texto(label, tamano = textSize, color = c.suave.copy(alpha = 0.8f))
                campo()
            }
        }
    )
}
