package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.max

@Composable
fun Pantalla(
    titulo: String,
    descripcion: String,
    onRetroceder: (() -> Unit)? = null,
    accion: Icono? = null,
    accionTexto: String = "",
    onAccion: () -> Unit = {},
    contenido: @Composable ColumnScope.() -> Unit
) {
    Box(Modifier.fillMaxSize().papel()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = LocalInsetVentana.current + if (onRetroceder == null) 80.dp else 14.dp)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth().widthIn(max = 1900.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onRetroceder != null) {
                    IconoLapiz(Icono.Atras, Modifier.clickable(onClick = onRetroceder).padding(6.dp), tamano = 30.dp, descripcion = "Retroceder")
                    Spacer(Modifier.width(6.dp))
                }
                Column(Modifier.weight(1f)) {
                    Titulo(titulo, tamano = 26)
                    Texto(descripcion, tamano = 14, color = lapiz.suave)
                }
                if (accion != null) {
                    Row(
                        Modifier.boceto(radio = 16.dp, rayado = lapiz.grafito.copy(alpha = 0.14f), grosor = 1.8.dp, semilla = titulo.hashCode() + 1).clickable(onClick = onAccion).padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconoLapiz(accion, tamano = 18.dp, descripcion = accionTexto)
                        if (accionTexto.isNotBlank()) {
                            Spacer(Modifier.width(6.dp))
                            Titulo(accionTexto, tamano = 14)
                        }
                    }
                }
            }
            LineaALapiz(Modifier.widthIn(max = 1900.dp).padding(top = 6.dp, bottom = 10.dp))
            Column(
                Modifier.weight(1f).fillMaxWidth().widthIn(max = 1900.dp).verticalScroll(rememberScrollState()).padding(horizontal = 2.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                contenido()
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun <T> Rejilla(elementos: List<T>, anchoMinimo: Dp = 330.dp, elemento: @Composable (T) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columnas = (maxWidth / anchoMinimo).toInt().coerceIn(1, 5)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            elementos.chunked(columnas).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    fila.forEach { Box(Modifier.weight(1f)) { elemento(it) } }
                    repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
fun DosColumnas(izquierda: @Composable ColumnScope.() -> Unit, derecha: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 860.dp) Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(Modifier.weight(1.35f), verticalArrangement = Arrangement.spacedBy(14.dp), content = izquierda)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp), content = derecha)
        } else Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            izquierda()
            derecha()
        }
    }
}

@Composable
fun TresColumnas(
    primera: @Composable ColumnScope.() -> Unit,
    segunda: @Composable ColumnScope.() -> Unit,
    tercera: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val espacio = Arrangement.spacedBy(14.dp)
        when {
            maxWidth >= 1150.dp -> Row(horizontalArrangement = espacio) {
                Column(Modifier.weight(1f), verticalArrangement = espacio, content = primera)
                Column(Modifier.weight(1f), verticalArrangement = espacio, content = segunda)
                Column(Modifier.weight(1f), verticalArrangement = espacio, content = tercera)
            }
            maxWidth >= 760.dp -> Row(horizontalArrangement = espacio) {
                Column(Modifier.weight(1f), verticalArrangement = espacio, content = primera)
                Column(Modifier.weight(1f), verticalArrangement = espacio) {
                    segunda()
                    tercera()
                }
            }
            else -> Column(verticalArrangement = espacio) {
                primera()
                segunda()
                tercera()
            }
        }
    }
}
