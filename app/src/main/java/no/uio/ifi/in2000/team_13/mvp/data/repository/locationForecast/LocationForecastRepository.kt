package no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast

import android.util.Log
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.LocationForecastDataSource
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LocationForecastResponse
import javax.inject.Inject

class LocationForecastRepository @Inject constructor(private val locationForecastDataSource: LocationForecastDataSource) {

    suspend fun getLocationForecast(lat: Double, lon: Double): LocationForecastResponse {
        return try {
            locationForecastDataSource.fetchNowForecast(lat, lon)
        } catch (e: Exception) {
            Log.e("LocationForecastRepository", "Error fetching location forecast: ${e.message}")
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
}






