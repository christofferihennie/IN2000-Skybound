package no.uio.ifi.in2000.team_13.mvp.data.repository.locationForecast

import android.util.Log
import no.uio.ifi.in2000.team_13.mvp.data.datasource.locationForecast.LocationForecastDataSource
import no.uio.ifi.in2000.team_13.mvp.model.locationForecast.LocationForecastResponse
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
}






