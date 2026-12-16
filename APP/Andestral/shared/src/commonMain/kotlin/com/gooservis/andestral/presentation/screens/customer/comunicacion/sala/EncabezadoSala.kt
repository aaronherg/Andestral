package com.gooservis.andestral.presentation.screens.customer.comunicacion.sala

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.reuniones.Reunion
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.Chip
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.IconoLapiz
import com.gooservis.andestral.presentation.component.Punto
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.boceto
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.max

@Composable
fun EncabezadoSala(state: CUSReunionSalaUiState, reunion: Reunion, onRetroceder: () -> Unit, onTema: () -> Unit, onVista: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconoLapiz(Icono.Atras, Modifier.clickable(onClick = onRetroceder).padding(6.dp), tamano = 28.dp, descripcion = "Salir de la sala")
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f)) {
            Titulo(reunion.titulo, tamano = 19)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Punto(lapiz.rojo, 8.dp)
                Spacer(Modifier.width(6.dp))
                Texto("${(state.segundos / 60).toString().padStart(2, '0')}:${(state.segundos % 60).toString().padStart(2, '0')} · ${state.participantes.size + 1} en la sala", tamano = 13, color = lapiz.suave)
            }
        }
        if (reunion.temas.isNotEmpty()) Row(Modifier.clickable(onClick = onTema), verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.End) {
                Texto("Tema ${state.tema + 1}/${reunion.temas.size}", tamano = 12, color = lapiz.suave)
                Texto(reunion.temas[state.tema], tamano = 14, lineas = 1)
            }
            Spacer(Modifier.width(8.dp))
            AnilloProgreso((state.tema + 1f) / reunion.temas.size, tamano = 42.dp, color = lapiz.azul, texto = "${state.tema + 1}")
        }
        Spacer(Modifier.width(10.dp))
        Chip(if (state.vistaOrador) "Cuadros" else "Orador", false, onVista)
    }
}

@Composable
fun Subtitulo(state: CUSReunionSalaUiState, modifier: Modifier) {
    val quien = state.participantes.firstOrNull { it.miembro.id == state.hablaId } ?: return
    Column(modifier.padding(10.dp).widthIn(max = 620.dp).boceto(radio = 16.dp, relleno = lapiz.hoja, semilla = 901).padding(horizontal = 16.dp, vertical = 8.dp)) {
        Texto(quien.miembro.nombre, tamano = 12, color = lapiz.verde)
        Texto(state.fraseActual, tamano = 16, alineacion = TextAlign.Center)
    }
}
