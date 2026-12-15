package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import javafx.application.Platform
import javafx.concurrent.Worker
import javafx.embed.swing.JFXPanel
import javafx.scene.Scene
import javafx.scene.web.WebEngine
import javafx.scene.web.WebView as FxWebView

@Composable
actual fun WebView(
    url: String,
    modifier: Modifier,
    controller: WebViewController,
    reintento: Int,
    onLoadingChanged: (Boolean) -> Unit,
    onProgressChanged: (Float) -> Unit,
    onNavigationChanged: (Boolean) -> Unit,
    onError: (String) -> Unit,
    onSystemColors: (Long, Long) -> Unit,
    onNetworkChanged: () -> Unit,
    safeTop: Float,
    safeBottom: Float
) {
    val alCargar = rememberUpdatedState(onLoadingChanged)
    val alProgreso = rememberUpdatedState(onProgressChanged)
    val alNavegar = rememberUpdatedState(onNavigationChanged)
    val alFallar = rememberUpdatedState(onError)
    val panel = remember { JFXPanel() }
    val motor = remember { arrayOfNulls<WebEngine>(1) }

    DisposableEffect(panel) {
        Platform.setImplicitExit(false)
        Platform.runLater {
            val vista = FxWebView()
            val engine = vista.engine
            engine.userAgent = (engine.userAgent ?: "") + " AndestralApplication/Desktop"

            engine.loadWorker.stateProperty().addListener { _, _, estado ->
                when (estado) {
                    Worker.State.SCHEDULED, Worker.State.RUNNING -> alCargar.value(true)
                    Worker.State.SUCCEEDED -> {
                        alCargar.value(false)
                        alNavegar.value(engine.history.currentIndex > 0)
                    }
                    Worker.State.FAILED -> alFallar.value("Revisa tu conexión e inténtalo nuevamente.")
                    else -> Unit
                }
            }
            engine.loadWorker.progressProperty().addListener { _, _, avance ->
                val valor = avance.toDouble()
                if (valor >= 0) alProgreso.value(valor.toFloat())
            }

            panel.scene = Scene(vista)
            motor[0] = engine
            engine.load(url)
        }

        controller.atras = {
            Platform.runLater {
                val engine = motor[0]
                if (engine != null && engine.history.currentIndex > 0) engine.history.go(-1)
            }
        }
        controller.recargar = { Platform.runLater { motor[0]?.reload() } }
        controller.cargarUrl = { destino -> Platform.runLater { motor[0]?.load(destino) } }

        onDispose {
            controller.atras = {}
            controller.recargar = {}
            controller.cargarUrl = {}
            Platform.runLater {
                motor[0]?.load(null)
                motor[0] = null
            }
        }
    }

    LaunchedEffect(reintento) {
        if (reintento > 0) Platform.runLater { motor[0]?.load(url) }
    }

    SwingPanel(
        modifier = modifier,
        factory = { panel }
    )
}
