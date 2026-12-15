package com.gooservis.andestral.shared

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import androidx.core.view.WindowCompat
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView as AndroidWebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat

private val esquemasInternos = setOf("http", "https", "file", "about", "javascript", "data", "blob")

@SuppressLint("SetJavaScriptEnabled")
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
    val context = LocalContext.current
    val alCargar by rememberUpdatedState(onLoadingChanged)
    val alProgreso by rememberUpdatedState(onProgressChanged)
    val alNavegar by rememberUpdatedState(onNavigationChanged)
    val alFallar by rememberUpdatedState(onError)
    val alColores by rememberUpdatedState(onSystemColors)
    val alRed by rememberUpdatedState(onNetworkChanged)
    val margenSuperior by rememberUpdatedState(safeTop)
    val margenInferior by rememberUpdatedState(safeBottom)

    var webView by remember { mutableStateOf<AndroidWebView?>(null) }
    var puedeRetroceder by remember { mutableStateOf(false) }
    var archivoPendiente by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    var permisoPendiente by remember { mutableStateOf<PermissionRequest?>(null) }
    var ubicacionPendiente by remember { mutableStateOf<Pair<String, GeoCallback>?>(null) }

    val selectorArchivos = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
        archivoPendiente?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultado.resultCode, resultado.data))
        archivoPendiente = null
    }

    val solicitudPermisos = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultado ->
        val solicitud = permisoPendiente
        permisoPendiente = null
        if (solicitud != null) {
            val concedidos = solicitud.resources.filter { recurso ->
                permisosAndroid(recurso).all { permiso -> resultado[permiso] == true || tienePermiso(context, permiso) }
            }
            if (concedidos.isEmpty()) solicitud.deny() else solicitud.grant(concedidos.toTypedArray())
        }
    }

    val solicitudUbicacion = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultado ->
        val pendiente = ubicacionPendiente
        ubicacionPendiente = null
        if (pendiente != null) {
            val concedido = resultado.values.any { it } || tienePermiso(context, Manifest.permission.ACCESS_FINE_LOCATION)
            pendiente.second.invoke(pendiente.first, concedido, false)
        }
    }

    BackHandler(enabled = puedeRetroceder) {
        webView?.goBack()
    }

    DisposableEffect(webView) {
        val vista = webView
        controller.atras = { if (vista?.canGoBack() == true) vista.goBack() }
        controller.recargar = { vista?.reload() }
        controller.cargarUrl = { destino -> vista?.loadUrl(destino) }
        onDispose {
            controller.atras = {}
            controller.recargar = {}
            controller.cargarUrl = {}
        }
    }

    DisposableEffect(context) {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val principal = Handler(Looper.getMainLooper())
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                principal.post { alRed() }
            }

            override fun onLost(network: Network) {
                principal.post { alRed() }
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                principal.post { alRed() }
            }
        }
        val registrado = runCatching { manager?.registerDefaultNetworkCallback(callback) }.isSuccess
        onDispose {
            if (registrado) runCatching { manager?.unregisterNetworkCallback(callback) }
        }
    }

    LaunchedEffect(safeTop, safeBottom, webView) {
        webView?.evaluateJavascript(scriptMargenes(safeTop, safeBottom), null)
    }

    LaunchedEffect(reintento) {
        if (reintento > 0) {
            val vista = webView
            val actual = vista?.url?.takeIf { it.isNotBlank() && it != "about:blank" }
            vista?.loadUrl(actual ?: url)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            AndroidWebView(ctx).apply {
                val vista = this
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                if ((ctx.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
                    AndroidWebView.setWebContentsDebuggingEnabled(true)
                }

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    allowFileAccess = false
                    allowContentAccess = true
                    setGeolocationEnabled(true)
                    setSupportZoom(false)
                    builtInZoomControls = false
                    displayZoomControls = false
                    javaScriptCanOpenWindowsAutomatically = true
                    setSupportMultipleWindows(false)
                    userAgentString = userAgentString + " AndestralApplication/Android"
                }

                CookieManager.getInstance().apply {
                    setAcceptCookie(true)
                    setAcceptThirdPartyCookies(vista, true)
                }

                setDownloadListener(DownloadListener { descarga, _, _, _, _ ->
                    runCatching {
                        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(descarga)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                })

                addJavascriptInterface(
                    PuenteColores { superior, inferior ->
                        vista.post {
                            alColores(superior, inferior)
                            aplicarIconos(ctx, superior, inferior)
                        }
                    },
                    "AndestralApplication"
                )

                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: AndroidWebView?, url: String?, favicon: Bitmap?) {
                        alCargar(true)
                    }

                    override fun onPageCommitVisible(view: AndroidWebView?, url: String?) {
                        view?.evaluateJavascript(scriptMargenes(margenSuperior, margenInferior), null)
                    }

                    override fun onPageFinished(view: AndroidWebView?, url: String?) {
                        view?.evaluateJavascript(scriptMargenes(margenSuperior, margenInferior), null)
                        view?.evaluateJavascript(SCRIPT_COLORES, null)
                        alCargar(false)
                        val atras = view?.canGoBack() == true
                        puedeRetroceder = atras
                        alNavegar(atras)
                    }

                    override fun doUpdateVisitedHistory(view: AndroidWebView?, url: String?, isReload: Boolean) {
                        val atras = view?.canGoBack() == true
                        puedeRetroceder = atras
                        alNavegar(atras)
                    }

                    override fun onReceivedError(view: AndroidWebView?, request: WebResourceRequest?, error: WebResourceError?) {
                        if (request?.isForMainFrame == true) {
                            alFallar(error?.description?.toString().orEmpty().ifBlank { "Revisa tu conexión e inténtalo nuevamente." })
                        }
                    }

                    override fun shouldOverrideUrlLoading(view: AndroidWebView?, request: WebResourceRequest?): Boolean {
                        val destino = request?.url ?: return false
                        val rutaDestino = destino.path.orEmpty().trimEnd('/')
                        if (rutaDestino == "/pages" || rutaDestino == "/pages/index.html") return true
                        if ((destino.scheme ?: "").lowercase() in esquemasInternos) return false
                        runCatching {
                            ctx.startActivity(Intent(Intent.ACTION_VIEW, destino).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                        return true
                    }
                }

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: AndroidWebView?, newProgress: Int) {
                        alProgreso(newProgress / 100f)
                    }

                    override fun onShowFileChooser(
                        view: AndroidWebView?,
                        filePathCallback: ValueCallback<Array<Uri>>?,
                        fileChooserParams: FileChooserParams?
                    ): Boolean {
                        archivoPendiente?.onReceiveValue(null)
                        archivoPendiente = filePathCallback
                        val intent = fileChooserParams?.createIntent() ?: return false
                        return runCatching { selectorArchivos.launch(intent) }.fold(
                            onSuccess = { true },
                            onFailure = {
                                archivoPendiente?.onReceiveValue(null)
                                archivoPendiente = null
                                false
                            }
                        )
                    }

                    override fun onPermissionRequest(request: PermissionRequest?) {
                        request ?: return
                        val faltantes = request.resources
                            .flatMap { permisosAndroid(it) }
                            .distinct()
                            .filter { !tienePermiso(ctx, it) }
                        if (faltantes.isEmpty()) {
                            request.grant(request.resources)
                        } else {
                            permisoPendiente?.deny()
                            permisoPendiente = request
                            solicitudPermisos.launch(faltantes.toTypedArray())
                        }
                    }

                    override fun onGeolocationPermissionsShowPrompt(origin: String?, callback: GeolocationPermissions.Callback?) {
                        if (origin == null || callback == null) return
                        if (tienePermiso(ctx, Manifest.permission.ACCESS_FINE_LOCATION) || tienePermiso(ctx, Manifest.permission.ACCESS_COARSE_LOCATION)) {
                            callback.invoke(origin, true, false)
                        } else {
                            ubicacionPendiente = origin to GeoCallback { o, permitido, recordar -> callback.invoke(o, permitido, recordar) }
                            solicitudUbicacion.launch(
                                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                            )
                        }
                    }
                }

                webView = this
                loadUrl(url)
            }
        },
        onRelease = { vista ->
            vista.stopLoading()
            vista.destroy()
        }
    )
}

