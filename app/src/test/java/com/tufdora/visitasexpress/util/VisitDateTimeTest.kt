package com.tufdora.visitasexpress.util

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VisitDateTimeTest {

    @Test
    fun utcMillisRoundTrip_preservesExactCalendarDate() {
        val original = LocalDate.of(2026, 12, 7)

        val millis = localDateToUtcMillis(original)
        val restored = utcMillisToLocalDate(millis)

        assertEquals(original, restored)
    }

    @Test
    fun formatScheduledAt_formatsDateAndTime() {
        val formatted = formatScheduledAt(
            date = LocalDate.of(2026, 3, 5),
            hour = 9,
            minute = 5,
        )

        assertEquals("05/03/2026 09:05", formatted)
    }

    @Test
    fun parseScheduledAt_parsesFullDateTime() {
        val parsed = parseScheduledAt("08/12/2026 15:30")

        assertEquals(
            ParsedScheduledAt(
                date = LocalDate.of(2026, 12, 8),
                hour = 15,
                minute = 30,
            ),
            parsed,
        )
    }

    @Test
    fun parseScheduledAt_dateOnlyUsesDefaultTime() {
        val parsed = parseScheduledAt("08/12/2026")

        assertEquals(
            ParsedScheduledAt(
                date = LocalDate.of(2026, 12, 8),
                hour = DEFAULT_VISIT_HOUR,
                minute = DEFAULT_VISIT_MINUTE,
            ),
            parsed,
        )
    }

    @Test
    fun parseScheduledAt_rejectsImpossibleOrMalformedDatesStrictly() {
        assertNull(parseScheduledAt("31/02/2026 10:00"))
        assertNull(parseScheduledAt("29/02/2026 10:00"))
        assertNull(parseScheduledAt("Mañana 10:00"))
        assertNull(parseScheduledAt(""))
    }
}
