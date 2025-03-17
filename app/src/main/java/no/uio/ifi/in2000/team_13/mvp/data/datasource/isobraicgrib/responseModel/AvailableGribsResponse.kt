package no.uio.ifi.in2000.team_13.mvp.data.datasource.isobraicgrib.responseModel

import kotlinx.serialization.Serializable

@Serializable
data class AvailableGribsResponse(
    val updated: String,
    val uri: String
)
