package com.gooservis.andestral

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import com.gooservis.andestral.ui.theme.BackgroundMain
import com.gooservis.andestral.ui.theme.BorderColor
import com.gooservis.andestral.ui.theme.PrimaryText
import com.gooservis.andestral.ui.theme.SecondaryText
import java.awt.Cursor
import java.awt.GraphicsEnvironment
import java.awt.MouseInfo
import java.awt.Rectangle
import java.awt.Toolkit

enum class EstiloVentana { WINDOWS, LINUX, MAC }

fun estiloVentana(): EstiloVentana {
    val so = System.getProperty("ventana.estilo", System.getProperty("os.name", "")).lowercase()
    return when {
        so.contains("mac") || so.contains("darwin") -> EstiloVentana.MAC
        so.contains("win") -> EstiloVentana.WINDOWS
        else -> EstiloVentana.LINUX
    }
}

private val RadioVentana = 12.dp
private val GrosorBorde = 6.dp
private const val ANCHO_MINIMO = 520
private const val ALTO_MINIMO = 360

@Composable
fun FrameWindowScope.MarcoVentana(
    titulo: String,
    estado: WindowState,
    alCerrar: () -> Unit,
    contenido: @Composable () -> Unit
) {
    val estilo = remember { estiloVentana() }
    val maximizada = estado.placement == WindowPlacement.Maximized

    LaunchedEffect(Unit) {
        window.minimumSize = java.awt.Dimension(ANCHO_MINIMO, ALTO_MINIMO)
    }
    LaunchedEffect(estado.placement) {
        val configuracion = window.graphicsConfiguration ?: GraphicsEnvironment.getLocalGraphicsEnvironment().defaultScreenDevice.defaultConfiguration
        val pantalla = configuracion.bounds
        val margenes = Toolkit.getDefaultToolkit().getScreenInsets(configuracion)
        window.maximizedBounds = Rectangle(
            margenes.left,
            margenes.top,
            pantalla.width - margenes.left - margenes.right,
            pantalla.height - margenes.top - margenes.bottom
        )
    }

    val forma = if (maximizada) RectangleShape else RoundedCornerShape(RadioVentana)
    val alternarMaximizada = {
        estado.placement = if (maximizada) WindowPlacement.Floating else WindowPlacement.Maximized
    }
    val minimizar = { estado.isMinimized = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(forma)
            .background(BackgroundMain)
            .then(if (maximizada) Modifier else Modifier.border(1.dp, BorderColor.copy(alpha = 0.7f), forma))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BarraTitulo(estilo, titulo, maximizada, minimizar, alternarMaximizada, alCerrar)
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                contenido()
            }
        }
        if (!maximizada) BordesRedimension()
    }
}

@Composable
private fun FrameWindowScope.BarraTitulo(
    estilo: EstiloVentana,
    titulo: String,
    maximizada: Boolean,
    minimizar: () -> Unit,
    alternarMaximizada: () -> Unit,
    cerrar: () -> Unit
) {
    val alto = when (estilo) {
        EstiloVentana.WINDOWS -> 36.dp
        EstiloVentana.LINUX -> 40.dp
        EstiloVentana.MAC -> 38.dp
    }
    Box(modifier = Modifier.fillMaxWidth().height(alto)) {
        WindowDraggableArea(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) { detectTapGestures(onDoubleTap = { alternarMaximizada() }) }
        ) {
            Box(modifier = Modifier.fillMaxSize())
        }
        when (estilo) {
            EstiloVentana.WINDOWS -> BarraWindows(titulo, maximizada, minimizar, alternarMaximizada, cerrar)
            EstiloVentana.LINUX -> BarraLinux(titulo, maximizada, minimizar, alternarMaximizada, cerrar)
            EstiloVentana.MAC -> BarraMac(titulo, minimizar, alternarMaximizada, cerrar)
        }
    }
}

