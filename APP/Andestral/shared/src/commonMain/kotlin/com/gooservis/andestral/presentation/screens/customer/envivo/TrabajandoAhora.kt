package com.gooservis.andestral.presentation.screens.customer.envivo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.IconoLapiz
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.koinInject

@Composable
fun TrabajandoAhora(modifier: Modifier = Modifier) {
    val proyectos by koinInject<ProyectoRepository>().proyectos.collectAsState()
    val trabajando = proyectos.flatMap { proyecto -> proyecto.actividad.map { "$it · ${proyecto.nombre}" } }
    var abierta by remember { mutableStateOf(false) }
    var cerrada by remember { mutableStateOf(emptyList<String>()) }
    if (trabajando.isEmpty() || trabajando == cerrada) return
    Tarjeta(modifier.widthIn(max = 320.dp), semilla = 977) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Texto(
                    if (trabajando.size == 1) "1 trabajando" else "${trabajando.size} trabajando",
                    Modifier.clickable { abierta = !abierta },
                    tamano = 14
                )
                IconoLapiz(Icono.Cerrar, Modifier.clickable { cerrada = trabajando }.padding(4.dp), tamano = 16.dp, descripcion = "Ocultar")
            }
            if (abierta) trabajando.take(4).forEach { Texto(it, tamano = 12, color = lapiz.suave) }
        }
    }
}
