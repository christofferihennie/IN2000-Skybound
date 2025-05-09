package no.uio.ifi.in2000.team_13.ignis

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateAndTime
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateEuFormat
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateRange
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalDate
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalDayMonth
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime
import no.uio.ifi.in2000.team_13.ignis.utils.localDateWithMonth
import no.uio.ifi.in2000.team_13.ignis.utils.timeSpanWithMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class DateFormattingTest {

    // Use a fixed Instant for consistent testing across different system time zones
    // Example: 2024-05-15 14:30:00 UTC
    private val testInstant = Instant.parse("2024-05-15T14:30:00Z")

    // Example: 2024-05-15 16:45:00 UTC
    private val testInstantEnd = Instant.parse("2024-05-15T16:45:00Z")

    // Determine the expected time based on the system's default time zone
    // This makes the test adaptable to where it's run, but assumes the logic
    // within the functions (using TimeZone.currentSystemDefault()) is correct.
    private val systemZone = TimeZone.currentSystemDefault()
    private val testLocalDateTime = testInstant.toLocalDateTime(systemZone)
    private val testLocalDateTimeEnd = testInstantEnd.toLocalDateTime(systemZone)


    @Test
    fun testFullLocalDateAndTime() {
        val expectedDay = testLocalDateTime.dayOfMonth.toString().padStart(2, '0')
        val expectedMonth = testLocalDateTime.monthNumber.toString().padStart(2, '0')
        val expectedHour = testLocalDateTime.hour.toString().padStart(2, '0')
        val expectedMinute = testLocalDateTime.minute.toString().padStart(2, '0')
        val expected = "$expectedDay.$expectedMonth - $expectedHour:$expectedMinute"
        assertEquals(expected, fullLocalDateAndTime(testInstant))
    }

    @Test
    fun testFullLocalDateRange() {
        val expectedFromDay = testLocalDateTime.dayOfMonth.toString().padStart(2, '0')
        val expectedFromMonth = testLocalDateTime.monthNumber.toString().padStart(2, '0')
        val expectedFromHour = testLocalDateTime.hour.toString().padStart(2, '0')
        val expectedFromMinute = testLocalDateTime.minute.toString().padStart(2, '0')

        val expectedToHour = testLocalDateTimeEnd.hour.toString().padStart(2, '0')
        val expectedToMinute = testLocalDateTimeEnd.minute.toString().padStart(2, '0')

        val expected =
            "$expectedFromDay.$expectedFromMonth $expectedFromHour:$expectedFromMinute - $expectedToHour:$expectedToMinute"
        assertEquals(expected, fullLocalDateRange(testInstant, testInstantEnd))
    }

    @Test
    fun testJustLocalTime() {
        val expectedHour = testLocalDateTime.hour.toString().padStart(2, '0')
        val expectedMinute = testLocalDateTime.minute.toString().padStart(2, '0')
        // Assuming nanoseconds are 0 for the test instant or not relevant for the format
        val expected = "$expectedHour:$expectedMinute"
        assertEquals(expected, justLocalTime(testInstant))
    }

    @Test
    fun testJustLocalDate() {
        val expectedYear = testLocalDateTime.year
        val expectedMonth = testLocalDateTime.monthNumber.toString().padStart(2, '0')
        val expectedDay = testLocalDateTime.dayOfMonth.toString().padStart(2, '0')
        val expected = "$expectedYear-$expectedMonth-$expectedDay"
        assertEquals(expected, justLocalDate(testInstant))
    }

    @Test
    fun testJustLocalDayMonth() {
        val expectedDay = testLocalDateTime.dayOfMonth.toString().padStart(2, '0')
        val expectedMonth = testLocalDateTime.monthNumber.toString().padStart(2, '0')
        val expected = "$expectedDay.$expectedMonth"
        assertEquals(expected, justLocalDayMonth(testInstant))
    }

    @Test
    fun testLocalDateWithMonth() {
        val months = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        val expectedDay = testLocalDateTime.dayOfMonth.toString().padStart(2, '0')
        val expectedMonthName = months[testLocalDateTime.monthNumber - 1]
        val expected = "$expectedDay. $expectedMonthName"
        assertEquals(expected, localDateWithMonth(testInstant))
    }

    @Test
    fun testFullLocalDateEuFormat() {
        val expectedDay = testLocalDateTime.dayOfMonth.toString().padStart(2, '0')
        val expectedMonth = testLocalDateTime.monthNumber.toString().padStart(2, '0')
        val expectedYear = (testLocalDateTime.year % 100).toString().padStart(2, '0')
        val expected = "$expectedDay.$expectedMonth.$expectedYear"
        assertEquals(expected, fullLocalDateEuFormat(testInstant))
    }

    @Test
    fun testTimeSpanWithMonth_SameDay() {
        // 2024-05-15T14:30:00Z in Europe/Oslo is 2024-05-15 16:30
        val from = Instant.parse("2024-05-15T14:30:00Z")
        val to = Instant.parse("2024-05-15T18:00:00Z")
        // 2024-05-15T18:00:00Z in Europe/Oslo is 2024-05-15 20:00
        // Hardcoded for Europe/Oslo (UTC+2)
        val expected = "15. May kl. 16:30 - kl. 20:00"
        assertEquals(expected, timeSpanWithMonth(from, to))
    }

    @Test
    fun testTimeSpanWithMonth_DifferentDaySameMonth() {
        val from = Instant.parse("2024-05-15T14:30:00Z") // 16:30
        val to = Instant.parse("2024-05-16T09:15:00Z")   // 11:15
        val expected = "15. May kl. 16:30 - 16. kl. 11:15"
        assertEquals(expected, timeSpanWithMonth(from, to))
    }

    @Test
    fun testTimeSpanWithMonth_DifferentMonth() {
        val from = Instant.parse("2024-04-30T23:00:00Z") // 01.05 01:00
        val to = Instant.parse("2024-06-01T10:00:00Z")   // 01.06 12:00
        val expected = "1. May kl. 01:00 - 1. June kl. 12:00"
        assertEquals(expected, timeSpanWithMonth(from, to))
    }
}
