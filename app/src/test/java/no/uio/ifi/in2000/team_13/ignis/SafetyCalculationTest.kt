package no.uio.ifi.in2000.team_13.ignis

import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.SafetyCalculation
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.SafetyCalculation.Parameter
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.SafetyCalculation.SafetyLevel
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.WeatherConditionsRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.WeatherConditions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito

class SafetyCalculationTest {

    private lateinit var repository: WeatherConditionsRepository
    private lateinit var safetyCalculation: SafetyCalculation

    private val defaultWeatherConditions = WeatherConditions(
        idealGroundTemperature = 20,
        minGroundTemperature = 10,
        maxGroundTemperature = 30,
        maxGroundWindSpeed = 10f,
        maxAirWindSpeed = 15f,
        maxShearWindSpeed = 15f,
        maxRelativeHumidity = 80,
        maxDewPointTemperature = 15,
        minDewPointTemperature = 0,
        maxCloudCoverageLowPercentage = 5,
        maxCloudCoverageMediumPercentage = 15,
        maxCloudCoverageHighPercentage = 15,
        maxFogCoverage = 100,
        maxPrecipitation = 10f
    )

    @Before
    fun setUp() {
        repository = Mockito.mock(WeatherConditionsRepository::class.java)
        Mockito.`when`(runBlocking { repository.getWeatherConditions() })
            .thenReturn(defaultWeatherConditions)
        safetyCalculation = SafetyCalculation(repository)
    }

