package com.gooservis.andestral.presentation.screens.customer.comunicacion.entrante

import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import org.koin.compose.koinInject
import com.gooservis.andestral.shared.crearAltavoz
import com.gooservis.andestral.data.repository.customer.voz.VozRepository
import com.gooservis.andestral.data.repository.customer.llamadas.LlamadaRepository
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.BotonRedondo
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.boceto
import com.gooservis.andestral.presentation.component.insetsApp
import com.gooservis.andestral.presentation.component.papel
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSLlamadaEntranteScreen(miembroId: Int, onContestar: () -> Unit, onRechazar: () -> Unit, viewModel: CUSLlamadaEntranteViewModel = koinViewModel()) {
    val miembros by viewModel.miembros.collectAsState()
    val miembro = miembros.firstOrNull { it.id == miembroId } ?: return
    val voces = koinInject<VozRepository>()
    val llamadas = koinInject<LlamadaRepository>()
    val altavoz = remember { crearAltavoz() }
    LaunchedEffect(miembroId) {
        val audio = voces.muestra(miembro.voz, "Hola, soy ${miembro.nombre}. Te estoy llamando.")
        if (audio.isNotEmpty()) altavoz.reproducir(audio)
    }
    val transicion = rememberInfiniteTransition()
    val pulso by transicion.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart))
    Column(Modifier.fillMaxSize().papel().insetsApp().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))
            Texto("Llamada entrante", tamano = 18, color = lapiz.suave)
            Titulo(miembro.nombre, tamano = 38)
        }
        Box(Modifier.size(280.dp), contentAlignment = Alignment.Center) {
            repeat(3) { i ->
                val fase = (pulso + i / 3f) % 1f
                Box(Modifier.size(130.dp + 150.dp * fase).boceto(color = lapiz.grafito.copy(alpha = 1f - fase), radio = 140.dp, semilla = 70 + i))
            }
            Avatar(miembro.nombre, miembro.agente, tamano = 130.dp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(64.dp)) {
            BotonRedondo(Icono.Colgar, { altavoz.detener(); llamadas.atender(); viewModel.rechazar(miembroId); onRechazar() }, "Rechazar", color = lapiz.rojo, activo = true, tamano = 78.dp)
            BotonRedondo(Icono.Telefono, { altavoz.detener(); llamadas.atender(); onContestar() }, "Contestar", color = lapiz.verde, activo = true, tamano = 78.dp)
        }
    }
}
