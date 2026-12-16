package com.gooservis.andestral

import androidx.compose.ui.awt.ComposeWindow
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.win32.StdCallLibrary
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private interface User32Lib : StdCallLibrary {
    fun GetWindowLongW(hWnd: Pointer, nIndex: Int): Int
    fun SetWindowLongW(hWnd: Pointer, nIndex: Int, dwNewLong: Int): Int
    fun GetWindowLongPtrW(hWnd: Pointer, nIndex: Int): Pointer
    fun SetWindowLongPtrW(hWnd: Pointer, nIndex: Int, proc: StdCallLibrary.StdCallCallback): Pointer
    fun CallWindowProcW(previo: Pointer, hWnd: Pointer, msg: Int, wParam: Long, lParam: Long): Long
    fun SetWindowPos(hWnd: Pointer, despues: Pointer?, x: Int, y: Int, cx: Int, cy: Int, flags: Int): Boolean
    fun GetWindowRect(hWnd: Pointer, rect: Pointer): Boolean
    fun IsZoomed(hWnd: Pointer): Boolean
    fun IsWindowVisible(hWnd: Pointer): Boolean
    fun PostMessageW(hWnd: Pointer, msg: Int, wParam: Long, lParam: Long): Boolean
    fun GetDpiForWindow(hWnd: Pointer): Int
    fun GetSystemMetricsForDpi(indice: Int, dpi: Int): Int
    fun MonitorFromWindow(hWnd: Pointer, flags: Int): Pointer?
    fun GetMonitorInfoW(monitor: Pointer, info: Pointer): Boolean
    fun SetClassLongPtrW(hWnd: Pointer, indice: Int, valor: Pointer): Pointer
    fun FillRect(hdc: Pointer, rect: Pointer, pincel: Pointer): Int
    fun GetClientRect(hWnd: Pointer, rect: Pointer): Boolean
    fun SetWindowRgn(hWnd: Pointer, region: Pointer?, redibujar: Boolean): Int
    fun EnumChildWindows(padre: Pointer, proc: StdCallLibrary.StdCallCallback, lParam: Long): Boolean
}

private interface Gdi32Lib : StdCallLibrary {
    fun CreateSolidBrush(color: Int): Pointer
    fun CreateRoundRectRgn(izquierda: Int, arriba: Int, derecha: Int, abajo: Int, anchoElipse: Int, altoElipse: Int): Pointer
}

private interface NtdllLib : StdCallLibrary {
    fun RtlGetVersion(info: Pointer): Int
}

private interface DwmLib : StdCallLibrary {
    fun DwmSetWindowAttribute(hWnd: Pointer, atributo: Int, valor: Pointer, tam: Int): Int
    fun DwmExtendFrameIntoClientArea(hWnd: Pointer, margenes: Pointer): Int
}

private class ProcVentana(
    private val raiz: Pointer,
    private val esRaiz: Boolean
) : StdCallLibrary.StdCallCallback {
    lateinit var previo: Pointer

    fun callback(hWnd: Pointer, msg: Int, wParam: Long, lParam: Long): Long {
        try {
            if (msg == WM_ERASEBKGND) {
                if (NativoWindows.pintarFondo(hWnd, Pointer(wParam))) return 1L
            }
            if (esRaiz && (msg == WM_SIZE || msg == WM_WINDOWPOSCHANGED || msg == WM_EXITSIZEMOVE)) {
                val resultado = NativoWindows.llamarPrevio(previo, hWnd, msg, wParam, lParam)
                when (msg) {
                    WM_WINDOWPOSCHANGED -> {
                        val pos = Pointer(lParam)
                        if ((pos.getInt(32) and 0x0001) == 0) NativoWindows.redondear(hWnd, pos.getInt(24), pos.getInt(28))
                    }
                    WM_SIZE -> if (wParam != 1L) NativoWindows.redondear(hWnd, (lParam and 0xFFFF).toInt(), ((lParam shr 16) and 0xFFFF).toInt())
                    else -> NativoWindows.redondear(hWnd)
                }
                return resultado
            }
            if (msg == WM_NCHITTEST) {
                val x = (lParam and 0xFFFF).toShort().toInt()
                val y = ((lParam shr 16) and 0xFFFF).toShort().toInt()
                val zona = NativoWindows.zona(raiz, x, y)
                if (zona != HTCLIENT) {
                    return if (esRaiz) zona.toLong() else HTTRANSPARENT.toLong()
                }
            } else if (esRaiz && msg == WM_GETMINMAXINFO) {
                val resultado = NativoWindows.llamarPrevio(previo, hWnd, msg, wParam, lParam)
                NativoWindows.limitesMaximizado(hWnd, Pointer(lParam))
                return resultado
            } else if (esRaiz && msg == WM_NCCALCSIZE) {
                return 0L
            }
        } catch (_: Throwable) {
        }
        return NativoWindows.llamarPrevio(previo, hWnd, msg, wParam, lParam)
    }
}

