package com.gooservis.andestral.presentation.navegation

import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import com.gooservis.andestral.presentation.screens.customer.envivo.TrabajandoAhora
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.first
import com.gooservis.andestral.data.repository.customer.reuniones.ReunionRepository
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.librery.LLAMADA_VIVA
import com.gooservis.andestral.librery.EnVivo
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import com.gooservis.andestral.data.repository.customer.llamadas.LlamadaRepository
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.toRoute
import com.gooservis.andestral.presentation.screens.customer.CustomerMain
import com.gooservis.andestral.presentation.screens.customer.comunicacion.CUSComunicacionScreen
import com.gooservis.andestral.presentation.screens.customer.comunicacion.encurso.CUSLlamadaEnCursoScreen
import com.gooservis.andestral.presentation.screens.customer.comunicacion.encurso.CUSLlamadaEnCursoViewModel
import com.gooservis.andestral.presentation.screens.customer.comunicacion.entrante.CUSLlamadaEntranteScreen
import com.gooservis.andestral.presentation.screens.customer.comunicacion.sala.CUSReunionSalaScreen
import com.gooservis.andestral.presentation.screens.customer.comunicacion.sala.CUSReunionSalaViewModel
import com.gooservis.andestral.presentation.screens.customer.envivo.MiniSesion
import com.gooservis.andestral.presentation.screens.customer.equipo.CUSEquipoScreen
import com.gooservis.andestral.presentation.screens.customer.equipo.ficha.CUSMiembroFichaScreen
import com.gooservis.andestral.presentation.screens.customer.equipo.rol.CUSRolScreen
import com.gooservis.andestral.presentation.screens.customer.estaciones.CUSEstacionesScreen
import com.gooservis.andestral.presentation.screens.customer.inicio.CUSInicioScreen
import com.gooservis.andestral.presentation.screens.customer.motores.CUSMotoresScreen
import com.gooservis.andestral.presentation.screens.customer.perfil.CUSPerfilScreen
import com.gooservis.andestral.presentation.screens.customer.perfil.ajustes.CUSPerfilAjustesScreen
import com.gooservis.andestral.presentation.screens.customer.perfil.seguridad.CUSPerfilSeguridadScreen
import com.gooservis.andestral.presentation.screens.customer.permisos.CUSPermisosScreen
import com.gooservis.andestral.presentation.screens.customer.proyectos.CUSProyectosScreen
import com.gooservis.andestral.presentation.screens.customer.proyectos.detalle.CUSProyectoDetalleScreen
import com.gooservis.andestral.presentation.screens.customer.proyectos.tarea.CUSTareaScreen
import com.gooservis.andestral.presentation.screens.general.login.LoginScreen
import com.gooservis.andestral.presentation.screens.general.registro.RegistroScreen
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

sealed class Screen {
    @Serializable data object LoginScreen : Screen()
    @Serializable data object RegistroScreen : Screen()
    @Serializable data object CUSInicioScreen : Screen()
    @Serializable data object CUSProyectosScreen : Screen()
    @Serializable data class CUSProyectoDetalleScreen(val proyectoId: Int) : Screen()
    @Serializable data class CUSTareaScreen(val tareaId: Int) : Screen()
    @Serializable data object CUSEquipoScreen : Screen()
    @Serializable data class CUSMiembroFichaScreen(val miembroId: Int) : Screen()
    @Serializable data class CUSRolScreen(val rolId: Int) : Screen()
    @Serializable data object CUSComunicacionScreen : Screen()
    @Serializable data class CUSLlamadaEntranteScreen(val miembroId: Int) : Screen()
    @Serializable data class CUSLlamadaEnCursoScreen(val miembroId: Int) : Screen()
    @Serializable data class CUSReunionSalaScreen(val reunionId: Int) : Screen()
    @Serializable data object CUSPermisosScreen : Screen()
    @Serializable data object CUSMotoresScreen : Screen()
    @Serializable data object CUSEstacionesScreen : Screen()
    @Serializable data object CUSPerfilScreen : Screen()
    @Serializable data object CUSPerfilSeguridadScreen : Screen()
    @Serializable data object CUSPerfilAjustesScreen : Screen()
}

