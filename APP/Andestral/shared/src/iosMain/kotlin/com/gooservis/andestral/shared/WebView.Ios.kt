package com.gooservis.andestral.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSError
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.WebKit.WKAudiovisualMediaTypeNone
import platform.WebKit.WKNavigation
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.darwin.NSObject
import kotlin.experimental.ExperimentalObjCName
import kotlin.native.ObjCSignatureOverride

@OptIn(ExperimentalForeignApi::class, ExperimentalObjCName::class)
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

    val vista = remember {
        val configuracion = WKWebViewConfiguration().apply {
            allowsInlineMediaPlayback = true
            mediaTypesRequiringUserActionForPlayback = WKAudiovisualMediaTypeNone
        }
        WKWebView(frame = CGRectMake(0.0, 0.0, 0.0, 0.0), configuration = configuracion).apply {
            allowsBackForwardNavigationGestures = true
            customUserAgent = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Mobile/15E148 AndestralApplication/iOS"
        }
    }

    val delegado = remember {
        object : NSObject(), WKNavigationDelegateProtocol {
            @ObjCSignatureOverride
            override fun webView(webView: WKWebView, didStartProvisionalNavigation: WKNavigation?) {
                alCargar.value(true)
                alProgreso.value(0.3f)
            }

            @ObjCSignatureOverride
            override fun webView(webView: WKWebView, didFinishNavigation: WKNavigation?) {
                alCargar.value(false)
                alNavegar.value(webView.canGoBack)
            }

            @ObjCSignatureOverride
            override fun webView(webView: WKWebView, didFailNavigation: WKNavigation?, withError: NSError) {
                alFallar.value(withError.localizedDescription)
            }

            @ObjCSignatureOverride
            override fun webView(webView: WKWebView, didFailProvisionalNavigation: WKNavigation?, withError: NSError) {
                alFallar.value(withError.localizedDescription)
            }
        }
    }

    fun cargar(destino: String) {
        NSURL.URLWithString(destino)?.let { vista.loadRequest(NSURLRequest.requestWithURL(it)) }
    }

    DisposableEffect(vista) {
        controller.atras = { if (vista.canGoBack) vista.goBack() }
        controller.recargar = { vista.reload() }
        controller.cargarUrl = { destino -> cargar(destino) }
        onDispose {
            controller.atras = {}
            controller.recargar = {}
            controller.cargarUrl = {}
        }
    }

    LaunchedEffect(reintento) {
        if (reintento > 0) cargar(url)
    }

    UIKitView(
        modifier = modifier,
        factory = {
            vista.navigationDelegate = delegado
            cargar(url)
            vista
        },
        onRelease = { v ->
            v.navigationDelegate = null
            v.stopLoading()
        }
    )
}
