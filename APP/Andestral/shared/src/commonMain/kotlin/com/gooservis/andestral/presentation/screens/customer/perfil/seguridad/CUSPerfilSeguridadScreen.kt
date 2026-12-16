package com.gooservis.andestral.presentation.screens.customer.perfil.seguridad

import com.gooservis.andestral.presentation.component.PestanasIcono
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.InputCode
import com.gooservis.andestral.presentation.component.Modal
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.Pestanas
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSPerfilSeguridadScreen(onRetroceder: () -> Unit, viewModel: CUSPerfilSeguridadViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var cambiarDosPasos by remember { mutableStateOf(false) }
    var codigo by remember { mutableStateOf("") }
    if (cambiarDosPasos) Modal(
        if (state.dosFactores) "Desactivar verificación" else "Verificación de acceso personal",
        { cambiarDosPasos = false },
        "Escribe el código que enviamos a tu correo."
    ) {
        InputCode(codigo, { codigo = it })
        Button(if (state.dosFactores) "Desactivar" else "Activar", {
            viewModel.dosFactores(!state.dosFactores, codigo)
            cambiarDosPasos = false
        }, enabled = codigo.length == 6, peligro = state.dosFactores)
    }
    Pantalla("Seguridad", "Protege tu cuenta y revisa quién entra", onRetroceder) {
        PortadaSeguridad(state)
        PestanasIcono(IconosSeguridad.keys.toList(), state.pestana, IconosSeguridad) { v -> viewModel.cambiar { it.copy(pestana = v) } }
        AnimatedContent(state.pestana, transitionSpec = { (fadeIn() + slideInVertically { it / 12 }) togetherWith fadeOut() }, label = "seguridad") { pestana ->
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when (pestana) {
                    "Contraseña" -> SeguridadClave(state, viewModel::cambiar, viewModel::cambiarClave)
                    "Dos pasos" -> SeguridadDosPasos(state) {
                        codigo = ""
                        cambiarDosPasos = true
                        viewModel.pedirCodigo()
                    }
                    "Huella" -> SeguridadHuella(state, viewModel::huella)
                    "Dispositivos" -> SeguridadDispositivos(state, viewModel::cerrar, viewModel::cerrarOtras)
                    else -> HistorialAccesos(state, viewModel::filtrar)
                }
            }
        }
    }
}
