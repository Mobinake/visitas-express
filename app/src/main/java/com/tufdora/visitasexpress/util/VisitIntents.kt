package com.tufdora.visitasexpress.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.model.VisitStatus

/**
 * Resultado al intentar disparar un Intent implícito hacia una app externa.
 */
enum class IntentLaunchResult {
    LAUNCHED,
    INVALID_PHONE,
    NO_APP_FOUND,
}

/**
 * Conserva solo los dígitos del teléfono para construir enlaces `https://wa.me/<numero>`.
 */
fun sanitizePhoneForWhatsApp(rawPhone: String): String =
    rawPhone.filter { it in '0'..'9' }

/**
 * Construye el texto prellenado para el recordatorio por WhatsApp.
 */
fun buildReminderMessage(visit: Visit): String = buildString {
    append("Hola, te recuerdo la visita: ${visit.title} (${visit.scheduledAt}).")
    if (visit.notes.isNotBlank()) {
        append(" Nota: ${visit.notes}")
    }
}

/**
 * Construye el enlace `wa.me` completo o devuelve `null` si el teléfono no tiene dígitos.
 */
fun buildWhatsAppUrl(visit: Visit): String? {
    val digits = sanitizePhoneForWhatsApp(visit.phone)
    if (digits.isEmpty()) return null
    val encodedMessage = Uri.encode(buildReminderMessage(visit))
    return "https://wa.me/$digits?text=$encodedMessage"
}

/**
 * Construye el resumen plano de la visita para compartir mediante el Share Sheet del sistema.
 */
fun buildShareSummary(visit: Visit): String {
    val statusLabel = when (visit.status) {
        VisitStatus.PENDIENTE -> "Pendiente"
        VisitStatus.COMPLETADA -> "Completada"
    }
    return buildString {
        appendLine("Visita: ${visit.title}")
        appendLine("Fecha y hora: ${visit.scheduledAt}")
        appendLine("Teléfono: ${visit.phone}")
        append("Estado: $statusLabel")
        if (visit.notes.isNotBlank()) {
            appendLine()
            append("Notas: ${visit.notes}")
        }
    }
}

/**
 * Abre WhatsApp (o el navegador si aplica) usando `Intent.ACTION_VIEW` con `https://wa.me/...`.
 */
fun openWhatsAppReminder(context: Context, visit: Visit): IntentLaunchResult {
    val url = buildWhatsAppUrl(visit) ?: return IntentLaunchResult.INVALID_PHONE
    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
    return try {
        context.startActivity(intent)
        IntentLaunchResult.LAUNCHED
    } catch (_: ActivityNotFoundException) {
        IntentLaunchResult.NO_APP_FOUND
    }
}

/**
 * Abre el Share Sheet nativo (`Intent.ACTION_SEND`) con el resumen de la visita.
 */
fun shareVisitSummary(context: Context, visit: Visit): Boolean {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, visit.title)
        putExtra(Intent.EXTRA_TEXT, buildShareSummary(visit))
    }
    val chooser = Intent.createChooser(sendIntent, "Compartir resumen de visita")
    return try {
        context.startActivity(chooser)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
