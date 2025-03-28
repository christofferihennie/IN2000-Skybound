package no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import kotlinx.datetime.Clock
import no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.responseModel.AvailableGribFileResponse
import no.uio.ifi.in2000.team_13.ignis.utils.FetchError
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import javax.inject.Inject

class IsobaricGribForecastDataSource @Inject constructor(
    @ApplicationContext private val context: Context, private val httpClient: HttpClient
) {

    suspend fun fetchGribFileData(gribData: AvailableGribFileResponse): File {
        var statusCode: Int = 400
        return try {
            val response = httpClient.get(gribData.uri) {
                headers {
                    append("Accept", "application/octet-stream")
                }
            }
            statusCode = response.status.value

            val data: InputStream = response.body()

            makeTempFile(data)
        } catch (e: Exception) {
            Log.e("Isobaricgrib", e.message.toString())
            throw FetchError("Isobaricgrib", statusCode, "Failed to fetch: ${e.message}")
        }
    }

    private fun makeTempFile(data: InputStream): File {
        return try {
            val fileName = "gribData_" + Clock.System.toString()

            val gribFile = File.createTempFile(fileName, ".grib2", context.cacheDir)

            FileOutputStream(gribFile).use { outputStream ->
                data.copyTo(outputStream)
            }

            gribFile
        } catch (e: Exception) {
            Log.e("IsobaricgribDataSource", e.message.toString())
            throw Exception(e)
        }
    }
}