@Composable
private fun MarcaTitulo(titulo: String, centrada: Boolean = false) {
    Row(
        modifier = Modifier.padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource("logotipo_clean.png"),
            contentDescription = null,
            modifier = Modifier.size(if (centrada) 16.dp else 18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = titulo,
            color = if (centrada) SecondaryText else PrimaryText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun BarraWindows(
    titulo: String,
    maximizada: Boolean,
    minimizar: () -> Unit,
    alternarMaximizada: () -> Unit,
    cerrar: () -> Unit
) {
    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.weight(1f)) { MarcaTitulo(titulo) }
        BotonWindows(Glifo.MINIMIZAR, minimizar)
        BotonWindows(if (maximizada) Glifo.RESTAURAR else Glifo.MAXIMIZAR, alternarMaximizada)
        BotonWindows(Glifo.CERRAR, cerrar, cierre = true)
    }
}

@Composable
private fun BotonWindows(glifo: Glifo, alClic: () -> Unit, cierre: Boolean = false) {
    val interaccion = remember { MutableInteractionSource() }
    val encima by interaccion.collectIsHoveredAsState()
    val fondo = when {
        encima && cierre -> Color(0xFFE81123)
        encima -> Color.White.copy(alpha = 0.10f)
        else -> Color.Transparent
    }
    Box(
        modifier = Modifier
            .width(46.dp)
            .fillMaxHeight()
            .background(fondo)
            .hoverable(interaccion)
            .pointerInput(Unit) { detectTap(alClic) },
        contentAlignment = Alignment.Center
    ) {
        DibujoGlifo(glifo, Color.White.copy(alpha = if (encima && cierre) 1f else 0.88f), 10.dp, 1.2f)
    }
}

@Composable
private fun BarraLinux(
    titulo: String,
    maximizada: Boolean,
    minimizar: () -> Unit,
    alternarMaximizada: () -> Unit,
    cerrar: () -> Unit
) {
    Row(modifier = Modifier.fillMaxSize().padding(end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.weight(1f)) { MarcaTitulo(titulo) }
        BotonLinux(Glifo.MINIMIZAR, minimizar)
        Spacer(modifier = Modifier.width(8.dp))
        BotonLinux(if (maximizada) Glifo.RESTAURAR else Glifo.MAXIMIZAR, alternarMaximizada)
        Spacer(modifier = Modifier.width(8.dp))
        BotonLinux(Glifo.CERRAR, cerrar, cierre = true)
    }
}

@Composable
private fun BotonLinux(glifo: Glifo, alClic: () -> Unit, cierre: Boolean = false) {
    val interaccion = remember { MutableInteractionSource() }
    val encima by interaccion.collectIsHoveredAsState()
    val fondo = when {
        encima && cierre -> Color(0xFFE5484D)
        encima -> Color.White.copy(alpha = 0.18f)
        else -> Color.White.copy(alpha = 0.08f)
    }
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(fondo)
            .hoverable(interaccion)
            .pointerInput(Unit) { detectTap(alClic) },
        contentAlignment = Alignment.Center
    ) {
        DibujoGlifo(glifo, Color.White.copy(alpha = 0.92f), 9.dp, 1.2f)
    }
}

@Composable
private fun BarraMac(
    titulo: String,
    minimizar: () -> Unit,
    alternarMaximizada: () -> Unit,
    cerrar: () -> Unit
) {
    val interaccion = remember { MutableInteractionSource() }
    val encima by interaccion.collectIsHoveredAsState()
    Box(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(start = 14.dp).fillMaxHeight().hoverable(interaccion),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BotonMac(Color(0xFFFF5F57), Glifo.CERRAR, encima, cerrar)
            Spacer(modifier = Modifier.width(8.dp))
            BotonMac(Color(0xFFFEBC2E), Glifo.MINIMIZAR, encima, minimizar)
            Spacer(modifier = Modifier.width(8.dp))
            BotonMac(Color(0xFF28C840), Glifo.MAXIMIZAR, encima, alternarMaximizada)
        }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            MarcaTitulo(titulo, centrada = true)
        }
    }
}

@Composable
private fun BotonMac(color: Color, glifo: Glifo, mostrarGlifo: Boolean, alClic: () -> Unit) {
    Box(
        modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(color)
            .pointerInput(Unit) { detectTap(alClic) },
        contentAlignment = Alignment.Center
    ) {
        if (mostrarGlifo) DibujoGlifo(glifo, Color.Black.copy(alpha = 0.55f), 6.dp, 1.1f)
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

private suspend fun androidx.compose.ui.input.pointer.PointerInputScope.detectTap(alClic: () -> Unit) {
    detectTapGestures(onTap = { alClic() })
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
    Box(modifier = Modifier.fillMaxSize()) {
        ManejadorBorde(Borde.N, Modifier.align(Alignment.TopCenter).fillMaxWidth().height(GrosorBorde))
        ManejadorBorde(Borde.S, Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(GrosorBorde))
        ManejadorBorde(Borde.O, Modifier.align(Alignment.CenterStart).fillMaxHeight().width(GrosorBorde))
        ManejadorBorde(Borde.E, Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(GrosorBorde))
        ManejadorBorde(Borde.NO, Modifier.align(Alignment.TopStart).size(GrosorBorde * 2))
        ManejadorBorde(Borde.NE, Modifier.align(Alignment.TopEnd).size(GrosorBorde * 2))
        ManejadorBorde(Borde.SO, Modifier.align(Alignment.BottomStart).size(GrosorBorde * 2))
        ManejadorBorde(Borde.SE, Modifier.align(Alignment.BottomEnd).size(GrosorBorde * 2))
    }
}

@Composable
private fun FrameWindowScope.ManejadorBorde(borde: Borde, modifier: Modifier) {
    var puntoInicial = remember { intArrayOf(0, 0) }
    var limitesIniciales = remember { Rectangle() }
    Box(
        modifier = modifier
            .pointerHoverIcon(PointerIcon(Cursor.getPredefinedCursor(borde.cursor)))
            .pointerInput(borde) {
                detectDragGestures(
                    onDragStart = {
                        val p = MouseInfo.getPointerInfo().location
                        puntoInicial = intArrayOf(p.x, p.y)
                        limitesIniciales = window.bounds
                    },
                    onDrag = { cambio, _ ->
                        cambio.consume()
                        val p = MouseInfo.getPointerInfo().location
                        val dx = p.x - puntoInicial[0]
                        val dy = p.y - puntoInicial[1]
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
