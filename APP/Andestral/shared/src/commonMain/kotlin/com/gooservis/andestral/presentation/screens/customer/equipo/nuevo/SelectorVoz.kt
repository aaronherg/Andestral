package com.gooservis.andestral.presentation.screens.customer.equipo.nuevo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.voz.VozDisponible
import com.gooservis.andestral.data.repository.customer.voz.VozRepository
import com.gooservis.andestral.presentation.component.Chip
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Pestanas
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.ui.theme.lapiz
import com.gooservis.andestral.shared.crearAltavoz
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun SelectorVoz(miembroId: Int, nombre: String, voz: String, onVoz: (String) -> Unit) {
    val repositorio = koinInject<VozRepository>()
    val miembros by koinInject<EquipoRepository>().miembros.collectAsState()
    val altavoz = remember { crearAltavoz() }
    val alcance = rememberCoroutineScope()
    var voces by remember { mutableStateOf(emptyList<VozDisponible>()) }
    var genero by remember { mutableStateOf("") }
    var prueba by remember { mutableStateOf<Job?>(null) }
    LaunchedEffect(Unit) { voces = repositorio.voces() }
    val ocupadas = miembros.filter { it.id != miembroId && it.voz.isNotBlank() }.associate { it.voz to it.nombre }
    val mostrado = genero.ifEmpty { voces.firstOrNull { it.id == voz }?.genero ?: "Mujer" }

    Texto("Voz (cada agente tiene la suya; toca para escucharla)", color = lapiz.suave)
    Pestanas(listOf("Mujer", "Hombre"), mostrado) { genero = it }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        voces.filter { it.genero == mostrado && it.id !in ocupadas }.forEach { opcion ->
            Chip("${opcion.nombre} · ${opcion.acento}", opcion.id == voz, {
                onVoz(opcion.id)
                prueba?.cancel()
                altavoz.detener()
                prueba = alcance.launch {
                    val audio = repositorio.muestra(opcion.id, "Hola, soy ${nombre.ifBlank { opcion.nombre }}. Así voy a sonar en las reuniones.")
                    if (audio.isNotEmpty()) altavoz.reproducir(audio)
                }
            }, lapiz.verde, if (opcion.id == voz) Icono.Check else Icono.Altavoz)
        }
    }
    if (voz.isBlank()) Texto("Si no eliges, se le asigna una libre.", tamano = 13, color = lapiz.suave)
}
