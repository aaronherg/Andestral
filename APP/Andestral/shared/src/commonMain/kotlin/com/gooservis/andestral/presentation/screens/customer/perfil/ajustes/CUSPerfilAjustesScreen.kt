package com.gooservis.andestral.presentation.screens.customer.perfil.ajustes

import com.gooservis.andestral.presentation.component.PestanasIcono
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.Mensaje
import com.gooservis.andestral.data.repository.customer.reuniones.Reunion
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.presentation.component.Ajuste
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.Chip
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.IconoLapiz
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.Pestanas
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.Select
import com.gooservis.andestral.presentation.component.SelectorHora
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.screens.customer.perfil.SeccionPerfil
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSPerfilAjustesScreen(onRetroceder: () -> Unit, viewModel: CUSPerfilAjustesViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var filtro by remember { mutableStateOf(Filtro()) }
    val canales = listOf("En la app", "Correo", "WhatsApp")
    Pantalla("Ajustes", "Cómo y cuándo te avisa tu equipo", onRetroceder) {
        PestanasIcono(listOf("Avisos", "Silencio", "Llamadas y reuniones", "Idioma"), state.pestana, mapOf("Avisos" to Icono.Campana, "Silencio" to Icono.Luna, "Llamadas y reuniones" to Icono.Reunion, "Idioma" to Icono.Mensaje)) { v -> viewModel.cambiar { it.copy(pestana = v) } }
        if (state.pestana == "Avisos") {
        Tarjeta(semilla = 840) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                canales.forEach { canal ->
                    val cantidad = state.avisos.count { canal in it.canales }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnilloProgreso(cantidad / state.avisos.size.toFloat(), tamano = 92.dp, color = lapiz.azul, texto = "$cantidad")
                        Texto(canal, tamano = 13, color = lapiz.suave)
                    }
                }
            }
        }
        Titulo("Avisos", tamano = 19)
        BarraFiltros(filtro, { filtro = it }, listOf("Canal" to canales))
        Rejilla(state.avisos.filter { a -> filtro.texto(a.titulo, a.detalle) && canales.filter { it in filtro.opciones }.let { el -> el.isEmpty() || el.any { it in a.canales } } }, 380.dp) { aviso ->
            Tarjeta(semilla = aviso.titulo.hashCode()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoLapiz(aviso.icono, color = if (aviso.canales.isEmpty()) lapiz.tenue else lapiz.azul, tamano = 30.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Titulo(aviso.titulo, tamano = 16)
                        Texto(aviso.detalle, tamano = 13, color = lapiz.suave)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    canales.forEach { canal -> Chip(canal, canal in aviso.canales, { viewModel.canal(aviso, canal) }, lapiz.verde, if (canal in aviso.canales) Icono.Check else null) }
                }
            }
        }
        }
        Column(Modifier.fillMaxWidth()) {
            when (state.pestana) {
                "Silencio" -> SeccionPerfil("Horario de silencio", Icono.Luna, 841) {
                    Ajuste("No molestar", "Tus agentes esperan hasta que termine.", state.silencio) { v -> viewModel.cambiar { it.copy(silencio = v) } }
                    if (state.silencio) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SelectorHora(state.desde, "Desde", { v -> viewModel.cambiar { it.copy(desde = v) } }, Modifier.weight(1f))
                            SelectorHora(state.hasta, "Hasta", { v -> viewModel.cambiar { it.copy(hasta = v) } }, Modifier.weight(1f))
                        }
                        Ajuste("Dejar pasar lo urgente", "Las llamadas urgentes sí suenan.", state.soloUrgentes) { v -> viewModel.cambiar { it.copy(soloUrgentes = v) } }
                    }
                }
                "Llamadas y reuniones" -> SeccionPerfil("Llamadas y reuniones", Icono.Reunion, 842) {
                    Ajuste("Entrar con micrófono apagado", "Tú decides cuándo hablar.", state.microApagado) { v -> viewModel.cambiar { it.copy(microApagado = v) } }
                    Ajuste("Subtítulos en vivo", "Muestra lo que dicen los agentes.", state.subtitulos) { v -> viewModel.cambiar { it.copy(subtitulos = v) } }
                    Texto("Avisar antes de una reunión", color = lapiz.suave)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("5", "10", "30", "60").forEach { m -> Chip("$m min", m == state.minutosAntes, { viewModel.cambiar { it.copy(minutosAntes = m) } }, lapiz.azul) }
                    }
                }
                "Idioma" -> SeccionPerfil("Idioma", Icono.Mensaje, 843) {
                    Select(state.idioma, { v -> viewModel.cambiar { it.copy(idioma = v) } }, "Idioma de la aplicación y de los agentes", listOf("es" to "Español", "en" to "English", "fr" to "Français", "ht" to "Kreyòl"))
                    Texto("La traducción se conectará más adelante.", tamano = 13, color = lapiz.suave)
                }
            }
        }
    }
}
