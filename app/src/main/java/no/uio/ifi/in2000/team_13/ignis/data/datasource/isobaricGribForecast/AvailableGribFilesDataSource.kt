package no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.responseModel.AvailableGribFileResponse
import no.uio.ifi.in2000.team_13.ignis.utils.FetchError
import javax.inject.Inject

class AvailableGribFilesDataSource @Inject constructor(
    private val httpClient: HttpClient
) {

    private var _url: String =
        "https://api.met.no/weatherapi/isobaricgrib/1.0/available.json?type=grib2&area=southern_norway"

    suspend fun fetchAvailableGribFiles(): List<AvailableGribFileResponse> {
        var statusCode: Int = 400

        try {
            val response: HttpResponse = httpClient.get(_url)

            statusCode = response.status.value

            val parsedResponse: List<AvailableGribFileResponse> = response.body()
            Log.d("AvailableGribsDatasource", "Response: $parsedResponse")

            return parsedResponse
        } catch (e: Exception) {
            throw FetchError("AvailableGribs", statusCode, "Failed to fetch: ${e.message}")
        }
    }

}