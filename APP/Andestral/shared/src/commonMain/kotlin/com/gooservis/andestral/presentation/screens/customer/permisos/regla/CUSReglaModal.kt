package com.gooservis.andestral.presentation.screens.customer.permisos.regla

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.Modal
import com.gooservis.andestral.presentation.component.TextArea

@Composable
fun CUSReglaModal(onGuardar: (String, String) -> Unit, onCerrar: () -> Unit) {
    var titulo by remember { mutableStateOf("") }
    var detalle by remember { mutableStateOf("") }
    Modal("Nueva regla", onCerrar, "Algo que todo el equipo debe cumplir") {
        Input(titulo, { titulo = it }, "Nombre de la regla")
        TextArea(detalle, { detalle = it }, "¿Qué debe cumplirse y cuándo?")
        Button("Guardar regla", {
            onGuardar(titulo.trim(), detalle.trim())
            onCerrar()
        }, enabled = titulo.isNotBlank() && detalle.isNotBlank())
    }
}
