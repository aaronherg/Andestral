package com.gooservis.andestral

import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.gooservis.andestral.data.repository.customer.sesion.SesionRepository
import com.gooservis.andestral.librery.elegirProtocoloFileRed
import com.gooservis.andestral.librery.estado
import com.gooservis.andestral.presentation.component.CargaGlobalHost
import com.gooservis.andestral.presentation.component.NotificationHost
import com.gooservis.andestral.presentation.component.papel
import com.gooservis.andestral.presentation.navegation.NavigationNavHost
import com.gooservis.andestral.presentation.screens.general.introduction.IntroductionScreen
import com.gooservis.andestral.ui.theme.TemaLapiz
import com.gooservis.andestral.ui.theme.lapiz
import io.ktor.client.HttpClient
import org.koin.compose.koinInject
import org.koin.core.qualifier.named

@Composable
@Preview
fun App() {
    val cliente = koinInject<HttpClient>(named("apiClient"))
    LaunchedEffect(Unit) { elegirProtocoloFileRed(cliente) }
    val sesionRepository = koinInject<SesionRepository>()
    val sesion by sesionRepository.estado.collectAsState()
    val navHostController = rememberNavController()

    TemaLapiz {
        Box(Modifier.fillMaxSize().background(lapiz.papel)) {
            if (!sesion.lista) Unit
            else if (!sesion.introduccionVista) IntroductionScreen()
            else NavigationNavHost(navHostController = navHostController, sesionActiva = sesion.activa)
            NotificationHost()
            CargaGlobalHost()
        }
    }
}
