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

class LocationForecastRepository @Inject constructor(private val locationForecastDataSource: LocationForecastDataSource) {

    suspend fun getLocationForecast(lat: Double, lon: Double): LocationForecastResponse {
        return try {
            locationForecastDataSource.fetchNowForecast(lat, lon)
        } catch (e: Exception) {
            Log.e("LocationForecastRepository", "Error fetching location forecast: ${e.message}")
            throw e
        }
    }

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

                }
                else {
                    averageWindStrength
                }
                val averageFogFraction: Double = sortedGroupData.mapNotNull {
                    it.data.instant.details.fogAreaFraction
                }.average()

                val averageDewPoint: Double = sortedGroupData.mapNotNull {
                    it.data.instant.details.dewPointTemperature
                }.average()

                val averageCloudFraction: Double = sortedGroupData.mapNotNull {
                    it.data.instant.details.cloudAreaFraction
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
                    precipitationAmount = avgPrecipitationAmount,
                    symbolCode = groupSymbolCode,
                    fogFraction = averageFogFraction,
                    dewPoint = averageDewPoint,
                    cloudFractionLow = averageCloudFraction,
                    cloudFractionMedium = averageCloudFraction,
                    cloudFractionHigh = averageCloudFraction

                )
            }
        } catch (e: Exception) {
            Log.e(
                "LocationForecastRepository", "Error fetching quick view forecast: ${e.message}"
            )
            throw e
        }
    }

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

                DetailedFourHourForecast(
                    time = it.time,
                    temperature = instantData.airTemperature ?: 0.0,
                    humidity = instantData.relativeHumidity ?: 0.0,
                    windSpeed = instantData.windSpeed ?: 0.0,
                    windSpeedOfGust = instantData.windSpeedOfGust ?: 0.0,
                    precipitationAmount = nextHourData?.precipitationAmount ?: 0.0,
                    statusSymbol = it.data.next1Hours?.summary?.symbolCode ?: "missing_symbol",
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






