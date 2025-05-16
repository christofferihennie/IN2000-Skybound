package no.uio.ifi.in2000.team_13.ignis

import no.uio.ifi.in2000.team_13.ignis.ui.utils.isCoordinatesBetween
import no.uio.ifi.in2000.team_13.ignis.ui.utils.parseCoordinates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParseCoordinatesTest {

    @Test
    fun `parseCoordinates with valid coordinates returns correct pair`() {
        // Test with valid coordinates
        val result = parseCoordinates("59.9139,10.7522")
        assertEquals(59.9139, result.first, 0.0001) // Oslo latitude
        assertEquals(10.7522, result.second, 0.0001) // Oslo longitude

        // Test with negative coordinates within bounds
        val resultNegative = parseCoordinates("-33.0,10.0")
        assertEquals(-33.0, resultNegative.first, 0.0001)
        assertEquals(10.0, resultNegative.second, 0.0001)

        // Test with decimal precision within bounds
        val resultPrecision = parseCoordinates("40.7128,14.0")
        assertEquals(40.7128, resultPrecision.first, 0.0001)
        assertEquals(14.0, resultPrecision.second, 0.0001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parseCoordinates with latitude out of bounds throws IllegalArgumentException`() {
        parseCoordinates("90.0,0.0") // 90.0 is out of bounds (maxLat is 64.25)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parseCoordinates with longitude out of bounds throws IllegalArgumentException`() {
        parseCoordinates("59.9139,100.0") // 100.0 is out of bounds (maxLon is 14.51)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parseCoordinates with negative latitude out of bounds throws IllegalArgumentException`() {
        parseCoordinates("-60.0,10.0") // -60.0 is out of bounds (minLat is -55.35)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parseCoordinates with negative longitude out of bounds throws IllegalArgumentException`() {
        parseCoordinates("59.9139,-10.0") // -10.0 is out of bounds (minLon is -1.45)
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

    @Test
    fun `isCoordinatesBetween returns true for coordinates within bounds`() {
        assertTrue(isCoordinatesBetween(59.9139, 10.7522)) // Oslo
        assertTrue(isCoordinatesBetween(-55.35, -1.45)) // On the min bounds
        assertTrue(isCoordinatesBetween(64.25, 14.51)) // On the max bounds
    }

    @Test
    fun `isCoordinatesBetween returns false for coordinates out of bounds`() {
        assertFalse(isCoordinatesBetween(65.0, 10.0)) // Latitude too high
        assertFalse(isCoordinatesBetween(-56.0, 10.0)) // Latitude too low
        assertFalse(isCoordinatesBetween(59.9139, 15.0)) // Longitude too high
        assertFalse(isCoordinatesBetween(59.9139, -2.0)) // Longitude too low
    }
}
