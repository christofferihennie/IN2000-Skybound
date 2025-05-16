@file:OptIn(FormatStringsInDatetimeFormats::class)

package no.uio.ifi.in2000.team_13.ignis.ui.utils

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern
import kotlinx.datetime.toLocalDateTime

val months: List<String> = listOf(
    "January",
    "February",
    "March",
    "April",
    "May",
    "June",
    "July",
    "August",
    "September",
    "October",
    "November",
    "December"
)

private fun Instant.toLocalDateTime(): LocalDateTime =
    toLocalDateTime(TimeZone.currentSystemDefault())

private fun formatInstant(instant: Instant, pattern: String): String {
    val formatter = LocalDateTime.Format { byUnicodePattern(pattern) }
    return instant.toLocalDateTime().format(formatter)
}

/**
 * Formats a range between two [Instant]s as "dd.MM HH:mm - HH:mm", e.g. "15.04 14:00 - 16:00.
 *
 * @param from The starting [Instant].
 * @param to The ending [Instant].
 * @return The formatted date range string.
 */
fun fullLocalDateRange(from: Instant, to: Instant): String {
    val fromDate = formatInstant(from, "dd.MM HH:mm")
    val toDate = formatInstant(to, "HH:mm")
    return "$fromDate - $toDate"
}

/**
 * Formats an [Instant] to a string with the pattern "HH:mm", e.g. "13:43".
 *
 * @param instant The [Instant] to format.
 * @return The formatted time string.
 */
fun justLocalTime(instant: Instant): String = formatInstant(instant, "HH:mm")

/**
 * Formats an [Instant] to a string with the day and full month name, e.g., "05. March".
 *
 * @param instant The [Instant] to format.
 * @return The formatted date with month name.
 */
fun localDateWithMonth(instant: Instant): String {
    val localDate: LocalDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val day: String = localDate.dayOfMonth.toString().padStart(2, '0')
    val month: String = months[localDate.monthNumber - 1]

    return "$day. $month"
}

/**
 * Formats a time span between two [Instant]s, including day, month, and time.
 * The format adapts based on whether the dates are in the same month or day.
 *
 * @param from The starting [Instant].
 * @param to The ending [Instant].
 * @return The formatted time span string.
 */
fun timeSpanWithMonth(from: Instant, to: Instant): String {
    val fromDateTime = from.toLocalDateTime(TimeZone.currentSystemDefault())
    val toDateTime = to.toLocalDateTime(TimeZone.currentSystemDefault())

    return when {
        fromDateTime.month != toDateTime.month -> {
            "${fromDateTime.dayOfMonth}. ${months[fromDateTime.monthNumber - 1]} kl. ${
                fromDateTime.hour.toString().padStart(2, '0')
            }:${
                fromDateTime.minute.toString().padStart(2, '0')
            } - ${toDateTime.dayOfMonth}. ${months[toDateTime.monthNumber - 1]} kl. ${
                toDateTime.hour.toString().padStart(2, '0')
            }:${toDateTime.minute.toString().padStart(2, '0')}"
        }

        fromDateTime.date != toDateTime.date -> {
            "${fromDateTime.dayOfMonth}. ${months[fromDateTime.monthNumber - 1]} kl. ${
                fromDateTime.hour.toString().padStart(2, '0')
            }:${
                fromDateTime.minute.toString().padStart(2, '0')
            } - ${toDateTime.dayOfMonth}. kl. ${
                toDateTime.hour.toString().padStart(2, '0')
            }:${toDateTime.minute.toString().padStart(2, '0')}"
        }

        else -> "${fromDateTime.dayOfMonth}. ${months[fromDateTime.monthNumber - 1]} kl. ${
            fromDateTime.hour.toString().padStart(2, '0')
        }:${fromDateTime.minute.toString().padStart(2, '0')} - kl. ${
            toDateTime.hour.toString().padStart(2, '0')
        }:${toDateTime.minute.toString().padStart(2, '0')}"
    }
}
