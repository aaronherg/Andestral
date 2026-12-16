package com.gooservis.andestral.presentation.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.max

@Composable
fun Modal(
    titulo: String,
    onCerrar: () -> Unit,
    descripcion: String = "",
    ancho: Dp = 540.dp,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val movil = maxWidth < 600.dp
            val alto = maxHeight * 0.9f
            val entrada = remember { Animatable(0f) }
            LaunchedEffect(Unit) { entrada.animateTo(1f, spring(dampingRatio = .8f, stiffness = 420f)) }
            Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onCerrar))
            Column(
                Modifier
                    .align(if (movil) Alignment.BottomCenter else Alignment.Center)
                    .then(if (movil) Modifier.fillMaxWidth() else Modifier.width(ancho))
                    .heightIn(max = alto)
                    .padding(8.dp)
                    .graphicsLayer {
                        alpha = entrada.value.coerceIn(0f, 1f)
                        translationY = (1f - entrada.value) * 90f
                        scaleX = .96f + .04f * entrada.value
                        scaleY = .96f + .04f * entrada.value
                    }
                    .boceto(radio = 24.dp, relleno = lapiz.papel, grosor = 2.dp, semilla = titulo.hashCode())
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Titulo(titulo, tamano = 22)
                        if (descripcion.isNotBlank()) Texto(descripcion, tamano = 14, color = lapiz.suave)
                    }
                    IconoLapiz(Icono.Cerrar, Modifier.clickable(onClick = onCerrar).padding(8.dp), color = lapiz.suave, tamano = 18.dp, descripcion = "Cerrar")
                }
                LineaALapiz(Modifier.padding(vertical = 6.dp))
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(2.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = contenido)
            }
        }
    }
}

@Composable
fun ModalTexto(
    titulo: String,
    etiqueta: String,
    confirmar: String,
    onConfirmar: (String) -> Unit,
    onCerrar: () -> Unit,
    descripcion: String = "",
    inicial: String = "",
    obligatorio: Boolean = true,
    peligro: Boolean = false
) {
    var texto by remember { mutableStateOf(inicial) }
    Modal(titulo, onCerrar, descripcion) {
        TextArea(texto, { texto = it }, etiqueta, minHeight = 100)
        Button(confirmar, {
            onConfirmar(texto.trim())
            onCerrar()
        }, enabled = !obligatorio || texto.isNotBlank(), peligro = peligro)
    }
}
