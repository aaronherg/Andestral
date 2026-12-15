package com.gooservis.andestral.presentation.screens.general.andestral

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import andestral.shared.generated.resources.Res
import andestral.shared.generated.resources.logotipo_clean
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.NotificationType
import com.gooservis.andestral.presentation.component.Notificacion
import com.gooservis.andestral.presentation.component.SkeletonBox
import com.gooservis.andestral.presentation.component.mostrarCargaGlobal
import com.gooservis.andestral.presentation.component.ocultarCargaGlobal
import com.gooservis.andestral.ui.theme.BackgroundMain
import com.gooservis.andestral.ui.theme.PrimaryText
import com.gooservis.andestral.ui.theme.SecondaryText
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DefaultScreen(
    viewModel: DefaultViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.verificando) {
        if (state.verificando) mostrarCargaGlobal("Verificando conexión...") else ocultarCargaGlobal()
    }

    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            Notificacion(
                titulo = it.titulo,
                descripcion = it.descripcion,
                tipo = if (it.exitoso) NotificationType.Exitoso else NotificationType.Error
            )
            viewModel.mensajeMostrado()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundMain)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.logotipo_clean),
                contentDescription = null,
                modifier = Modifier.size(96.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Bienvenido",
                color = PrimaryText,
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (state.cargando) {
                SkeletonBox(modifier = Modifier.fillMaxWidth(0.7f).height(16.dp))
            } else {
                Text(
                    text = "Esta es la pantalla por defecto de la aplicación",
                    color = SecondaryText,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                text = "Probar conexión",
                onClick = viewModel::verificarServidor,
                enabled = !state.cargando && !state.verificando
            )
        }
    }
}
