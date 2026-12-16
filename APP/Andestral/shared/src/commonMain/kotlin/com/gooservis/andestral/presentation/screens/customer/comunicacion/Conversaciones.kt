package com.gooservis.andestral.presentation.screens.customer.comunicacion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.llamadas.Llamada
import com.gooservis.andestral.data.repository.customer.llamadas.TipoLlamada
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.BotonRedondo
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Etiqueta
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.LineaALapiz
import com.gooservis.andestral.presentation.component.Punto
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.boceto
import com.gooservis.andestral.presentation.component.fecha
import com.gooservis.andestral.presentation.component.fechaCorta
import com.gooservis.andestral.presentation.component.fechaDe
import com.gooservis.andestral.presentation.component.hoy
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun colorLlamada(tipo: TipoLlamada): Color = when (tipo) {
    TipoLlamada.Entrante -> lapiz.verde
    TipoLlamada.Saliente -> lapiz.azul
    TipoLlamada.Perdida -> lapiz.rojo
}

@Composable
fun PorDevolver(llamadas: List<Llamada>, miembros: List<Miembro>, onLlamar: (Int) -> Unit) {
    val perdidas = llamadas.filter { it.tipo == TipoLlamada.Perdida }
    if (perdidas.isEmpty()) return
    Column(Modifier.fillMaxWidth().boceto(color = lapiz.rojo, radio = 20.dp, rayado = lapiz.rojo.copy(alpha = 0.07f), grosor = 2.dp, semilla = 952).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Titulo("Te quedaron por devolver", tamano = 16, color = lapiz.rojo)
        perdidas.forEach { l ->
            val m = miembros.firstOrNull { it.id == l.miembroId }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(m?.nombre.orEmpty(), m?.agente == true, tamano = 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Titulo(m?.nombre.orEmpty(), tamano = 15)
                    Texto(l.motivo, tamano = 13, color = lapiz.suave)
                }
                BotonRedondo(Icono.Telefono, { onLlamar(l.miembroId) }, color = lapiz.verde, tamano = 44.dp)
            }
        }
    }
}

@Composable
fun LineaDeLlamadas(llamadas: List<Llamada>, miembros: List<Miembro>, abierta: Int, onAbrir: (Int) -> Unit, onLlamar: (Int) -> Unit) {
    val guia = lapiz.tenue
    llamadas.groupBy { fechaDe(it.cuando) }.toList().sortedByDescending { it.first }.forEach { (fecha, lista) ->
        val dias = (hoy().toEpochDays() - fecha.toEpochDays()).toInt()
        Etiqueta(if (dias == 0) "Hoy" else if (dias == 1) "Ayer" else fechaCorta(fecha), lapiz.azul, Icono.Calendario)
        lista.forEach { l ->
            val m = miembros.firstOrNull { it.id == l.miembroId }
            val color = colorLlamada(l.tipo)
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                Column(Modifier.width(30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.width(2.dp).height(18.dp).background(guia))
                    Punto(color, 14.dp)
                    Box(Modifier.width(2.dp).weight(1f).background(guia))
                }
                Spacer(Modifier.width(8.dp))
                Column(
                    Modifier.weight(1f).padding(bottom = 10.dp)
                        .boceto(color = color.copy(alpha = 0.55f), radio = 20.dp, relleno = lapiz.hoja, semilla = l.id + 40)
                        .clickable { onAbrir(l.id) }
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(m?.nombre.orEmpty(), m?.agente == true, tamano = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Titulo(m?.nombre ?: "Desconocido", tamano = 16)
                            Texto(l.motivo, tamano = 14)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Texto(l.cuando.substringAfter(" ", l.cuando), tamano = 13, color = lapiz.suave)
                            Etiqueta(if (l.tipo == TipoLlamada.Perdida) "Perdida" else l.duracion, color)
                        }
                    }
                    AnimatedVisibility(abierta == l.id) {
                        Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LineaALapiz()
                            Texto("Resumen", tamano = 12, color = lapiz.suave)
                            Texto(l.resumen, tamano = 15)
                            Button("Volver a llamar", { onLlamar(l.miembroId) }, icono = Icono.Telefono)
                        }
                    }
                }
            }
        }
    }
}
