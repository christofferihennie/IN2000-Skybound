package no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LocationForecastResponse
import no.uio.ifi.in2000.team_13.ignis.utils.FetchError
import javax.inject.Inject

class LocationForecastDataSource @Inject constructor(private val httpClient: HttpClient) {
    private val _baseURL = "https://api.met.no/weatherapi/locationforecast/2.0/complete"

    suspend fun fetchNowForecast(lat: Double, lon: Double): LocationForecastResponse {
        var statusCode: Int = 400

        return try {
            val request: HttpResponse = httpClient.get(_baseURL) {
                url {
                    parameters.append("lat", lat.toString())
                    parameters.append("lon", lon.toString())
                }
            }

            statusCode = request.status.value
            val response: LocationForecastResponse = request.body()

            Log.d("NowForecastDataSource", "Response: $response")

            response
        } catch (exception: Exception) {
            Log.e(
                "${LocationForecastDataSource::class.simpleName}",
                "Error fetching now cast: ${exception.message}"
            )

            throw FetchError("Now cast", statusCode, "Failed to fetch: ${exception.message}")
        }
    }
}
