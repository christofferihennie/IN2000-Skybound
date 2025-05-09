package no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast

import android.util.Log
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.LocationForecastDataSource
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedFourHourForecast
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LocationForecastResponse
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastInstantData
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastNextHoursDetails
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastNextHoursSummary
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastTimeseries
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.hours

/**
 * Repository for fetching and processing weather forecast data for a specific location.
 * Provides methods to retrieve detailed and summarized forecasts, grouped forecasts,
 * and specific weather parameters such as pressure.
 *
 * @property locationForecastDataSource Data source for fetching raw forecast data.
 */
class LocationForecastRepository @Inject constructor(
    private val locationForecastDataSource: LocationForecastDataSource
) {

    /**
     * Fetches the full location forecast for the given latitude and longitude.
     *
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return [LocationForecastResponse] containing the forecast data.
     * @throws Exception if fetching fails.
     */
    suspend fun getLocationForecast(lat: Double, lon: Double): LocationForecastResponse {
        return try {
            locationForecastDataSource.fetchNowForecast(lat, lon)
        } catch (e: Exception) {
            Log.e("LocationForecastRepository", "Error fetching location forecast: ${e.message}")
            throw e
        }
    }

    /**
     * Groups forecast data into 4-hour launch windows and calculates averages for each window.
     *
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return List of [LaunchWindowForecast] objects, each representing a 4-hour window.
     * @throws Exception if fetching or processing fails.
     */
    suspend fun getLaunchWindowsGroupedBy4Hours(
        lat: Double, lon: Double
    ): List<LaunchWindowForecast> {
        return try {
            Log.d("LocationForecastRepository", "Lat: $lat, Lon: $lon")
            val locationForecast: LocationForecastResponse = getLocationForecast(lat, lon)

            val sortedData: List<_LocationForecastTimeseries> =
                locationForecast.properties.timeseries.sortedBy { it.time }

            sortedData.groupBy { instant ->
                val time = instant.time
                val hour = time.toLocalDateTime(TimeZone.UTC).hour
                val blockStartHour = (hour / 4) * 4
                time.toLocalDateTime(TimeZone.UTC).date.atStartOfDayIn(TimeZone.UTC) + blockStartHour.hours
            }.map { (k, group) ->
                val sortedGroupData: List<_LocationForecastTimeseries> = group.sortedBy { it.time }

                val lastInstant = k.plus(4, DateTimeUnit.HOUR)

                // Window forecast data averages
                val averageTemperature: Int =
                    sortedGroupData.mapNotNull { it.data.instant.details.airTemperature }.average()
                        .roundToInt()
                val averageHumidity: Int =
                    sortedGroupData.mapNotNull { it.data.instant.details.relativeHumidity }
                        .average().roundToInt()
                val averageWindStrength: Int =
                    sortedGroupData.mapNotNull { it.data.instant.details.windSpeed }.average()
                        .roundToInt()
                var avgPrecipitationAmount: Double = sortedGroupData.mapNotNull {
                    it.data.next1Hours?.details?.precipitationAmount
                        ?: it.data.next6Hours?.details?.precipitationAmount
                        ?: it.data.next12Hours?.details?.precipitationAmount
                }.average()

                if (!avgPrecipitationAmount.isNaN()) avgPrecipitationAmount = 0.0

                val gustData: List<Double> =
                    sortedData.mapNotNull { it.data.instant.details.windSpeedOfGust }
                val averageGustStrength: Int = if (gustData.isNotEmpty()) {
                    gustData.average().roundToInt()
                } else {
                    averageWindStrength
                }
                val averageWindDirection: Double =
                    sortedGroupData.mapNotNull { it.data.instant.details.windFromDirection }
                        .average()

                val averageFogFraction: Double = sortedGroupData.mapNotNull {
                    it.data.instant.details.fogAreaFraction
                }.average()

                val averageDewPoint: Double = sortedGroupData.mapNotNull {
                    it.data.instant.details.dewPointTemperature
                }.average()

                val lowCloudAreaFraction: Double = sortedGroupData.mapNotNull {
                    it.data.instant.details.cloudAreaFractionLow
                }.average()

                val mediumCloudAreaFraction: Double = sortedGroupData.mapNotNull {
                    it.data.instant.details.cloudAreaFractionMedium
                }.average()

                val highCloudAreaFraction: Double = sortedGroupData.mapNotNull {
                    it.data.instant.details.cloudAreaFractionHigh
                }.average()

                val groupSymbolCode =
                    sortedGroupData.firstOrNull()?.data?.next6Hours?.summary?.symbolCode
                        ?: sortedData.firstOrNull()?.data?.next1Hours?.summary?.symbolCode
                        ?: "missing_symbol"

                LaunchWindowForecast(
                    fromTime = k,
                    toTime = lastInstant,
                    temperature = averageTemperature,
                    humidity = averageHumidity,
                    windStrength = averageWindStrength,
                    windGustStrength = averageGustStrength,
                    windDirection = averageWindDirection,
                    precipitationAmount = avgPrecipitationAmount,
                    symbolCode = groupSymbolCode,
                    fogFraction = averageFogFraction,
                    dewPoint = averageDewPoint,
                    cloudFractionLow = lowCloudAreaFraction,
                    cloudFractionMedium = mediumCloudAreaFraction,
                    cloudFractionHigh = highCloudAreaFraction

                )
            }
        } catch (e: Exception) {
            Log.e(
                "LocationForecastRepository", "Error fetching quick view forecast: ${e.message}"
            )
            throw e
        }
    }

    /**
     * Retrieves a quick view forecast for the given location, providing a summary for each time step.
     *
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return List of [QuickViewForecast] objects.
     * @throws Exception if fetching or processing fails.
     */
    suspend fun getQuickViewForecast(lat: Double, lon: Double): List<QuickViewForecast> {
        return try {
            Log.d("LocationForecastRepository", "Lat: $lat, Lon: $lon")
            val locationForecast: LocationForecastResponse = getLocationForecast(lat, lon)

            locationForecast.properties.timeseries.sortedBy { it.time }.map {
                Log.d("LocationForecastRepository", "Data: $it")
                val instantData: _LocationForecastInstantData = it.data.instant.details
                val nextHourData: _LocationForecastNextHoursDetails? =
                    it.data.next1Hours?.details ?: it.data.next6Hours?.details
                val nextHourSymbolCode: _LocationForecastNextHoursSummary? =
                    it.data.next1Hours?.summary ?: it.data.next6Hours?.summary

                QuickViewForecast(
                    dateTime = it.time,
                    temperature = instantData.airTemperature?.roundToInt() ?: 0,
                    precipitationAmount = nextHourData?.precipitationAmount ?: 0.0,
                    windStrength = instantData.windSpeed?.roundToInt() ?: 0,
                    humidity = instantData.relativeHumidity?.roundToInt() ?: 0,
                    symbolCode = nextHourSymbolCode?.symbolCode ?: "missing_symbol",
                    windDirection = instantData.windFromDirection ?: 0.0,
                    windGust = instantData.windSpeedOfGust ?: 0.0
                )
            }
        } catch (e: Exception) {
            Log.e(
                "LocationForecastRepository", "Error fetching quick view forecast: ${e.message}"
            )
            throw e
        }
    }

    /**
     * Retrieves the air pressure at sea level for a specific time and location.
     *
     * @param time The [Instant] for which to retrieve the pressure.
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return The air pressure at sea level in hPa, or 1013.25 if not available.
     * @throws Exception if fetching fails.
     */
    suspend fun getPressureAtSeaLevel(time: Instant, lat: Double, lon: Double): Double {
        return try {
            val locationForecast = getLocationForecast(lat, lon)
            val dataAtSelectedTime =
                locationForecast.properties.timeseries.firstOrNull { it.time == time }?.data?.instant?.details

            dataAtSelectedTime?.airPressureAtSeaLevel ?: 1013.25
        } catch (e: Exception) {
            Log.e(
                "LocationForecastRepository", "Error fetching pressure at sea level: ${e.message}"
            )
            throw e
        }
    }

    /**
     * Retrieves a detailed forecast for the next 4 hours starting from the specified time.
     *
     * @param time The [Instant] marking the start of the 4-hour window.
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return List of [DetailedFourHourForecast] objects for each hour in the window.
     * @throws Exception if fetching or processing fails.
     */
    suspend fun getDetailedLaunchWindowForecast(
        time: Instant, lat: Double, lon: Double
    ): List<DetailedFourHourForecast> {
        return try {
            val locationForecast = getLocationForecast(lat, lon)
            val nextHours = locationForecast.properties.timeseries.filter {
                it.time >= time && it.time < time.plus(
                    4, DateTimeUnit.HOUR
                )
            }.sortedBy { it.time }

            nextHours.map {
                val instantData: _LocationForecastInstantData = it.data.instant.details
                val nextHourData: _LocationForecastNextHoursDetails? =
                    it.data.next1Hours?.details ?: it.data.next6Hours?.details

                val symbolCode: String =
                    it.data.next6Hours?.summary?.symbolCode
                        ?: it.data.next1Hours?.summary?.symbolCode
                        ?: "missing_symbol"

                DetailedFourHourForecast(
                    time = it.time,
                    temperature = instantData.airTemperature ?: 0.0,
                    humidity = instantData.relativeHumidity ?: 0.0,
                    windSpeed = instantData.windSpeed ?: 0.0,
                    windSpeedOfGust = instantData.windSpeedOfGust ?: 0.0,
                    windDirection = instantData.windFromDirection ?: 0.0,
                    precipitationAmount = nextHourData?.precipitationAmount ?: 0.0,
                    statusSymbol = symbolCode,
                    fogFraction = instantData.fogAreaFraction ?: 0.0,
                    dewPoint = instantData.dewPointTemperature ?: 0.0,
                    cloudFraction = instantData.cloudAreaFraction ?: 0.0
                )
            }

        } catch (e: Exception) {
            Log.e(
                "LocationForecastRepository", "Error fetching next 4 hours forecast: ${e.message}"
            )
            throw e
        }
    }
}
