package com.tufdora.visitasexpress

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tufdora.visitasexpress.navigation.VisitasNavHost
import com.tufdora.visitasexpress.ui.theme.VisitasExpressTheme

/**
 * Activity única de la aplicación con soporte Edge-to-Edge y grafo de navegación Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VisitasExpressTheme {
                VisitasNavHost()
            }
        }
    }
}
