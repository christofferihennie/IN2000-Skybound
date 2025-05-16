package no.uio.ifi.in2000.team_13.ignis.model.locationForecast

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LocationForecastResponse(
    val geometry: _LocationForecastGeometry,
    val properties: _LocationForecastProperties
)

@Serializable
data class _LocationForecastGeometry(
    val coordinates: List<Double>
)

@Serializable
data class _LocationForecastProperties(
    val meta: _LocationForecastMeta,
    val timeseries: List<_LocationForecastTimeseries>
)

@Serializable
data class _LocationForecastMeta(
    val units: _LocationForecastUnits,
    @SerialName("updated_at") val updatedAt: Instant
)

@Serializable
data class _LocationForecastTimeseries(
    val time: Instant,
    val data: _LocationForecastData
)

@Serializable
data class _LocationForecastUnits(
    @SerialName("air_pressure_at_sea_level") val airPressureAtSeaLevel: String? = null,
    @SerialName("air_temperature") val airTemperature: String? = null,
    @SerialName("air_temperature_max") val airTemperatureMax: String? = null,
    @SerialName("air_temperature_min") val airTemperatureMin: String? = null,
    @SerialName("cloud_area_fraction") val cloudAreaFraction: String? = null,
    @SerialName("cloud_area_fraction_high") val cloudAreaFractionHigh: String? = null,
    @SerialName("cloud_area_fraction_low") val cloudAreaFractionLow: String? = null,
    @SerialName("cloud_area_fraction_medium") val cloudAreaFractionMedium: String? = null,
    @SerialName("dew_point_temperature") val dewPointTemperature: String? = null,
    @SerialName("fog_area_fraction") val fogAreaFraction: String? = null,
    @SerialName("precipitation_amount") val precipitationAmount: String? = null,
    @SerialName("precipitation_amount_max") val precipitationAmountMax: String? = null,
    @SerialName("precipitation_amount_min") val precipitationAmountMin: String? = null,
    @SerialName("probability_of_precipitation") val probabilityOfPrecipitation: String? = null,
    @SerialName("probability_of_thunder") val probabilityOfThunder: String? = null,
    @SerialName("relative_humidity") val relativeHumidity: String? = null,
    @SerialName("ultraviolet_index_clear_sky_max") val ultravioletIndexClearSkyMax: String? = null,
    @SerialName("wind_from_direction") val windFromDirection: String? = null,
    @SerialName("wind_speed") val windSpeed: String? = null,
    @SerialName("wind_speed_of_gust") val windSpeedOfGust: String? = null
)

@Serializable
data class _LocationForecastData(
    val instant: _LocationForecastInstant,
    @SerialName("next_1_hours") val next1Hours: _LocationForecastNextHours? = null,
    @SerialName("next_6_hours") val next6Hours: _LocationForecastNextHours? = null,
    @SerialName("next_12_hours") val next12Hours: _LocationForecastNextHours? = null
)

@Serializable
data class _LocationForecastInstant(
    val details: _LocationForecastInstantData
)

@Serializable
data class _LocationForecastInstantData(
    @SerialName("air_pressure_at_sea_level") val airPressureAtSeaLevel: Double? = null,
    @SerialName("air_temperature") val airTemperature: Double? = null,
    @SerialName("cloud_area_fraction") val cloudAreaFraction: Double? = null,
    @SerialName("cloud_area_fraction_high") val cloudAreaFractionHigh: Double? = null,
    @SerialName("cloud_area_fraction_low") val cloudAreaFractionLow: Double? = null,
    @SerialName("cloud_area_fraction_medium") val cloudAreaFractionMedium: Double? = null,
    @SerialName("dew_point_temperature") val dewPointTemperature: Double? = null,
    @SerialName("fog_area_fraction") val fogAreaFraction: Double? = null,
    @SerialName("relative_humidity") val relativeHumidity: Double? = null,
    @SerialName("wind_from_direction") val windFromDirection: Double? = null,
    @SerialName("wind_speed") val windSpeed: Double? = null,
    @SerialName("wind_speed_of_gust") val windSpeedOfGust: Double? = null
)

@Serializable
data class _LocationForecastNextHours(
    val summary: _LocationForecastNextHoursSummary,
    val details: _LocationForecastNextHoursDetails
)

@Serializable
data class _LocationForecastNextHoursSummary(
    @SerialName("symbol_code") val symbolCode: String? = null
)

@Serializable
data class _LocationForecastNextHoursDetails(
    @SerialName("air_temperature_max") val airTemperatureMax: Double? = null,
    @SerialName("air_temperature_min") val airTemperatureMin: Double? = null,
    @SerialName("precipitation_amount") val precipitationAmount: Double? = null,
    @SerialName("precipitation_amount_max") val precipitationAmountMax: Double? = null,
    @SerialName("precipitation_amount_min") val precipitationAmountMin: Double? = null,
    @SerialName("probability_of_precipitation") val probabilityOfPrecipitation: Double? = null,
    @SerialName("probability_of_thunder") val probabilityOfThunder: Double? = null,
    @SerialName("ultraviolet_index_clear_sky_max") val ultravioletIndexClearSkyMax: Double? = null
)