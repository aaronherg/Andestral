package com.gooservis.andestral.presentation.component

import andestral.shared.generated.resources.*
import androidx.compose.animation.*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.max
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

enum class NotificationType {
    Exitoso, Error, Advertencia, Informacion
}

private const val MENSAJE_RESTRINGIDO = "Usted no tiene permiso para ejecutar esta accion"

private var notificacionCounter = 0
private val notificacionesGlobal = mutableStateListOf<NotificacionData>()

data class NotificacionData(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val tipo: NotificationType
)

fun Notificacion(titulo: String, descripcion: String, tipo: NotificationType) {
    val restringida = descripcion.trim().equals(MENSAJE_RESTRINGIDO, ignoreCase = true)

    if (restringida && notificacionesGlobal.any {
            it.descripcion.equals(MENSAJE_RESTRINGIDO, ignoreCase = true)
        }) {
        return
    }

    notificacionCounter++
    notificacionesGlobal.add(
        NotificacionData(
            id = notificacionCounter,
            titulo = if (restringida) "Restringido" else titulo,
            descripcion = if (restringida) MENSAJE_RESTRINGIDO else descripcion,
            tipo = if (restringida) NotificationType.Advertencia else tipo
        )
    )
}

@Composable
fun NotificationHost() {
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 35.dp, end = 10.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (notificacion in notificacionesGlobal) {
                key(notificacion.id) {
                    NotificationItem(
                        title = notificacion.titulo,
                        description = notificacion.descripcion,
                        type = notificacion.tipo,
                        onDismiss = {
                            scope.launch {
                                notificacionesGlobal.remove(notificacion)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationItem(
    title: String,
    description: String,
    type: NotificationType,
    onDismiss: () -> Unit
) {
    val c = lapiz
    val (color, icono) = when (type) {
        NotificationType.Exitoso -> c.verde to Icono.Check
        NotificationType.Error -> c.rojo to Icono.Cerrar
        NotificationType.Advertencia -> c.rojo to Icono.Alerta
        NotificationType.Informacion -> c.azul to Icono.Info
    }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(title, description) {
        visible = true
        delay(3200)
        visible = false
        delay(260)
        onDismiss()
    }
    AnimatedVisibility(visible, enter = fadeIn() + slideInHorizontally { it / 2 }, exit = fadeOut() + slideOutHorizontally { it / 2 }) {
        Row(
            Modifier.widthIn(max = 300.dp).boceto(color = color, radio = 12.dp, relleno = c.hoja, grosor = 1.8.dp, semilla = title.hashCode(), dibujar = true).padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconoLapiz(icono, color = color, tamano = 22.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Titulo(title, tamano = 15, color = color)
                Texto(description, tamano = 14)
            }
        }
    }
}