    @Test
    fun `returns SAFE when all parameters are ideal`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 0.0
        )

        println(result)
        assertEquals(SafetyLevel.SAFE, result.safetyLevel)
        assertNull(result.causeOfDanger)
    }

    @Test
    fun `returns DANGER when precipitation is high`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 10.0, // maxPrecipitation
            fogFraction = 0.0,
            dewPoint = 15.0,
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 0.0
        )

        println(result)
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertNotNull(result.causeOfDanger)
        assertEquals(Parameter.PRECIPITATION, result.causeOfDanger?.value)
    }

    @Test
    fun `returns DANGER when fog is high`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 100.0, // maxFogCoverage
            dewPoint = 15.0,
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 0.0
        )

        println(result)
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertNotNull(result.causeOfDanger)
        assertEquals(Parameter.FOG, result.causeOfDanger?.value)
    }

    @Test
    fun `returns DANGER when wind is too high`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 11.0, // above maxGroundWindSpeed
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 0.0
        )

        println(result)
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertNotNull(result.causeOfDanger)
        assertEquals(Parameter.WIND, result.causeOfDanger?.value)
    }

    @Test
    fun `returns DANGER when temperature is below minimum`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 5.0, // below minGroundTemperature
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 0.0
        )
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertEquals(Parameter.TEMPERATURE, result.causeOfDanger?.value)
    }

    @Test
    fun `returns DANGER when temperature is above maximum`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 35.0, // above maxGroundTemperature
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 0.0
        )
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertEquals(Parameter.TEMPERATURE, result.causeOfDanger?.value)
    }

    @Test
    fun `returns SAFE when humidity is moderate`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 40.0, // moderate humidity
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 0.0
        )
        assertEquals(SafetyLevel.SAFE, result.safetyLevel)
        assertNull(result.causeOfDanger)
    }

    @Test
    fun `returns WARNING when humidity is above maximum`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 90.0, // above maxRelativeHumidity
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 0.0
        )
        assertEquals(SafetyLevel.WARNING, result.safetyLevel)
        assertEquals(Parameter.HUMIDITY, result.causeOfDanger?.value)
    }

    @Test
    fun `returns DANGER when wind gust is above maximum`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 16.0, // above maxAirWindSpeed
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 0.0
        )
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertEquals(Parameter.WIND_GUST, result.causeOfDanger?.value)
    }

    @Test
    fun `returns DANGER when dew point is above maximum`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 16.0, // above maxDewPointTemperature
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 0.0
        )
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertEquals(Parameter.DEW_POINT, result.causeOfDanger?.value)
    }

    @Test
    fun `returns SAFE when dew point is at minimum`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0, // minDewPointTemperature
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 0.0
        )
        assertEquals(SafetyLevel.SAFE, result.safetyLevel)
        assertNull(result.causeOfDanger)
    }

    @Test
    fun `returns SAFE when cloud coverage is moderate`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 2.0, // below max 5
            cloudCoverageMedium = 7.0, // below max 15
            cloudCoverageHigh = 10.0 // below max 15
        )
        assertEquals(SafetyLevel.SAFE, result.safetyLevel)
        assertNull(result.causeOfDanger)
    }

    @Test
    fun `returns WARNING when cloud coverage is above maximum`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 6.0, // above max 5
            cloudCoverageMedium = 16.0, // above max 15
            cloudCoverageHigh = 16.0 // above max 15
        )
        assertEquals(SafetyLevel.WARNING, result.safetyLevel)
        assert(
            result.causeOfDanger?.value == Parameter.CLOUD_COVER_LOW ||
                    result.causeOfDanger?.value == Parameter.CLOUD_COVER_MEDIUM ||
                    result.causeOfDanger?.value == Parameter.CLOUD_COVER_HIGH
        )
    }

    @Test
    fun `returns DANGER when multiple parameters are bad but precipitation is the worst`() =
        runBlocking {
            val result = safetyCalculation.calculateSafetyLevel(
                temperature = 5.0, // bad
                humidity = 90.0, // bad
                windSpeed = 12.0, // bad
                windSpeedOfGust = 16.0, // bad
                precipitationAmount = 10.0, // triggers DANGER
                fogFraction = 0.0,
                dewPoint = 16.0, // bad
                cloudCoverageLow = 6.0,
                cloudCoverageMedium = 16.0,
                cloudCoverageHigh = 16.0
            )
            assertEquals(SafetyLevel.DANGER, result.safetyLevel)
            assertEquals(Parameter.PRECIPITATION, result.causeOfDanger?.value)
        }

    @Test
    fun `returns DANGER when multiple parameters are bad but fog is the worst`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 5.0, // bad
            humidity = 90.0, // bad
            windSpeed = 12.0, // bad
            windSpeedOfGust = 16.0, // bad
            precipitationAmount = 0.0,
            fogFraction = 100.0, // triggers DANGER
            dewPoint = 16.0, // bad
            cloudCoverageLow = 6.0,
            cloudCoverageMedium = 16.0,
            cloudCoverageHigh = 16.0
        )
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertEquals(Parameter.FOG, result.causeOfDanger?.value)
    }

    @Test
    fun `returns DANGER for upper edge of max values`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 30.0, // maxGroundTemperature
            humidity = 80.0, // maxRelativeHumidity
            windSpeed = 10.0, // maxGroundWindSpeed
            windSpeedOfGust = 15.0, // maxAirWindSpeed
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 15.0, // maxDewPointTemperature
            cloudCoverageLow = 5.0,
            cloudCoverageMedium = 15.0,
            cloudCoverageHigh = 15.0
        )
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertEquals(Parameter.TEMPERATURE, result.causeOfDanger?.value)
    }

    @Test
    fun `returns WARNING when values are mixed but not extreme`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 15.0, // below ideal but above min
            humidity = 60.0, // moderate-high
            windSpeed = 5.0, // moderate
            windSpeedOfGust = 7.0, // moderate
            precipitationAmount = 0.08, // low
            fogFraction = 0.01, // some fog
            dewPoint = 10.0, // moderate
            cloudCoverageLow = 4.0,
            cloudCoverageMedium = 10.0,
            cloudCoverageHigh = 12.0
        )
        assertEquals(SafetyLevel.WARNING, result.safetyLevel)
        assertNotNull(result.causeOfDanger)
    }

    @Test
    fun `returns DANGER when some values are negative or nonsensical`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = -10.0, // way below min
            humidity = -5.0, // invalid negative
            windSpeed = -1.0, // invalid negative
            windSpeedOfGust = 0.0,
            precipitationAmount = -2.0, // invalid negative
            fogFraction = 0.0,
            dewPoint = -20.0, // way below min
            cloudCoverageLow = 5.0,
            cloudCoverageMedium = 15.0,
            cloudCoverageHigh = 15.0
        )
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertNotNull(result.causeOfDanger)
    }

    @Test
    fun `returns WARNING when some values are at ideal and others are bad but not extreme`() =
        runBlocking {
            val result = safetyCalculation.calculateSafetyLevel(
                temperature = 20.0, // ideal
                humidity = 70.0, // high but not max
                windSpeed = 9.0, // just below max
                windSpeedOfGust = 14.0, // just below max
                precipitationAmount = 0.0,
                fogFraction = 0.0,
                dewPoint = 5.0, // bad
                cloudCoverageLow = 3.0,
                cloudCoverageMedium = 12.0,
                cloudCoverageHigh = 13.0
            )
            assertEquals(SafetyLevel.WARNING, result.safetyLevel)
            assertNotNull(result.causeOfDanger)
        }

    @Test
    fun `returns SAFE when some values are low and others are high but within safe range`() =
        runBlocking {
            val result = safetyCalculation.calculateSafetyLevel(
                temperature = 12.0, // above min, below ideal
                humidity = 10.0, // low
                windSpeed = 2.0, // low
                windSpeedOfGust = 3.0, // low
                precipitationAmount = 0.0,
                fogFraction = 0.0,
                dewPoint = 2.0, // low
                cloudCoverageLow = 2.0,
                cloudCoverageMedium = 10.0,
                cloudCoverageHigh = 10.0
            )
            assertEquals(SafetyLevel.SAFE, result.safetyLevel)
            assertNull(result.causeOfDanger)
        }

    @Test
    fun `returns DANGER when everything is at or above max except one parameter`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 31.0, // above max
            humidity = 81.0, // above max
            windSpeed = 11.0, // above max
            windSpeedOfGust = 16.0, // above max
            precipitationAmount = 11.0, // above max
            fogFraction = 101.0, // above max
            dewPoint = 16.0, // above max
            cloudCoverageLow = 6.0,
            cloudCoverageMedium = 16.0,
            cloudCoverageHigh = 16.0
        )
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertNotNull(result.causeOfDanger)
    }

    @Test
    fun `returns WARNING when values are oscillating between low and high`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 10.0, // min
            humidity = 80.0, // max
            windSpeed = 0.0, // min
            windSpeedOfGust = 15.0, // max
            precipitationAmount = 0.0,
            fogFraction = 100.0, // max
            dewPoint = 0.0, // min
            cloudCoverageLow = 5.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 15.0
        )
        // Should be DANGER due to fog, but if fog is not hard-checked, could be WARNING
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertNotNull(result.causeOfDanger)
    }

    @Test
    fun `returns WARNING when only cloudCoverageMedium is above max`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 16.0,
            cloudCoverageHigh = 0.0
        )
        assertEquals(SafetyLevel.WARNING, result.safetyLevel)
        assertEquals(Parameter.CLOUD_COVER_MEDIUM, result.causeOfDanger?.value)
    }

    @Test
    fun `returns WARNING when only cloudCoverageHigh is above max`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 16.0
        )
        assertEquals(SafetyLevel.WARNING, result.safetyLevel)
        assertEquals(Parameter.CLOUD_COVER_HIGH, result.causeOfDanger?.value)
    }

    @Test
    fun `returns SAFE when all cloud coverages are zero`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 0.0,
            cloudCoverageMedium = 0.0,
            cloudCoverageHigh = 0.0
        )
        assertEquals(SafetyLevel.SAFE, result.safetyLevel)
        assertNull(result.causeOfDanger)
    }

    @Test
    fun `returns SAFE when cloud coverages are mixed but not extreme`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 20.0,
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudCoverageLow = 3.0,
            cloudCoverageMedium = 8.0,
            cloudCoverageHigh = 12.0
        )
        assertEquals(SafetyLevel.SAFE, result.safetyLevel)
        assertNull(result.causeOfDanger)
    }
}
