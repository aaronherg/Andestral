package com.gooservis.andestral.presentation.screens.customer.proyectos.detalle.trabajo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.trabajo.Entrega
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Etiqueta
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Modal
import com.gooservis.andestral.presentation.component.TextArea
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun CUSEntregaModal(entrega: Entrega, state: CUSTrabajoUiState, onResolver: (Boolean, String) -> Unit, onCerrar: () -> Unit) {
    var motivo by remember { mutableStateOf("") }
    val autor = state.miembros.firstOrNull { it.id == entrega.autorId }
    Modal("Revisar entrega", onCerrar, "${autor?.nombre.orEmpty()} · ${entrega.rama}", ancho = 600.dp) {
        Texto(entrega.resumen, tamano = 16)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Etiqueta("${entrega.archivos.size} archivos", icono = Icono.Libro)
            Etiqueta("+${entrega.agregadas}", lapiz.verde)
            Etiqueta("−${entrega.quitadas}", lapiz.rojo)
        }
        entrega.archivos.forEach { Texto("• $it", tamano = 14, color = lapiz.suave) }
        TextArea(motivo, { motivo = it }, "Comentario (obligatorio si la devuelves)", minHeight = 80)
        Button("Aprobar e integrar", {
            onResolver(true, motivo.trim())
            onCerrar()
        }, icono = Icono.Check)
        Button("Devolver con cambios", {
            onResolver(false, motivo.trim())
            onCerrar()
        }, enabled = motivo.isNotBlank(), peligro = true, principal = false, icono = Icono.Atras)
    }
}
