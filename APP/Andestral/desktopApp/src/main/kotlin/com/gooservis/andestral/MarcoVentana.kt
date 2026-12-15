package com.gooservis.andestral

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import com.gooservis.andestral.presentation.component.LocalInsetVentana
import androidx.compose.foundation.window.WindowDraggableArea
import com.gooservis.andestral.ui.theme.BackgroundMain
import com.gooservis.andestral.ui.theme.BorderColor
import com.gooservis.andestral.ui.theme.PrimaryText
import com.gooservis.andestral.ui.theme.SecondaryText
import java.awt.Cursor
import java.awt.Dimension
import java.awt.GraphicsEnvironment
import java.awt.MouseInfo
import java.awt.Rectangle
import java.awt.Toolkit

class ColoresVentana(val fondo: Color, val tinta: Color, val suave: Color)

val LocalColoresVentana = compositionLocalOf { ColoresVentana(BackgroundMain, PrimaryText, SecondaryText) }

enum class EstiloVentana { WINDOWS, LINUX, MAC }

fun estiloVentana(): EstiloVentana {
    val so = System.getProperty("ventana.estilo", System.getProperty("os.name", "")).lowercase()
    return when {
        so.contains("mac") || so.contains("darwin") -> EstiloVentana.MAC
        so.contains("win") -> EstiloVentana.WINDOWS
        else -> EstiloVentana.LINUX
    }
}

fun macNativo(): Boolean {
    val so = System.getProperty("os.name", "").lowercase()
    return so.contains("mac") || so.contains("darwin")
}

private const val ANCHO_MINIMO = 520
private const val ALTO_MINIMO = 360
private val AltoBarra = 36.dp
private val AnchoBotonWindows = 46.dp

@Composable
fun FrameWindowScope.MarcoVentana(
    titulo: String,
    estado: WindowState,
    alCerrar: () -> Unit,
    colores: ColoresVentana = ColoresVentana(BackgroundMain, PrimaryText, SecondaryText),
    maximizarAlIniciar: Boolean = true,
    contenido: @Composable () -> Unit
) {
    LaunchedEffect(Unit) { window.minimumSize = Dimension(ANCHO_MINIMO, ALTO_MINIMO) }
    CompositionLocalProvider(LocalColoresVentana provides colores) {
    when (remember { estiloVentana() }) {
        EstiloVentana.WINDOWS -> MarcoWindows(titulo, estado, alCerrar, maximizarAlIniciar, contenido)
        EstiloVentana.MAC -> if (macNativo()) MarcoMac(titulo, contenido) else MarcoLinux(titulo, alCerrar, maximizarAlIniciar, contenido, simulaMac = true)
        EstiloVentana.LINUX -> MarcoLinux(titulo, alCerrar, maximizarAlIniciar, contenido, simulaMac = false)
    }
    }
}

@Composable
private fun FrameWindowScope.MarcoWindows(
    titulo: String,
    estado: WindowState,
    alCerrar: () -> Unit,
    maximizarAlIniciar: Boolean,
    contenido: @Composable () -> Unit
) {
    val densidad = LocalDensity.current.density
    LaunchedEffect(Unit) { NativoWindows.instalar(window, maximizarAlIniciar) }
    val colorFondo = LocalColoresVentana.current.fondo
    SideEffect {
        val fondo = java.awt.Color(colorFondo.toArgb())
        window.background = fondo
        window.contentPane.background = fondo
        NativoWindows.fijarFondo(colorFondo.toArgb())
    }
    SideEffect { NativoWindows.geometria(AltoBarra.value * densidad, AnchoBotonWindows.value * 3 * densidad) }
    var maximizada by remember { mutableStateOf(false) }
    DisposableEffect(window) {
        val oyente = object : java.awt.event.ComponentAdapter() {
            override fun componentResized(e: java.awt.event.ComponentEvent) {
                maximizada = NativoWindows.estaMaximizada(window)
            }
        }
        window.addComponentListener(oyente)
        maximizada = NativoWindows.estaMaximizada(window)
        onDispose { window.removeComponentListener(oyente) }
    }
    Box(modifier = Modifier.fillMaxSize().background(LocalColoresVentana.current.fondo)) {
        CompositionLocalProvider(LocalInsetVentana provides AltoBarra) { contenido() }
        Row(modifier = Modifier.fillMaxWidth().height(AltoBarra), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f)) { MarcaTitulo(titulo) }
            BotonWindows(Glifo.MINIMIZAR, { NativoWindows.comando(window, SC_MINIMIZE) })
            BotonWindows(
                if (maximizada) Glifo.RESTAURAR else Glifo.MAXIMIZAR,
                { NativoWindows.comando(window, if (NativoWindows.estaMaximizada(window)) SC_RESTORE else SC_MAXIMIZE) }
            )
            BotonWindows(Glifo.CERRAR, alCerrar, cierre = true)
        }
    }
}

