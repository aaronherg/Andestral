package com.gooservis.andestral.presentation.screens.general.registro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.CampoTelefono
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.InputCode
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.ReglasClave
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.max
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RegistroScreen(
    onRetroceder: () -> Unit,
    onRegistrado: () -> Unit,
    viewModel: RegistroViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(state.registrado) { if (state.registrado) onRegistrado() }
    val pasos = listOf("Tus datos", "Tu contraseña", "Verifica tu correo")
    Pantalla("Crear cuenta", "Paso ${state.paso + 1} de 3 · ${pasos[state.paso]}", onRetroceder = { viewModel.atras(onRetroceder) }) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().align(Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (state.paso) {
                0 -> {
                    Input(state.nombres, { v -> viewModel.cambiar { it.copy(nombres = v) } }, "Nombres")
                    Input(state.apellidos, { v -> viewModel.cambiar { it.copy(apellidos = v) } }, "Apellidos")
                    Input(state.empresa, { v -> viewModel.cambiar { it.copy(empresa = v) } }, "Empresa o equipo")
                    Input(state.correo, { v -> viewModel.cambiar { it.copy(correo = v) } }, "Correo")
                    CampoTelefono(state.pais, state.prefijo, state.telefono, { p -> viewModel.cambiar { it.copy(pais = p.codigo, prefijo = p.prefijo) } }, { v -> viewModel.cambiar { it.copy(telefono = v) } })
                }
                1 -> {
                    Input(state.clave, { v -> viewModel.cambiar { it.copy(clave = v) } }, "Contraseña", isPassword = true)
                    Input(state.repetir, { v -> viewModel.cambiar { it.copy(repetir = v) } }, "Confirmar contraseña", isPassword = true)
                    ReglasClave(state.clave, state.repetir)
                }
                else -> {
                    Texto("Enviamos un código de 6 dígitos a ${state.correo}. Datos de prueba: 123456.", color = lapiz.suave)
                    InputCode(state.codigo, { v -> viewModel.cambiar { it.copy(codigo = v) } })
                }
            }
            state.mensaje?.let { Texto(it, color = lapiz.rojo) }
            Button(if (state.paso == 2) "Crear cuenta" else "Continuar", viewModel::continuar)
        }
    }
}
