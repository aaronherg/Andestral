package com.gooservis.andestral.presentation.component

import andestral.shared.generated.resources.Res
import andestral.shared.generated.resources.logotipo_clean
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.max
import org.jetbrains.compose.resources.painterResource

data class MainDestination(
    val title: String,
    val icon: Icono,
    val action: () -> Unit
)

@Composable
fun MainShell(
    visible: Boolean = true,
    selectedItem: String,
    destinations: List<MainDestination>,
    nombreUsuario: String,
    rolUsuario: String,
    onPerfil: () -> Unit,
    onSeguridad: () -> Unit,
    onAjustes: () -> Unit,
    onCerrarSesion: () -> Unit,
    tarjetaInferior: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(lapiz.papel)) {
        val density = LocalDensity.current
        val mobile = maxWidth < 600.dp
        val drawerWidth = if (mobile) 258.dp else 286.dp
        var drawerOpen by remember { mutableStateOf(false) }

        LaunchedEffect(visible) { if (!visible) drawerOpen = false }

        val drawerSpring = spring<Float>(dampingRatio = .82f, stiffness = 420f)
        val offset = animateDpAsState(if (visible && drawerOpen) drawerWidth else 0.dp, spring(dampingRatio = .82f, stiffness = 420f))
        val scale = animateFloatAsState(if (visible && drawerOpen) (if (mobile) .88f else .91f) else 1f, drawerSpring)
        val cornerRadius = animateDpAsState(if (visible && drawerOpen) 36.dp else 0.dp, spring(dampingRatio = .82f, stiffness = 420f))
        val safeOffset = offset.value.coerceIn(0.dp, drawerWidth)
        val safeScale = scale.value.coerceIn(if (mobile) .88f else .91f, 1f)
        val safeCornerRadius = cornerRadius.value.coerceIn(0.dp, 36.dp)
        val drawerVisible = visible && (drawerOpen || safeOffset > .5.dp)

        val edgeSwipe = Modifier.pointerInput(visible, drawerOpen) {
            var trackingSwipe = false
            var horizontalDrag = 0f
            detectHorizontalDragGestures(
                onDragStart = { position ->
                    trackingSwipe = visible && (drawerOpen || position.x <= size.width * .20f)
                    horizontalDrag = 0f
                },
                onHorizontalDrag = { _, dragAmount ->
                    if (trackingSwipe) {
                        horizontalDrag += dragAmount
                        if (!drawerOpen && horizontalDrag >= 72f) {
                            drawerOpen = true
                            trackingSwipe = false
                        } else if (drawerOpen && horizontalDrag <= -72f) {
                            drawerOpen = false
                            trackingSwipe = false
                        }
                    }
                },
                onDragEnd = { trackingSwipe = false },
                onDragCancel = { trackingSwipe = false }
            )
        }

        Box(Modifier.fillMaxSize().then(edgeSwipe)) {
            if (drawerVisible) {
                Box(Modifier.fillMaxSize().papel(margen = true))
                MainDrawer(
                    modifier = Modifier.graphicsLayer {
                        translationX = with(density) { (if (drawerOpen) 0.dp else safeOffset - drawerWidth).toPx() }
                    },
                    width = drawerWidth,
                    selectedItem = selectedItem,
                    destinations = destinations.map { destination ->
                        destination.copy(action = { drawerOpen = false; destination.action() })
                    },
                    nombreUsuario = nombreUsuario,
                    rolUsuario = rolUsuario,
                    tarjetaInferior = tarjetaInferior,
                    onProfile = { drawerOpen = false; onPerfil() },
                    onLogout = { drawerOpen = false; onCerrarSesion() }
                )
            }

            Box(Modifier.fillMaxSize().graphicsLayer {
                translationX = with(density) { safeOffset.toPx() }
                scaleX = safeScale
                scaleY = safeScale
                transformOrigin = TransformOrigin(0f, .5f)
            }) {
                val marco = if (safeCornerRadius > 1.dp) Modifier.boceto(radio = safeCornerRadius, grosor = 2.dp, semilla = 99) else Modifier
                Box(Modifier.fillMaxSize().then(marco).clip(RoundedCornerShape(safeCornerRadius))) {
                    content()
                    Box(Modifier.fillMaxSize()) {
                        if (visible && drawerOpen) Box(Modifier.fillMaxSize().clickable { drawerOpen = false })
                        if (visible) Box(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).padding(top = LocalInsetVentana.current)) {
                            MainTopBar(nombreUsuario, rolUsuario, { drawerOpen = !drawerOpen }, onPerfil, onSeguridad, onAjustes, onCerrarSesion)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainTopBar(
    nombreUsuario: String,
    rolUsuario: String,
    onMenu: () -> Unit,
    onPerfil: () -> Unit,
    onSeguridad: () -> Unit,
    onAjustes: () -> Unit,
    onSalir: () -> Unit
) {
    var menuPerfil by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.TopCenter) {
        Row(
            Modifier.fillMaxWidth().widthIn(max = 640.dp).height(80.dp).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painterResource(Res.drawable.logotipo_clean),
                contentDescription = "Abrir menú",
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onMenu),
                contentScale = ContentScale.Fit
            )
            Column(Modifier.weight(1f).padding(horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Titulo("A N D E S T R A L", tamano = 17, alineacion = TextAlign.Center)
                LineaALapiz(Modifier.width(150.dp), color = lapiz.grafito, semilla = 12)
            }
            Box {
                Avatar(nombreUsuario, agente = false, modifier = Modifier.clickable { menuPerfil = !menuPerfil }, tamano = 44.dp)
                if (menuPerfil) MenuPerfil(
                    nombreUsuario, rolUsuario,
                    cerrar = { menuPerfil = false },
                    perfil = { menuPerfil = false; onPerfil() },
                    seguridad = { menuPerfil = false; onSeguridad() },
                    ajustes = { menuPerfil = false; onAjustes() },
                    salir = { menuPerfil = false; onSalir() }
                )
            }
        }
    }
}

@Composable
private fun MainDrawer(
    modifier: Modifier,
    width: Dp,
    selectedItem: String,
    destinations: List<MainDestination>,
    nombreUsuario: String,
    rolUsuario: String,
    tarjetaInferior: (@Composable () -> Unit)?,
    onProfile: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier.fillMaxHeight().width(width).windowInsetsPadding(WindowInsets.statusBars).padding(top = LocalInsetVentana.current).padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onProfile).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(nombreUsuario, agente = false, tamano = 62.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Titulo(nombreUsuario, tamano = 17)
                Texto(rolUsuario, tamano = 13, color = lapiz.suave)
            }
        }
        Spacer(Modifier.height(30.dp))

        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            destinations.forEach { destination ->
                val active = selectedItem == destination.title
                val fondo = if (active) Modifier.boceto(radio = 18.dp, rayado = lapiz.grafito.copy(alpha = 0.18f), semilla = destination.title.hashCode(), dibujar = true) else Modifier
                Row(
                    Modifier
                        .fillMaxWidth()
                        .then(fondo)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = destination.action)
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconoLapiz(destination.icon, color = if (active) lapiz.grafito else lapiz.suave, tamano = 24.dp)
                    Spacer(Modifier.width(14.dp))
                    if (active) Titulo(destination.title, tamano = 16) else Texto(destination.title, tamano = 17, color = lapiz.suave)
                }
                Spacer(Modifier.height(3.dp))
            }
        }

        Spacer(Modifier.height(12.dp))
        if (tarjetaInferior != null) {
            tarjetaInferior()
            Spacer(Modifier.height(10.dp))
        }
        Row(
            Modifier
                .fillMaxWidth()
                .boceto(color = lapiz.rojo, radio = 18.dp, rayado = lapiz.rojo.copy(alpha = 0.10f), semilla = 404)
                .clickable(onClick = onLogout)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconoLapiz(Icono.Salir, color = lapiz.rojo, tamano = 22.dp)
            Spacer(Modifier.width(13.dp))
            Titulo("Abandonar", tamano = 15, color = lapiz.rojo)
        }
    }
}

