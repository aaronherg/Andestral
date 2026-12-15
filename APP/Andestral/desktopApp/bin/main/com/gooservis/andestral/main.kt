package com.gooservis.andestral

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import com.gooservis.andestral.di.initKoin

fun main() {
    initKoin()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            icon = painterResource("logotipo_clean.png"),
            title = "Andestral",
            state = WindowState(placement = WindowPlacement.Maximized)
        ) {
            App()
        }
    }
}
