package no.uio.ifi.in2000.team_13.ignis.service

import androidx.compose.ui.util.fastRoundToInt
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.WeatherConditionsRepository
import javax.inject.Inject
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class SafetyCalculation @Inject constructor(
    private val weatherConditionsRepository: WeatherConditionsRepository
) {

    enum class Parameter {
        TEMPERATURE, WIND, WIND_GUST, HUMIDITY, PRECIPITATION, FOG, CLOUD_COVER_LOW, CLOUD_COVER_MEDIUM, CLOUD_COVER_HIGH, DEW_POINT
    }

    enum class SafetyLevel {
        SAFE, WARNING, DANGER
    }

    data class SafetyResult(
        val value: Double, val safetyLevel: SafetyLevel, val causeOfDanger: CauseOfDanger?
    )

    data class CauseOfDanger(
        val value: Parameter, val safetyScore: Double, val degreeOfDanger: Int
    )

    internal fun powerScore(value: Number, max: Number, power: Int = 2): Double = when {
        value.toDouble() <= 0.0 -> 100.0
        value.toDouble() >= max.toDouble() -> 0.0
        else -> 100.0 * (1 - (value.toDouble() / max.toDouble()).pow(power.toDouble()))
    }

    internal fun gaussianScore(
        value: Number,
        ideal: Number,
        min: Number,
        max: Number,
        kInput: Double = 3.0
    ): Double {
        val currentValue = value.toDouble()
        val idealValue = ideal.toDouble()
        val minValue = min.toDouble()
        val maxValue = max.toDouble()

        if (currentValue == idealValue) return 100.0
        if (currentValue <= minValue || currentValue >= maxValue) return 0.0

        val deltaT = currentValue - idealValue
        val lowRange = idealValue - minValue
        val highRange = maxValue - idealValue

        val validatedK = if (kInput <= 0.0) 4.0 else kInput

        return try {
            val squaredNormalizedDeviation: Double
            if (deltaT < 0) { // Below ideal
                if (lowRange <= 0) return 0.0
                squaredNormalizedDeviation = (deltaT / lowRange).pow(2)
            } else { // Above ideal
                if (highRange <= 0) return 0.0
                squaredNormalizedDeviation = (deltaT / highRange).pow(2)
            }

            val score = 100.0 * exp(-validatedK * squaredNormalizedDeviation)

            score.coerceIn(0.0, 100.0)
        } catch (_: Exception) {
            0.0
        }
    }

    internal fun exponentialDecayScore(value: Number, k: Double = 1.0): Double {
        if (value.toDouble() == 0.0) return 100.0
        if (value.toDouble() < 0.0) return 0.0

        return try {
            max(0.0, min(100.0, 100.0 * exp(-k * value.toDouble())))
        } catch (_: Exception) {
            0.0
        }
    }

    data class Score(
        val safetyScore: Double,
        val measurement: Double,
        val weight: Double,
        val weightedSafetyScore: Double = safetyScore * weight,
    )

    suspend fun calculateSafetyLevel(
        temperature: Double,
        humidity: Double,
        windSpeed: Double,
        windSpeedOfGust: Double,
        precipitationAmount: Double,
        fogFraction: Double,
        dewPoint: Double,
        cloudCoverageLow: Double,
        cloudCoverageMedium: Double,
        cloudCoverageHigh: Double
    ): SafetyResult {
        // Get user specified weather conditions
        val userSpecifiedWeatherConditions = weatherConditionsRepository.getWeatherConditions()

        // Calculate temperature safety level
        val groundLevelTemperatureSafetyRating = gaussianScore(
            temperature.fastRoundToInt(),
            userSpecifiedWeatherConditions.idealGroundTemperature,
            userSpecifiedWeatherConditions.minGroundTemperature,
            userSpecifiedWeatherConditions.maxGroundTemperature,
        )

        // Calculate ground level wind safety level
        val groundLevelWindSafetyRating = powerScore(
            windSpeed, userSpecifiedWeatherConditions.maxGroundWindSpeed
        )

        // Calculate ground level wind gust safety level
        val groundLevelWindGustSafetyRating = powerScore(
            windSpeedOfGust, userSpecifiedWeatherConditions.maxAirWindSpeed
        )

        // Calculate humidity safety level (lower humidity is better)
        val humiditySafetyRating = powerScore(
            humidity, userSpecifiedWeatherConditions.maxRelativeHumidity
        )

        val dewPointSafetyRating = gaussianScore(
            dewPoint.fastRoundToInt(),
            0,
            userSpecifiedWeatherConditions.minDewPointTemperature,
            userSpecifiedWeatherConditions.maxDewPointTemperature
        )

        // Calculate cloud coverage safety level
        val cloudCoverageLowSafetyRating = powerScore(
            cloudCoverageLow,
            userSpecifiedWeatherConditions.maxCloudCoverageLowPercentage
        )
        val cloudCoverageMediumSafetyRating = powerScore(
            cloudCoverageMedium,
            userSpecifiedWeatherConditions.maxCloudCoverageMediumPercentage
        )
        val cloudCoverageHighSafetyRating = powerScore(
            cloudCoverageHigh,
            userSpecifiedWeatherConditions.maxCloudCoverageHighPercentage
        )

        // Calculate fog safety level
        val fogSafetyRating = powerScore(
            fogFraction, userSpecifiedWeatherConditions.maxFogCoverage
        )

        // Calculate precipitation safety level
        val precipitationSafetyRating = exponentialDecayScore(precipitationAmount)

        // Calculated complete scores
        val temperatureScore = Score(
            safetyScore = groundLevelTemperatureSafetyRating,
            measurement = temperature,
            weight = 0.6
        )
        val humidityScore = Score(
            safetyScore = humiditySafetyRating, measurement = humidity, weight = 0.6
        )
        val windScore = Score(
            safetyScore = groundLevelWindSafetyRating, measurement = windSpeed, weight = 0.8
        )
        val windGustScore = Score(
            safetyScore = groundLevelWindGustSafetyRating,
            measurement = windSpeedOfGust,
            weight = 0.7
        )
        val dewPointScore = Score(
            safetyScore = dewPointSafetyRating, measurement = dewPoint, weight = 0.6
        )
        val cloudCoverageLowScore = Score(
            safetyScore = cloudCoverageLowSafetyRating, measurement = cloudCoverageLow, weight = 0.2
        )
        val cloudCoverageMediumScore = Score(
            safetyScore = cloudCoverageMediumSafetyRating,
            measurement = cloudCoverageMedium,
            weight = 0.17
        )
        val cloudCoverageHighScore = Score(
            safetyScore = cloudCoverageHighSafetyRating,
            measurement = cloudCoverageHigh,
            weight = 0.15
        )

        val fogScore = Score(
            safetyScore = fogSafetyRating, measurement = fogFraction, weight = 1.0
        )
        val precipitationScore = Score(
            safetyScore = precipitationSafetyRating, measurement = precipitationAmount, weight = 1.0
        )

        val allRatings = mapOf(
            Parameter.TEMPERATURE to temperatureScore,
            Parameter.WIND to windScore,
            Parameter.WIND_GUST to windGustScore,
            Parameter.HUMIDITY to humidityScore,
            Parameter.DEW_POINT to dewPointScore,
            Parameter.CLOUD_COVER_LOW to cloudCoverageLowScore,
            Parameter.CLOUD_COVER_MEDIUM to cloudCoverageMediumScore,
            Parameter.CLOUD_COVER_HIGH to cloudCoverageHighScore,
            Parameter.FOG to fogScore,
            Parameter.PRECIPITATION to precipitationScore
        )

        val validScores = allRatings.values.filter { !it.safetyScore.isNaN() && !it.weight.isNaN() }
        val overallSafetyRating =
            if (validScores.isNotEmpty())
                validScores.sumOf { it.weightedSafetyScore } / validScores.sumOf { it.weight }
            else
                0.0

        // Print debug info as a table with aligned columns
        println("=== Safety Calculation Debug Info ===")
        println(
            String.format(
                "%-16s %-10s %-6s %-8s %-8s %-8s %-8s %-8s",
                "Parameter",
                "Value",
                "Unit",
                "Min",
                "Ideal",
                "Max",
                "Safety",
                "Weighted"
            )
        )
        println("---------------------------------------------------------------------------------------------")
        println(
            String.format(
                "%-16s %-10.2f %-6s %-8d %-8d %-8d %-8.1f %-8.1f",
                "Temperature",
                temperature,
                "°C",
                userSpecifiedWeatherConditions.minGroundTemperature,
                userSpecifiedWeatherConditions.idealGroundTemperature,
                userSpecifiedWeatherConditions.maxGroundTemperature,
                groundLevelTemperatureSafetyRating,
                temperatureScore.weightedSafetyScore
            )
        )
        println(
            String.format(
                "%-16s %-10.2f %-6s %-8.1f %-8.1f %-8.1f %-8.1f %-8.1f",
                "Wind Speed",
                windSpeed,
                "m/s",
                0.0,
                0.0,
                userSpecifiedWeatherConditions.maxGroundWindSpeed.toDouble(),
                groundLevelWindSafetyRating,
                windScore.weightedSafetyScore
            )
        )
        println(
            String.format(
                "%-16s %-10.2f %-6s %-8.1f %-8.1f %-8.1f %-8.1f %-8.1f",
                "Wind Gust",
                windSpeedOfGust,
                "m/s",
                0.0,
                0.0,
                userSpecifiedWeatherConditions.maxAirWindSpeed.toDouble(),
                groundLevelWindGustSafetyRating,
                windGustScore.weightedSafetyScore
            )
        )
        println(
            String.format(
                "%-16s %-10.2f %-6s %-8.1f %-8.1f %-8.1f %-8.1f %-8.1f",
                "Humidity",
                humidity,
                "%",
                0.0,
                0.0,
                userSpecifiedWeatherConditions.maxRelativeHumidity.toDouble(),
                humiditySafetyRating,
                humidityScore.weightedSafetyScore
            )
        )
        println(
            String.format(
                "%-16s %-10.2f %-6s %-8.1f %-8s %-8.1f %-8.1f %-8.1f",
                "Dew Point",
                dewPoint,
                "°C",
                userSpecifiedWeatherConditions.minDewPointTemperature.toDouble(),
                "0",
                userSpecifiedWeatherConditions.maxDewPointTemperature.toDouble(),
                dewPointSafetyRating,
                dewPointScore.weightedSafetyScore
            )
        )
        println(
            String.format(
                "%-16s %-10.2f %-6s %-8.1f %-8.1f %-8.1f %-8.1f %-8.1f",
                "Cloud Cover Low",
                cloudCoverageLow,
                "%",
                0.0,
                0.0,
                userSpecifiedWeatherConditions.maxCloudCoverageLowPercentage.toDouble(),
                cloudCoverageLowSafetyRating,
                cloudCoverageLowScore.weightedSafetyScore
            )
        )
        println(
            String.format(
                "%-16s %-10.2f %-6s %-8.1f %-8.1f %-8.1f %-8.1f %-8.1f",
                "Cloud Cover Medium",
                cloudCoverageMedium,
                "%",
                0.0,
                0.0,
                userSpecifiedWeatherConditions.maxCloudCoverageMediumPercentage.toDouble(),
                cloudCoverageMediumSafetyRating,
                cloudCoverageMediumScore.weightedSafetyScore
            )
        )
        println(
            String.format(
                "%-16s %-10.2f %-6s %-8.1f %-8.1f %-8.1f %-8.1f %-8.1f",
                "Cloud Cover High",
                cloudCoverageHigh,
                "%",
                0.0,
                0.0,
                userSpecifiedWeatherConditions.maxCloudCoverageHighPercentage.toDouble(),
                cloudCoverageHighSafetyRating,
                cloudCoverageHighScore.weightedSafetyScore
            )
        )
        println(
            String.format(
                "%-16s %-10.2f %-6s %-8.1f %-8.1f %-8.1f %-8.1f %-8s",
                "Fog Fraction",
                fogFraction,
                "%",
                0.0,
                0.0,
                userSpecifiedWeatherConditions.maxFogCoverage.toDouble(),
                fogSafetyRating,
                "-"
            )
        )
        println(
            String.format(
                "%-16s %-10.2f %-6s %-8.1f %-8.1f %-8.1f %-8.1f %-8s",
                "Precipitation",
                precipitationAmount,
                "mm",
                0.0,
                0.0,
                userSpecifiedWeatherConditions.maxPrecipitation.toDouble(),
                precipitationSafetyRating,
                "-"
            )
        )
        println("---------------------------------------------------------------------------------------------")

        // Hard checks: if precipitation or fog conditions are not near ideal, return danger.
        if (precipitationScore.safetyScore < 90.0) return SafetyResult(
            value = overallSafetyRating,
            safetyLevel = SafetyLevel.DANGER,
            causeOfDanger = CauseOfDanger(
                value = Parameter.PRECIPITATION,
                safetyScore = precipitationScore.safetyScore,
                degreeOfDanger = 3
            )
        )

        if (fogScore.safetyScore < 90.0) return SafetyResult(
            value = overallSafetyRating,
            safetyLevel = SafetyLevel.DANGER,
            causeOfDanger = CauseOfDanger(
                value = Parameter.FOG, safetyScore = fogScore.safetyScore, degreeOfDanger = 3
            )
        )

        // Determine the overall safety level based on the weighted score.
        val safetyLevel = when {
            overallSafetyRating >= 85.0 -> SafetyLevel.SAFE
            overallSafetyRating >= 40.0 -> SafetyLevel.WARNING
            else -> SafetyLevel.DANGER
        }

        // Evaluate all ratings to identify the worst parameter (if any is extremely low).

        println("Overall Safety Rating: $overallSafetyRating, Level: $safetyLevel, Cause: ${allRatings.filter { it.value.safetyScore <= 5.0 }}")

        allRatings.forEach {
            if (it.value.safetyScore <= 5.0) {
                return SafetyResult(
                    value = overallSafetyRating,
                    safetyLevel = SafetyLevel.DANGER,
                    causeOfDanger = CauseOfDanger(
                        value = it.key, safetyScore = it.value.safetyScore, degreeOfDanger = 3
                    )
                )
            }
        }


        return if (safetyLevel == SafetyLevel.SAFE) {
            SafetyResult(
                value = overallSafetyRating, safetyLevel = safetyLevel, causeOfDanger = null
            )
        } else {
            val lowestRating = allRatings.minByOrNull { it.value.safetyScore }!!
            SafetyResult(
                value = overallSafetyRating,
                safetyLevel = safetyLevel,
                causeOfDanger = CauseOfDanger(
                    value = lowestRating.key,
                    safetyScore = lowestRating.value.safetyScore,
                    degreeOfDanger = when {
                        lowestRating.value.safetyScore < 10.0 -> 3
                        lowestRating.value.safetyScore < 30.0 -> 2
                        else -> 1
                    }
                )
            )
        }
    }
}
