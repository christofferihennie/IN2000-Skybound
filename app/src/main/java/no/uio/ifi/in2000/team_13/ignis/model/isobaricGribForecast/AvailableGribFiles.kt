package no.uio.ifi.in2000.team_13.ignis.model.isobaricGribForecast

import kotlinx.datetime.Instant

data class AvailableGribFiles(
    val updated: Instant,
    val timeStart: Instant,
    val uri: String,
    val timeEnd: Instant,
    val symbolCode: String
)