@Composable
fun NavigationNavHost(navHostController: NavHostController, sesionActiva: Boolean) {
    val entrada by navHostController.currentBackStackEntryAsState()
    val route = entrada?.destination?.route.orEmpty()
    val seccion = customerSection(route)
    val inicio: Screen = remember { if (sesionActiva) Screen.CUSInicioScreen else Screen.LoginScreen }
    val grafo = remember { movableContentOf<Screen> { NavigationGraph(navHostController, it) } }

    val llamada = koinInject<CUSLlamadaEnCursoViewModel>()
    val llamadas = koinInject<LlamadaRepository>()
    val enVivo = koinInject<EnVivo>()
    val miembrosListos = koinInject<EquipoRepository>().miembros
    val reunionesListas = koinInject<ReunionRepository>().reuniones
    LaunchedEffect(sesionActiva) {
        var anterior = 0
        if (sesionActiva) {
            val previa = enVivo.esperar()
            if (previa != null) {
                withTimeoutOrNull(15_000) {
                    if (previa.tipo == LLAMADA_VIVA) miembrosListos.first { lista -> lista.any { it.id == previa.id } }
                    else {
                        miembrosListos.first { it.isNotEmpty() }
                        reunionesListas.first { lista -> lista.any { it.id == previa.id && !it.pasada } }
                    }
                }?.let {
                    navHostController.navigate(if (previa.tipo == LLAMADA_VIVA) Screen.CUSLlamadaEnCursoScreen(previa.id) else Screen.CUSReunionSalaScreen(previa.id)) { launchSingleTop = true }
                }
            }
        }
        while (sesionActiva) {
            val miembro = llamadas.entrante()
            val ruta = navHostController.currentBackStackEntry?.destination?.route.orEmpty()
            if (miembro != 0 && miembro != anterior && !ruta.contains("CUSLlamada") && !ruta.contains("Sala") && llamada.uiState.value.miembro == null) {
                navHostController.navigate(Screen.CUSLlamadaEntranteScreen(miembro)) { launchSingleTop = true }
            }
            anterior = miembro
            delay(3000)
        }
    }
    val reunion = koinInject<CUSReunionSalaViewModel>()

    Box(Modifier.fillMaxSize()) {
    if (seccion != null) CustomerMain(
        visible = esPrincipal(route),
        selectedItem = seccion,
        onInicio = { navHostController.navigateCustomer(Screen.CUSInicioScreen) },
        onProyectos = { navHostController.navigateCustomer(Screen.CUSProyectosScreen) },
        onEquipo = { navHostController.navigateCustomer(Screen.CUSEquipoScreen) },
        onMotores = { navHostController.navigateCustomer(Screen.CUSMotoresScreen) },
        onEstaciones = { navHostController.navigateCustomer(Screen.CUSEstacionesScreen) },
        onComunicacion = { navHostController.navigateCustomer(Screen.CUSComunicacionScreen) },
        onPermisos = { navHostController.navigateCustomer(Screen.CUSPermisosScreen) },
        onPerfil = { navHostController.navigate(Screen.CUSPerfilScreen) { launchSingleTop = true } },
        onSeguridad = { navHostController.navigate(Screen.CUSPerfilSeguridadScreen) { launchSingleTop = true } },
        onAjustes = { navHostController.navigate(Screen.CUSPerfilAjustesScreen) { launchSingleTop = true } },
        onCerrarSesion = { llamada.colgar(); reunion.salir(); navHostController.navigate(Screen.LoginScreen) { popUpTo(Screen.CUSInicioScreen) { inclusive = true }; launchSingleTop = true } }
    ) { grafo(inicio) }
    else grafo(inicio)

        if (seccion != null) TrabajandoAhora(Modifier.align(Alignment.BottomStart).padding(start = 10.dp, bottom = 96.dp))
        if (seccion != null) MiniSesion(
            llamada = llamada,
            reunion = reunion,
            verLlamada = !route.contains("CUSLlamadaEnCurso"),
            verReunion = !route.contains("CUSReunionSala"),
            onLlamada = { navHostController.navigate(Screen.CUSLlamadaEnCursoScreen(it)) { launchSingleTop = true } },
            onReunion = { navHostController.navigate(Screen.CUSReunionSalaScreen(it)) { launchSingleTop = true } },
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}

private inline fun <reified T : Any> NavHostController.navigateCustomer(destino: T) {
    navigate(destino) {
        launchSingleTop = true
        popUpTo(Screen.CUSInicioScreen) { saveState = false }
    }
}

private val secciones = listOf(
    "CUSInicioScreen" to "Inicio",
    "CUSProyecto" to "Proyectos",
    "CUSTarea" to "Proyectos",
    "CUSEquipoScreen" to "Equipo",
    "CUSMiembro" to "Equipo",
    "CUSRolScreen" to "Equipo",
    "CUSMotoresScreen" to "Motores",
    "CUSEstacionesScreen" to "Estaciones",
    "CUSComunicacionScreen" to "Comunicación",
    "CUSLlamada" to "Comunicación",
    "CUSReunion" to "Comunicación",
    "CUSPermisosScreen" to "Permisos",
    "CUSPerfil" to "Perfil"
)

private fun customerSection(route: String): String? = secciones.firstOrNull { route.contains(it.first) }?.second

private val principales = listOf("CUSInicioScreen", "CUSProyectosScreen", "CUSEquipoScreen", "CUSComunicacionScreen", "CUSPermisosScreen", "CUSMotoresScreen", "CUSEstacionesScreen")

private fun esPrincipal(route: String) = principales.any { route.contains(it) }

@Composable
private fun NavigationGraph(nav: NavHostController, inicio: Screen) {
    val atras: () -> Unit = { nav.popBackStack() }
    val llamar: (Int) -> Unit = { nav.navigate(Screen.CUSLlamadaEnCursoScreen(it)) }
    val sala: (Int) -> Unit = { nav.navigate(Screen.CUSReunionSalaScreen(it)) }
    val tarea: (Int) -> Unit = { nav.navigate(Screen.CUSTareaScreen(it)) }
    val miembro: (Int) -> Unit = { nav.navigate(Screen.CUSMiembroFichaScreen(it)) }
    NavHost(
        navController = nav,
        startDestination = inicio,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        composable<Screen.LoginScreen> {
            LoginScreen(
                onIniciarSesion = { nav.navigate(Screen.CUSInicioScreen) { popUpTo(Screen.LoginScreen) { inclusive = true } } },
                onRegistro = { nav.navigate(Screen.RegistroScreen) }
            )
        }
        composable<Screen.RegistroScreen> {
            RegistroScreen(
                onRetroceder = atras,
                onRegistrado = { nav.navigate(Screen.CUSInicioScreen) { popUpTo(Screen.LoginScreen) { inclusive = true } } }
            )
        }
        composable<Screen.CUSInicioScreen> {
            CUSInicioScreen(
                onProyecto = { nav.navigate(Screen.CUSProyectoDetalleScreen(it)) },
                onReunion = sala,
                onPermisos = { nav.navigate(Screen.CUSPermisosScreen) },
                onMiembro = miembro,
                onTarea = tarea,
                onMotores = { nav.navigate(Screen.CUSMotoresScreen) },
                onEstaciones = { nav.navigate(Screen.CUSEstacionesScreen) }
            )
        }
        composable<Screen.CUSProyectosScreen> { CUSProyectosScreen(onProyecto = { nav.navigate(Screen.CUSProyectoDetalleScreen(it)) }) }
        composable<Screen.CUSProyectoDetalleScreen> { CUSProyectoDetalleScreen(it.toRoute<Screen.CUSProyectoDetalleScreen>().proyectoId, atras, tarea, onEstaciones = { nav.navigate(Screen.CUSEstacionesScreen) }) }
        composable<Screen.CUSTareaScreen> { CUSTareaScreen(it.toRoute<Screen.CUSTareaScreen>().tareaId, atras) }
        composable<Screen.CUSEquipoScreen> {
            CUSEquipoScreen(onFicha = miembro, onRol = { nav.navigate(Screen.CUSRolScreen(it)) })
        }
        composable<Screen.CUSMiembroFichaScreen> {
            CUSMiembroFichaScreen(it.toRoute<Screen.CUSMiembroFichaScreen>().miembroId, atras, onLlamar = llamar, onTarea = tarea)
        }
        composable<Screen.CUSRolScreen> { CUSRolScreen(it.toRoute<Screen.CUSRolScreen>().rolId, atras) }
        composable<Screen.CUSComunicacionScreen> { CUSComunicacionScreen(onLlamar = llamar, onSala = sala) }
        composable<Screen.CUSLlamadaEntranteScreen> { entrada ->
            val id = entrada.toRoute<Screen.CUSLlamadaEntranteScreen>().miembroId
            CUSLlamadaEntranteScreen(id, onContestar = { nav.navigate(Screen.CUSLlamadaEnCursoScreen(id)) { popUpTo(Screen.CUSInicioScreen) } }, onRechazar = atras)
        }
        composable<Screen.CUSLlamadaEnCursoScreen> { CUSLlamadaEnCursoScreen(it.toRoute<Screen.CUSLlamadaEnCursoScreen>().miembroId, atras) }
        composable<Screen.CUSReunionSalaScreen> { CUSReunionSalaScreen(it.toRoute<Screen.CUSReunionSalaScreen>().reunionId, atras, onFinalizada = atras) }
        composable<Screen.CUSPermisosScreen> { CUSPermisosScreen() }
        composable<Screen.CUSMotoresScreen> { CUSMotoresScreen() }
        composable<Screen.CUSEstacionesScreen> { CUSEstacionesScreen() }
        composable<Screen.CUSPerfilScreen> { CUSPerfilScreen(atras, onSeguridad = { nav.navigate(Screen.CUSPerfilSeguridadScreen) }) }
        composable<Screen.CUSPerfilSeguridadScreen> { CUSPerfilSeguridadScreen(atras) }
        composable<Screen.CUSPerfilAjustesScreen> { CUSPerfilAjustesScreen(atras) }
    }
}