private const val WM_ERASEBKGND = 0x0014
private const val WM_SIZE = 0x0005
private const val WM_EXITSIZEMOVE = 0x0232
private const val WM_WINDOWPOSCHANGED = 0x0047
private const val WM_GETMINMAXINFO = 0x0024
private const val WM_NCCALCSIZE = 0x0083
private const val WM_NCHITTEST = 0x0084
private const val WM_SYSCOMMAND = 0x0112
private const val HTCLIENT = 1
private const val HTCAPTION = 2
private const val HTLEFT = 10
private const val HTRIGHT = 11
private const val HTTOP = 12
private const val HTTOPLEFT = 13
private const val HTTOPRIGHT = 14
private const val HTBOTTOM = 15
private const val HTBOTTOMLEFT = 16
private const val HTBOTTOMRIGHT = 17
private const val HTTRANSPARENT = -1
private const val GWL_STYLE = -16
private const val GWLP_WNDPROC = -4
private const val WS_MAXIMIZEBOX = 0x00010000
private const val WS_MINIMIZEBOX = 0x00020000
private const val WS_THICKFRAME = 0x00040000
private const val SWP_FLAGS = 0x0001 or 0x0002 or 0x0004 or 0x0010 or 0x0020
const val SC_MINIMIZE = 0xF020
const val SC_MAXIMIZE = 0xF030
const val SC_RESTORE = 0xF120

object NativoWindows {
    private val user32: User32Lib? = runCatching {
        if (Native.POINTER_SIZE == 8) Native.load("user32", User32Lib::class.java) else null
    }.getOrNull()
    private val gdi: Gdi32Lib? = runCatching { Native.load("gdi32", Gdi32Lib::class.java) }.getOrNull()
    private val regionManual: Boolean = runCatching {
        val info = Memory(276)
        info.setInt(0, 276)
        Native.load("ntdll", NtdllLib::class.java).RtlGetVersion(info)
        info.getInt(12) < 22000
    }.getOrDefault(true)
    private val dwm: DwmLib? = runCatching { Native.load("dwmapi", DwmLib::class.java) }.getOrNull()

    private val procesos = mutableListOf<ProcVentana>()
    private val enlazados = HashSet<Long>()
    private val enumeradores = mutableListOf<Any>()

    @Volatile private var altoBarraPx = 0
    @Volatile private var anchoBotonesPx = 0

    val disponible: Boolean get() = user32 != null

    fun geometria(altoBarra: Float, anchoBotones: Float) {
        altoBarraPx = altoBarra.toInt()
        anchoBotonesPx = anchoBotones.toInt()
    }

    internal fun llamarPrevio(previo: Pointer, hWnd: Pointer, msg: Int, wParam: Long, lParam: Long): Long =
        user32!!.CallWindowProcW(previo, hWnd, msg, wParam, lParam)

    internal fun maximizada(hWnd: Pointer): Boolean = user32?.IsZoomed(hWnd) ?: false

    internal fun limitesMaximizado(hWnd: Pointer, destino: Pointer) {
        val u = user32 ?: return
        val monitor = u.MonitorFromWindow(hWnd, 2) ?: return
        val info = Memory(40)
        info.setInt(0, 40)
        if (!u.GetMonitorInfoW(monitor, info)) return
        destino.setInt(8, info.getInt(28) - info.getInt(20))
        destino.setInt(12, info.getInt(32) - info.getInt(24))
        destino.setInt(16, info.getInt(20) - info.getInt(4))
        destino.setInt(20, info.getInt(24) - info.getInt(8))
    }

    @Volatile private var pincelActual: Pointer? = null
    private val ventanasEnlazadas = mutableListOf<Pointer>()

    private fun pincel(): Pointer? {
        if (pincelActual == null) pincelActual = gdi?.CreateSolidBrush(0x00191717)
        return pincelActual
    }

    fun fijarFondo(argb: Int) {
        val u = user32 ?: return
        val g = gdi ?: return
        val r = (argb shr 16) and 0xFF
        val verde = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        val nuevo = g.CreateSolidBrush((b shl 16) or (verde shl 8) or r)
        pincelActual = nuevo
        synchronized(ventanasEnlazadas) { ventanasEnlazadas.forEach { u.SetClassLongPtrW(it, -10, nuevo) } }
    }

    internal fun pintarFondo(hWnd: Pointer, hdc: Pointer): Boolean {
        val u = user32 ?: return false
        val pincel = pincel() ?: return false
        val rect = Memory(16)
        if (!u.GetClientRect(hWnd, rect)) return false
        u.FillRect(hdc, rect, pincel)
        return true
    }

