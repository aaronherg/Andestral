package com.gooservis.andestral.presentation.screens.customer.envivo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.koinInject

@Composable
fun TrabajandoAhora(modifier: Modifier = Modifier) {
    val proyectos by koinInject<ProyectoRepository>().proyectos.collectAsState()
    val trabajando = proyectos.flatMap { proyecto -> proyecto.actividad.map { proyecto.nombre to it } }
    if (trabajando.isEmpty()) return
    Tarjeta(modifier.widthIn(max = 360.dp), semilla = 977) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Titulo("Trabajando ahora", tamano = 15)
            trabajando.take(4).forEach { (proyecto, detalle) -> Texto("$detalle · $proyecto", tamano = 13, color = lapiz.suave) }
        }
    }
}
