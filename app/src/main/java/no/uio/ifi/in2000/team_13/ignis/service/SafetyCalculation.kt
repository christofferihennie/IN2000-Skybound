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
        cloudFraction: Double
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
        val windWeight = 0.8
        val windGustWeight = 0.7
        val humidityWeight = 0.6
        val dewPointWeight = 0.6
        val temperatureWeight = 0.6
        val cloudCoverageWeight = 0.2

        val weightedTemperatureSafetyRating = groundLevelTemperatureSafetyRating * temperatureWeight
        val weightedDewPointSafetyRating = dewPointSafetyRating * dewPointWeight
        val weightedHumiditySafetyRating = humiditySafetyRating * humidityWeight
        val weightedWindSafetyRating = groundLevelWindSafetyRating * windWeight
        val weightedWindGustSafetyRating = groundLevelWindGustSafetyRating * windGustWeight
        val weightedCloudCoverageSafetyRating = cloudCoverageSafetyRating * cloudCoverageWeight

        val overallSafetyRating =
            (weightedTemperatureSafetyRating +
                    weightedHumiditySafetyRating +
                    weightedWindSafetyRating +
                    weightedWindGustSafetyRating +
                    weightedDewPointSafetyRating +
                    weightedCloudCoverageSafetyRating
                    ) / (
                    temperatureWeight +
                            windWeight +
                            humidityWeight +
                            dewPointWeight +
                            windGustWeight +
                            cloudCoverageWeight
                    )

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

        // Determine the cause of danger based on the ratings
        val allRatings = mapOf<Parameter, Double>(
            Parameter.TEMPERATURE to groundLevelTemperatureSafetyRating,
            Parameter.WIND to groundLevelWindSafetyRating,
            Parameter.WIND_GUST to groundLevelWindGustSafetyRating,
            Parameter.HUMIDITY to humiditySafetyRating,
            Parameter.DEW_POINT to dewPointSafetyRating,
            Parameter.CLOUD_COVER to cloudCoverageSafetyRating
        )

        allRatings.forEach {
            if (it.value <= 5.0) {
                return SafetyResult(
                    value = overallSafetyRating,
                    safetyLevel = SafetyLevel.DANGER,
                    causeOfDanger = CauseOfDanger(
                        value = it.key,
                        safetyScore = it.value,
                        degreeOfDanger = 3
                    )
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