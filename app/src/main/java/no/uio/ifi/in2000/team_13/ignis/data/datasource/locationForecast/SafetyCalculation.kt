package no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast

import androidx.compose.ui.util.fastRoundToInt
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.WeatherConditionsRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.WeatherConditions
import java.util.Locale
import javax.inject.Inject
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Service for calculating safety levels based on weather parameters and user-specified thresholds.
 * Provides methods to compute safety scores for various meteorological parameters and determine
 * an overall safety level for a launch.
 *
 * @property weatherConditionsRepository Repository for retrieving user-specified weather conditions.
 */
class SafetyCalculation @Inject constructor(
    private val weatherConditionsRepository: WeatherConditionsRepository
) {

    /**
     * Enum representing the different weather parameters considered in the safety calculation.
     */
    enum class Parameter {
        TEMPERATURE, WIND, WIND_GUST, HUMIDITY, PRECIPITATION, FOG, CLOUD_COVER_LOW, CLOUD_COVER_MEDIUM, CLOUD_COVER_HIGH, DEW_POINT
    }

    /**
     * Enum representing the safety level.
     */
    enum class SafetyLevel {
        SAFE, WARNING, DANGER
    }

    /**
     * Result of the safety calculation, including the overall value, safety level, and cause of danger if any.
     *
     * @property value The overall safety score.
     * @property safetyLevel The determined safety level.
     * @property causeOfDanger The parameter causing danger, if applicable.
     */
    data class SafetyResult(
        val value: Double, val safetyLevel: SafetyLevel, val causeOfDanger: CauseOfDanger? = null
    )

    /**
     * Describes the cause of danger in the safety calculation.
     *
     * @property value The parameter causing danger.
     * @property safetyScore The safety score of the parameter.
     * @property degreeOfDanger The degree of danger (1: low, 2: medium, 3: high).
     */
    data class CauseOfDanger(
        val value: Parameter, val safetyScore: Double, val degreeOfDanger: Int
    )

    /**
     * Calculates a safety score using a power function, where lower values are safer.
     *
     * @param value The measured value.
     * @param max The maximum acceptable value.
     * @param power The exponent for the power function.
     * @return The safety score (0-100).
     */
    internal fun powerScore(value: Number, max: Number, power: Int = 2): Double = when {
        value.toDouble() <= 0.0 -> 100.0
        value.toDouble() >= max.toDouble() -> 0.0
        else -> 100.0 * (1 - (value.toDouble() / max.toDouble()).pow(power.toDouble()))
    }

    /**
     * Calculates a safety score using a Gaussian function centered on the ideal value.
     *
     * @param value The measured value.
     * @param ideal The ideal value.
     * @param min The minimum acceptable value.
     * @param max The maximum acceptable value.
     * @param kInput The steepness parameter for the Gaussian.
     * @return The safety score (0-100).
     */
    internal fun gaussianScore(
        value: Number, ideal: Number, min: Number, max: Number, kInput: Double = 3.0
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

    /**
     * Calculates a safety score using exponential decay, where lower values safer.
     *
     * @param value The measured value.
     * @param k The decay constant.
     * @return The safety score (0-100).
     */
    internal fun exponentialDecayScore(value: Number, k: Double = 1.0): Double {
        if (value.toDouble() == 0.0) return 100.0
        if (value.toDouble() < 0.0) return 0.0

        return try {
            max(0.0, min(100.0, 100.0 * exp(-k * value.toDouble())))
        } catch (_: Exception) {
            0.0
        }
    }

    /**
     * Data class representing the score for a parameter, including weighting.
     *
     * @property safetyScore The calculated safety score.
     * @property measurement The measured value.
     * @property weight The weight of this parameter in the overall calculation.
     * @property weightedSafetyScore The weighted safety score.
     */
    data class Score(
        val safetyScore: Double,
        val measurement: Double,
        val weight: Double,
        val weightedSafetyScore: Double = safetyScore * weight,
    )

    /**
     * Calculates the overall safety level based on provided weather parameters and user-specified thresholds.
     *
     * @param temperature The measured temperature (°C).
     * @param humidity The measured relative humidity (%).
     * @param windSpeed The measured wind speed (m/s).
     * @param windSpeedOfGust The measured wind gust speed (m/s).
     * @param precipitationAmount The measured precipitation amount (mm).
     * @param fogFraction The measured fog fraction (%).
     * @param dewPoint The measured dew point temperature (°C).
     * @param cloudCoverageLow The measured low cloud coverage (%).
     * @param cloudCoverageMedium The measured medium cloud coverage (%).
     * @param cloudCoverageHigh The measured high cloud coverage (%).
     * @return [SafetyResult] containing the overall safety score, safety level, and cause of danger if any.
     */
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
            cloudCoverageLow, userSpecifiedWeatherConditions.maxCloudCoverageLowPercentage
        )

        val cloudCoverageMediumSafetyRating = powerScore(
            cloudCoverageMedium, userSpecifiedWeatherConditions.maxCloudCoverageMediumPercentage
        )

        val cloudCoverageHighSafetyRating = powerScore(
            cloudCoverageHigh, userSpecifiedWeatherConditions.maxCloudCoverageHighPercentage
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
            if (validScores.isNotEmpty()) validScores.sumOf { it.weightedSafetyScore } / validScores.sumOf { it.weight }
            else 0.0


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

        // Debugging log
        debugLog(allRatings, userSpecifiedWeatherConditions)
        println("Overall Safety Rating: $overallSafetyRating, Level: $safetyLevel, Cause: ${allRatings.filter { it.value.safetyScore <= 5.0 }}")

        // Evaluate all ratings to identify the worst parameter (if any is extremely low).
        val criticalParameters = mapOf(
            Parameter.TEMPERATURE to temperatureScore,
            Parameter.DEW_POINT to dewPointScore,
            Parameter.WIND to windScore,
            Parameter.WIND_GUST to windGustScore,
            Parameter.FOG to fogScore,
            Parameter.PRECIPITATION to precipitationScore
        )

        val nonCriticalParameters = mapOf(
            Parameter.HUMIDITY to humidityScore,
            Parameter.CLOUD_COVER_LOW to cloudCoverageLowScore,
            Parameter.CLOUD_COVER_MEDIUM to cloudCoverageMediumScore,
            Parameter.CLOUD_COVER_HIGH to cloudCoverageHighScore,
        )

        criticalParameters.forEach {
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

        nonCriticalParameters.forEach {
            if (it.value.safetyScore <= 10.0) {
                return SafetyResult(
                    value = overallSafetyRating,
                    safetyLevel = SafetyLevel.WARNING,
                    causeOfDanger = CauseOfDanger(
                        value = it.key, safetyScore = it.value.safetyScore, degreeOfDanger = 1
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

    /**
     * Debug logging function to print detailed information about the safety calculation.
     */
    private fun debugLog(allRatings: Map<Parameter, Score>, weatherConditions: WeatherConditions) {
        data class DebugInfo(
            val parameter: Score,
            val label: Map<String, String>,
            val conditions: Map<String, Number>
        )

        val parameters = allRatings.keys.map {
            val label = when (it) {
                Parameter.TEMPERATURE -> mapOf<String, String>("Temperature" to "°C")
                Parameter.WIND -> mapOf<String, String>("Wind Speed" to "m/s")
                Parameter.WIND_GUST -> mapOf<String, String>("Wind Gust Speed" to "m/s")
                Parameter.HUMIDITY -> mapOf<String, String>("Humidity" to "%")
                Parameter.PRECIPITATION -> mapOf<String, String>("Precipitation" to "mm")
                Parameter.FOG -> mapOf<String, String>("Fog" to "%")
                Parameter.CLOUD_COVER_LOW -> mapOf<String, String>("Cloud Cover Low" to "%")
                Parameter.CLOUD_COVER_MEDIUM -> mapOf<String, String>("Cloud Cover Medium" to "%")
                Parameter.CLOUD_COVER_HIGH -> mapOf<String, String>("Cloud Cover High" to "%")
                Parameter.DEW_POINT -> mapOf<String, String>("Dew Point" to "°C")
            }
            val conditions = when (it) {
                Parameter.TEMPERATURE -> mapOf<String, Number>(
                    "min" to weatherConditions.minGroundTemperature,
                    "ideal" to weatherConditions.idealGroundTemperature,
                    "max" to weatherConditions.maxGroundTemperature
                )

                Parameter.WIND -> mapOf<String, Number>(
                    "min" to 0, "ideal" to 0, "max" to weatherConditions.maxGroundWindSpeed
                )

                Parameter.WIND_GUST -> mapOf<String, Number>(
                    "min" to 0, "ideal" to 0, "max" to weatherConditions.maxAirWindSpeed
                )

                Parameter.HUMIDITY -> mapOf<String, Number>(
                    "min" to 0, "ideal" to 0, "max" to weatherConditions.maxRelativeHumidity
                )

                Parameter.PRECIPITATION -> mapOf<String, Number>(
                    "min" to 0, "ideal" to 0, "max" to weatherConditions.maxPrecipitation
                )

                Parameter.FOG -> mapOf<String, Number>(
                    "min" to 0, "ideal" to 0, "max" to weatherConditions.maxFogCoverage
                )

                Parameter.CLOUD_COVER_LOW -> mapOf<String, Number>(
                    "min" to 0,
                    "ideal" to 0,
                    "max" to weatherConditions.maxCloudCoverageLowPercentage
                )

                Parameter.CLOUD_COVER_MEDIUM -> mapOf<String, Number>(
                    "min" to 0,
                    "ideal" to 0,
                    "max" to weatherConditions.maxCloudCoverageMediumPercentage
                )

                Parameter.CLOUD_COVER_HIGH -> mapOf<String, Number>(
                    "min" to 0,
                    "ideal" to 0,
                    "max" to weatherConditions.maxCloudCoverageHighPercentage
                )

                Parameter.DEW_POINT -> mapOf<String, Number>(
                    "min" to weatherConditions.minDewPointTemperature,
                    "ideal" to 0,
                    "max" to weatherConditions.maxDewPointTemperature
                )
            }

            DebugInfo(
                parameter = allRatings[it]!!, label = label, conditions = conditions
            )
        }
        println("=== Safety Calculation Debug Info ===")
        println(
            String.format(
                "%-20s %-10s %-6s %-8s %-8s %-8s %-8s %-8s",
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
        parameters.forEach {
            println(
                String.Companion.format(
                    Locale.US,
                    "%-20s %-10.2f %-6s %-8.2f %-8.2f %-8.2f %-8.1f %-8.1f",
                    it.label.keys.firstOrNull(),
                    it.parameter.measurement.toDouble(),
                    it.label.values.firstOrNull(),
                    it.conditions["min"]?.toDouble(),
                    it.conditions["ideal"]?.toDouble(),
                    it.conditions["max"]?.toDouble(),
                    it.parameter.safetyScore,
                    it.parameter.weightedSafetyScore
                )
            )
        }
        println("---------------------------------------------------------------------------------------------")
    }
}