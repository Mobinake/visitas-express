package com.tufdora.visitasexpress.model

/**
 * Estado posible de una visita registrada en la agenda.
 */
enum class VisitStatus {
    PENDIENTE,
    COMPLETADA,
}

/**
 * Opciones de filtrado por estado disponibles en la lista principal.
 */
enum class VisitFilter(val label: String) {
    TODAS("Todas"),
    PENDIENTES("Pendientes"),
    COMPLETADAS("Completadas"),
}

/**
 * Representa una visita o cita programada con un contacto.
 */
data class Visit(
    val id: String,
    val title: String,
    val phone: String,
    val scheduledAt: String,
    val notes: String = "",
    val status: VisitStatus = VisitStatus.PENDIENTE,
)
