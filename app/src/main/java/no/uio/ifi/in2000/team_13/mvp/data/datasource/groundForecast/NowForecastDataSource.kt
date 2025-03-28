package no.uio.ifi.in2000.team_13.ignis.data.datasource.groundForecast

import NowForecastResponse
import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import no.uio.ifi.in2000.team_13.ignis.utils.FetchError
import javax.inject.Inject

class NowForecastDataSource @Inject constructor(private val httpClient: HttpClient) {
    private val _baseURL = "https://api.met.no/weatherapi/nowcast/2.0/complete"

    suspend fun fetchNowForecast(lat: Double, lon: Double): NowForecastResponse {
        var statusCode: Int = 400

        return try {
            val response: HttpResponse = httpClient.get(_baseURL) {
                url {
                    parameters.append("lat", lat.toString())
                    parameters.append("lon", lon.toString())
                }
            }

            statusCode = response.status.value
            val parsedResponse: NowForecastResponse = response.body()

            Log.d("NowForecastDataSource", "Response: $parsedResponse")
            Log.d("NowForecastDataSource", "Headers: ${response.headers}")

            parsedResponse
        } catch (exception: Exception) {
            Log.e(
                "${NowForecastDataSource::class.simpleName}",
                "Error fetching now cast: ${exception.message}"
            )

            throw FetchError("Now cast", statusCode, "Failed to fetch: ${exception.message}")
        }
    }
}