@Composable
private fun MenuPerfil(
    nombre: String,
    rol: String,
    cerrar: () -> Unit,
    perfil: () -> Unit,
    seguridad: () -> Unit,
    ajustes: () -> Unit,
    salir: () -> Unit
) {
    val bajar = with(LocalDensity.current) { 52.dp.roundToPx() }
    val aparecer = remember { Animatable(0f) }
    LaunchedEffect(Unit) { aparecer.animateTo(1f, spring(dampingRatio = .75f, stiffness = 500f)) }
    Popup(alignment = Alignment.TopEnd, offset = IntOffset(0, bajar), onDismissRequest = cerrar, properties = PopupProperties(focusable = true)) {
        Column(
            Modifier
                .width(264.dp)
                .graphicsLayer {
                    alpha = aparecer.value.coerceIn(0f, 1f)
                    scaleX = .9f + .1f * aparecer.value
                    scaleY = .9f + .1f * aparecer.value
                    transformOrigin = TransformOrigin(1f, 0f)
                }
                .padding(4.dp)
                .boceto(radio = 18.dp, relleno = lapiz.hoja, grosor = 1.6.dp, semilla = 210)
                .padding(10.dp)
        ) {
            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar(nombre, agente = false, tamano = 42.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Titulo(nombre, tamano = 15)
                    Texto(rol, tamano = 13, color = lapiz.suave)
                }
            }
            LineaALapiz()
            FilaPerfil("Mi perfil", Icono.Persona, lapiz.grafito, perfil)
            FilaPerfil("Seguridad", Icono.Candado, lapiz.grafito, seguridad)
            FilaPerfil("Ajustes", Icono.Ajustes, lapiz.grafito, ajustes)
            LineaALapiz(semilla = 9)
            FilaPerfil("Cerrar sesión", Icono.Salir, lapiz.rojo, salir)
        }
    }
}

@Composable
private fun FilaPerfil(texto: String, icono: Icono, color: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(11.dp)).clickable(onClick = onClick).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        IconoLapiz(icono, color = color, tamano = 19.dp)
        Spacer(Modifier.width(12.dp))
        Texto(texto, tamano = 16, color = color)
    }
}
