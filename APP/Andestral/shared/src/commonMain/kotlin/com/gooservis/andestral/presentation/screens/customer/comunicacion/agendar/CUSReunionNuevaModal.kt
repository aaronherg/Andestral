package com.gooservis.andestral.presentation.screens.customer.comunicacion.agendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.Modal
import com.gooservis.andestral.presentation.component.SelectorFecha
import com.gooservis.andestral.presentation.component.SelectorHora
import com.gooservis.andestral.presentation.component.SelectorMiembros
import com.gooservis.andestral.presentation.component.TextArea
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun CUSReunionNuevaModal(miembros: List<Miembro>, onAgendar: (String, String, String, String, Set<Int>) -> Unit, onCerrar: () -> Unit) {
    var titulo by remember { mutableStateOf("") }
    var dia by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var temas by remember { mutableStateOf("") }
    var elegidos by remember { mutableStateOf(setOf<Int>()) }
    Modal("Agendar reunión", onCerrar, "Cuándo y quiénes participan", ancho = 600.dp) {
        Input(titulo, { titulo = it }, "Tema de la reunión")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SelectorFecha(dia, "Día", { dia = it }, Modifier.weight(1f))
            SelectorHora(hora, "Hora", { hora = it }, Modifier.weight(1f))
        }
        TextArea(temas, { temas = it }, "Orden del día, un tema por línea", minHeight = 80)
        Texto("Participantes", color = lapiz.suave)
        SelectorMiembros(miembros, elegidos) { elegidos = it }
        Button("Agendar", {
            onAgendar(titulo.trim(), dia, hora, temas, elegidos)
            onCerrar()
        }, enabled = titulo.isNotBlank() && dia.isNotBlank() && hora.isNotBlank() && elegidos.isNotEmpty())
    }
}
