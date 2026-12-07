package com.tufdora.visitasexpress.data

import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.model.VisitStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Implementación en memoria de [VisitRepository] respaldada por un [StateFlow].
 */
class InMemoryVisitRepository(
    initialVisits: List<Visit> = SeedVisits,
) : VisitRepository {

    private val _visits = MutableStateFlow(initialVisits)
    override val visits: StateFlow<List<Visit>> = _visits.asStateFlow()

    override fun getVisitById(id: String): Visit? =
        _visits.value.find { it.id == id }

    override fun saveVisit(visit: Visit) {
        _visits.update { current ->
            val exists = current.any { it.id == visit.id }
            if (exists) {
                current.map { if (it.id == visit.id) visit else it }
            } else {
                listOf(visit) + current
            }
        }
    }

    override fun toggleStatus(id: String) {
        _visits.update { current ->
            current.map { visit ->
                if (visit.id == id) {
                    val nextStatus = when (visit.status) {
                        VisitStatus.PENDIENTE -> VisitStatus.COMPLETADA
                        VisitStatus.COMPLETADA -> VisitStatus.PENDIENTE
                    }
                    visit.copy(status = nextStatus)
                } else {
                    visit
                }
            }
        }
    }

    override fun deleteVisit(id: String) {
        _visits.update { current -> current.filterNot { it.id == id } }
    }
}

val SeedVisits: List<Visit> = listOf(
    Visit(
        id = "visit-1",
        title = "Revisión de caldera — Carlos Méndez",
        phone = "+5491145821034",
        scheduledAt = "07/12/2026 16:30",
        notes = "Llevar kit de limpieza de quemadores y manómetro.",
        status = VisitStatus.PENDIENTE,
    ),
    Visit(
        id = "visit-2",
        title = "Presupuesto instalación eléctrica — Laura Gómez",
        phone = "+5491162904412",
        scheduledAt = "08/12/2026 10:00",
        notes = "Tablero monofásico nuevo y 4 tomas en taller.",
        status = VisitStatus.PENDIENTE,
    ),
    Visit(
        id = "visit-3",
        title = "Entrega de equipamiento — Estudio Sur",
        phone = "+5491150198821",
        scheduledAt = "08/12/2026 15:00",
        notes = "Confirmar recepción con Portería antes de subir.",
        status = VisitStatus.PENDIENTE,
    ),
    Visit(
        id = "visit-4",
        title = "Relevamiento de red Wi-Fi — Café Central",
        phone = "+5491138472910",
        scheduledAt = "10/12/2026 09:30",
        notes = "Evaluar cobertura en patio trasero y caja.",
        status = VisitStatus.PENDIENTE,
    ),
    Visit(
        id = "visit-5",
        title = "Mantenimiento aire acondicionado — Sofía Ruiz",
        phone = "+5491141239980",
        scheduledAt = "06/12/2026 11:00",
        notes = "Limpieza de filtros y control de presión completados.",
        status = VisitStatus.COMPLETADA,
    ),
    Visit(
        id = "visit-6",
        title = "Reunión de avance — Imprenta Norte",
        phone = "+5491157632204",
        scheduledAt = "05/12/2026 14:00",
        notes = "Se aprobaron muestras y fecha de entrega.",
        status = VisitStatus.COMPLETADA,
    ),
)
