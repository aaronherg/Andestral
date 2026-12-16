package com.gooservis.andestral.presentation.screens.customer.proyectos.detalle

import com.gooservis.andestral.data.repository.customer.proyectos.LIDER
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.Mensaje
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.BotonRedondo
import com.gooservis.andestral.presentation.component.BurbujaFrase
import com.gooservis.andestral.presentation.component.Fila
import com.gooservis.andestral.presentation.component.Garabato
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.TextArea
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Vacio
import com.gooservis.andestral.presentation.component.colorEstado
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun ConversacionProyecto(state: CUSProyectoDetalleUiState, proyecto: Proyecto, filtro: Filtro, onFiltro: (Filtro) -> Unit, onEnviar: (String) -> Unit, onTarea: (Int) -> Unit) {
    var texto by remember { mutableStateOf("") }
    val autores = listOf(LIDER to "Tú") + state.miembros.filter { it.id in proyecto.integrantes }.map { it.id to it.nombre }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        BarraFiltros(filtro, onFiltro, personas = autores)
        if (proyecto.mensajes.isEmpty()) Vacio("Habla con tu equipo", "Cuenta qué necesitas y un agente con permiso lo convierte en tareas.", Icono.Mensaje)
        proyecto.mensajes.filter { filtro.texto(it.texto) && filtro.persona(it.autorId) }.forEach { mensaje ->
            val autor = state.miembros.firstOrNull { it.id == mensaje.autorId }
            BurbujaFrase(autor?.nombre ?: "Tú", mensaje.texto, autor != null)
            mensaje.tareas.forEach { id ->
                state.tareas.firstOrNull { it.id == id }?.let { t ->
                    Fila(
                        t.titulo, state.miembros.filter { it.id in t.responsables }.joinToString { it.nombre },
                        semilla = t.id, color = colorEstado(t.estado), onClick = { onTarea(t.id) },
                        final = { AnilloProgreso(t.avance, tamano = 40.dp, color = colorEstado(t.estado)) }
                    )
                }
            }
        }
        state.escribiendo?.let {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Garabato(Modifier.size(34.dp))
                Spacer(Modifier.width(10.dp))
                Texto("$it está escribiendo…", color = lapiz.suave)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TextArea(texto, { texto = it }, "Ej.: diseñar la pantalla de pagos y probarla en Android", modifier = Modifier.weight(1f), minHeight = 56)
            BotonRedondo(Icono.Enviar, {
                onEnviar(texto)
                texto = ""
            }, tamano = 54.dp)
        }
    }
}
