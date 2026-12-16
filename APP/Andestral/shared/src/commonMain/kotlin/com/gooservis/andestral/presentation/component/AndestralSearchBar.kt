package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gooservis.andestral.ui.theme.lapiz
import com.gooservis.andestral.ui.theme.letraTexto

@Composable
fun AndestralSearchBar(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().boceto(color = lapiz.suave, radio = 18.dp, relleno = lapiz.hoja, semilla = 17).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconoLapiz(Icono.Buscar, color = lapiz.suave, tamano = 20.dp)
        Spacer(Modifier.width(10.dp))
        BasicTextField(value, onValueChange, Modifier.weight(1f), singleLine = true, cursorBrush = SolidColor(lapiz.grafito), textStyle = TextStyle(color = lapiz.grafito, fontSize = 16.sp, fontFamily = letraTexto()), decorationBox = { campo ->
            Box {
                if (value.isBlank()) Texto("Buscar", color = lapiz.suave)
                campo()
            }
        })
        if (value.isNotBlank()) IconoLapiz(Icono.Cerrar, Modifier.clickable { onValueChange("") }, color = lapiz.suave, tamano = 16.dp)
    }
}
