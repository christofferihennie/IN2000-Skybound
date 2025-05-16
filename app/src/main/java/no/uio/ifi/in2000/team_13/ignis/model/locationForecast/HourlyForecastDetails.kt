package no.uio.ifi.in2000.team_13.ignis.model.locationForecast

import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.SafetyCalculation.SafetyResult

data class DetailedForecast(
    val fromTime: Instant,
    val toTime: Instant,
    val safetyResult: SafetyResult,
    val isFavorite: Boolean,
    val details: List<HourlyForecastDetails>
)

data class HourlyForecastDetails(
    val time: Instant,
    val temperature: Double?,
    val humidity: Double?,
    val windSpeed: Double?,
    val windSpeedOfGust: Double?,
    val windDirection: Double?,
    val precipitationAmount: Double?,
    val statusSymbol: String,
    val fogFraction: Double?,
    val dewPoint: Double?,
    val cloudFraction: Double?
)