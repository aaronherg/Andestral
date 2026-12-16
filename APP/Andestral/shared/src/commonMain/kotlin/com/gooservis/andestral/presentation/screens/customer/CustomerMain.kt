package com.gooservis.andestral.presentation.screens.customer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.proyectos.Proyecto
import com.gooservis.andestral.data.repository.customer.trabajo.Computadora
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.ControlesApariencia
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.IconoLapiz
import com.gooservis.andestral.presentation.component.MainDestination
import com.gooservis.andestral.presentation.component.MainShell
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CustomerMain(
    visible: Boolean,
    selectedItem: String,
    onInicio: () -> Unit,
    onProyectos: () -> Unit,
    onEquipo: () -> Unit,
    onMotores: () -> Unit,
    onEstaciones: () -> Unit,
    onComunicacion: () -> Unit,
    onPermisos: () -> Unit,
    onPerfil: () -> Unit,
    onSeguridad: () -> Unit,
    onAjustes: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: CustomerMainViewModel = koinViewModel(),
    content: @Composable () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()
    val destinations = listOf(
        MainDestination("Inicio", Icono.Inicio, onInicio),
        MainDestination("Proyectos", Icono.Proyecto, onProyectos),
        MainDestination("Motores", Icono.Chispa, onMotores),
        MainDestination("Estaciones", Icono.Computadora, onEstaciones),
        MainDestination("Comunicación", Icono.Telefono, onComunicacion),
        MainDestination("Permisos", Icono.Escudo, onPermisos)
    )
    MainShell(
        visible = visible,
        selectedItem = selectedItem,
        destinations = destinations,
        nombreUsuario = estado.nombre,
        rolUsuario = "Líder · ${estado.empresa}",
        onPerfil = onPerfil,
        onSeguridad = onSeguridad,
        onAjustes = onAjustes,
        onCerrarSesion = {
            viewModel.cerrarSesion()
            onCerrarSesion()
        },
        tarjetaInferior = {
            ControlesApariencia()
            Spacer(Modifier.height(10.dp))
            Tarjeta(semilla = 500, onClick = onEquipo) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoLapiz(Icono.Agente, tamano = 28.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Titulo("${estado.agentesConectados} agentes", tamano = 15)
                        Texto("Ver tu equipo", tamano = 12, color = lapiz.azul)
                    }
                    IconoLapiz(Icono.Adelante, color = lapiz.suave, tamano = 16.dp)
                }
            }
        },
        content = content
    )
}
