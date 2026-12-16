package com.gooservis.andestral.presentation.component

import andestral.shared.generated.resources.Res
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.gooservis.andestral.ui.theme.lapiz
import com.gooservis.andestral.ui.theme.letraTexto
import kotlin.math.max
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap

@Serializable
data class Pais(val codigo: String, val nombre: String, val prefijo: String)

@Serializable
private data class CatalogoPaises(val paises: List<Pais> = emptyList())

private val lector = Json { ignoreUnknownKeys = true }
private var paisesEnMemoria: List<Pais> = emptyList()
private val banderasEnMemoria = mutableMapOf<String, ImageBitmap>()

private fun sinAcentos(texto: String) = texto.lowercase().replace('á', 'a').replace('é', 'e').replace('í', 'i').replace('ó', 'o').replace('ú', 'u')

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun rememberPaises(): List<Pais> {
    val paises by produceState(paisesEnMemoria) {
        if (paisesEnMemoria.isEmpty()) paisesEnMemoria = runCatching { lector.decodeFromString<CatalogoPaises>(Res.readBytes("files/paises.json").decodeToString()).paises }.getOrDefault(emptyList())
        value = paisesEnMemoria
    }
    return paises
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun Bandera(codigo: String) {
    val clave = codigo.lowercase()
    val imagen by produceState(banderasEnMemoria[clave], clave) {
        value = banderasEnMemoria[clave] ?: runCatching { Res.readBytes("files/banderas/$clave.png").decodeToImageBitmap() }.getOrNull()?.also { banderasEnMemoria[clave] = it }
    }
    Box(Modifier.size(22.dp, 16.dp).clip(RoundedCornerShape(3.dp))) {
        imagen?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
    }
}

@Composable
fun SelectorPrefijo(codigo: String, prefijo: String, onElegir: (Pais) -> Unit, modifier: Modifier = Modifier) {
    val paises = rememberPaises()
    var abierto by remember { mutableStateOf(false) }
    var busqueda by remember { mutableStateOf("") }
    var alto by remember { mutableStateOf(0) }
    val giro by animateFloatAsState(if (abierto) 180f else 0f, tween(160))
    val separacion = with(LocalDensity.current) { 6.dp.roundToPx() }
    val c = lapiz
    Box(modifier) {
        Row(
            Modifier
                .fillMaxSize()
                .onSizeChanged { alto = it.height }
                .boceto(color = if (abierto) c.azul else c.suave.copy(alpha = 0.7f), radio = 12.dp, relleno = c.hoja, grosor = if (abierto) 2.dp else 1.3.dp, semilla = 995)
                .clickable {
                    busqueda = ""
                    abierto = !abierto
                }
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Bandera(codigo)
                Spacer(Modifier.width(8.dp))
                Titulo(prefijo, tamano = 14)
            }
            IconoLapiz(Icono.Abajo, Modifier.graphicsLayer { rotationZ = giro }, color = c.suave, tamano = 15.dp)
        }
        if (abierto) Popup(offset = IntOffset(0, alto + separacion), onDismissRequest = { abierto = false }, properties = PopupProperties(focusable = true)) {
            val foco = remember { FocusRequester() }
            val visibles = paises.filter { busqueda.isBlank() || sinAcentos("${it.nombre} ${it.prefijo} ${it.codigo}").contains(sinAcentos(busqueda.trim())) }
            val lista = rememberLazyListState(paises.indexOfFirst { it.codigo == codigo }.coerceAtLeast(0))
            LaunchedEffect(Unit) { foco.requestFocus() }
            Column(Modifier.width(320.dp).boceto(radio = 14.dp, relleno = c.hoja, grosor = 1.6.dp, semilla = 997).padding(8.dp)) {
                BasicTextField(
                    busqueda, { busqueda = it },
                    Modifier.fillMaxWidth().focusRequester(foco).boceto(color = c.tenue, radio = 9.dp, relleno = c.papel, semilla = 998).padding(horizontal = 12.dp, vertical = 9.dp),
                    singleLine = true,
                    cursorBrush = SolidColor(c.grafito),
                    textStyle = TextStyle(color = c.grafito, fontSize = 15.sp, fontFamily = letraTexto()),
                    decorationBox = { campo ->
                        Box {
                            if (busqueda.isEmpty()) Texto("Buscar país o código", color = c.suave)
                            campo()
                        }
                    }
                )
                Spacer(Modifier.height(6.dp))
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 260.dp), lista) {
                    items(visibles, key = { it.codigo }) { p ->
                        val elegido = p.codigo == codigo
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (elegido) c.azul.copy(alpha = 0.16f) else Color.Transparent)
                                .clickable {
                                    onElegir(p)
                                    abierto = false
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Bandera(p.codigo)
                            Spacer(Modifier.width(10.dp))
                            Texto(p.nombre, Modifier.weight(1f), tamano = 15, lineas = 1)
                            Texto(p.prefijo, tamano = 14, color = if (elegido) c.azul else c.suave)
                        }
                    }
                }
                if (visibles.isEmpty()) Texto("Sin resultados", Modifier.padding(10.dp), color = c.suave)
            }
        }
    }
}

@Composable
fun CampoTelefono(codigo: String, prefijo: String, numero: String, onPais: (Pais) -> Unit, onNumero: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SelectorPrefijo(codigo, prefijo, onPais, Modifier.width(136.dp).fillMaxHeight())
        Input(numero, { n -> onNumero(n.filter { it.isDigit() || it == ' ' || it == '-' }.take(20)) }, "Teléfono", modifier = Modifier.weight(1f))
    }
}
