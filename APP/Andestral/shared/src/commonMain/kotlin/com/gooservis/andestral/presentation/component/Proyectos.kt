package com.gooservis.andestral.presentation.component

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.equipo.Miembro
import com.gooservis.andestral.data.repository.customer.proyectos.EstadoTarea
import com.gooservis.andestral.data.repository.customer.proyectos.Nota
import com.gooservis.andestral.data.repository.customer.proyectos.Prioridad
import com.gooservis.andestral.data.repository.customer.proyectos.Tarea
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun colorEstado(estado: EstadoTarea): Color = when (estado) {
    EstadoTarea.PorHacer -> lapiz.suave
    EstadoTarea.EnCurso -> lapiz.azul
    EstadoTarea.EnRevision -> lapiz.naranja
    EstadoTarea.Hecha -> lapiz.verde
}

@Composable
fun colorPrioridad(prioridad: Prioridad): Color = when (prioridad) {
    Prioridad.Alta -> lapiz.rojo
    Prioridad.Media -> lapiz.naranja
    Prioridad.Baja -> lapiz.azul
}

@Composable
fun colorAvance(avance: Float): Color = when {
    avance >= 0.75f -> lapiz.verde
    avance >= 0.4f -> lapiz.azul
    else -> lapiz.naranja
}

@Composable
fun Avatares(miembros: List<Miembro>, maximo: Int = 5) {
    Row(horizontalArrangement = Arrangement.spacedBy((-8).dp), verticalAlignment = Alignment.CenterVertically) {
        miembros.take(maximo).forEach { Avatar(it.nombre, it.agente, tamano = 32.dp) }
        if (miembros.size > maximo) Texto("  +${miembros.size - maximo}", color = lapiz.suave)
    }
}

@Composable
fun TarjetaTarea(tarea: Tarea, miembros: List<Miembro>, onClick: () -> Unit, onMover: (EstadoTarea) -> Unit) {
    Tarjeta(semilla = tarea.id + 60, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Punto(colorPrioridad(tarea.prioridad), 8.dp)
            Spacer(Modifier.width(8.dp))
            Titulo(tarea.titulo, Modifier.weight(1f), tamano = 15)
        }
        Spacer(Modifier.height(8.dp))
        BarraAvance(tarea.avance, color = colorEstado(tarea.estado))
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatares(miembros.filter { it.id in tarea.responsables }, 3)
            Spacer(Modifier.weight(1f))
            if (tarea.estado != EstadoTarea.PorHacer) IconoLapiz(Icono.Atras, Modifier.clickable { onMover(EstadoTarea.entries[tarea.estado.ordinal - 1]) }.padding(4.dp), color = lapiz.suave, tamano = 18.dp, descripcion = "Regresar estado")
            if (tarea.estado != EstadoTarea.Hecha) IconoLapiz(Icono.Adelante, Modifier.clickable { onMover(EstadoTarea.entries[tarea.estado.ordinal + 1]) }.padding(4.dp), color = lapiz.suave, tamano = 18.dp, descripcion = "Avanzar estado")
        }
    }
}

@Composable
fun LineaBitacora(autor: Miembro?, nota: Nota, tarea: String = "", onClick: (() -> Unit)? = null) {
    val linea = lapiz.tenue
    Row(Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).height(IntrinsicSize.Min)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(autor?.nombre ?: "Tú", autor?.agente == true, tamano = 34.dp)
            Box(Modifier.width(1.5.dp).weight(1f).background(linea.copy(alpha = 0.6f)))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(bottom = 6.dp)) {
            Row {
                Titulo(autor?.nombre ?: "Tú", tamano = 14)
                Spacer(Modifier.width(8.dp))
                Texto(nota.cuando, tamano = 12, color = lapiz.suave)
            }
            Texto(nota.texto, tamano = 15, color = if (nota.cambio) lapiz.suave else lapiz.grafito)
            if (tarea.isNotBlank()) Texto(tarea, tamano = 13, color = lapiz.azul)
        }
    }
}
