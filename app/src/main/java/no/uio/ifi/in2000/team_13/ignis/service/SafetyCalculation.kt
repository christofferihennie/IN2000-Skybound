package no.uio.ifi.in2000.team_13.ignis.service

import androidx.compose.ui.util.fastRoundToInt
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.WeatherConditionsRepository
import javax.inject.Inject

class SafetyCalculation @Inject constructor(private val weatherConditionsRepository: WeatherConditionsRepository) {

    enum class Parameter {
        TEMPERATURE, WIND, WIND_GUST, HUMIDITY, PRECIPITATION, FOG, CLOUD_COVER, DEW_POINT
    }

    enum class SafetyLevel {
        SAFE, WARNING, DANGER
    }

    enum class LaunchMode {
        TEST,    // Stationary rocket (ignore wind)
        LAUNCH   // Real launch (care about wind)
    }


    data class SafetyResult(
        val value: Double, val safetyLevel: SafetyLevel, val causeOfDanger: CauseOfDanger?
    )

    data class CauseOfDanger(
        val value: Parameter,
        val safetyScore: Double,
        val degreeOfDanger: Int,
    )


    internal fun safetyScoreCalculation(v: Int, ideal: Int, min: Int, max: Int): Double {
        return when {
            v < min || v > max -> 0.0
            v == ideal -> 100.0
            v < ideal -> 100.0 * (v - min) / (ideal - min)
            else ->  // v > i
                100.0 * (max - v) / (max - ideal)
        }
    }

    internal fun safetyScoreCalculation(
        v: Double, ideal: Double, min: Double, max: Double
    ): Double {
        return when {
            v < min || v > max -> 0.0
            v == ideal -> 100.0
            v < ideal -> 100.0 * (v - min) / (ideal - min)
            else ->  // v > i
                100.0 * (max - v) / (max - ideal)
        }
    }


