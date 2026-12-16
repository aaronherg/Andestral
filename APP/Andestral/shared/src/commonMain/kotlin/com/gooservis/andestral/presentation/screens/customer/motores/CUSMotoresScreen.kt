package com.gooservis.andestral.presentation.screens.customer.motores

import com.gooservis.andestral.data.repository.customer.motores.ACCESO_EQUIPO
import com.gooservis.andestral.data.repository.customer.motores.ACCESO_API
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.librery.Filtro
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.Avatares
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.Etiqueta
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.SkeletonLista
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.Vacio
import com.gooservis.andestral.presentation.screens.customer.motores.configurar.CUSMotorModal
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.sin
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSMotoresScreen(viewModel: CUSMotoresViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var abierto by remember { mutableStateOf<String?>(null) }
    var filtro by remember { mutableStateOf(Filtro()) }
    state.motores.firstOrNull { it.id == abierto }?.let { motor ->
        CUSMotorModal(motor, state.computadoras, viewModel::guardar, { viewModel.desconectar(motor) }) { abierto = null }
    }
    Pantalla("Motores", "Las inteligencias con las que trabaja tu empresa") {
        if (state.cargando) {
            SkeletonLista(2)
            return@Pantalla
        }
        val estados = listOf("Conectados", "Sin configurar")
        val accesos = listOf(ACCESO_EQUIPO, ACCESO_API)
        BarraFiltros(filtro, { filtro = it }, listOf("Estado" to estados, "Conexión" to accesos))
        val visibles = state.motores.filter {
            filtro.texto(it.nombre, it.empresa, it.programa, it.modelos.joinToString()) &&
                filtro.elige(estados, if (it.conectado) estados[0] else estados[1]) && filtro.elige(accesos, it.acceso)
        }
        if (visibles.isEmpty()) Vacio("Sin motores", "Nada coincide con los filtros.", Icono.Chispa)
        Rejilla(visibles, 380.dp) { m ->
            val agentes = state.miembros.filter { it.agente && it.motorId == m.id }
            val equipo = state.computadoras.firstOrNull { it.id == m.computadoraId }
            Tarjeta(semilla = m.id.hashCode(), color = if (m.conectado) lapiz.verde else lapiz.grafito, onClick = { abierto = m.id }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnilloProgreso(m.habilitados.size.toFloat() / m.modelos.size, tamano = 84.dp, texto = "${m.habilitados.size}/${m.modelos.size}")
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Titulo(m.nombre, tamano = 22)
                        Texto("${m.empresa} · ${m.programa}", tamano = 14, color = lapiz.suave)
                        Spacer(Modifier.height(6.dp))
                        Etiqueta(if (m.conectado) "Conectado" else "Sin configurar", if (m.conectado) lapiz.verde else lapiz.suave)
                    }
                }
                Spacer(Modifier.height(14.dp))
                if (m.conectado) Texto(
                    if (m.acceso == ACCESO_EQUIPO) "Con tu plan en ${state.computadoras.firstOrNull { it.id == m.computadoraId }?.nombre ?: "un equipo"}" else "Por API · clave terminada en ${m.pista}",
                    tamano = 14
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatares(agentes)
                    Spacer(Modifier.width(8.dp))
                    Texto("${agentes.size} agentes", Modifier.weight(1f), tamano = 13, color = lapiz.suave)
                    Texto(if (m.conectado) "Administrar" else "Configurar", color = lapiz.azul)
                }
            }
        }
    }
}