private fun scriptMargenes(superior: Float, inferior: Float): String =
    "document.documentElement.style.setProperty('--app-safe-top','${(superior - 14f).coerceAtLeast(0f)}px');" +
        "document.documentElement.style.setProperty('--app-safe-bottom','${inferior}px');"

private const val SCRIPT_COLORES = """
(function () {
    if (window.__andestralColores) return;
    window.__andestralColores = true;
    var ultimo = '';
    function respaldo() {
        return document.documentElement.getAttribute('data-theme') === 'dark' ? [10, 20, 21] : [243, 248, 248];
    }
    function fondo(x, y) {
        var e = document.elementFromPoint(x, y);
        while (e) {
            var c = getComputedStyle(e).backgroundColor;
            var m = c && c.match(/rgba?\(([^)]+)\)/);
            if (m) {
                var p = m[1].split(',').map(parseFloat);
                if (p.length < 4 || p[3] > 0.5) return [Math.round(p[0]), Math.round(p[1]), Math.round(p[2])];
            }
            e = e.parentElement;
        }
        return respaldo();
    }
    function revisar() {
        var t = fondo(window.innerWidth / 2, 2);
        var b = fondo(window.innerWidth / 2, window.innerHeight - 3);
        var s = t.join(',') + '|' + b.join(',');
        if (s !== ultimo) {
            ultimo = s;
            AndestralApplication.colores(t[0], t[1], t[2], b[0], b[1], b[2]);
        }
    }
    revisar();
    setInterval(revisar, 400);
})();
"""

private class PuenteColores(private val alCambiar: (Long, Long) -> Unit) {
    @JavascriptInterface
    fun colores(sr: Int, sg: Int, sb: Int, ir: Int, ig: Int, ib: Int) {
        alCambiar(argb(sr, sg, sb), argb(ir, ig, ib))
    }
}

private fun argb(r: Int, g: Int, b: Int): Long =
    (0xFFL shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()

private fun luminancia(color: Long): Double {
    val r = (color shr 16) and 0xFF
    val g = (color shr 8) and 0xFF
    val b = color and 0xFF
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
}

private fun aplicarIconos(context: Context, superior: Long, inferior: Long) {
    val ventana = generateSequence(context) { (it as? ContextWrapper)?.baseContext }
        .filterIsInstance<Activity>()
        .firstOrNull()
        ?.window ?: return
    val control = WindowCompat.getInsetsController(ventana, ventana.decorView)
    control.isAppearanceLightStatusBars = luminancia(superior) > 0.5
    control.isAppearanceLightNavigationBars = luminancia(inferior) > 0.5
}

private fun interface GeoCallback {
    fun invoke(origen: String, permitido: Boolean, recordar: Boolean)
}

private fun permisosAndroid(recurso: String): List<String> = when (recurso) {
    PermissionRequest.RESOURCE_VIDEO_CAPTURE -> listOf(Manifest.permission.CAMERA)
    PermissionRequest.RESOURCE_AUDIO_CAPTURE -> listOf(Manifest.permission.RECORD_AUDIO)
    else -> emptyList()
}

private fun tienePermiso(context: android.content.Context, permiso: String): Boolean =
    ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED
