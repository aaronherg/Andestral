package com.gooservis.andestral.presentation.screens.customer.comunicacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.reuniones.Reunion
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Etiqueta
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.TarjetaAgregar
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.boceto
import com.gooservis.andestral.presentation.component.fechaDe
import com.gooservis.andestral.presentation.component.hoy
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun ProximaReunion(reunion: Reunion?, miembros: List<Miembro>, onSala: (Int) -> Unit, onAgendar: () -> Unit, modifier: Modifier) {
    if (reunion == null) {
        TarjetaAgregar("Agendar una reunión", "No tienes reuniones próximas", modifier, onClick = onAgendar)
        return
    }
    val dias = (fechaDe(reunion.dia, false).toEpochDays() - hoy().toEpochDays()).toInt()
    Column(
        modifier.boceto(color = lapiz.azul, radio = 26.dp, relleno = lapiz.hoja, rayado = lapiz.azul.copy(alpha = 0.07f), grosor = 2.2.dp, semilla = 960, dibujar = true).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Etiqueta("Próxima reunión", lapiz.azul, Icono.Calendario)
            Spacer(Modifier.weight(1f))
            AnilloProgreso(1f - dias.coerceIn(0, 7) / 7f, tamano = 76.dp, color = lapiz.azul, texto = if (dias <= 0) "Hoy" else "$dias d")
        }
        Titulo(reunion.titulo, tamano = 30)
        Texto("${reunion.dia} · ${reunion.hora}", tamano = 17, color = lapiz.suave)
        reunion.temas.take(3).forEachIndexed { i, tema ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Titulo("${i + 1}", tamano = 15, color = lapiz.azul)
                Spacer(Modifier.width(10.dp))
                Texto(tema, tamano = 15)
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            miembros.filter { it.id in reunion.participantes }.take(6).forEach { Avatar(it.nombre, it.agente, tamano = 44.dp, activo = it.conectado) }
        }
        Button("Entrar a la sala", { onSala(reunion.id) }, icono = Icono.Reunion)
    }
}
