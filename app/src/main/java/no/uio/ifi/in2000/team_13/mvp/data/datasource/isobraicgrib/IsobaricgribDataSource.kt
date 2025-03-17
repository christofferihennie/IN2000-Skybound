package no.uio.ifi.in2000.team_13.mvp.data.datasource.isobraicgrib

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsChannel
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import no.uio.ifi.in2000.team_13.mvp.helper.FetchError
import ucar.nc2.dataset.NetcdfDatasets
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject


class IsobaricgribDataSource @Inject constructor(
    @ApplicationContext private val context: Context, private val httpClient: HttpClient
) {

    suspend fun fetchGRIBData(url: String) {
        try {
            withContext(Dispatchers.IO) {
                val response = httpClient.get(url)

                Log.d("IsobaricgribDataSource", "Url: ${response.call.request.url}")
                Log.d("IsobaricgribDataSource", "Status: ${response.status}")

                val filename: String = "grid_temp_data_" + System.currentTimeMillis()
                val tempFile: File = File.createTempFile(filename, null, context.cacheDir)
                Log.d("IsobaricgribDataSource", "Temp file: ${tempFile.exists()}")
                Log.d("IsobaricgribDataSource", "Temp file path: ${tempFile.absolutePath}")
                Log.d("IsobaricgribDataSource", "Temp file path: ${tempFile.path}")
                FileOutputStream(tempFile).use { fos ->
                    response.bodyAsChannel().toInputStream().copyTo(fos)
                }

                val parsedData = parseGRIBData(tempFile.absolutePath)
                parsedData.forEach { (key, value) ->
                    Log.d("IsobaricgribDataSource", "$key: $value")
                }
            }
        } catch (e: Exception) {
            throw FetchError("Isobaricgrib", 400, "Failed to fetch: ${e.message}")
        }
    }

    private fun parseGRIBData(filePath: String): MutableMap<String, Any> {
        Log.d("IsobaricgribDataSource", "Parsing GRIB data from file: $filePath")
        val result = mutableMapOf<String, Any>()

        try {
            // Open the GRIB file using NetCDF
            NetcdfDatasets.openDataset(filePath).use { dataset ->
                dataset.variables.forEach {
                    println(it)
                }
            }
        } catch (e: Exception) {
            throw IOException("Error parsing GRIB file: ${e.message}", e)
        }

        return result
    }
}