    internal fun redondear(hWnd: Pointer, anchoNuevo: Int = -1, altoNuevo: Int = -1) {
        val u = user32 ?: return
        val g = gdi ?: return
        if (!regionManual) return
        if (u.IsZoomed(hWnd)) {
            u.SetWindowRgn(hWnd, null, true)
            return
        }
        var ancho = anchoNuevo
        var alto = altoNuevo
        if (ancho <= 0 || alto <= 0) {
            val buffer = Memory(16)
            if (!u.GetWindowRect(hWnd, buffer)) return
            ancho = buffer.getInt(8) - buffer.getInt(0)
            alto = buffer.getInt(12) - buffer.getInt(4)
        }
        if (ancho <= 0 || alto <= 0) return
        val radio = 12 * u.GetDpiForWindow(hWnd).coerceAtLeast(96) / 96
        u.SetWindowRgn(hWnd, g.CreateRoundRectRgn(0, 0, ancho + 1, alto + 1, radio * 2, radio * 2), true)
    }

    internal fun zona(hWnd: Pointer, sx: Int, sy: Int): Int {
        val u = user32 ?: return HTCLIENT
        val buffer = Memory(16)
        if (!u.GetWindowRect(hWnd, buffer)) return HTCLIENT
        val ancho = buffer.getInt(8) - buffer.getInt(0)
        val alto = buffer.getInt(12) - buffer.getInt(4)
        val x = sx - buffer.getInt(0)
        val y = sy - buffer.getInt(4)
        if (!u.IsZoomed(hWnd)) {
            val dpi = u.GetDpiForWindow(hWnd).coerceAtLeast(96)
            val b = (6 * dpi / 96).coerceAtLeast(4)
            val c = b * 3
            val izquierda = x < b
            val derecha = x >= ancho - b
            val arriba = y < b
            val abajo = y >= alto - b
            if (arriba) return if (x < c) HTTOPLEFT else if (x >= ancho - c) HTTOPRIGHT else HTTOP
            if (abajo) return if (x < c) HTBOTTOMLEFT else if (x >= ancho - c) HTBOTTOMRIGHT else HTBOTTOM
            if (izquierda) return if (y < c) HTTOPLEFT else if (y >= alto - c) HTBOTTOMLEFT else HTLEFT
            if (derecha) return if (y < c) HTTOPRIGHT else if (y >= alto - c) HTBOTTOMRIGHT else HTRIGHT
        }
        if (y < altoBarraPx && x < ancho - anchoBotonesPx) return HTCAPTION
        return HTCLIENT
    }

    fun estaMaximizada(ventana: ComposeWindow): Boolean {
        val u = user32 ?: return false
        val h = ventana.windowHandle
        return h != 0L && u.IsZoomed(Pointer(h))
    }

    fun comando(ventana: ComposeWindow, comando: Int) {
        val u = user32 ?: return
        u.PostMessageW(Pointer(ventana.windowHandle), WM_SYSCOMMAND, comando.toLong(), 0L)
    }

    suspend fun instalar(ventana: ComposeWindow, maximizar: Boolean = true) {
        val u = user32 ?: return
        var h = ventana.windowHandle
        while (h == 0L) {
            delay(100)
            h = ventana.windowHandle
        }
        val hRaiz = Pointer(h)
        if (enlazados.add(Pointer.nativeValue(hRaiz))) {
            val estilo = u.GetWindowLongW(hRaiz, GWL_STYLE)
            u.SetWindowLongW(hRaiz, GWL_STYLE, estilo or WS_THICKFRAME or WS_MAXIMIZEBOX or WS_MINIMIZEBOX)
            enlazar(u, hRaiz, hRaiz, true)
            dwm?.let { d ->
                val esquinas = Memory(4).apply { setInt(0, 2) }
                d.DwmSetWindowAttribute(hRaiz, 33, esquinas, 4)
            }
            u.SetWindowPos(hRaiz, null, 0, 0, 0, 0, SWP_FLAGS)
            redondear(hRaiz)
        }
        coroutineScope {
            if (maximizar) {
                launch {
                    while (!u.IsWindowVisible(hRaiz)) delay(200)
                    delay(150)
                    u.PostMessageW(hRaiz, WM_SYSCOMMAND, SC_MAXIMIZE.toLong(), 0L)
                }
            }
            launch {
                for (i in 0 until 40) {
                    enlazarHijos(u, hRaiz)
                    delay(250)
                }
            }
        }
    }

    private fun enlazar(u: User32Lib, hWnd: Pointer, raiz: Pointer, esRaiz: Boolean) {
        val proc = ProcVentana(raiz, esRaiz)
        pincel()?.let { u.SetClassLongPtrW(hWnd, -10, it) }
        synchronized(ventanasEnlazadas) { ventanasEnlazadas.add(hWnd) }
        proc.previo = u.GetWindowLongPtrW(hWnd, GWLP_WNDPROC)
        procesos.add(proc)
        u.SetWindowLongPtrW(hWnd, GWLP_WNDPROC, proc)
    }

    private fun enlazarHijos(u: User32Lib, raiz: Pointer) {
        val enumerador = object : StdCallLibrary.StdCallCallback {
            @Suppress("unused")
            fun callback(hijo: Pointer, lParam: Long): Boolean {
                if (enlazados.add(Pointer.nativeValue(hijo))) enlazar(u, hijo, raiz, false)
                return true
            }
        }
        enumeradores.add(enumerador)
        u.EnumChildWindows(raiz, enumerador, 0L)
    }
}
