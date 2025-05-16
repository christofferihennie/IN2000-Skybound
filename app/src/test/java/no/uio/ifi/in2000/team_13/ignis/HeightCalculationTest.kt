package no.uio.ifi.in2000.team_13.ignis

import no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.ReadIsobaricGribData
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

class HeightCalculationTest {

    private lateinit var readIsobaricGribData: ReadIsobaricGribData

    @Before
    fun init() {
        readIsobaricGribData = ReadIsobaricGribData()
    }

    @Test
    fun `test estimate height at sea level`() {
        val pressureLevel = 1013.25 // hPa
        val temperature = 288.15 // K (15°C)
        val pressureAtGroundLevel = 1013.25 // hPa

        val estimatedHeight = readIsobaricGribData.estimateHeight(
            pressureLevel, temperature, pressureAtGroundLevel
        )

        assertTrue(
            "Expected height should be around 0m, actual: $estimatedHeight",
            estimatedHeight == 0.0
        )
    }

    @Test
    fun `test estimate height to 2000 meter`() {
        val pressureLevel = 795.0 // hPa
        val temperature = 275.0 // K
        val pressureAtGroundLevel = 1013.25 // hPa

        val estimatedHeight = readIsobaricGribData.estimateHeight(
            pressureLevel, temperature, pressureAtGroundLevel
        )

        assertTrue(
            "Expected height should be around 2000m, actual: $estimatedHeight ",
            abs(estimatedHeight - 2000) < 100
        )
    }

    @Test
    fun `test estimated height to 5000 meter`() {
        val pressureLevel = 540.0 // hPa
        val temperature = 255.0 // K (-50°C)
        val pressureAtGroundLevel = 1013.25 // hPa

        val estimatedHeight = readIsobaricGribData.estimateHeight(
            pressureLevel, temperature, pressureAtGroundLevel
        )

        assertTrue(
            "Expected height should be around 5000m, actual: $estimatedHeight ",
            abs(estimatedHeight - 5000) < 500
        )
    }

    @Test
    fun `test estimated height to 10 000 meter`() {
        val pressureLevel = 265.0 // hPa
        val temperature = 223.15 // K (10°C)
        val pressureAtGroundLevel = 1013.25 // hPa

        val estimatedHeight = readIsobaricGribData.estimateHeight(
            pressureLevel, temperature, pressureAtGroundLevel
        )

        assertTrue(
            "Expected height should be between 10k and 8k meters, actual: $estimatedHeight ",
            (10_000 > estimatedHeight) && (estimatedHeight > 8000)
        )
    }
}
