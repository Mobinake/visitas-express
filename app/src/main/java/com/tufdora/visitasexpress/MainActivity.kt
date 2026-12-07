package com.tufdora.visitasexpress

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.tufdora.visitasexpress.ui.theme.VisitasExpressTheme
import com.tufdora.visitasexpress.ui.visits.VisitsListRoute
import kotlinx.coroutines.launch

/**
 * Activity única de la aplicación con soporte Edge-to-Edge y Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VisitasExpressTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                VisitsListRoute(
                    snackbarHostState = snackbarHostState,
                    onVisitClick = {
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar("Detalle de visita disponible en Bloque 2")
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
        }
    }
}
