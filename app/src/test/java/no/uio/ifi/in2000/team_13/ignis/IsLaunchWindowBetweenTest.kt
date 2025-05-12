package no.uio.ifi.in2000.team_13.ignis

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito

class IsLaunchWindowBetweenTest {

    private lateinit var repository: LocationForecastRepository

    @Before
    fun setup() {
        repository =
            Mockito.mock(LocationForecastRepository::class.java, Mockito.CALLS_REAL_METHODS)
    }

    private fun makeInstant(hour: Int, minute: Int = 0): Instant {
        val date = LocalDate(2024, 6, 1)
        val time = LocalTime(hour, minute)
        return LocalDateTime(date, time).toInstant(TimeZone.currentSystemDefault())
    }

    @Test
    fun `returns true when window is fully inside range`() {
        val start = makeInstant(10, 0)
        val end = makeInstant(12, 0)
        val range = Pair(LocalTime(9, 0), LocalTime(13, 0))
        val result = repository.isLaunchWindowBetween(start, end, range)
        assert(result) { "Expected true when window is fully inside range, but got false" }
    }

    @Test
    fun `returns true when window start is at range start`() {
        val start = makeInstant(8, 0)
        val end = makeInstant(10, 0)
        val range = Pair(LocalTime(8, 0), LocalTime(12, 0))
        val result = repository.isLaunchWindowBetween(start, end, range)
        assert(result) { "Expected true when window start is at range start, but got false" }
    }

    @Test
    fun `returns true when window end is at range end`() {
        val start = makeInstant(10, 0)
        val end = makeInstant(12, 0)
        val range = Pair(LocalTime(9, 0), LocalTime(12, 0))
        val result = repository.isLaunchWindowBetween(start, end, range)
        assert(result) { "Expected true when window end is at range end, but got false" }
    }

    @Test
    fun `returns false when window starts before range`() {
        val start = makeInstant(7, 0)
        val end = makeInstant(10, 0)
        val range = Pair(LocalTime(8, 0), LocalTime(12, 0))
        val result = repository.isLaunchWindowBetween(start, end, range)
        assert(!result) { "Expected false when window starts before range, but got true" }
    }

    @Test
    fun `returns false when window ends after range`() {
        val start = makeInstant(10, 0)
        val end = makeInstant(14, 0)
        val range = Pair(LocalTime(9, 0), LocalTime(13, 0))
        val result = repository.isLaunchWindowBetween(start, end, range)
        assert(!result) { "Expected false when window start is in range, but got true" }
    }

    @Test
    fun `returns false when window is completely before range`() {
        val start = makeInstant(5, 0)
        val end = makeInstant(7, 0)
        val range = Pair(LocalTime(8, 0), LocalTime(12, 0))
        val result = repository.isLaunchWindowBetween(start, end, range)
        assert(!result) { "Expected false when window is completely before range, but got true" }
    }

    @Test
    fun `returns false when window is completely after range`() {
        val start = makeInstant(14, 0)
        val end = makeInstant(16, 0)
        val range = Pair(LocalTime(8, 0), LocalTime(12, 0))
        val result = repository.isLaunchWindowBetween(start, end, range)
        assert(!result) { "Expected false when window is completely after range, but got true" }
    }

    @Test
    fun `returns false when windowStartTime is null`() {
        val end = makeInstant(10, 0)
        val range = Pair(LocalTime(8, 0), LocalTime(12, 0))
        val result = repository.isLaunchWindowBetween(null, end, range)
        assert(!result) { "Expected false when windowStartTime is null, but got true" }
    }

    @Test
    fun `returns false when windowEndTime is null`() {
        val start = makeInstant(10, 0)
        val range = Pair(LocalTime(8, 0), LocalTime(12, 0))
        val result = repository.isLaunchWindowBetween(start, null, range)
        assert(!result) { "Expected false when windowEndTime is null, but got true" }
    }

    @Test
    fun `returns false when both times are null`() {
        val range = Pair(LocalTime(8, 0), LocalTime(12, 0))
        val result = repository.isLaunchWindowBetween(null, null, range)
        assert(!result) { "Expected false when both times are null, but got true" }
    }

    @Test
    fun `returns true when range start and end are equal`() {
        val start = makeInstant(10, 0)
        val end = makeInstant(10, 0)
        val range = Pair(LocalTime(10, 0), LocalTime(10, 0))
        val result = repository.isLaunchWindowBetween(start, end, range)
        assert(result) { "Expected true when range start and end are equal, but got false" }
    }

    @Test
    fun `returns true when window is within range with minutes`() {
        val start = makeInstant(9, 15)
        val end = makeInstant(11, 45)
        val range = Pair(LocalTime(9, 0), LocalTime(12, 0))
        val result = repository.isLaunchWindowBetween(start, end, range)
        assert(result) { "Expected true when window is within range with minutes, but got false" }
    }

    @Test
    fun `returns true when window is exactly at the range boundaries`() {
        val start = makeInstant(8, 0)
        val end = makeInstant(12, 0)
        val range = Pair(LocalTime(8, 0), LocalTime(12, 0))
        val result = repository.isLaunchWindowBetween(start, end, range)
        assert(result) { "Expected true when window is exactly at the range boundaries, but got false" }
    }

    @Test
    fun `returns true when window is a single point at range start`() {
        val start = makeInstant(8, 0)
        val end = makeInstant(8, 0)
        val range = Pair(LocalTime(8, 0), LocalTime(12, 0))
        val result = repository.isLaunchWindowBetween(start, end, range)
        assert(result) { "Expected true when window is a single point at range start, but got false" }
    }

    @Test
    fun `returns true when window is a single point at range end`() {
        val start = makeInstant(12, 0)
        val end = makeInstant(12, 0)
        val range = Pair(LocalTime(8, 0), LocalTime(12, 0))
        val result = repository.isLaunchWindowBetween(start, end, range)
        assert(result) { "Expected true when window is a single point at range end, but got false" }
    }
}
