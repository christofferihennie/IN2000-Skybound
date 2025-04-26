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


fun fullLocalDateAndTime(instant: Instant): String {
    val dateTimeFormat: DateTimeFormat<LocalDateTime> =
        LocalDateTime.Format { byUnicodePattern("dd.MM - HH:mm") }
    return dateTimeFormat.format(instant.toLocalDateTime(TimeZone.currentSystemDefault()))
}

fun fullLocalDateRange(from: Instant, to: Instant): String {
    val fromDateTimeFormat: DateTimeFormat<LocalDateTime> =
        LocalDateTime.Format { byUnicodePattern("dd.MM HH:mm") }
    val toDateTimeFormat: DateTimeFormat<LocalDateTime> =
        LocalDateTime.Format { byUnicodePattern("HH:mm") }
    val fromDate = fromDateTimeFormat.format(from.toLocalDateTime(TimeZone.currentSystemDefault()))
    val toDate = toDateTimeFormat.format(to.toLocalDateTime(TimeZone.currentSystemDefault()))
    return "$fromDate - $toDate"
}

fun justLocalTime(instant: Instant): String {
    return instant.toLocalDateTime(TimeZone.currentSystemDefault()).time.toString()
}

fun justLocalDate(instant: Instant): String {
    return instant.toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()
}

fun justLocalDayMonth(instant: Instant): String {
    val dayMonthFormatter: DateTimeFormat<LocalDate> =
        LocalDate.Format { byUnicodePattern("dd.MM") }
    val localDate = instant
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .date
    return dayMonthFormatter.format(localDate)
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

    val localDate: LocalDate = instant.toLocalDateTime(TimeZone.currentSystemDefault()).date
    val day: String = localDate.dayOfMonth.toString()
    val month: String = months[localDate.monthNumber - 1]

    return "${day.padStart(2, '0')}. $month"
}
