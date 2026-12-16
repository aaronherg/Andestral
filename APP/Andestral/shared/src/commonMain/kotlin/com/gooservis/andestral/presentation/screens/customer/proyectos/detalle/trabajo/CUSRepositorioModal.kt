package com.gooservis.andestral.presentation.screens.customer.proyectos.detalle.trabajo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.gooservis.andestral.data.repository.customer.trabajo.Computadora
import com.gooservis.andestral.data.repository.customer.trabajo.EspacioTrabajo
import com.gooservis.andestral.presentation.component.Ajuste
import com.gooservis.andestral.presentation.component.Button
import com.gooservis.andestral.presentation.component.Modal
import com.gooservis.andestral.presentation.component.Select

@Composable
fun CUSRepositorioModal(
    actual: EspacioTrabajo?,
    computadoras: List<Computadora>,
    onConectar: (EspacioTrabajo) -> Unit,
    onDesconectar: () -> Unit,
    onCerrar: () -> Unit
) {
    var equipo by remember { mutableStateOf(actual?.computadoraId?.toString().orEmpty()) }
    var revision by remember { mutableStateOf(actual?.revisionObligatoria ?: true) }
    Modal("Lugar de trabajo", onCerrar, "En qué equipo físico trabajan los agentes este proyecto") {
        Select(equipo, { equipo = it }, "Equipo físico", computadoras.map { it.id.toString() to "${it.nombre}${if (it.conectada) "" else " (apagado)"}" })
        Ajuste("Revisar antes de integrar", "Ningún cambio entra sin tu aprobación.", revision) { revision = it }
        Button("Guardar", {
            onConectar(EspacioTrabajo(0, equipo.toInt(), revision))
            onCerrar()
        }, enabled = equipo.isNotBlank())
        if (actual != null) Button("Quitar lugar de trabajo", {
            onDesconectar()
            onCerrar()
        }, peligro = true, principal = false)
    }
}
