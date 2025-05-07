package no.uio.ifi.in2000.team_13.ignis

import no.uio.ifi.in2000.team_13.ignis.utils.getCompassBearing
import org.junit.Assert.assertEquals
import org.junit.Test

class CompassModelTest {

    @Test
    fun `returns N for north degrees`() {
        assertEquals("N", getCompassBearing(0f))
        assertEquals("N", getCompassBearing(360f))
        assertEquals("N", getCompassBearing(359f))
        assertEquals("N", getCompassBearing(10f))
        assertEquals("N", getCompassBearing(340f))
    }

    @Test
    fun `returns NE for north-east degrees`() {
        assertEquals("NE", getCompassBearing(23f))
        assertEquals("NE", getCompassBearing(45f))
        assertEquals("NE", getCompassBearing(67f))
    }

    @Test
    fun `returns E for east degrees`() {
        assertEquals("E", getCompassBearing(68f))
        assertEquals("E", getCompassBearing(90f))
        assertEquals("E", getCompassBearing(112f))
    }

    @Test
    fun `returns SE for south-east degrees`() {
        assertEquals("SE", getCompassBearing(113f))
        assertEquals("SE", getCompassBearing(135f))
        assertEquals("SE", getCompassBearing(157f))
    }

    @Test
    fun `returns S for south degrees`() {
        assertEquals("S", getCompassBearing(158f))
        assertEquals("S", getCompassBearing(180f))
        assertEquals("S", getCompassBearing(202f))
    }

    @Test
    fun `returns SW for south-west degrees`() {
        assertEquals("SW", getCompassBearing(203f))
        assertEquals("SW", getCompassBearing(225f))
        assertEquals("SW", getCompassBearing(247f))
    }

    @Test
    fun `returns W for west degrees`() {
        assertEquals("W", getCompassBearing(248f))
        assertEquals("W", getCompassBearing(270f))
        assertEquals("W", getCompassBearing(292f))
    }

    @Test
    fun `returns NW for north-west degrees`() {
        assertEquals("NW", getCompassBearing(293f))
        assertEquals("NW", getCompassBearing(315f))
        assertEquals("NW", getCompassBearing(337f))
    }

    @Test
    fun `handles negative degrees correctly`() {
        assertEquals("N", getCompassBearing(-1f))
        assertEquals("NW", getCompassBearing(-30f))
        assertEquals("W", getCompassBearing(-90f))
    }

    @Test
    fun `handles large degrees correctly`() {
        assertEquals("N", getCompassBearing(720f))
        assertEquals("E", getCompassBearing(450f))
        assertEquals("S", getCompassBearing(540f))
    }
}
