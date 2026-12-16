package com.gooservis.andestral.presentation.screens.customer.proyectos.tarea

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.EstadoTarea
import com.gooservis.andestral.data.repository.customer.proyectos.Mensaje
import com.gooservis.andestral.data.repository.customer.proyectos.Prioridad
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Chip
import com.gooservis.andestral.presentation.component.Dialogo
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.LineaBitacora
import com.gooservis.andestral.presentation.component.Marca
import com.gooservis.andestral.presentation.component.ModalTexto
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.SelectorFecha
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.colorEstado
import com.gooservis.andestral.presentation.component.colorPrioridad
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSTareaScreen(tareaId: Int, onRetroceder: () -> Unit, viewModel: CUSTareaViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(tareaId) { viewModel.cargar(tareaId) }
    var nuevoPaso by remember { mutableStateOf(false) }
    var intervenir by remember { mutableStateOf(false) }
    var borrar by remember { mutableStateOf(false) }
    val t = state.tarea ?: return
    val proyecto = state.proyecto ?: return
    val creador = state.miembros.firstOrNull { it.id == t.creadaPor }?.nombre ?: "ti"
    Pantalla(t.titulo, "${proyecto.nombre} · creada por $creador", onRetroceder, Icono.Basura, "", { borrar = true }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnilloProgreso(t.avance, tamano = 118.dp, color = colorEstado(t.estado), detalle = t.estado.texto)
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (t.descripcion.isNotBlank()) Texto(t.descripcion, color = lapiz.suave)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectorFecha(t.inicio, "Inicio", { viewModel.fechas(it, t.fin) }, Modifier.weight(1f))
                    SelectorFecha(t.fin, "Finalizó", { viewModel.fechas(t.inicio, it) }, Modifier.weight(1f))
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EstadoTarea.entries.forEach { Chip(it.texto, it == t.estado, { viewModel.estado(it) }, colorEstado(it)) }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Prioridad.entries.forEach { Chip("Prioridad ${it.texto.lowercase()}", it == t.prioridad, { viewModel.prioridad(it) }, colorPrioridad(it), Icono.Bandera) }
        }
        if (t.estado != EstadoTarea.Hecha) Button("Poner a trabajar", viewModel::trabajar, icono = Icono.Chispa)
        Titulo("Responsables", tamano = 18)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.miembros.filter { it.id in proyecto.integrantes || it.id in t.responsables }.forEach { m ->
                Chip(m.nombre, m.id in t.responsables, { viewModel.responsable(m) }, lapiz.verde, if (m.agente) Icono.Agente else Icono.Persona)
            }
        }
        Titulo("Pasos", tamano = 18)
        t.pasos.forEachIndexed { i, p ->
            Row(Modifier.fillMaxWidth().clickable { viewModel.paso(i) }.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Marca(p.hecho, { viewModel.paso(i) })
                Spacer(Modifier.width(12.dp))
                Texto(p.texto, tamano = 16, color = if (p.hecho) lapiz.suave else lapiz.grafito)
            }
        }
        Button("Agregar paso", { nuevoPaso = true }, principal = false, icono = Icono.Mas)
        Titulo("Bitácora de intervenciones", tamano = 18)
        t.notas.forEach { nota -> LineaBitacora(state.miembros.firstOrNull { it.id == nota.autorId }, nota) }
        Button("Intervenir", { intervenir = true }, icono = Icono.Mensaje)
    }
    if (nuevoPaso) ModalTexto("Nuevo paso", "¿Qué falta por hacer?", "Agregar", viewModel::nuevoPaso, { nuevoPaso = false })
    if (intervenir) ModalTexto("Intervenir", "Escribe lo que hiciste, viste o necesitas", "Anotar en la bitácora", viewModel::comentar, { intervenir = false }, descripcion = t.titulo)
    if (borrar) Dialogo("¿Eliminar la tarea?", t.titulo, "Eliminar", {
        borrar = false
        viewModel.eliminar(onRetroceder)
    }, { borrar = false }, peligro = true)
}
