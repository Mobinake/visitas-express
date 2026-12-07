package com.tufdora.visitasexpress.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale

private val DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.ROOT)
        .withResolverStyle(ResolverStyle.STRICT)

private val TIME_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
        .withResolverStyle(ResolverStyle.STRICT)

private val DATE_TIME_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm", Locale.ROOT)
        .withResolverStyle(ResolverStyle.STRICT)

const val DEFAULT_VISIT_HOUR: Int = 10
const val DEFAULT_VISIT_MINUTE: Int = 0

/**
 * Fecha y hora descompuestas a partir del string `scheduledAt` de una visita.
 */
data class ParsedScheduledAt(
    val date: LocalDate,
    val hour: Int,
    val minute: Int,
)

/**
 * Convierte milisegundos en medianoche UTC (formato de Material 3 DatePicker) a [LocalDate]
 * sin aplicar desplazamientos de zona horaria local.
 */
fun utcMillisToLocalDate(utcMillis: Long): LocalDate =
    Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()

/**
 * Convierte un [LocalDate] a milisegundos en medianoche UTC para preseleccionar el calendario.
 */
fun localDateToUtcMillis(date: LocalDate): Long =
    date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

/**
 * Formatea una fecha como `dd/MM/yyyy`.
 */
fun formatDisplayDate(date: LocalDate): String =
    date.format(DATE_FORMATTER)

/**
 * Formatea una hora y minuto como `HH:mm`.
 */
fun formatDisplayTime(hour: Int, minute: Int): String =
    LocalTime.of(hour, minute).format(TIME_FORMATTER)

/**
 * Combina fecha y hora en el formato estándar `dd/MM/yyyy HH:mm`.
 */
fun formatScheduledAt(date: LocalDate, hour: Int, minute: Int): String =
    LocalDateTime.of(date, LocalTime.of(hour, minute)).format(DATE_TIME_FORMATTER)

/**
 * Intenta parsear `dd/MM/yyyy HH:mm` o `dd/MM/yyyy` de forma estricta;
 * devuelve `null` si el formato o la fecha no es válida (ej. `31/02/2026`).
 */
fun parseScheduledAt(raw: String): ParsedScheduledAt? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null

    runCatching { LocalDateTime.parse(trimmed, DATE_TIME_FORMATTER) }
        .getOrNull()
        ?.let { dateTime ->
            return ParsedScheduledAt(
                date = dateTime.toLocalDate(),
                hour = dateTime.hour,
                minute = dateTime.minute,
            )
        }

    return runCatching { LocalDate.parse(trimmed, DATE_FORMATTER) }
        .getOrNull()
        ?.let { date ->
            ParsedScheduledAt(
                date = date,
                hour = DEFAULT_VISIT_HOUR,
                minute = DEFAULT_VISIT_MINUTE,
            )
        }
}
