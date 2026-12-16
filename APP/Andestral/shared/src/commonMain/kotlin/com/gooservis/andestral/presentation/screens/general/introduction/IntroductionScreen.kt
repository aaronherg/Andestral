package com.gooservis.andestral.presentation.screens.general.introduction

import androidx.compose.runtime.getValue
import andestral.shared.generated.resources.Res
import andestral.shared.generated.resources.logotipo_clean
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gooservis.andestral.presentation.component.BotonRedondo
import com.gooservis.andestral.presentation.component.Icono
import com.gooservis.andestral.presentation.component.IconoLapiz
import com.gooservis.andestral.presentation.component.Texto
import com.gooservis.andestral.presentation.component.Titulo
import com.gooservis.andestral.presentation.component.boceto
import com.gooservis.andestral.presentation.component.insetsApp
import com.gooservis.andestral.presentation.component.papel
import com.gooservis.andestral.ui.theme.lapiz
import kotlin.math.max
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun IntroductionScreen(viewModel: IntroductionViewModel = koinViewModel()) {
    val pagina by viewModel.pagina.collectAsState()
    BoxWithConstraints(Modifier.fillMaxSize().papel()) {
        val amplio = maxWidth >= 840.dp
        val tarjeta: @Composable (Modifier) -> Unit = { modifier ->
            AnimatedContent(
                targetState = pagina,
                modifier = modifier,
                transitionSpec = { (fadeIn() + slideInHorizontally { it / 5 }) togetherWith (fadeOut() + slideOutHorizontally { -it / 8 }) },
                label = "intro-page"
            ) { indice ->
                IntroCard(viewModel.paginas[indice], indice, viewModel.paginas.size, viewModel::siguiente)
            }
        }
        Box(Modifier.fillMaxSize().insetsApp().verticalScroll(rememberScrollState()), contentAlignment = Alignment.Center) {
            if (amplio) {
                Row(Modifier.fillMaxWidth().padding(64.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(Res.drawable.logotipo_clean), "Andestral", Modifier.weight(1f).heightIn(max = 460.dp))
                    tarjeta(Modifier.weight(1f))
                }
            } else {
                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(Res.drawable.logotipo_clean), "Andestral", Modifier.size(230.dp))
                    tarjeta(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun IntroCard(pagina: IntroPagina, indice: Int, total: Int, onSiguiente: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        IconoLapiz(pagina.icono, tamano = 76.dp)
        Spacer(Modifier.height(18.dp))
        Titulo(pagina.titulo, tamano = 28, alineacion = TextAlign.Center)
        Texto(pagina.descripcion, Modifier.widthIn(max = 440.dp), tamano = 17, color = lapiz.suave, alineacion = TextAlign.Center)
        Spacer(Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            pagina.detalles.forEach {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoLapiz(Icono.Check, color = lapiz.verde, tamano = 16.dp)
                    Spacer(Modifier.width(10.dp))
                    Texto(it, tamano = 15)
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(total) {
                Box(Modifier.size(if (it == indice) 26.dp else 10.dp, 10.dp).boceto(radio = 6.dp, rayado = lapiz.grafito.copy(alpha = if (it == indice) 0.8f else 0.1f), grosor = 1.dp, semilla = it))
            }
        }
        Spacer(Modifier.height(20.dp))
        BotonRedondo(if (indice == total - 1) Icono.Check else Icono.Adelante, onSiguiente, tamano = 78.dp)
    }
}
