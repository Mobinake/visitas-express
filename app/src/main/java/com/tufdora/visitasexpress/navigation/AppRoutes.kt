package com.tufdora.visitasexpress.navigation

import kotlinx.serialization.Serializable

/**
 * Destino principal de navegación para la lista de visitas.
 */
@Serializable
data object VisitsListDestination

/**
 * Destino de navegación tipado para el detalle de una visita específica.
 */
@Serializable
data class VisitDetailDestination(val visitId: String)
