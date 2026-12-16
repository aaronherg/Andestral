package com.gooservis.andestral.presentation.screens.customer.comunicacion.encurso

import androidx.compose.ui.text.style.TextAlign
import com.gooservis.andestral.presentation.component.IconoLapiz
import androidx.compose.foundation.clickable
import org.koin.compose.koinInject
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.presentation.component.Avatar
import com.gooservis.andestral.presentation.component.BotonRedondo
import com.gooservis.andestral.presentation.component.BurbujaFrase
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.OndaVoz
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.insetsApp
import com.gooservis.andestral.presentation.component.papel
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.max

@Composable
fun CUSLlamadaEnCursoScreen(miembroId: Int, onColgar: () -> Unit, viewModel: CUSLlamadaEnCursoViewModel = koinInject()) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(miembroId) { viewModel.iniciar(miembroId) }
    val miembro = state.miembro ?: return
    val lista = rememberLazyListState()
    LaunchedEffect(state.frases.size) { if (state.frases.isNotEmpty()) lista.animateScrollToItem(state.frases.lastIndex) }
    Column(Modifier.fillMaxSize().papel().insetsApp().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        IconoLapiz(Icono.Atras, Modifier.align(Alignment.Start).clickable(onClick = onColgar).padding(6.dp), tamano = 28.dp, descripcion = "Seguir en segundo plano")
        Avatar(miembro.nombre, miembro.agente, tamano = 92.dp, activo = !state.callado)
        Titulo(miembro.nombre, tamano = 28)
        Texto("${(state.segundos / 60).toString().padStart(2, '0')}:${(state.segundos % 60).toString().padStart(2, '0')}", color = lapiz.suave)
        OndaVoz(activa = state.hablando && !state.callado, modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().height(54.dp))
        LazyColumn(Modifier.weight(1f).widthIn(max = 620.dp).fillMaxWidth(), lista, verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
            items(state.frases) { BurbujaFrase(if (it.delAgente) miembro.nombre else "Tú", it.texto, it.delAgente) }
        }
        if (state.parcial.isNotBlank()) Texto(state.parcial, color = lapiz.azul, alineacion = TextAlign.Center)
        if (state.aviso.isNotBlank()) Texto(state.aviso, color = lapiz.naranja, alineacion = TextAlign.Center)
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            BotonRedondo(if (state.silenciado) Icono.Silencio else Icono.Microfono, viewModel::silenciar, "Micrófono", activo = state.silenciado)
            BotonRedondo(Icono.Altavoz, viewModel::altavoz, "Altavoz", activo = state.altavoz)
            BotonRedondo(Icono.Mano, viewModel::callar, if (state.callado) "Habla" else "Cállate", activo = state.callado)
            BotonRedondo(Icono.Colgar, { viewModel.colgar(); onColgar() }, "Colgar", color = lapiz.rojo, activo = true)
        }
    }
}
