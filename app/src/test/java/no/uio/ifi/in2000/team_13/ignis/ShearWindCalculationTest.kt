package no.uio.ifi.in2000.team_13.ignis

import no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.ReadIsobaricGribData
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ShearWindCalculationTest {

    private lateinit var readIsobaricGribData: ReadIsobaricGribData

    @Before
    fun init() {
        readIsobaricGribData = ReadIsobaricGribData()
    }

    @Test
    fun `shear is zero when wind is identical at both levels`() {
        val result = readIsobaricGribData.calculateShearWind(
            lowerLevelWindSpeed = 20.0,
            lowerLevelWindDirection = 90.0,
            lowerLevelHeight = 1000,
            upperLevelWindSpeed = 20.0,
            upperLevelWindDirection = 90.0,
            upperLevelHeight = 2000
        )
        assertEquals(0.0, result, 1e-6)
    }

    @Test
    fun `shear is correct for pure speed change, same direction`() {
        val result = readIsobaricGribData.calculateShearWind(
            lowerLevelWindSpeed = 10.0,
            lowerLevelWindDirection = 180.0,
            lowerLevelHeight = 0,
            upperLevelWindSpeed = 20.0,
            upperLevelWindDirection = 180.0,
            upperLevelHeight = 1000
        )
        // Shear magnitude = 10, height diff = 1 km, shear rate = 10.0 m/s per km
        assertEquals(10.0, result, 0.01)
    }

    @Test
    fun `shear is correct for pure direction change, same speed`() {
        val result = readIsobaricGribData.calculateShearWind(
            lowerLevelWindSpeed = 10.0,
            lowerLevelWindDirection = 0.0,
            lowerLevelHeight = 0,
            upperLevelWindSpeed = 10.0,
            upperLevelWindDirection = 90.0,
            upperLevelHeight = 1000
        )
        // U1 = 0, V1 = -10; U2 = -10, V2 = 0; deltaU = -10, deltaV = 10
        // Shear magnitude = sqrt(10^2 + 10^2) = 14.142, height diff = 1 km
        assertEquals(14.142, result, 0.01)
    }

    @Test
    fun `shear is correct for both speed and direction change`() {
        val result = readIsobaricGribData.calculateShearWind(
            lowerLevelWindSpeed = 10.0,
            lowerLevelWindDirection = 0.0,
            lowerLevelHeight = 0,
            upperLevelWindSpeed = 20.0,
            upperLevelWindDirection = 90.0,
            upperLevelHeight = 2000
        )
        // U1 = 0, V1 = -10; U2 = -20, V2 = 0; deltaU = -20, deltaV = 10
        // Shear magnitude = sqrt(20^2 + 10^2) = 22.360, height diff = 2 km
        assertEquals(11.180, result, 0.01)
    }

    @Test
    fun `shear is zero when height difference is zero`() {
        val result = readIsobaricGribData.calculateShearWind(
            lowerLevelWindSpeed = 10.0,
            lowerLevelWindDirection = 0.0,
            lowerLevelHeight = 1000,
            upperLevelWindSpeed = 20.0,
            upperLevelWindDirection = 90.0,
            upperLevelHeight = 1000
        )
        assertEquals(0.0, result, 1e-6)
    }

    @Test
    fun `shear is correct for negative height difference (upper below lower)`() {
        val result = readIsobaricGribData.calculateShearWind(
            lowerLevelWindSpeed = 15.0,
            lowerLevelWindDirection = 45.0,
            lowerLevelHeight = 2000,
            upperLevelWindSpeed = 25.0,
            upperLevelWindDirection = 135.0,
            upperLevelHeight = 1000
        )
        val resultSwapped = readIsobaricGribData.calculateShearWind(
            lowerLevelWindSpeed = 25.0,
            lowerLevelWindDirection = 135.0,
            lowerLevelHeight = 1000,
            upperLevelWindSpeed = 15.0,
            upperLevelWindDirection = 45.0,
            upperLevelHeight = 2000
        )
        assertEquals(resultSwapped, result, 1e-6)
    }

    @Test
    fun `shear is correct for very small height difference`() {
        val result = readIsobaricGribData.calculateShearWind(
            lowerLevelWindSpeed = 10.0,
            lowerLevelWindDirection = 0.0,
            lowerLevelHeight = 1000,
            upperLevelWindSpeed = 20.0,
            upperLevelWindDirection = 90.0,
            upperLevelHeight = 1001
        )
        // Large shear rate due to small height difference
        assert(result > 100)
    }

    @Test
    fun `shear is correct for zero wind at one level only`() {
        val result = readIsobaricGribData.calculateShearWind(
            lowerLevelWindSpeed = 0.0,
            lowerLevelWindDirection = 0.0,
            lowerLevelHeight = 0,
            upperLevelWindSpeed = 10.0,
            upperLevelWindDirection = 90.0,
            upperLevelHeight = 1000
        )
        // U1 = 0, V1 = 0; U2 = -10, V2 = 0; deltaU = -10, deltaV = 0
        // Shear magnitude = 10, height diff = 1 km
        assertEquals(10.0, result, 0.01)
    }

    @Test
    fun `shear is correct for 180 degree wind reversal`() {
        val result = readIsobaricGribData.calculateShearWind(
            lowerLevelWindSpeed = 10.0,
            lowerLevelWindDirection = 0.0,
            lowerLevelHeight = 0,
            upperLevelWindSpeed = 10.0,
            upperLevelWindDirection = 180.0,
            upperLevelHeight = 1000
        )
        // U1 = 0, V1 = -10; U2 = 0, V2 = 10; deltaV = 20
        // Shear magnitude = 20, height diff = 1 km
        assertEquals(20.0, result, 0.01)
    }

    @Test
    fun `shear is correct for extreme wind speeds`() {
        val result = readIsobaricGribData.calculateShearWind(
            lowerLevelWindSpeed = 100.0,
            lowerLevelWindDirection = 270.0,
            lowerLevelHeight = 0,
            upperLevelWindSpeed = 200.0,
            upperLevelWindDirection = 90.0,
            upperLevelHeight = 10000
        )
        // U1 = 100, V1 = 0; U2 = -200, V2 = 0; deltaU = -300, deltaV = 0
        // Shear magnitude = 300, height diff = 10 km
        assertEquals(30.0, result, 0.01)
    }
}