@Composable
private fun FrameWindowScope.MarcoMac(titulo: String, contenido: @Composable () -> Unit) {
    val colorFondoMac = LocalColoresVentana.current.fondo
    SideEffect {
        window.background = java.awt.Color(colorFondoMac.toArgb())
        window.rootPane.putClientProperty("apple.awt.fullWindowContent", true)
        window.rootPane.putClientProperty("apple.awt.transparentTitleBar", true)
        window.rootPane.putClientProperty("apple.awt.windowTitleVisible", false)
    }
    var pantallaCompleta by remember { mutableStateOf(false) }
    DisposableEffect(window) {
        val oyente = object : java.awt.event.ComponentAdapter() {
            override fun componentResized(e: java.awt.event.ComponentEvent) {
                val pantalla = (window.graphicsConfiguration ?: GraphicsEnvironment.getLocalGraphicsEnvironment().defaultScreenDevice.defaultConfiguration).bounds
                pantallaCompleta = window.width >= pantalla.width && window.height >= pantalla.height
            }
        }
        window.addComponentListener(oyente)
        onDispose { window.removeComponentListener(oyente) }
    }
    Box(modifier = Modifier.fillMaxSize().background(LocalColoresVentana.current.fondo)) {
        CompositionLocalProvider(LocalInsetVentana provides (if (pantallaCompleta) 0.dp else 28.dp)) { contenido() }
        if (!pantallaCompleta) {
            Box(modifier = Modifier.fillMaxWidth().height(28.dp), contentAlignment = Alignment.Center) {
                MarcaTitulo(titulo, centrada = true)
            }
        }
    }
}

@Composable
private fun FrameWindowScope.MarcoLinux(
    titulo: String,
    alCerrar: () -> Unit,
    maximizarAlIniciar: Boolean,
    contenido: @Composable () -> Unit,
    simulaMac: Boolean
) {
    var maximizada by remember { mutableStateOf(false) }
    var normales by remember { mutableStateOf<Rectangle?>(null) }
    var pulsacion by remember { mutableStateOf(Pair(0, 0)) }
    var origen by remember { mutableStateOf(Pair(0, 0)) }

    fun utilizable(): Rectangle {
        val configuracion = window.graphicsConfiguration ?: GraphicsEnvironment.getLocalGraphicsEnvironment().defaultScreenDevice.defaultConfiguration
        val pantalla = configuracion.bounds
        val m = Toolkit.getDefaultToolkit().getScreenInsets(configuracion)
        return Rectangle(pantalla.x + m.left, pantalla.y + m.top, pantalla.width - m.left - m.right, pantalla.height - m.top - m.bottom)
    }

    fun alternar() {
        if (maximizada) {
            window.bounds = normales ?: Rectangle(utilizable().x + 80, utilizable().y + 60, 1100, 720)
            maximizada = false
        } else {
            normales = window.bounds
            window.bounds = utilizable()
            maximizada = true
        }
    }

    fun minimizar() {
        window.extendedState = window.extendedState or java.awt.Frame.ICONIFIED
    }

    LaunchedEffect(Unit) {
        val u = utilizable()
        if (maximizarAlIniciar) {
            normales = Rectangle(u.x + (u.width - 1100) / 2, u.y + (u.height - 720) / 2, 1100, 720)
            window.bounds = u
            maximizada = true
        } else {
            normales = window.bounds
        }
    }

    val forma = if (maximizada) RectangleShape else RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(forma)
            .background(LocalColoresVentana.current.fondo)
            .then(if (maximizada) Modifier else Modifier.border(1.dp, LocalColoresVentana.current.tinta.copy(alpha = 0.18f), forma))
    ) {
        CompositionLocalProvider(LocalInsetVentana provides 40.dp) { contenido() }
        Box(modifier = Modifier.fillMaxWidth().height(40.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) { detectTapGestures(onDoubleTap = { alternar() }) }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = {
                                    val p = MouseInfo.getPointerInfo().location
                                    if (maximizada) {
                                        val proporcion = (p.x - window.x).toFloat() / window.width.coerceAtLeast(1)
                                        val n = normales ?: Rectangle(p.x - 550, p.y - 12, 1100, 720)
                                        window.bounds = Rectangle((p.x - n.width * proporcion).toInt(), p.y - 20, n.width, n.height)
                                        maximizada = false
                                    }
                                    pulsacion = Pair(p.x, p.y)
                                    origen = Pair(window.x, window.y)
                                },
                                onDrag = { cambio, _ ->
                                    cambio.consume()
                                    val p = MouseInfo.getPointerInfo().location
                                    window.setLocation(origen.first + p.x - pulsacion.first, origen.second + p.y - pulsacion.second)
                                }
                            )
                        }
                )
                if (simulaMac) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        MarcaTitulo(titulo, centrada = true)
                    }
                    SemaforoMac({ alCerrar() }, { minimizar() }, { alternar() })
                } else {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) { MarcaTitulo(titulo) }
                        BotonLinux(Glifo.MINIMIZAR, { minimizar() })
                        Spacer(modifier = Modifier.width(8.dp))
                        BotonLinux(if (maximizada) Glifo.RESTAURAR else Glifo.MAXIMIZAR, { alternar() })
                        Spacer(modifier = Modifier.width(8.dp))
                        BotonLinux(Glifo.CERRAR, alCerrar, cierre = true)
                    }
                }
            }
        if (!maximizada) BordesRedimension()
    }
}

