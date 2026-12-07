package com.tufdora.visitasexpress.model

/**
 * Estado posible de una visita registrada en la agenda.
 */
enum class VisitStatus {
    PENDIENTE,
    COMPLETADA,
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
