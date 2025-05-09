package no.uio.ifi.in2000.team_13.ignis.model.locationForecast

import kotlinx.datetime.Instant

data class LaunchWindowForecast(
    val fromTime: Instant,
    val toTime: Instant,
    val temperature: Int,
    val precipitationAmount: Double,
    val windStrength: Int,
    val windGustStrength: Int,
    val windDirection: Double,
    val humidity: Int,
    val symbolCode: String,
    val fogFraction: Double,
    val dewPoint: Double,
    val cloudFractionLow: Double,
    val cloudFractionMedium: Double,
    val cloudFractionHigh: Double

)