@Composable
private fun MarcaTitulo(titulo: String, centrada: Boolean = false) {
    Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource("logotipo_clean.png"),
            contentDescription = null,
            modifier = Modifier.size(if (centrada) 16.dp else 18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = titulo,
            color = if (centrada) LocalColoresVentana.current.suave else LocalColoresVentana.current.tinta,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun BotonWindows(glifo: Glifo, alClic: () -> Unit, cierre: Boolean = false) {
    val interaccion = remember { MutableInteractionSource() }
    val encima by interaccion.collectIsHoveredAsState()
    val fondo = when {
        encima && cierre -> Color(0xFFE81123)
        encima -> LocalColoresVentana.current.tinta.copy(alpha = 0.10f)
        else -> Color.Transparent
    }
    Box(
        modifier = Modifier
            .width(AnchoBotonWindows)
            .fillMaxHeight()
            .background(fondo)
            .hoverable(interaccion)
            .pointerInput(Unit) { detectTapGestures(onTap = { alClic() }) },
        contentAlignment = Alignment.Center
    ) {
        DibujoGlifo(glifo, if (encima && cierre) Color.White else LocalColoresVentana.current.tinta.copy(alpha = 0.88f), 10.dp, 1.2f)
    }
}

@Composable
private fun SemaforoMac(cerrar: () -> Unit, minimizar: () -> Unit, maximizar: () -> Unit) {
    val interaccion = remember { MutableInteractionSource() }
    val encima by interaccion.collectIsHoveredAsState()
    Row(
        modifier = Modifier.padding(start = 14.dp).fillMaxHeight().hoverable(interaccion),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BotonMac(Color(0xFFFF5F57), Glifo.CERRAR, encima, cerrar)
        Spacer(modifier = Modifier.width(8.dp))
        BotonMac(Color(0xFFFEBC2E), Glifo.MINIMIZAR, encima, minimizar)
        Spacer(modifier = Modifier.width(8.dp))
        BotonMac(Color(0xFF28C840), Glifo.MAXIMIZAR, encima, maximizar)
    }
}

@Composable
private fun BotonMac(color: Color, glifo: Glifo, mostrarGlifo: Boolean, alClic: () -> Unit) {
    Box(
        modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(color)
            .pointerInput(Unit) { detectTapGestures(onTap = { alClic() }) },
        contentAlignment = Alignment.Center
    ) {
        if (mostrarGlifo) DibujoGlifo(glifo, Color.Black.copy(alpha = 0.55f), 6.dp, 1.1f)
    }
}

@Composable
private fun BotonLinux(glifo: Glifo, alClic: () -> Unit, cierre: Boolean = false) {
    val interaccion = remember { MutableInteractionSource() }
    val encima by interaccion.collectIsHoveredAsState()
    val fondo = when {
        encima && cierre -> Color(0xFFE5484D)
        encima -> LocalColoresVentana.current.tinta.copy(alpha = 0.18f)
        else -> LocalColoresVentana.current.tinta.copy(alpha = 0.08f)
    }
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(fondo)
            .hoverable(interaccion)
            .pointerInput(Unit) { detectTapGestures(onTap = { alClic() }) },
        contentAlignment = Alignment.Center
    ) {
        DibujoGlifo(glifo, if (false) Color.White else LocalColoresVentana.current.tinta.copy(alpha = 0.92f), 9.dp, 1.2f)
    }
}

private enum class Glifo { MINIMIZAR, MAXIMIZAR, RESTAURAR, CERRAR }

@Composable
private fun DibujoGlifo(glifo: Glifo, color: Color, tam: Dp, grosor: Float) {
    Canvas(modifier = Modifier.size(tam)) {
        val g = grosor * density
        val s = size.width
        val trazo = Stroke(width = g, cap = StrokeCap.Round)
        when (glifo) {
            Glifo.MINIMIZAR -> drawLine(color, Offset(0f, s / 2), Offset(s, s / 2), g, StrokeCap.Round)
            Glifo.MAXIMIZAR -> drawRect(color, Offset(g / 2, g / 2), Size(s - g, s - g), style = trazo)
            Glifo.RESTAURAR -> {
                val d = s * 0.7f
                drawRect(color, Offset(g / 2, s - d + g / 2), Size(d - g, d - g), style = trazo)
                drawLine(color, Offset(s - d + g / 2, g / 2), Offset(s - g / 2, g / 2), g, StrokeCap.Round)
                drawLine(color, Offset(s - g / 2, g / 2), Offset(s - g / 2, d - g / 2), g, StrokeCap.Round)
            }
            Glifo.CERRAR -> {
                drawLine(color, Offset(0f, 0f), Offset(s, s), g, StrokeCap.Round)
                drawLine(color, Offset(s, 0f), Offset(0f, s), g, StrokeCap.Round)
            }
        }
    }
}

private enum class Borde(val cursor: Int, val izquierda: Boolean, val derecha: Boolean, val arriba: Boolean, val abajo: Boolean) {
    N(Cursor.N_RESIZE_CURSOR, false, false, true, false),
    S(Cursor.S_RESIZE_CURSOR, false, false, false, true),
    O(Cursor.W_RESIZE_CURSOR, true, false, false, false),
    E(Cursor.E_RESIZE_CURSOR, false, true, false, false),
    NO(Cursor.NW_RESIZE_CURSOR, true, false, true, false),
    NE(Cursor.NE_RESIZE_CURSOR, false, true, true, false),
    SO(Cursor.SW_RESIZE_CURSOR, true, false, false, true),
    SE(Cursor.SE_RESIZE_CURSOR, false, true, false, true)
}

@Composable
private fun FrameWindowScope.BordesRedimension() {
    val g = 6.dp
    Box(modifier = Modifier.fillMaxSize()) {
        ManejadorBorde(Borde.N, Modifier.align(Alignment.TopCenter).fillMaxWidth().height(g))
        ManejadorBorde(Borde.S, Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(g))
        ManejadorBorde(Borde.O, Modifier.align(Alignment.CenterStart).fillMaxHeight().width(g))
        ManejadorBorde(Borde.E, Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(g))
        ManejadorBorde(Borde.NO, Modifier.align(Alignment.TopStart).size(g * 2))
        ManejadorBorde(Borde.NE, Modifier.align(Alignment.TopEnd).size(g * 2))
        ManejadorBorde(Borde.SO, Modifier.align(Alignment.BottomStart).size(g * 2))
        ManejadorBorde(Borde.SE, Modifier.align(Alignment.BottomEnd).size(g * 2))
    }
}

@Composable
private fun FrameWindowScope.ManejadorBorde(borde: Borde, modifier: Modifier) {
    var puntoInicial by remember { mutableStateOf(Pair(0, 0)) }
    var limitesIniciales by remember { mutableStateOf(Rectangle()) }
    Box(
        modifier = modifier
            .pointerHoverIcon(PointerIcon(Cursor.getPredefinedCursor(borde.cursor)))
            .pointerInput(borde) {
                detectDragGestures(
                    onDragStart = {
                        val p = MouseInfo.getPointerInfo().location
                        puntoInicial = Pair(p.x, p.y)
                        limitesIniciales = window.bounds
                    },
                    onDrag = { cambio, _ ->
                        cambio.consume()
                        val p = MouseInfo.getPointerInfo().location
                        val dx = p.x - puntoInicial.first
                        val dy = p.y - puntoInicial.second
                        val b = Rectangle(limitesIniciales)
                        if (borde.derecha) b.width = (limitesIniciales.width + dx).coerceAtLeast(ANCHO_MINIMO)
                        if (borde.abajo) b.height = (limitesIniciales.height + dy).coerceAtLeast(ALTO_MINIMO)
                        if (borde.izquierda) {
                            val ancho = (limitesIniciales.width - dx).coerceAtLeast(ANCHO_MINIMO)
                            b.x = limitesIniciales.x + limitesIniciales.width - ancho
                            b.width = ancho
                        }
                        if (borde.arriba) {
                            val alto = (limitesIniciales.height - dy).coerceAtLeast(ALTO_MINIMO)
                            b.y = limitesIniciales.y + limitesIniciales.height - alto
                            b.height = alto
                        }
                        window.bounds = b
                    }
                )
            }
    )
}
