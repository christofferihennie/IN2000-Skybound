package no.uio.ifi.in2000.team_13.ignis.model.locationForecast

import kotlinx.datetime.Instant

data class QuickViewForecast(
    val dateTime: Instant,
    val temperature: Int,
    val precipitationAmount: Double,
    val windStrength: Int,
    val humidity: Int,
    val symbolCode: String,
    val windDirection: Double,
    val windGust: Double,
)

