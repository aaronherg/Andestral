package com.gooservis.andestral.presentation.screens.customer.equipo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.gooservis.andestral.data.repository.customer.equipo.CatalogoAcciones
import com.gooservis.andestral.data.repository.customer.equipo.Nivel
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.presentation.component.AnilloProgreso
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.Pestanas
import com.gooservis.andestral.presentation.component.Punto
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.SkeletonLista
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.Vacio
import com.gooservis.andestral.presentation.component.colorAvance
import com.gooservis.andestral.presentation.screens.customer.equipo.nuevo.CUSMiembroModal
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSEquipoScreen(onFicha: (Int) -> Unit, onRol: (Int) -> Unit, viewModel: CUSEquipoViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    val enRoles = state.pestana == "Roles"
    var nuevo by remember { mutableStateOf(false) }
    if (nuevo) CUSMiembroModal(null, state.roles, state.motores, viewModel::guardar) { nuevo = false }
    Pantalla("Equipo", "Tus agentes, las personas y lo que puede cada quien", accion = Icono.Mas, accionTexto = if (enRoles) "Rol" else "Agregar", onAccion = { if (enRoles) onRol(0) else nuevo = true }) {
        Pestanas(listOf("Agentes", "Personas", "Roles"), state.pestana, viewModel::pestana)
        if (state.cargando) {
            SkeletonLista()
            return@Pantalla
        }
        if (enRoles) {
            val total = CatalogoAcciones.sumOf { it.acciones.size }
            BarraFiltros(state.filtro, viewModel::filtrar)
            Rejilla(state.roles.filter { state.filtro.texto(it.nombre, it.descripcion) }, 320.dp) { rol ->
                val concedidas = rol.acciones.count { it.value != Nivel.No }
                Tarjeta(semilla = rol.id, onClick = { onRol(rol.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnilloProgreso(concedidas.toFloat() / total, tamano = 68.dp, color = lapiz.azul, texto = "$concedidas")
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Titulo(rol.nombre, tamano = 18)
                            Texto(rol.descripcion, tamano = 14, color = lapiz.suave)
                            Texto("${state.porRol[rol.id] ?: 0} en el equipo · $concedidas de $total acciones", tamano = 13, color = lapiz.suave)
                        }
                    }
                }
            }
        } else {
            BarraFiltros(
                state.filtro, viewModel::filtrar,
                buildList {
                    add("Rol" to state.roles.map { it.nombre })
                    if (state.pestana == "Agentes") add("Modelo" to state.motores.flatMap { it.modelos.filter { m -> m in it.habilitados } })
                    add("Estado" to listOf("Conectados", "Fuera"))
                }
            )
            if (state.miembros.isEmpty()) Vacio("Nadie por aquí", "No hay miembros con esa búsqueda.", Icono.Equipo)
            Rejilla(state.miembros, 250.dp) { c ->
                val m = c.miembro
                Tarjeta(semilla = m.id, onClick = { onFicha(m.id) }) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.Center) {
                            AnilloProgreso(c.avance, tamano = 100.dp, color = colorAvance(c.avance), texto = "")
                            Avatar(m.nombre, m.agente, tamano = 62.dp)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Punto(if (m.conectado) lapiz.verde else lapiz.tenue, 8.dp)
                            Spacer(Modifier.width(6.dp))
                            Titulo(m.nombre, tamano = 18)
                        }
                        Texto(c.rol, tamano = 14)
                        Texto(if (m.agente) m.motor else m.especialidad, tamano = 13, color = lapiz.suave)
                        Texto("${c.abiertas} tareas abiertas · ${(c.avance * 100).toInt()}%", tamano = 13, color = lapiz.suave)
                    }
                }
            }
        }
    }
}
