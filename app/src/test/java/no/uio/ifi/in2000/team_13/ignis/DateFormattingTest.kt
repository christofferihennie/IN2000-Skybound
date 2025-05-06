package no.uio.ifi.in2000.team_13.ignis

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateAndTime
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateRange
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalDate
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalDayMonth
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime
import no.uio.ifi.in2000.team_13.ignis.utils.localDateWithMonth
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
}