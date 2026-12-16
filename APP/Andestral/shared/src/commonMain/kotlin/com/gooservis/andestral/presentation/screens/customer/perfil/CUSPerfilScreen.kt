package com.gooservis.andestral.presentation.screens.customer.perfil

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.gooservis.andestral.presentation.component.Ajuste
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.CampoTelefono
import com.gooservis.andestral.presentation.component.DosColumnas
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.SkeletonLista
import com.gooservis.andestral.presentation.component.TextArea
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSPerfilScreen(onRetroceder: () -> Unit, onSeguridad: () -> Unit, viewModel: CUSPerfilViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val u = state.usuario
    Pantalla(
        "Mi perfil", "Tus datos personales y de contacto", onRetroceder,
        Icono.Guardar, "Guardar", viewModel::guardar
    ) {
        if (state.cargando) {
            SkeletonLista(3)
            return@Pantalla
        }
        PortadaPerfil(state)
        DosColumnas(
            izquierda = {
                SeccionPerfil("Datos personales", Icono.Persona, 820) {
                    Input(u.nombres, { v -> viewModel.cambiar { it.copy(nombres = v.take(80)) } }, "Nombres *")
                    Input(u.apellidos, { v -> viewModel.cambiar { it.copy(apellidos = v.take(120)) } }, "Apellidos *")
                    Input(u.documento, { v -> viewModel.cambiar { it.copy(documento = v.take(30)) } }, "Documento de identidad")
                    Input(u.empresa, { v -> viewModel.cambiar { it.copy(empresa = v) } }, "Empresa o equipo")
                    TextArea(u.direccion, { v -> viewModel.cambiar { it.copy(direccion = v.take(250)) } }, "Dirección", minHeight = 96)
                }
                SeccionPerfil("Contacto", Icono.Telefono, 821) {
                    Input(u.correo, { v -> viewModel.cambiar { it.copy(correo = v) } }, "Correo")
                    Texto("Aquí recibes los códigos de seguridad.", tamano = 12, color = lapiz.suave)
                    CampoTelefono(u.pais, u.prefijo, u.telefono, { p -> viewModel.cambiar { it.copy(pais = p.codigo, prefijo = p.prefijo) } }, { v -> viewModel.cambiar { it.copy(telefono = v) } })
                    Ajuste("Avisos por WhatsApp", "Los avisos críticos de tus agentes.", u.whatsapp) { v -> viewModel.cambiar { it.copy(whatsapp = v) } }
                }
            },
            derecha = {
                SeccionPerfil("Tu cuenta", Icono.Llave, 824) {
                    DatoCuenta("Usuario", u.correo)
                    DatoCuenta("Rol", "Líder")
                    DatoCuenta("Verificación", if (u.dosFactores) "Dos pasos activa" else "Sin dos pasos")
                    DatoCuenta("Huella", if (u.huella) "Activada" else "Desactivada")
                }
                SeccionPerfil("Seguridad", Icono.Candado, 823) {
                    Texto("Usa una contraseña única con mayúscula, minúscula, número y carácter especial.", tamano = 14, color = lapiz.suave)
                    Button("Ir a Seguridad", onSeguridad, icono = Icono.Escudo)
                }
            }
        )
    }
}
