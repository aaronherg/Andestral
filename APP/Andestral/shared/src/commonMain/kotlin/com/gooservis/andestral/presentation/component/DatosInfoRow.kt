package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun DatosInfoRow(
    label: String,
    value: String,
    alignment: Alignment.Horizontal = Alignment.CenterHorizontally
) {
    Column(horizontalAlignment = alignment) {
        Texto(label, tamano = 13, color = lapiz.suave)
        SelectionContainer { Titulo(value, tamano = 15) }
    }
}
