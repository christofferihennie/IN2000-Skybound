@file:OptIn(FormatStringsInDatetimeFormats::class)

package no.uio.ifi.in2000.team_13.ignis.utils

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern
import kotlinx.datetime.toLocalDateTime

private fun Instant.toLocalDateTime(): LocalDateTime =
    toLocalDateTime(TimeZone.currentSystemDefault())

private fun LocalDateTime.format(formatter: DateTimeFormat<LocalDateTime>): String =
    formatter.format(this)

private fun formatInstant(instant: Instant, pattern: String): String {
    val formatter = LocalDateTime.Format { byUnicodePattern(pattern) }
    return instant.toLocalDateTime().format(formatter)
}

fun fullLocalDateAndTime(instant: Instant): String =
    formatInstant(instant, "dd.MM - HH:mm")

fun fullLocalDateRange(from: Instant, to: Instant): String {
    val fromDate = formatInstant(from, "dd.MM HH:mm")
    val toDate = formatInstant(to, "HH:mm")
    return "$fromDate - $toDate"
}

fun justLocalTime(instant: Instant): String =
    formatInstant(instant, "HH:mm")

fun justLocalDate(instant: Instant): String =
    formatInstant(instant, "yyyy-MM-dd")


fun justLocalDayMonth(instant: Instant): String {
    val formatter = LocalDate.Format { byUnicodePattern("dd.MM") }
    return instant.toLocalDateTime().date.format(formatter)
}

fun fullLocalDateEuFormat(instant: Instant): String {
    val dayMonthYearFormatter: DateTimeFormat<LocalDate> =
        LocalDate.Format { byUnicodePattern("dd.MM.yy") }
    val localDate = instant
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date
    return dayMonthYearFormatter.format(localDate)
}

fun localDateWithMonth(instant: Instant): String {
    val months: List<String> = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val localDate: LocalDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val day: String = localDate.dayOfMonth.toString().padStart(2, '0')
    val month: String = months[localDate.monthNumber - 1]

    return "$day. $month"
}
