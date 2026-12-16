package com.gooservis.andestral.presentation.screens.customer.comunicacion

import com.gooservis.andestral.presentation.component.PestanasIcono
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.data.repository.customer.llamadas.TipoLlamada
import com.gooservis.andestral.librery.accion
import com.gooservis.andestral.presentation.component.BarraFiltros
import com.gooservis.andestral.presentation.component.BarrasRanking
import com.gooservis.andestral.presentation.component.Dona
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.Pantalla
import com.gooservis.andestral.presentation.component.Porcion
import com.gooservis.andestral.presentation.component.Rejilla
import com.gooservis.andestral.presentation.component.SkeletonLista
import com.gooservis.andestral.presentation.component.Tarjeta
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.Vacio
import com.gooservis.andestral.presentation.component.fecha
import com.gooservis.andestral.presentation.component.fechaDe
import com.gooservis.andestral.presentation.screens.customer.comunicacion.agendar.CUSReunionNuevaModal
import com.gooservis.andestral.ui.theme.lapiz
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CUSComunicacionScreen(onLlamar: (Int) -> Unit, onSala: (Int) -> Unit, viewModel: CUSComunicacionViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var agendar by remember { mutableStateOf(false) }
    if (agendar) CUSReunionNuevaModal(state.miembros, viewModel::agendar) { agendar = false }
    Pantalla("Comunicación", "Tu centro de llamadas y reuniones", accion = Icono.Calendario, accionTexto = "Agendar", onAccion = { agendar = true }) {
        if (state.cargando) {
            SkeletonLista()
            return@Pantalla
        }
        PestanasIcono(listOf(OPERATIVO, HISTORIAL), state.pestana, mapOf(OPERATIVO to Icono.Telefono, HISTORIAL to Icono.Libro), viewModel::pestana)
        if (state.pestana == OPERATIVO) {
            val proximas = state.reuniones.filter { !it.pasada }.sortedBy { fechaDe(it.dia, false) }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val amplio = maxWidth >= 900.dp
                val destacada: @Composable (Modifier) -> Unit = { m -> ProximaReunion(proximas.firstOrNull(), state.miembros, onSala, { agendar = true }, m) }
                val orbita: @Composable (Modifier) -> Unit = { m -> OrbitaLlamadas(state.miembros.filter { it.agente }, onLlamar, m) }
                if (amplio) Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    destacada(Modifier.weight(1.2f).height(400.dp))
                    orbita(Modifier.weight(1f).height(400.dp))
                } else Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    destacada(Modifier.fillMaxWidth())
                    orbita(Modifier.fillMaxWidth())
                }
            }

            Titulo("Tu semana", tamano = 19)
            SemanaAgenda(state.reuniones, state.dia, viewModel::elegirDia)
            val delDia = state.dia?.let { dia -> state.reuniones.filter { fechaDe(it.dia, it.pasada) == dia } } ?: proximas
            if (delDia.isEmpty()) Vacio("Día libre", "No hay reuniones esa fecha.", Icono.Calendario)
            Rejilla(delDia, 340.dp) { r -> TarjetaReunion(r, state.miembros, state.abierta == -r.id, { if (r.pasada) viewModel.abrir(-r.id) else onSala(r.id) }) }
        } else {
            val tipos = TipoLlamada.entries.map { it.texto }
            BarraFiltros(state.filtro, viewModel::filtrar, listOf("Tipo de llamada" to tipos), state.miembros.map { it.id to it.nombre }, fechas = true)
            val llamadas = state.llamadas.filter { l ->
                state.filtro.texto(l.motivo, l.resumen, state.miembros.firstOrNull { it.id == l.miembroId }?.nombre.orEmpty()) &&
                    state.filtro.persona(l.miembroId) && state.filtro.elige(tipos, l.tipo.texto) && state.filtro.fecha(fechaDe(l.cuando))
            }
            PorDevolver(llamadas, state.miembros, onLlamar)
            if (llamadas.isEmpty()) Vacio("Sin llamadas", "Nada coincide con los filtros.", Icono.Telefono)
            LineaDeLlamadas(llamadas, state.miembros, state.abierta, viewModel::abrir, onLlamar)
            Rejilla(listOf(0, 1), 420.dp) { bloque ->
                if (bloque == 0) Tarjeta(semilla = 950) {
                    Titulo("Cómo van tus llamadas", tamano = 16)
                    Spacer(Modifier.height(8.dp))
                    Dona(
                        listOf(
                            Porcion("Entrantes", llamadas.count { it.tipo == TipoLlamada.Entrante }, lapiz.verde),
                            Porcion("Salientes", llamadas.count { it.tipo == TipoLlamada.Saliente }, lapiz.azul),
                            Porcion("Perdidas", llamadas.count { it.tipo == TipoLlamada.Perdida }, lapiz.rojo)
                        ),
                        tamano = 112.dp, detalle = "llamadas"
                    )
                } else Tarjeta(semilla = 951) {
                    Titulo("Con quién hablas más", tamano = 16)
                    Spacer(Modifier.height(10.dp))
                    BarrasRanking(
                        llamadas.groupBy { it.miembroId }.map { (id, lista) -> Porcion(state.miembros.firstOrNull { it.id == id }?.nombre.orEmpty(), lista.size, lapiz.azul) }.sortedByDescending { it.cantidad }.take(5)
                    )
                }
            }
        }
    }
}
