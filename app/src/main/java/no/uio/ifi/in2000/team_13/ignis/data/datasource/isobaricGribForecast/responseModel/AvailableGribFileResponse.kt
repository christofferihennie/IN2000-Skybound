package no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.responseModel

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class AvailableGribFileResponse(
    val updated: Instant,
    val uri: String,
    val params: AvailableGribFileResponseParams,
    val endpoint: String
)

@Serializable
data class AvailableGribFileResponseParams(
    val area: String,
    val time: Instant
)
