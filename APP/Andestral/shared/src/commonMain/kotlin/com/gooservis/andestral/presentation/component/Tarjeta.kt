package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    semilla: Int = 1,
    rayada: Boolean = false,
    color: Color = lapiz.grafito,
    onClick: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .fillMaxWidth()
            .boceto(color = color.copy(alpha = if (color == lapiz.grafito) 0.32f else 0.8f), radio = 18.dp, relleno = lapiz.hoja, rayado = if (rayada) color.copy(alpha = 0.10f) else Color.Transparent, semilla = semilla, dibujar = true)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(18.dp),
        content = contenido
    )
}

@Composable
fun Fila(
    titulo: String,
    detalle: String = "",
    icono: Icono? = null,
    semilla: Int = titulo.hashCode(),
    color: Color = lapiz.grafito,
    onClick: (() -> Unit)? = null,
    avatar: (@Composable () -> Unit)? = null,
    final: (@Composable () -> Unit)? = null
) {
    Tarjeta(semilla = semilla, onClick = onClick, color = color) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (avatar != null) {
                avatar()
                Spacer(Modifier.width(12.dp))
            } else if (icono != null) {
                IconoLapiz(icono, color = color, tamano = 30.dp)
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f)) {
                Titulo(titulo, tamano = 17)
                if (detalle.isNotBlank()) Texto(detalle, tamano = 14, color = lapiz.suave)
            }
            Spacer(Modifier.width(8.dp))
            if (final != null) final() else if (onClick != null) IconoLapiz(Icono.Adelante, color = lapiz.suave, tamano = 18.dp)
        }
    }
}

@Composable
fun Etiqueta(texto: String, color: Color = lapiz.grafito, icono: Icono? = null) {
    Row(
        Modifier.boceto(color = color, radio = 20.dp, rayado = color.copy(alpha = 0.12f), grosor = 1.1.dp, semilla = texto.hashCode(), vivo = false).padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icono != null) {
            IconoLapiz(icono, color = color, tamano = 14.dp)
            Spacer(Modifier.width(4.dp))
        }
        Texto(texto, tamano = 13, color = color, lineas = 1)
    }
}

@Composable
fun Avatar(nombre: String, agente: Boolean, modifier: Modifier = Modifier, tamano: Dp = 46.dp, activo: Boolean = false) {
    val color = if (activo) lapiz.verde else lapiz.grafito
    Box(
        modifier.size(tamano).boceto(color = color, radio = if (agente) tamano * 0.28f else tamano / 2, relleno = lapiz.hoja, rayado = color.copy(alpha = if (agente) 0.14f else 0.07f), grosor = if (activo) 2.4.dp else 1.4.dp, semilla = nombre.hashCode()),
        contentAlignment = Alignment.Center
    ) {
        if (agente) IconoLapiz(Icono.Agente, tamano = tamano * 0.6f, color = lapiz.grafito)
        else Titulo(nombre.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercase() }.joinToString(""), tamano = (tamano.value * 0.34f).toInt())
    }
}

@Composable
fun BotonRedondo(icono: Icono, onClick: () -> Unit, etiqueta: String = "", color: Color = lapiz.grafito, activo: Boolean = false, tamano: Dp = 64.dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(tamano).boceto(color = color, radio = tamano / 2, relleno = lapiz.hoja, rayado = if (activo) color.copy(alpha = 0.35f) else Color.Transparent, grosor = 1.9.dp, semilla = icono.ordinal + 300).clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) { IconoLapiz(icono, color = color, tamano = tamano * 0.46f, descripcion = etiqueta) }
        if (etiqueta.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Texto(etiqueta, tamano = 13, color = lapiz.suave)
        }
    }
}

@Composable
fun Pestanas(opciones: List<String>, seleccion: String, onSeleccion: (String) -> Unit) = PestanasIcono(opciones, seleccion, emptyMap(), onSeleccion)

@Composable
fun PestanasIcono(opciones: List<String>, seleccion: String, iconos: Map<String, Icono>, onSeleccion: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        opciones.forEach { opcion ->
            val activa = opcion == seleccion
            val color = if (activa) lapiz.grafito else lapiz.suave
            Row(
                Modifier.boceto(color = if (activa) lapiz.grafito else lapiz.tenue, radio = 14.dp, rayado = if (activa) lapiz.grafito.copy(alpha = 0.16f) else Color.Transparent, grosor = if (activa) 2.dp else 1.2.dp, semilla = opcion.hashCode(), vivo = activa)
                    .clickable { onSeleccion(opcion) }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                iconos[opcion]?.let {
                    IconoLapiz(it, color = color, tamano = 18.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Texto(opcion, tamano = 15, color = color)
            }
        }
    }
}

@Composable
fun Vacio(titulo: String, detalle: String, icono: Icono = Icono.Libro) {
    Column(Modifier.fillMaxWidth().padding(vertical = 36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        IconoLapiz(icono, color = lapiz.suave, tamano = 64.dp)
        Spacer(Modifier.height(10.dp))
        Titulo(titulo, tamano = 19, alineacion = TextAlign.Center)
        Texto(detalle, color = lapiz.suave, alineacion = TextAlign.Center)
    }
}

@Composable
fun Ajuste(titulo: String, detalle: String, activo: Boolean, onCambio: (Boolean) -> Unit) {
    Tarjeta(semilla = titulo.hashCode(), onClick = { onCambio(!activo) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Titulo(titulo, tamano = 16)
                Texto(detalle, tamano = 14, color = lapiz.suave)
            }
            Spacer(Modifier.width(12.dp))
            Switch(activo, onCambio)
        }
    }
}

@Composable
fun Dialogo(titulo: String, texto: String, confirmar: String, onConfirmar: () -> Unit, onCerrar: () -> Unit, peligro: Boolean = false) {
    Modal(titulo, onCerrar, ancho = 420.dp) {
        Texto(texto, color = lapiz.suave)
        Button(confirmar, onConfirmar, peligro = peligro)
        Button("Cancelar", onCerrar, principal = false)
    }
}

@Composable
fun ReglasClave(clave: String, repetir: String) {
    val reglas = listOf(
        "Mínimo 8 caracteres" to (clave.length >= 8),
        "Una mayúscula" to clave.any(Char::isUpperCase),
        "Una minúscula" to clave.any(Char::isLowerCase),
        "Un número" to clave.any(Char::isDigit),
        "Un carácter especial" to clave.any { !it.isLetterOrDigit() && !it.isWhitespace() },
        "Las contraseñas coinciden" to (clave.isNotEmpty() && clave == repetir)
    )
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        reglas.forEach { (texto, cumple) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoLapiz(if (cumple) Icono.Check else Icono.Cerrar, color = if (cumple) lapiz.verde else lapiz.tenue, tamano = 14.dp)
                Spacer(Modifier.width(8.dp))
                Texto(texto, tamano = 14, color = if (cumple) lapiz.verde else lapiz.suave)
            }
        }
    }
}

fun claveValida(clave: String, repetir: String) = clave.length >= 8 && clave.any(Char::isUpperCase) && clave.any(Char::isLowerCase) && clave.any(Char::isDigit) && clave.any { !it.isLetterOrDigit() && !it.isWhitespace() } && clave == repetir
