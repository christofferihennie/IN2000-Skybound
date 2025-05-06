package no.uio.ifi.in2000.team_13.ignis

import no.uio.ifi.in2000.team_13.ignis.utils.parseCoordinates
import org.junit.Assert.assertEquals
import org.junit.Test

class ParseCoordinatesTest {

    @Test
    fun `parseCoordinates with valid coordinates returns correct pair`() {
        // Test with valid coordinates
        val result = parseCoordinates("59.9139,10.7522")
        assertEquals(59.9139, result.first, 0.0001) // Oslo latitude
        assertEquals(10.7522, result.second, 0.0001) // Oslo longitude

        // Test with negative coordinates
        val resultNegative = parseCoordinates("-33.8688,151.2093")
        assertEquals(-33.8688, resultNegative.first, 0.0001) // Sydney latitude
        assertEquals(151.2093, resultNegative.second, 0.0001) // Sydney longitude

        // Test with decimal precision
        val resultPrecision = parseCoordinates("40.7128,-74.0060")
        assertEquals(40.7128, resultPrecision.first, 0.0001) // New York latitude
        assertEquals(-74.0060, resultPrecision.second, 0.0001) // New York longitude
    }

    @Test
    fun `parseCoordinates with coordinates at extreme values returns correct pair`() {
        // Test with North Pole
        val northPole = parseCoordinates("90.0,0.0")
        assertEquals(90.0, northPole.first, 0.0001)
        assertEquals(0.0, northPole.second, 0.0001)

        // Test with South Pole
        val southPole = parseCoordinates("-90.0,0.0")
        assertEquals(-90.0, southPole.first, 0.0001)
        assertEquals(0.0, southPole.second, 0.0001)

        // Test with International Date Line
        val dateLine = parseCoordinates("0.0,180.0")
        assertEquals(0.0, dateLine.first, 0.0001)
        assertEquals(180.0, dateLine.second, 0.0001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parseCoordinates with missing comma throws IllegalArgumentException`() {
        parseCoordinates("59.9139 10.7522")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parseCoordinates with too many commas throws IllegalArgumentException`() {
        parseCoordinates("59.9139,10.7522,0.0")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parseCoordinates with empty string throws IllegalArgumentException`() {
        parseCoordinates("")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parseCoordinates with invalid latitude value throws IllegalArgumentException`() {
        parseCoordinates("abc,10.7522")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parseCoordinates with invalid longitude value throws IllegalArgumentException`() {
        parseCoordinates("59.9139,xyz")
    }
}
