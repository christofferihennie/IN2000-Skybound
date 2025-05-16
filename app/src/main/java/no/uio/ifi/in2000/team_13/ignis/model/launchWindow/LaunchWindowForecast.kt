package no.uio.ifi.in2000.team_13.ignis.model.launchWindow

import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.SafetyCalculation.SafetyResult

data class LaunchWindowForecast(
    val fromTime: Instant,
    val toTime: Instant,
    val symbolCode: String,
    val safetyStatus: SafetyResult,
    val data: LaunchWindowForecastDetails
)

data class LaunchWindowForecastDetails(
    val temperature: Int,
    val precipitationAmount: Double,
    val windStrength: Int,
    val windGustStrength: Int,
    val windDirection: Double,
    val humidity: Int,
    val fogFraction: Double,
    val dewPoint: Double,
    val cloudFractionLow: Double,
    val cloudFractionMedium: Double,
    val cloudFractionHigh: Double
)