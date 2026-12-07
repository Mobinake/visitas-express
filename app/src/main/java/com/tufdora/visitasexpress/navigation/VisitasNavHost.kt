package com.tufdora.visitasexpress.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tufdora.visitasexpress.ui.detail.VisitDetailRoute
import com.tufdora.visitasexpress.ui.form.VisitFormRoute
import com.tufdora.visitasexpress.ui.visits.VisitsListRoute

/**
 * Grafo de navegación principal de Visitas Express con rutas type-safe.
 */
@Composable
fun VisitasNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = VisitsListDestination,
        modifier = modifier,
    ) {
        composable<VisitsListDestination> {
            VisitsListRoute(
                onVisitClick = { visitId ->
                    navController.navigate(VisitDetailDestination(visitId)) {
                        launchSingleTop = true
                    }
                },
                onAddVisitClick = {
                    navController.navigate(VisitFormDestination()) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable<VisitDetailDestination> {
            VisitDetailRoute(
                onBackClick = { navController.navigateUp() },
                onEditClick = { visitId ->
                    navController.navigate(VisitFormDestination(visitId)) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable<VisitFormDestination> {
            VisitFormRoute(
                onBackClick = { navController.navigateUp() },
                onSaveSuccess = { navController.navigateUp() },
            )
        }
    }
}
