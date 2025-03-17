package no.uio.ifi.in2000.team_13.mvp.data.datasource.isobraicgrib

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import no.uio.ifi.in2000.team_13.mvp.data.datasource.isobraicgrib.responseModel.AvailableGribsResponse
import no.uio.ifi.in2000.team_13.mvp.helper.FetchError
import javax.inject.Inject

class AvailableGribsDatasource @Inject constructor(
    private val httpClient: HttpClient
) {

    private var _url: String =
        "https://api.met.no/weatherapi/isobaricgrib/1.0/available.json?type=grib2&area=southern_norway"

    suspend fun fetchAvailableGribs(): List<AvailableGribsResponse> {
        var statusCode: Int = 400

        try {
            val response: HttpResponse = httpClient.get(_url)

            statusCode = response.status.value

            val parsedResponse: List<AvailableGribsResponse> = response.body()
            Log.d("AvailableGribsDatasource", "Response: $parsedResponse")

            return parsedResponse
        } catch (e: Exception) {
            throw FetchError("AvailableGribs", statusCode, "Failed to fetch: ${e.message}")
        }
    }

}