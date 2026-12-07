package com.tufdora.visitasexpress.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tufdora.visitasexpress.ui.detail.VisitDetailRoute
import com.tufdora.visitasexpress.ui.visits.VisitsListRoute
import kotlinx.coroutines.launch

/**
 * Grafo de navegación principal de Visitas Express con rutas type-safe.
 */
@Composable
fun VisitasNavHost(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = VisitsListDestination,
        modifier = modifier,
    ) {
        composable<VisitsListDestination> {
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()

            VisitsListRoute(
                snackbarHostState = snackbarHostState,
                onVisitClick = { visitId ->
                    navController.navigate(VisitDetailDestination(visitId)) {
                        launchSingleTop = true
                    }
                },
                onAddVisitClick = {
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar("Formulario de alta disponible en Bloque 3")
                    }
                },
            )
        }

        composable<VisitDetailDestination> {
            VisitDetailRoute(
                onBackClick = { navController.navigateUp() },
            )
        }
    }
}
