package com.gooservis.andestral.presentation.screens.customer.comunicacion.sala

import org.koin.compose.koinInject
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.presentation.component.Dialogo
import com.gooservis.andestral.presentation.component.LocalInsetVentana
import com.gooservis.andestral.presentation.component.papel

@Composable
fun CUSReunionSalaScreen(reunionId: Int, onRetroceder: () -> Unit, onFinalizada: () -> Unit, viewModel: CUSReunionSalaViewModel = koinInject()) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(reunionId) { viewModel.iniciar(reunionId) }
    val reunion = state.reunion ?: return
    var terminar by remember { mutableStateOf(false) }

    BoxWithConstraints(Modifier.fillMaxSize().papel()) {
        val amplio = maxWidth >= 900.dp
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(top = LocalInsetVentana.current).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            EncabezadoSala(state, reunion, onRetroceder, viewModel::siguienteTema, viewModel::vista)
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    Cuadros(state, viewModel)
                    if (state.fraseActual.isNotBlank()) Subtitulo(state, Modifier.align(Alignment.BottomCenter))
                    if (!amplio && state.panel != null) PanelSala(state, viewModel, Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(0.85f))
                }
                if (amplio && state.panel != null) PanelSala(state, viewModel, Modifier.width(340.dp).fillMaxHeight())
            }
            ControlesSala(state, viewModel) { terminar = true }
        }
    }
    if (terminar) Dialogo("¿Terminar la reunión?", "Se guardarán los acuerdos.", "Terminar", {
        terminar = false
        viewModel.finalizar(onFinalizada)
    }, { terminar = false })
}
