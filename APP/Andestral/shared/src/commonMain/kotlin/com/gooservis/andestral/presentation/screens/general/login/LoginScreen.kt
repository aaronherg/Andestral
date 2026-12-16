package com.gooservis.andestral.presentation.screens.general.login

import androidx.compose.runtime.getValue
import andestral.shared.generated.resources.Res
import andestral.shared.generated.resources.logotipo_clean
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.reuniones.Reunion
import com.gooservis.andestral.presentation.component.BotonRedondo
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Fila
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.InputCode
import com.gooservis.andestral.presentation.component.ReglasClave
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.insetsApp
import com.gooservis.andestral.presentation.component.papel
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.max
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LoginScreen(
    onIniciarSesion: () -> Unit,
    onRegistro: () -> Unit,
    viewModel: LoginViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(state.ingresado) { if (state.ingresado) onIniciarSesion() }

    BoxWithConstraints(Modifier.fillMaxSize().papel()) {
        val amplio = maxWidth >= 840.dp
        Row(Modifier.fillMaxSize().insetsApp(), verticalAlignment = Alignment.CenterVertically) {
            if (amplio) LoginPresentacion(Modifier.weight(1f).padding(start = 64.dp, end = 32.dp))
            Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).widthIn(max = 460.dp).fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(painterResource(Res.drawable.logotipo_clean), "Andestral", Modifier.size(if (amplio) 170.dp else 140.dp))
                    Titulo(titulo(state.mode), tamano = 30, alineacion = TextAlign.Center)
                    Texto(descripcion(state), color = lapiz.suave, alineacion = TextAlign.Center)

                    AnimatedContent(state.mode, transitionSpec = { (fadeIn() + slideInHorizontally { it / 6 }) togetherWith fadeOut() }, label = "login") { modo ->
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            when (modo) {
                                LoginMode.Acceso -> {
                                    Input(state.usuario, viewModel::onUsuarioChange, "Usuario o correo")
                                    Input(state.contrasena, viewModel::onContrasenaChange, "Contraseña", isPassword = true)
                                    Texto("¿Olvidaste tu contraseña?", Modifier.align(Alignment.End).clickable(onClick = viewModel::recuperar), color = lapiz.azul)
                                }
                                LoginMode.MetodoDosFactores -> {
                                    Fila("Correo", "Recibe el código en tu correo", Icono.Correo, onClick = { viewModel.seleccionarMetodo("Correo") })
                                    Fila("Otro dispositivo", "Envía la solicitud a un equipo con sesión activa", Icono.Dispositivo, onClick = { viewModel.seleccionarMetodo("Dispositivo") })
                                }
                                LoginMode.CodigoDosFactores, LoginMode.RecuperarCodigo -> {
                                    InputCode(state.codigo, viewModel::onCodigoChange)
                                    Texto("Datos de prueba: el código es 123456", tamano = 13, color = lapiz.suave)
                                }
                                LoginMode.RecuperarCorreo -> Input(state.correo, viewModel::onCorreoChange, "Correo electrónico")
                                LoginMode.RecuperarClave -> {
                                    Input(state.nuevaContrasena, viewModel::onNuevaChange, "Nueva contraseña", isPassword = true)
                                    Input(state.repetirContrasena, viewModel::onRepetirChange, "Confirmar contraseña", isPassword = true)
                                    ReglasClave(state.nuevaContrasena, state.repetirContrasena)
                                }
                            }
                        }
                    }

                    state.mensaje?.let { Texto(it, color = lapiz.rojo, alineacion = TextAlign.Center) }
                    if (state.mode != LoginMode.MetodoDosFactores) Button(textoBoton(state.mode), viewModel::continuar)
                    if (state.mode == LoginMode.Acceso) {
                        if (state.huellaDisponible) BotonRedondo(Icono.Huella, viewModel::huella, "Entrar con huella", tamano = 72.dp)
                        Row {
                            Texto("¿No tienes cuenta? ", color = lapiz.suave)
                            Texto("Regístrate", Modifier.clickable(onClick = onRegistro), color = lapiz.azul)
                        }
                    } else Texto("Volver al inicio de sesión", Modifier.clickable(onClick = viewModel::volver).padding(8.dp), color = lapiz.suave)
                }
            }
        }
    }
}

@Composable
private fun LoginPresentacion(modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Titulo("Tu equipo,\nsiempre en la mesa.", tamano = 38)
        Texto("Habla, reúne y autoriza a tus agentes de IA como a cualquier compañero.", tamano = 18, color = lapiz.suave)
        Spacer(Modifier.height(12.dp))
        Fila("Llamadas", "Te avisan cuando te necesitan", Icono.Telefono)
        Fila("Reuniones", "Con orden, turnos y acuerdos", Icono.Reunion)
        Fila("Permisos", "Nada importante sin tu visto bueno", Icono.Escudo)
    }
}

private fun titulo(mode: LoginMode) = when (mode) {
    LoginMode.Acceso -> "Iniciar sesión"
    LoginMode.MetodoDosFactores, LoginMode.CodigoDosFactores -> "Seguridad"
    else -> "Recuperar"
}

private fun descripcion(state: LoginUiState) = when (state.mode) {
    LoginMode.Acceso -> "Entra con tus credenciales o con tu huella"
    LoginMode.MetodoDosFactores -> "Tu cuenta tiene verificación en dos pasos. Elige dónde recibir el código."
    LoginMode.CodigoDosFactores -> if (state.medio == "Correo") "Escribe el código de 6 dígitos que enviamos a tu correo." else "Escribe el código que aparece en tu otro dispositivo."
    LoginMode.RecuperarCorreo -> "Indica el correo de tu cuenta"
    LoginMode.RecuperarCodigo -> "Escribe el código que enviamos a tu correo"
    LoginMode.RecuperarClave -> "Crea una contraseña segura"
}

private fun textoBoton(mode: LoginMode) = when (mode) {
    LoginMode.Acceso -> "Iniciar sesión"
    LoginMode.CodigoDosFactores -> "Confirmar acceso"
    LoginMode.RecuperarCodigo -> "Validar código"
    LoginMode.RecuperarClave -> "Actualizar contraseña"
    else -> "Continuar"
}
