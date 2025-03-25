package no.uio.ifi.in2000.team_13.mvp.data.repository.nowForecast

import NowForecastResponse
import android.util.Log
import no.uio.ifi.in2000.team_13.mvp.data.datasource.groundForecast.NowForecastDataSource
import javax.inject.Inject

class NowForecastRepository @Inject constructor(private val nowForecastDataSource: NowForecastDataSource) {
    suspend fun getNowForecastAtLocation(lat: Double, lon: Double): NowForecastResponse {
        return try {
            nowForecastDataSource.fetchNowForecast(lat, lon)
        } catch (e: Exception) {
            Log.e("NowForecastRepository", "Error: $e")
            throw e
        }
    }
}