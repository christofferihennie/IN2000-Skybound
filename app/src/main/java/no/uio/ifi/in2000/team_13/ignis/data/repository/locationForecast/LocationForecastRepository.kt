package no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast

import android.util.Log
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.plus
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.LocationForecastDataSource
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedFourHourForecast
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LocationForecastResponse
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastInstantData
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastNextHoursDetails
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastNextHoursSummary
import javax.inject.Inject
import kotlin.math.roundToInt

class LocationForecastRepository @Inject constructor(private val locationForecastDataSource: LocationForecastDataSource) {

    suspend fun getLocationForecast(lat: Double, lon: Double): LocationForecastResponse {
        return try {
            locationForecastDataSource.fetchNowForecast(lat, lon)
        } catch (e: Exception) {
            Log.e("LocationForecastRepository", "Error fetching location forecast: ${e.message}")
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
                    symbolCode = nextHourSymbolCode?.symbolCode ?: "clearsky_day",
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

    suspend fun getNext4Hours(
        time: Instant,
        lat: Double,
        lon: Double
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
                    participationAmount = nextHourData?.precipitationAmount ?: 0.0,
                    statusSymbol = it.data.next1Hours?.summary?.symbolCode ?: "clearsky_day"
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






