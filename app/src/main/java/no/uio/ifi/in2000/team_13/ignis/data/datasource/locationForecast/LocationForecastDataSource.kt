package no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LocationForecastResponse
import no.uio.ifi.in2000.team_13.ignis.data.utils.FetchError
import no.uio.ifi.in2000.team_13.ignis.data.utils.NoNetworkError
import java.net.ConnectException
import java.net.UnknownHostException
import javax.inject.Inject

/**
 * Data source for fetching weather forecast data from the MET Norway API.
 * Handles network requests to the location forecast API and processes responses.
 *
 * @property httpClient The HTTP client used for network requests.
 */
class LocationForecastDataSource @Inject constructor(
    private val httpClient: HttpClient
) {

    private val _baseURL = "https://api.met.no/weatherapi/locationforecast/2.0/complete"

    /**
     * Fetches the current weather forecast for a given latitude and longitude.
     *
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return [LocationForecastResponse] containing the weather forecast data.
     * @throws FetchError if the request fails or the response cannot be processed.
     */
    suspend fun fetchNowForecast(lat: Double, lon: Double): LocationForecastResponse {
        try {
            val request: HttpResponse = httpClient.get(_baseURL) {
                url {
                    parameters.append("lat", lat.toString())
                    parameters.append("lon", lon.toString())
                }
            }
            return request.body()
        } catch (e: UnknownHostException) {
            Log.w("LocationForecastDataSource", "No internet error: ${e.message}")
            throw NoNetworkError("Location Forecast", "No internet error: ${e.message}")
        } catch (e: ConnectException) {
            Log.w("LocationForecastDataSource", "No internet error: ${e.message}")
            throw NoNetworkError("Location Forecast", "No internet error: ${e.message}")
        } catch (e: ResponseException) {
            val statusCode = e.response.status.value
            Log.w("LocationForecastDataSource", "HTTP error: $statusCode, ${e.message}")
            throw FetchError("Now cast", statusCode, "Failed to fetch: ${e.message}")
        } catch (e: Exception) {
            Log.w("LocationForecastDataSource", "Unknown error: ${e.message}")
            throw FetchError("Now cast", -1, "Failed to fetch: ${e.message}")
        }
    }
}
