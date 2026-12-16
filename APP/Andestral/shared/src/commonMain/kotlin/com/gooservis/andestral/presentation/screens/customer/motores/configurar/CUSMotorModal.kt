package com.gooservis.andestral.presentation.screens.customer.motores.configurar

import com.gooservis.andestral.data.repository.customer.motores.ACCESO_API
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.motores.Motor
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Chip
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Input
import com.gooservis.andestral.presentation.component.Modal
import com.gooservis.andestral.presentation.component.Select
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.ui.theme.lapiz

@Composable
fun CUSMotorModal(motor: Motor, onGuardar: (Motor, String) -> Unit, onDesconectar: () -> Unit, onCerrar: () -> Unit) {
    var clave by remember { mutableStateOf("") }
    var organizacion by remember { mutableStateOf(motor.organizacion) }
    var proyecto by remember { mutableStateOf(motor.proyecto) }
    var limite by remember { mutableStateOf(motor.limiteMensual) }
    var modelos by remember { mutableStateOf(motor.habilitados.ifEmpty { motor.modelos.toSet() }) }
    val conservaClave = motor.conectado && motor.pista.isNotBlank()
    val completo = modelos.isNotEmpty() && (clave.isNotBlank() || conservaClave)
    Modal("Motor ${motor.nombre}", onCerrar, "${motor.empresa} · ${motor.programa}", ancho = 600.dp) {
        Texto("Los agentes piensan con tu API key de ${motor.empresa}. Se guarda cifrada en el servidor; para trabajar en el código usan sAndestral en tu equipo.", tamano = 14, color = lapiz.suave)
        Input(clave, { clave = it }, if (conservaClave) "API key (vacío para conservar la actual)" else "API key", isPassword = true)
        if (motor.id == "openai") {
            Input(organizacion, { organizacion = it }, "ID de organización (opcional)")
            Input(proyecto, { proyecto = it }, "ID de proyecto (opcional)")
        }
        Texto("Modelos que podrán usar tus agentes", color = lapiz.suave)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            motor.modelos.forEach { m ->
                Chip(m, m in modelos, { modelos = if (m in modelos) modelos - m else modelos + m }, lapiz.verde, if (m in modelos) Icono.Check else null)
            }
        }
        Input(limite, { limite = it }, "Límite de gasto al mes en US$ (opcional)", type = "Number")
        Button(if (motor.conectado) "Guardar cambios" else "Probar y conectar", {
            onGuardar(
                motor.copy(
                    acceso = ACCESO_API, computadoraId = 0, habilitados = modelos,
                    pista = if (clave.isBlank()) motor.pista else clave.takeLast(4),
                    organizacion = organizacion.trim(), proyecto = proyecto.trim(), limiteMensual = limite
                ), clave.trim())
            onCerrar()
        }, enabled = completo)
        if (motor.conectado) Button("Desconectar", {
            onDesconectar()
            onCerrar()
        }, peligro = true, principal = false)
    }
}