    suspend fun calculateSafetyLevel(
        temperature: Double,
        humidity: Double,
        windSpeed: Double,
        windSpeedOfGust: Double,
        precipitationAmount: Double,
        fogFraction: Double,
        dewPoint: Double,
        cloudFraction: Double,
        mode: LaunchMode = LaunchMode.TEST // DEFAULT value is test for now
    ): SafetyResult {
        // Get user specified weather conditions
        val userSpecifiedWeatherConditions = weatherConditionsRepository.getWeatherConditions()

        // Calculate temperature safety level
        val groundLevelTemperatureSafetyRating = safetyScoreCalculation(
            temperature.fastRoundToInt(),
            userSpecifiedWeatherConditions.idealGroundTemperature,
            userSpecifiedWeatherConditions.minGroundTemperature,
            userSpecifiedWeatherConditions.maxGroundTemperature
        )

        // Calculate ground level wind safety level
        val groundLevelWindSafetyRating = safetyScoreCalculation(
            windSpeed, 0.0, 0.0, userSpecifiedWeatherConditions.maxGroundWindSpeed.toDouble()
        )


        // Calculate ground level wind gust safety level
        val groundLevelWindGustSafetyRating = safetyScoreCalculation(
            windSpeedOfGust, 0.0, 0.0, userSpecifiedWeatherConditions.maxAirWindSpeed.toDouble()
        )


        // Calculate humidity safety level
        val humiditySafetyRating = safetyScoreCalculation(
            humidity, 0.0, 0.0, userSpecifiedWeatherConditions.maxRelativeHumidity.toDouble()
        )

        // Calculate dew point safety level
        val dewPointSafetyRating = safetyScoreCalculation(
            dewPoint,
            userSpecifiedWeatherConditions.maxDewPointTemperature.toDouble(),
            userSpecifiedWeatherConditions.minDewPointTemperature.toDouble(),
            userSpecifiedWeatherConditions.maxDewPointTemperature.toDouble()
        )


        // Calculate cloud coverage safety level
        val cloudCoverageSafetyRating = safetyScoreCalculation(
            cloudFraction, 0.0, 0.0, userSpecifiedWeatherConditions.maxSightPercentage.toDouble()
        )

        // Calculate fog safety level
        val fogSafetyRating = safetyScoreCalculation(
            fogFraction, 0.0, 0.0, userSpecifiedWeatherConditions.maxFogCoverage.toDouble()
        )

        // Calculate precipitation safety level
        val precipitationSafetyRating = safetyScoreCalculation(
            precipitationAmount,
            0.0,
            0.0,
            userSpecifiedWeatherConditions.maxPrecipitation.toDouble()
        )

        // Apply a weighting factor to the ratings
        // Weights
        val windWeight = if (mode == LaunchMode.LAUNCH) 0.8 else 0.0 // We will ignore wind if it's a test
        val windGustWeight = if (mode == LaunchMode.LAUNCH) 0.7 else 0.0 // We will ignore gust if it's a test
        val humidityWeight = 0.6
        val dewPointWeight = 0.6
        val temperatureWeight = 0.6
        val cloudCoverageWeight = if (mode == LaunchMode.LAUNCH) 0.2 else 0.0 // Ignoring fog if test

        val weightedTemperatureSafetyRating = groundLevelTemperatureSafetyRating * temperatureWeight
        val weightedDewPointSafetyRating = dewPointSafetyRating * dewPointWeight
        val weightedHumiditySafetyRating = humiditySafetyRating * humidityWeight
        val weightedWindSafetyRating = groundLevelWindSafetyRating * windWeight
        val weightedWindGustSafetyRating = groundLevelWindGustSafetyRating * windGustWeight
        val weightedCloudCoverageSafetyRating = cloudCoverageSafetyRating * cloudCoverageWeight

        val totalWeight = temperatureWeight + windWeight + humidityWeight + dewPointWeight + windGustWeight + cloudCoverageWeight
        val overallSafetyRating = if (totalWeight > 0) {
            (weightedTemperatureSafetyRating +
                    weightedHumiditySafetyRating +
                    weightedWindSafetyRating +
                    weightedWindGustSafetyRating +
                    weightedDewPointSafetyRating +
                    weightedCloudCoverageSafetyRating) / totalWeight
        } else 100.0 // default to fully safe if no weight (should not happen)

        // Check if there are any rain or fog
        if (precipitationSafetyRating < 95.0)
            return SafetyResult(
                value = overallSafetyRating,
                safetyLevel = SafetyLevel.DANGER,
                causeOfDanger = CauseOfDanger(
                    value = Parameter.PRECIPITATION,
                    safetyScore = precipitationSafetyRating,
                    degreeOfDanger = 3
                )
            )

        if (fogSafetyRating < 95.0)
            return SafetyResult(
                value = overallSafetyRating,
                safetyLevel = SafetyLevel.DANGER,
                causeOfDanger = CauseOfDanger(
                    value = Parameter.FOG,
                    safetyScore = fogSafetyRating,
                    degreeOfDanger = 3
                )
            )

        // Determine the color based on the overall safety rating
        val safetyLevel = when {
            overallSafetyRating >= 85.0 -> SafetyLevel.SAFE // Safe
            overallSafetyRating >= 40.0 -> SafetyLevel.WARNING // Caution
            else -> SafetyLevel.DANGER // Danger
        }

        // Dynamically build relevant parameters based on mode
        val allRatings = buildMap<Parameter, Double> {
            put(Parameter.TEMPERATURE, groundLevelTemperatureSafetyRating)
            put(Parameter.HUMIDITY, humiditySafetyRating)
            put(Parameter.DEW_POINT, dewPointSafetyRating)

            if (mode == LaunchMode.LAUNCH) {
                put(Parameter.WIND, groundLevelWindSafetyRating)
                put(Parameter.WIND_GUST, groundLevelWindGustSafetyRating)
                put(Parameter.CLOUD_COVER, cloudCoverageSafetyRating)
            }
        }

        // Critical danger threshold
        allRatings.forEach {
            if (it.value <= 5.0) {
                return SafetyResult(
                    value = overallSafetyRating,
                    safetyLevel = SafetyLevel.DANGER,
                    causeOfDanger = CauseOfDanger(it.key, it.value, 3)
                )
            }
        }

        return when {
            safetyLevel == SafetyLevel.SAFE ->
                SafetyResult(
                    value = overallSafetyRating,
                    safetyLevel = safetyLevel,
                    causeOfDanger = null
                )

            else -> {
                val lowestRating = allRatings.minBy { it.value }
                SafetyResult(
                    value = overallSafetyRating,
                    safetyLevel = safetyLevel,
                    causeOfDanger = CauseOfDanger(
                        value = lowestRating.key,
                        safetyScore = lowestRating.value,
                        degreeOfDanger = if (lowestRating.value < 10.0) 3 else if (lowestRating.value < 30.0) 2 else 1
                    )
                )
            }
        }
    }

}