package com.gooservis.andestral

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import io.ktor.client.HttpClient
import org.koin.compose.koinInject
import org.koin.core.qualifier.named
import com.gooservis.andestral.librery.elegirProtocoloFileRed
import com.gooservis.andestral.presentation.component.CargaGlobalHost
import com.gooservis.andestral.presentation.component.NotificationHost
import com.gooservis.andestral.presentation.navegation.NavigationNavHost

@Composable
@Preview
fun App() {
    val cliente = koinInject<HttpClient>(named("apiClient"))
    LaunchedEffect(Unit) { elegirProtocoloFileRed(cliente) }

    val navHostController = rememberNavController()
    NavigationNavHost(navHostController = navHostController)

    NotificationHost()
    CargaGlobalHost()
}
