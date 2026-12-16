package com.gooservis.andestral.presentation.screens.customer.comunicacion.sala

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.Mensaje
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.IconoLapiz
import com.gooservis.andestral.presentation.component.ModalTexto
import com.gooservis.andestral.presentation.component.OndaVoz
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.boceto
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.min

@Composable
fun Cuadros(state: CUSReunionSalaUiState, viewModel: CUSReunionSalaViewModel) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val total = state.participantes.size + 1
        val grande = state.fijadoId ?: state.hablaId ?: state.participantes.firstOrNull()?.miembro?.id
        if (state.vistaOrador) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.participantes.firstOrNull { it.miembro.id == grande }?.let { Cuadro(it, state, viewModel, Modifier.weight(1f).fillMaxWidth()) }
                Row(Modifier.height(128.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CuadroPropio(state.micro, Modifier.width(150.dp).fillMaxHeight())
                    state.participantes.filter { it.miembro.id != grande }.forEach { Cuadro(it, state, viewModel, Modifier.width(150.dp).fillMaxHeight()) }
                }
            }
        } else {
            val columnas = when {
                total <= 1 -> 1
                maxWidth < 600.dp -> 2
                total <= 4 -> 2
                total <= 9 -> 3
                else -> 4
            }
            val filas = (total + columnas - 1) / columnas
            val alto = ((maxHeight - 10.dp * (filas - 1)) / filas).coerceAtLeast(150.dp)
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                (listOf<Participante?>(null) + state.participantes).chunked(columnas).forEach { fila ->
                    Row(Modifier.fillMaxWidth().height(alto), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        fila.forEach { p ->
                            if (p == null) CuadroPropio(state.micro, Modifier.weight(1f).fillMaxHeight())
                            else Cuadro(p, state, viewModel, Modifier.weight(1f).fillMaxHeight())
                        }
                        repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CuadroPropio(micro: Boolean, modifier: Modifier) {
    Box(modifier.boceto(color = lapiz.tenue, radio = 18.dp, relleno = lapiz.hoja, rayado = lapiz.grafito.copy(alpha = 0.04f), semilla = 909)) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar("Tú", false, tamano = 58.dp)
            Titulo("Tú", tamano = 15)
            Texto("Líder", tamano = 12, color = lapiz.suave)
        }
        IconoLapiz(if (micro) Icono.Microfono else Icono.Silencio, Modifier.align(Alignment.BottomStart).padding(10.dp), color = if (micro) lapiz.suave else lapiz.rojo, tamano = 18.dp)
    }
}

@Composable
private fun Cuadro(p: Participante, state: CUSReunionSalaUiState, viewModel: CUSReunionSalaViewModel, modifier: Modifier) {
    val m = p.miembro
    val habla = state.hablaId == m.id
    var menu by remember { mutableStateOf(false) }
    var encargo by remember { mutableStateOf(false) }
    if (encargo) ModalTexto(
        "Encargar a ${m.nombre}", "¿Qué debe hacer?", "Crear tarea", { viewModel.encargar(m.id, it) }, { encargo = false },
        inicial = state.reunion?.temas?.getOrNull(state.tema).orEmpty()
    )
    val turnoEnCola = state.cola.indexOf(m.id)
    Box(
        modifier
            .boceto(color = if (habla) lapiz.verde else lapiz.tenue, radio = 18.dp, relleno = lapiz.hoja, rayado = if (habla) lapiz.verde.copy(alpha = 0.09f) else Color.Transparent, grosor = if (habla) 2.8.dp else 1.2.dp, semilla = m.id + 910, vivo = habla)
            .clickable { menu = true }
    ) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(m.nombre, m.agente, tamano = if (habla) 66.dp else 56.dp, activo = habla)
            if (habla) OndaVoz(true, Modifier.width(96.dp).height(20.dp))
            Titulo(m.nombre, tamano = 15)
            Texto(p.rol, tamano = 12, color = lapiz.suave, lineas = 1)
        }
        Row(Modifier.align(Alignment.TopStart).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (p.manoLevantada) {
                IconoLapiz(Icono.Mano, color = lapiz.naranja, tamano = 20.dp)
                if (turnoEnCola >= 0) Titulo("${turnoEnCola + 1}", tamano = 13, color = lapiz.naranja)
            }
            p.reaccion?.let { IconoLapiz(it, color = lapiz.verde, tamano = 20.dp) }
        }
        IconoLapiz(Icono.Ajustes, Modifier.align(Alignment.TopEnd).padding(8.dp), color = lapiz.tenue, tamano = 16.dp, descripcion = "Administrar")
        Row(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoLapiz(if (p.silenciado) Icono.Silencio else Icono.Microfono, Modifier.clickable { viewModel.silenciar(m.id) }, color = if (p.silenciado) lapiz.rojo else lapiz.suave, tamano = 18.dp, descripcion = "Silenciar")
            Spacer(Modifier.weight(1f))
            if (p.intervenciones > 0) Texto("${p.intervenciones} ×", tamano = 12, color = lapiz.suave)
        }
        DropdownMenu(menu, { menu = false }, containerColor = lapiz.hoja, modifier = Modifier.widthIn(min = 230.dp)) {
            val opciones = listOf(
                Triple("Dar la palabra ahora", Icono.Mensaje) { viewModel.darPalabra(m.id) },
                Triple(if (p.manoLevantada) "Quitar de la cola" else "Poner en la cola", Icono.Mano) { viewModel.ponerEnCola(m.id) },
                Triple(if (p.silenciado) "Activar micrófono" else "Silenciar", Icono.Silencio) { viewModel.silenciar(m.id) },
                Triple("Pedir un resumen", Icono.Libro) { viewModel.resumen(m.id) },
                Triple("Encargar una tarea", Icono.Bandera) { encargo = true },
                Triple(if (state.fijadoId == m.id) "Dejar de fijar" else "Fijar en grande", Icono.Ojo) { viewModel.fijar(m.id) },
                Triple("Sacar de la reunión", Icono.Salir) { viewModel.sacar(m.id) }
            )
            opciones.forEach { (texto, icono, accion) ->
                DropdownMenuItem(
                    text = { Texto(texto, tamano = 15) },
                    leadingIcon = { IconoLapiz(icono, tamano = 18.dp) },
                    onClick = {
                        menu = false
                        accion()
                    }
                )
            }
        }
    }
}
