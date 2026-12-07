package com.tufdora.visitasexpress

import android.app.Application
import com.tufdora.visitasexpress.data.InMemoryVisitRepository
import com.tufdora.visitasexpress.data.VisitRepository

/**
 * Contenedor de dependencias a nivel de aplicación que sobrevive a rotaciones de Activity.
 */
class VisitasExpressApplication : Application() {
    val visitRepository: VisitRepository by lazy { InMemoryVisitRepository() }
}
