package com.gooservis.andestral.presentation.navegation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.gooservis.andestral.presentation.screens.general.andestral.DefaultScreen
import kotlinx.serialization.Serializable

@Composable
fun NavigationNavHost(navHostController: NavHostController) {
    NavHost(
        navController = navHostController,
        startDestination = Screen.DefaultScreen,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
    ) {
        composable<Screen.DefaultScreen> { DefaultScreen() }
    }
}

sealed class Screen {
    @Serializable data object DefaultScreen : Screen()
}
