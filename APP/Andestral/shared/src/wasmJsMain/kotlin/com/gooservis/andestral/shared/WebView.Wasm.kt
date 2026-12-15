package com.gooservis.andestral.shared

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import kotlinx.browser.document
import org.w3c.dom.HTMLIFrameElement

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
    val densidad = LocalDensity.current.density

    val marco = remember {
        (document.createElement("iframe") as HTMLIFrameElement).apply {
            style.setProperty("position", "fixed")
            style.setProperty("border", "0")
            style.setProperty("margin", "0")
            style.setProperty("padding", "0")
            style.setProperty("background", "#0A1415")
            style.setProperty("z-index", "10")
            style.setProperty("left", "0px")
            style.setProperty("top", "0px")
            style.setProperty("width", "0px")
            style.setProperty("height", "0px")
            setAttribute("allow", "camera; microphone; geolocation; clipboard-read; clipboard-write; fullscreen; payment; autoplay")
            setAttribute("allowfullscreen", "true")
        }
    }

    DisposableEffect(marco) {
        marco.addEventListener("load", {
            alCargar.value(false)
            alProgreso.value(1f)
        })
        alCargar.value(true)
        alProgreso.value(0.3f)
        marco.src = url
        document.body?.appendChild(marco)

        controller.atras = {}
        controller.recargar = { marco.src = marco.src }
        controller.cargarUrl = { destino -> alCargar.value(true); marco.src = destino }

        onDispose {
            controller.atras = {}
            controller.recargar = {}
            controller.cargarUrl = {}
            marco.remove()
        }
    }

    LaunchedEffect(reintento) {
        if (reintento > 0) {
            alCargar.value(true)
            marco.src = url
        }
    }

    Box(
        modifier = modifier.onGloballyPositioned { coordenadas ->
            val area = coordenadas.boundsInWindow()
            marco.style.setProperty("left", "${area.left / densidad}px")
            marco.style.setProperty("top", "${area.top / densidad}px")
            marco.style.setProperty("width", "${area.width / densidad}px")
            marco.style.setProperty("height", "${area.height / densidad}px")
        }
    )
}
