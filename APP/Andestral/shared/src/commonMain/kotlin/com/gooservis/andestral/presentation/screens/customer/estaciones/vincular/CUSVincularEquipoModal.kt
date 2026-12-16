package com.gooservis.andestral.presentation.screens.customer.estaciones.vincular

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Fila
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.Modal
import com.gooservis.andestral.presentation.component.Titulo

@Composable
fun CUSVincularEquipoModal(onVincular: (String) -> Unit, onCerrar: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    val codigo = remember { List(2) { (1000..9999).random() }.joinToString("-") }
    Modal("Vincular un equipo", onCerrar, "Una PC o servidor donde los agentes puedan trabajar") {
        listOf("Instala el programa Andestral Conector en ese equipo.", "Ábrelo y escribe este código.", "Los agentes que tengas allí (Claude Code, Codex…) aparecerán solos.").forEachIndexed { i, paso ->
            Fila(paso, "Paso ${i + 1}", Icono.Check)
        }
        Titulo(codigo, Modifier.fillMaxWidth(), tamano = 34, alineacion = TextAlign.Center)
        Input(nombre, { nombre = it }, "Nombre para reconocer el equipo")
        Button("Ya escribí el código", {
            onVincular(nombre.trim())
            onCerrar()
        }, enabled = nombre.isNotBlank())
    }
}
