package com.gooservis.andestral.presentation.screens.general.registro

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.CampoTelefono
import com.gooservis.andestral.presentation.component.Chip
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.InputCode
import com.gooservis.andestral.presentation.component.ReglasClave
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.insetsApp
import com.gooservis.andestral.presentation.component.papel
import com.gooservis.andestral.presentation.screens.general.login.LoginPresentacion
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.max
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RegistroScreen(
    onRetroceder: () -> Unit,
    onRegistrado: () -> Unit,
    viewModel: RegistroViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(state.registrado) { if (state.registrado) onRegistrado() }

    BoxWithConstraints(Modifier.fillMaxSize().papel()) {
        val amplio = maxWidth >= 840.dp
        Row(Modifier.fillMaxSize().insetsApp(), verticalAlignment = Alignment.CenterVertically) {
            if (amplio) LoginPresentacion(Modifier.weight(1f).padding(start = 64.dp, end = 32.dp))
            Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).widthIn(max = 520.dp).fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(painterResource(Res.drawable.logotipo_clean), "Andestral", Modifier.size(if (amplio) 130.dp else 110.dp))
                    Titulo("Crear cuenta", tamano = 30, alineacion = TextAlign.Center)
                    Texto(descripcion(state), color = lapiz.suave, alineacion = TextAlign.Center)
                    PasosRegistro(state.paso)

                    AnimatedContent(state.paso, transitionSpec = { (fadeIn() + slideInHorizontally { it / 6 }) togetherWith fadeOut() }, label = "registro") { paso ->
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            when (paso) {
                                0 -> {
                                    Pareja(
                                        amplio,
                                        { m -> Input(state.nombres, { v -> viewModel.cambiar { it.copy(nombres = v) } }, "Nombres", modifier = m) },
                                        { m -> Input(state.apellidos, { v -> viewModel.cambiar { it.copy(apellidos = v) } }, "Apellidos", modifier = m) }
                                    )
                                    Input(state.correo, { v -> viewModel.cambiar { it.copy(correo = v) } }, "Correo")
                                    CampoTelefono(state.pais, state.prefijo, state.telefono, { p -> viewModel.cambiar { it.copy(pais = p.codigo, prefijo = p.prefijo) } }, { v -> viewModel.cambiar { it.copy(telefono = v) } })
                                    Input(state.empresa, { v -> viewModel.cambiar { it.copy(empresa = v) } }, "Empresa o equipo (opcional)")
                                }
                                1 -> {
                                    Input(state.clave, { v -> viewModel.cambiar { it.copy(clave = v) } }, "Contraseña", isPassword = true)
                                    Input(state.repetir, { v -> viewModel.cambiar { it.copy(repetir = v) } }, "Confirmar contraseña", isPassword = true)
                                    ReglasClave(state.clave, state.repetir)
                                }
                                else -> InputCode(state.codigo, { v -> viewModel.cambiar { it.copy(codigo = v) } })
                            }
                        }
                    }

                    state.mensaje?.let { Texto(it, color = lapiz.rojo, alineacion = TextAlign.Center) }
                    Button(if (state.paso == 2) "Crear cuenta" else "Continuar", viewModel::continuar)
                    if (state.paso == 0) Row {
                        Texto("¿Ya tienes cuenta? ", color = lapiz.suave)
                        Texto("Inicia sesión", Modifier.clickable(onClick = onRetroceder), color = lapiz.azul)
                    } else Texto("Volver al paso anterior", Modifier.clickable { viewModel.atras(onRetroceder) }.padding(8.dp), color = lapiz.suave)
                }
            }
        }
    }
}

@Composable
private fun PasosRegistro(actual: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        listOf("Tus datos" to Icono.Persona, "Contraseña" to Icono.Candado, "Verificación" to Icono.Correo).forEachIndexed { indice, (nombre, icono) ->
            Chip(nombre, indice == actual, {}, if (indice < actual) lapiz.verde else lapiz.azul, if (indice < actual) Icono.Check else icono)
        }
    }
}

@Composable
private fun Pareja(amplio: Boolean, primero: @Composable (Modifier) -> Unit, segundo: @Composable (Modifier) -> Unit) {
    if (amplio) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        primero(Modifier.weight(1f))
        segundo(Modifier.weight(1f))
    } else {
        primero(Modifier.fillMaxWidth())
        segundo(Modifier.fillMaxWidth())
    }
}

private fun descripcion(state: RegistroUiState) = when (state.paso) {
    0 -> "Cuéntanos quién eres"
    1 -> "Crea una contraseña segura"
    else -> "Escribe el código de 6 dígitos que enviamos a ${state.correo}"
}
