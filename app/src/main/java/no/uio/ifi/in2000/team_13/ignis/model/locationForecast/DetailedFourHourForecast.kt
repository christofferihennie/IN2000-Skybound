package no.uio.ifi.in2000.team_13.ignis.model.locationForecast

import kotlinx.datetime.Instant

data class DetailedFourHourForecast(
    val time: Instant,
    val temperature: Double,
    val humidity: Double,
    val windSpeed: Double,
    val windDirection: Double,
    val windSpeedOfGust: Double,
    val precipitationAmount: Double,
    val statusSymbol: String,
    val fogFraction: Double,
    val dewPoint: Double,
    val cloudFraction: Double
)