package com.gooservis.andestral.presentation.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gooservis.andestral.ui.theme.lapiz
import com.gooservis.andestral.ui.theme.letraTexto

@Composable
fun Input(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    borderRadius: Int = 12,
    borderColor: Brush? = null,
    borderSize: Int = 1,
    textSize: Int = 17,
    alineacion: TextAlign = TextAlign.Start,
    horizontalPadding: Int = 16,
    verticalPadding: Int = 13,
    type: String = "Text",
    isPassword: Boolean = false,
    isDisabled: Boolean = false,
    modifier: Modifier = Modifier.fillMaxWidth(),
    onFocusChange: (Boolean) -> Unit = {}
) {
    var visible by remember { mutableStateOf(false) }
    var enfocado by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val c = lapiz
    Row(
        modifier = modifier
            .boceto(color = if (enfocado) c.grafito else c.suave.copy(alpha = 0.7f), radio = borderRadius.dp, relleno = c.hoja, grosor = if (enfocado) 2.dp else 1.3.dp, semilla = label.hashCode(), vivo = enfocado)
            .padding(horizontal = horizontalPadding.dp, vertical = verticalPadding.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val estilo = TextStyle(color = if (isDisabled) c.suave else c.grafito, fontSize = textSize.sp, textAlign = alineacion, fontFamily = letraTexto())
        BasicTextField(
            value = value,
            onValueChange = { nuevo -> if (!isDisabled && (type != "Number" || nuevo.all(Char::isDigit))) onValueChange(nuevo) },
            textStyle = estilo,
            cursorBrush = SolidColor(c.grafito),
            singleLine = true,
            visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (type == "Number") KeyboardType.Number else KeyboardType.Text, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            enabled = !isDisabled,
            modifier = Modifier.weight(1f).onFocusChanged { enfocado = it.isFocused; onFocusChange(it.isFocused) },
            decorationBox = { campo ->
                Box {
                    if (value.isEmpty()) Texto(label, tamano = textSize, color = c.suave.copy(alpha = 0.8f), lineas = 1)
                    campo()
                }
            }
        )
        if (isPassword) IconoLapiz(if (visible) Icono.Ojo else Icono.OjoCerrado, Modifier.clickable { visible = !visible }, color = c.suave, tamano = 22.dp, descripcion = "Mostrar contraseña")
        if (isDisabled) IconoLapiz(Icono.Candado, color = c.suave, tamano = 18.dp)
    }
}
