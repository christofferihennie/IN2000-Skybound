import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NowForecastResponse(
    val geometry: _NowForecastGeometryResponse, val properties: _NowForecastPropertiesResponse
)

@Serializable
data class _NowForecastGeometryResponse(
    val coordinates: List<Double>
)

@Serializable
data class _NowForecastPropertiesResponse(
    val meta: _NowForecastMetaResponse, val timeseries: List<_NowForecastTimeseriesResponse>
)

@Serializable
data class _NowForecastMetaResponse(
    @SerialName("updated_at") val updatedAt: Instant, val units: _NowForecastUnitsResponse
)

@Serializable
data class _NowForecastUnitsResponse(
    @SerialName("air_temperature") val airTemperature: String,
    @SerialName("precipitation_amount") val precipitationAmount: String,
    @SerialName("relative_humidity") val relativeHumidity: String,
    @SerialName("wind_from_direction") val windFromDirection: String,
    @SerialName("wind_speed") val windSpeed: String,
    @SerialName("wind_speed_of_gust") val windSpeedOfGust: String
)

@Serializable
data class _NowForecastTimeseriesResponse(
    val time: Instant, val data: _NowForecastDataResponse
)

@Serializable
data class _NowForecastDataResponse(
    val instant: _NowForecastInstantResponse,
    @SerialName("next_1_hours") val next1Hours: _NowForecastNextHoursResponse? = null
)

@Serializable
data class _NowForecastInstantResponse(
    val details: _NowForecastInstantDetailsResponse
)

@Serializable
data class _NowForecastInstantDetailsResponse(
    @SerialName("air_temperature") val airTemperature: Double? = null,
    @SerialName("precipitation_rate") val precipitationRate: Double? = null,
    @SerialName("relative_humidity") val relativeHumidity: Double? = null,
    @SerialName("wind_from_direction") val windFromDirection: Double? = null,
    @SerialName("wind_speed") val windSpeed: Double? = null,
    @SerialName("wind_speed_of_gust") val windSpeedOfGust: Double? = null
)

@Serializable
data class _NowForecastNextHoursResponse(
    val summary: _NowForecastSummaryResponse, val details: _NowForecastNextHoursDetailsResponse
)

@Serializable
data class _NowForecastSummaryResponse(
    @SerialName("symbol_code") val symbolCode: String
)

@Serializable
data class _NowForecastNextHoursDetailsResponse(
    @SerialName("precipitation_amount") val precipitationAmount: Double
)
