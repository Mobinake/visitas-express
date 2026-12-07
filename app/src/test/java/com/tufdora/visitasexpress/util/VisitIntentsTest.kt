package com.tufdora.visitasexpress.util

import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.model.VisitStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VisitIntentsTest {

    @Test
    fun sanitizePhoneForWhatsApp_keepsOnlyAsciiDigits() {
        val raw = "+54 (911) 4582-1034 ext ١٢"

        assertEquals("5491145821034", sanitizePhoneForWhatsApp(raw))
    }

    @Test
    fun buildReminderMessage_includesNotesOnlyWhenPresent() {
        val withNotes = Visit(
            id = "1",
            title = "Revisión caldera",
            phone = "+5491145821034",
            scheduledAt = "08/12/2026 10:00",
            notes = "Llevar manómetro",
        )
        val withoutNotes = withNotes.copy(notes = "   ")

        assertTrue(buildReminderMessage(withNotes).contains("Nota: Llevar manómetro"))
        assertFalse(buildReminderMessage(withoutNotes).contains("Nota:"))
    }

    @Test
    fun buildShareSummary_reflectsStatusAndOptionalNotes() {
        val completed = Visit(
            id = "1",
            title = "Entrega equipos",
            phone = "+5491150198821",
            scheduledAt = "08/12/2026 15:00",
            notes = "Portería",
            status = VisitStatus.COMPLETADA,
        )

        val summary = buildShareSummary(completed)

        assertTrue(summary.contains("Visita: Entrega equipos"))
        assertTrue(summary.contains("Estado: Completada"))
        assertTrue(summary.contains("Notas: Portería"))
    }
}
