package com.gooservis.andestral

import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.window.application
import com.gooservis.andestral.di.initKoin

fun main() {
    initKoin()

    application {
        val estilo = remember { estiloVentana() }
        val estado = rememberWindowState(
            placement = if (estilo == EstiloVentana.MAC) WindowPlacement.Maximized else WindowPlacement.Floating,
            position = WindowPosition(androidx.compose.ui.Alignment.Center),
            size = DpSize(1100.dp, 720.dp)
        )
        Window(
            onCloseRequest = ::exitApplication,
            icon = painterResource("logotipo_clean.png"),
            title = "Andestral",
            state = estado,
            undecorated = estilo != EstiloVentana.MAC,
            transparent = estilo == EstiloVentana.LINUX
        ) {
            MarcoVentana(
                titulo = "Andestral",
                estado = estado,
                alCerrar = ::exitApplication
            ) {
                App()
            }
        }
    }
}
