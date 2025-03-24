package no.uio.ifi.in2000.team_13.mvp.data.datasource.groundForecast

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import no.uio.ifi.in2000.team_13.mvp.helper.FetchError
import javax.inject.Inject

class NowForecastDataSource @Inject constructor(private val httpClient: HttpClient) {
    private val _baseURL = "https://api.met.no/weatherapi/nowcast/2.0/complete"

    suspend fun fetchNowForecast(lat: Float, lon: Float): Int {
        var statusCode: Int = 400

        try {
            val request: HttpResponse = httpClient.get(_baseURL) {
                url {
                    parameters.append("lat", (if (lat != 0f) lat else 59.933).toString())
                    parameters.append("lon", (if (lon != 0f) lon else 10.7166).toString())
                }
            }

            statusCode = request.status.value
            val response: String = request.body()

            println("${NowForecastDataSource::class}, $response")

            return request.status.value
        } catch (exception: Exception) {
            println("${NowForecastDataSource::class}, Error fetching nowcast: ${exception.message}")

            throw FetchError("Nowcast", statusCode, "Failed to fetch: ${exception.message}")
        }
    }
}