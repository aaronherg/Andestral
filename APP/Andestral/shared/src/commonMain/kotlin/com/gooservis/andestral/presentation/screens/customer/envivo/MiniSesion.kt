package com.gooservis.andestral.presentation.screens.customer.envivo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.reuniones.Reunion
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.BotonRedondo
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.IconoLapiz
import com.gooservis.andestral.presentation.component.Punto
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.boceto
import com.gooservis.andestral.presentation.screens.customer.comunicacion.encurso.CUSLlamadaEnCursoViewModel
import com.gooservis.andestral.presentation.screens.customer.comunicacion.sala.CUSReunionSalaViewModel
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun MiniSesion(
    llamada: CUSLlamadaEnCursoViewModel,
    reunion: CUSReunionSalaViewModel,
    verLlamada: Boolean,
    verReunion: Boolean,
    onLlamada: (Int) -> Unit,
    onReunion: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val enLlamada by llamada.uiState.collectAsState()
    val enReunion by reunion.uiState.collectAsState()
    Column(
        modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(12.dp).width(290.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val miembro = enLlamada.miembro
        if (verLlamada && miembro != null) TarjetaEnVivo(
            titulo = miembro.nombre,
            segundos = enLlamada.segundos,
            detalle = enLlamada.frases.lastOrNull()?.texto ?: "Llamada en curso",
            silenciado = enLlamada.silenciado,
            avatar = { Avatar(miembro.nombre, miembro.agente, tamano = 40.dp, activo = true) },
            onAbrir = { onLlamada(miembro.id) },
            onMicro = llamada::silenciar,
            onColgar = llamada::colgar
        )
        val sala = enReunion.reunion
        if (verReunion && sala != null) TarjetaEnVivo(
            titulo = sala.titulo,
            segundos = enReunion.segundos,
            detalle = enReunion.participantes.firstOrNull { it.miembro.id == enReunion.hablaId }?.let { "Habla ${it.miembro.nombre}" } ?: "Reunión en curso",
            silenciado = !enReunion.micro,
            avatar = { IconoLapiz(Icono.Reunion, color = lapiz.verde, tamano = 36.dp) },
            onAbrir = { onReunion(sala.id) },
            onMicro = reunion::micro,
            onColgar = reunion::salir
        )
    }
}

@Composable
private fun TarjetaEnVivo(
    titulo: String,
    segundos: Int,
    detalle: String,
    silenciado: Boolean,
    avatar: @Composable () -> Unit,
    onAbrir: () -> Unit,
    onMicro: () -> Unit,
    onColgar: () -> Unit
) {
    val entrada = remember { Animatable(0f) }
    LaunchedEffect(Unit) { entrada.animateTo(1f, spring(dampingRatio = .7f, stiffness = 350f)) }
    Column(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = (1f - entrada.value) * 420f
                alpha = entrada.value.coerceIn(0f, 1f)
            }
            .boceto(color = lapiz.verde, radio = 18.dp, relleno = lapiz.hoja, grosor = 2.4.dp, semilla = titulo.hashCode(), vivo = true)
            .clickable(onClick = onAbrir)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            avatar()
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Titulo(titulo, tamano = 15)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Punto(lapiz.rojo, 7.dp)
                    Spacer(Modifier.width(5.dp))
                    Texto("${(segundos / 60).toString().padStart(2, '0')}:${(segundos % 60).toString().padStart(2, '0')} · toca para volver", tamano = 12, color = lapiz.suave)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Texto(detalle, tamano = 13, color = lapiz.suave, lineas = 2)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.End)) {
            BotonRedondo(if (silenciado) Icono.Silencio else Icono.Microfono, onMicro, activo = silenciado, tamano = 38.dp)
            BotonRedondo(Icono.Colgar, onColgar, color = lapiz.rojo, activo = true, tamano = 38.dp)
        }
    }
}
