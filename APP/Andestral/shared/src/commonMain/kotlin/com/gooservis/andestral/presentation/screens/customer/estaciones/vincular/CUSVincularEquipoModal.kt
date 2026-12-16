package com.gooservis.andestral.presentation.screens.customer.estaciones.vincular

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Fila
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Modal
import com.gooservis.andestral.presentation.component.Titulo

@Composable
fun CUSVincularEquipoModal(codigo: String, onCerrar: () -> Unit) {
    Modal("Vincular un equipo", onCerrar, "Una PC o servidor donde los agentes puedan trabajar") {
        listOf("Instala el programa Andestral Conector en ese equipo.", "Ábrelo y escribe este código. Vence en 15 minutos.", "Los agentes que tengas allí (Claude Code, Codex…) aparecerán solos.").forEachIndexed { i, paso ->
            Fila(paso, "Paso ${i + 1}", Icono.Check)
        }
        Titulo(codigo.ifEmpty { "····-····" }, Modifier.fillMaxWidth(), tamano = 34, alineacion = TextAlign.Center)
        Button("Listo", onCerrar)
    }
}
