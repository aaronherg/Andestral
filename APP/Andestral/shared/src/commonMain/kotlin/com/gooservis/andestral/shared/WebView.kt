package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

class WebViewController {
    internal var atras: () -> Unit = {}
    internal var recargar: () -> Unit = {}
    internal var cargarUrl: (String) -> Unit = {}

    fun volver() = atras()
    fun recargarPagina() = recargar()
    fun abrir(url: String) = cargarUrl(url)
}

@Composable
expect fun WebView(
    url: String,
    modifier: Modifier = Modifier,
    controller: WebViewController = WebViewController(),
    reintento: Int = 0,
    onLoadingChanged: (Boolean) -> Unit = {},
    onProgressChanged: (Float) -> Unit = {},
    onNavigationChanged: (Boolean) -> Unit = {},
    onError: (String) -> Unit = {},
    onSystemColors: (Long, Long) -> Unit = { _, _ -> },
    onNetworkChanged: () -> Unit = {},
    safeTop: Float = 0f,
    safeBottom: Float = 0f
)
