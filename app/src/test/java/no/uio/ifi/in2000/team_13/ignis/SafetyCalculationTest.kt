package no.uio.ifi.in2000.team_13.ignis

import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.WeatherConditionsRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.WeatherConditions
import no.uio.ifi.in2000.team_13.ignis.service.SafetyCalculation
import no.uio.ifi.in2000.team_13.ignis.service.SafetyCalculation.Parameter
import no.uio.ifi.in2000.team_13.ignis.service.SafetyCalculation.SafetyLevel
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
        maxSightPercentage = 100,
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
            dewPoint = 15.0,
            cloudFraction = 0.0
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
            cloudFraction = 0.0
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
            cloudFraction = 0.0
        )

        println(result)
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertNotNull(result.causeOfDanger)
        assertEquals(Parameter.FOG, result.causeOfDanger?.value)
    }

    @Test
    fun `returns WARNING when temperature is suboptimal`() = runBlocking {
        val result = safetyCalculation.calculateSafetyLevel(
            temperature = 11.0, // closer to min, not ideal
            humidity = 0.0,
            windSpeed = 0.0,
            windSpeedOfGust = 0.0,
            precipitationAmount = 0.0,
            fogFraction = 0.0,
            dewPoint = 15.0,
            cloudFraction = 0.0
        )

        println(result)
        assertEquals(SafetyLevel.WARNING, result.safetyLevel)
        assertNotNull(result.causeOfDanger)
        assertEquals(Parameter.TEMPERATURE, result.causeOfDanger?.value)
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
            dewPoint = 15.0,
            cloudFraction = 0.0
        )

        println(result)
        assertEquals(SafetyLevel.DANGER, result.safetyLevel)
        assertNotNull(result.causeOfDanger)
        assertEquals(Parameter.WIND, result.causeOfDanger?.value)
    }
}
