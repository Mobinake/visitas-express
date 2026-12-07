package com.tufdora.visitasexpress.data

import com.tufdora.visitasexpress.model.Visit
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato de acceso y actualización de visitas para la capa de UI/ViewModel.
 */
interface VisitRepository {
    val visits: StateFlow<List<Visit>>
    fun getVisitById(id: String): Visit?
    fun saveVisit(visit: Visit)
    fun toggleStatus(id: String)
    fun deleteVisit(id: String)
}
