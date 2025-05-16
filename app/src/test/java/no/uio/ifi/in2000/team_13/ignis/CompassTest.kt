package no.uio.ifi.in2000.team_13.ignis

import no.uio.ifi.in2000.team_13.ignis.ui.utils.getCompassBearing
import org.junit.Assert.assertEquals
import org.junit.Test

class CompassModelTest {

    @Test
    fun `returns N for north degrees`() {
        assertEquals("N", getCompassBearing(0.0))
        assertEquals("N", getCompassBearing(360.0))
        assertEquals("N", getCompassBearing(359.0))
        assertEquals("N", getCompassBearing(10.0))
        assertEquals("N", getCompassBearing(340.0))
    }

    @Test
    fun `returns NE for north-east degrees`() {
        assertEquals("NE", getCompassBearing(23.0))
        assertEquals("NE", getCompassBearing(45.0))
        assertEquals("NE", getCompassBearing(67.0))
    }

    @Test
    fun `returns E for east degrees`() {
        assertEquals("E", getCompassBearing(68.0))
        assertEquals("E", getCompassBearing(90.0))
        assertEquals("E", getCompassBearing(112.0))
    }

    @Test
    fun `returns SE for south-east degrees`() {
        assertEquals("SE", getCompassBearing(113.0))
        assertEquals("SE", getCompassBearing(135.0))
        assertEquals("SE", getCompassBearing(157.0))
    }

    @Test
    fun `returns S for south degrees`() {
        assertEquals("S", getCompassBearing(158.0))
        assertEquals("S", getCompassBearing(180.0))
        assertEquals("S", getCompassBearing(202.0))
    }

    @Test
    fun `returns SW for south-west degrees`() {
        assertEquals("SW", getCompassBearing(203.0))
        assertEquals("SW", getCompassBearing(225.0))
        assertEquals("SW", getCompassBearing(247.0))
    }

    @Test
    fun `returns W for west degrees`() {
        assertEquals("W", getCompassBearing(248.0))
        assertEquals("W", getCompassBearing(270.0))
        assertEquals("W", getCompassBearing(292.0))
    }

    @Test
    fun `returns NW for north-west degrees`() {
        assertEquals("NW", getCompassBearing(293.0))
        assertEquals("NW", getCompassBearing(315.0))
        assertEquals("NW", getCompassBearing(337.0))
    }

    @Test
    fun `handles negative degrees correctly`() {
        assertEquals("N", getCompassBearing(-1.0))
        assertEquals("NW", getCompassBearing(-30.0))
        assertEquals("W", getCompassBearing(-90.0))
    }

    @Test
    fun `handles large degrees correctly`() {
        assertEquals("N", getCompassBearing(720.0))
        assertEquals("E", getCompassBearing(450.0))
        assertEquals("S", getCompassBearing(540.0))
    }
}
