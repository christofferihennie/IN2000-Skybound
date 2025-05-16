package no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.HttpResponse
import no.uio.ifi.in2000.team_13.ignis.model.isobaricGribForecast.AvailableGribFileResponse
import no.uio.ifi.in2000.team_13.ignis.service.GribFilesStorage
import no.uio.ifi.in2000.team_13.ignis.data.utils.FetchError
import no.uio.ifi.in2000.team_13.ignis.data.utils.NoNetworkError
import java.io.File
import java.io.InputStream
import java.net.ConnectException
import java.net.UnknownHostException
import javax.inject.Inject

/**
 * Data source for fetching isobaric GRIB forecast data from the MET API.
 * Provides functionality to retrieve available GRIB files and download specific GRIB file data.
 *
 * @property httpClient The HTTP client used for making API requests
 * @property storage The storage service for handling temporary GRIB files
 */
class IsobaricGribForecastDataSource @Inject constructor(
    private val httpClient: HttpClient, private val storage: GribFilesStorage,
) {
    private var _url: String =
        "https://api.met.no/weatherapi/isobaricgrib/1.0/available.json?type=grib2&area=southern_norway"

    /**
     * Fetches a list of available GRIB files from the MET API.
     *
     * @return A list of AvailableGribFileResponse objects containing metadata about available GRIB files
     * @throws FetchError If the API request fails with details about the failure
     */
    suspend fun fetchAvailableGribFiles(): List<AvailableGribFileResponse> {
        return try {
            val response: HttpResponse = httpClient.get(_url)

            val parsedResponse: List<AvailableGribFileResponse> = response.body()
            Log.d("IsobaricGribForecastDataSource", "Response: $parsedResponse")

            parsedResponse
        } catch (e: UnknownHostException) {
            Log.w("LocationForecastDataSource", "No internet error: ${e.message}")
            throw NoNetworkError("Available IsobaricGrib", "No internet error: ${e.message}")
        } catch (e: ConnectException) {
            Log.w("LocationForecastDataSource", "No internet error: ${e.message}")
            throw NoNetworkError("Available IsobaricGrib", "No internet error: ${e.message}")
        } catch (e: ResponseException) {
            val statusCode = e.response.status.value
            Log.w("IsobaricGribForecastDataSource", "HTTP error: $statusCode, ${e.message}")
            throw FetchError(
                "IsobaricGribForecastDataSource", statusCode, "Failed to fetch: ${e.message}"
            )
        } catch (e: Exception) {
            Log.w("IsobaricGribForecastDataSource", "Unknown error: ${e.message}")
            throw FetchError(
                "IsobaricGribForecastDataSource", -1, "Failed to fetch: ${e.message}"
            )
        }
    }

    /**
     * Downloads a specific GRIB file based on the provided metadata.
     *
     * @param gribData The metadata of the GRIB file to download, including URI and time information
     * @return A File object containing the downloaded GRIB data
     * @throws FetchError If the download fails with details about the failure
     */
    suspend fun fetchGribFileData(gribData: AvailableGribFileResponse): File {
        var statusCode = 400

        return try {
            val response = httpClient.get(gribData.uri) {
                headers {
                    append("Accept", "application/octet-stream")
                }
            }
            statusCode = response.status.value

            val data: InputStream = response.body()

            storage.makeTempFile(data, gribData.updated, gribData.params.time)
        } catch (e: UnknownHostException) {
            Log.w("LocationForecastDataSource", "No internet error: ${e.message}")
            throw NoNetworkError("IsobaricGrib", "No internet error: ${e.message}")
        } catch (e: ConnectException) {
            Log.w("LocationForecastDataSource", "No internet error: ${e.message}")
            throw NoNetworkError("IsobaricGrib", "No internet error: ${e.message}")
        } catch (e: ResponseException) {
            val statusCode = e.response.status.value
            Log.w("IsobaricGribForecastDataSource", "HTTP error: $statusCode, ${e.message}")
            throw FetchError(
                "IsobaricGribForecastDataSource", statusCode, "Failed to fetch: ${e.message}"
            )
        } catch (e: Exception) {
            Log.w("IsobaricGribForecastDataSource", "Unknown error: ${e.message}")
            throw FetchError(
                "IsobaricGribForecastDataSource", -1, "Failed to fetch: ${e.message}"
            )
        }
    }
}
