package no.uio.ifi.in2000.team_13.ignis.model.locationForecast

import kotlinx.datetime.Instant

data class DetailedFourHourForecast(
    val time: Instant,
    val temperature: Double,
    val humidity: Double,
    val windSpeed: Double,
    val windSpeedOfGust: Double,
    val participationAmount: Double,
    val statusSymbol: String,
)