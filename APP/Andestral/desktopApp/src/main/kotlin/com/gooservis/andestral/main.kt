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
import com.gooservis.andestral.ui.theme.TemaApp

fun main() {
    initKoin()

    application {
        val estilo = remember { estiloVentana() }
        val estado = rememberWindowState(
            placement = WindowPlacement.Floating,
            position = WindowPosition(androidx.compose.ui.Alignment.Center),
            size = DpSize(1100.dp, 720.dp)
        )
        Window(
            onCloseRequest = ::exitApplication,
            icon = painterResource("logotipo_clean.png"),
            title = "Andestral",
            state = estado,
            undecorated = !macNativo(),
            transparent = estilo != EstiloVentana.WINDOWS && !macNativo()
        ) {
            MarcoVentana(
                titulo = "Andestral",
                estado = estado,
                alCerrar = ::exitApplication,
                colores = ColoresVentana(TemaApp.colores.papel, TemaApp.colores.grafito, TemaApp.colores.suave)
            ) {
                App()
            }
        }
    }
}
