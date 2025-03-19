package no.uio.ifi.in2000.team_13.mvp.data.datasource.isobraicgrib

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.readRawBytes
import kotlinx.coroutines.runBlocking
import no.uio.ifi.in2000.team_13.mvp.data.datasource.isobraicgrib.responseModel.AvailableGribsResponse
import no.uio.ifi.in2000.team_13.mvp.helper.FetchError
import ucar.nc2.dataset.NetcdfDataset
import ucar.nc2.dataset.NetcdfDatasets
import java.io.File
import javax.inject.Inject

class IsobaricgribDataSource @Inject constructor(
    @ApplicationContext private val context: Context, private val httpClient: HttpClient
) {

    fun fetchGRIBData(gribData: AvailableGribsResponse) {
        runBlocking {
            try {
                val response = httpClient.get(gribData.uri) {
                    headers {
                        append("Accept", "application/octet-stream")
                    }
                }
                Log.d("IsobaricgribDataSource", "Url: ${response.call.request.url}")
                Log.d("IsobaricgribDataSource", "Status: ${response.status}")

                val data: ByteArray = response.readRawBytes()
                Log.d("IsobaricgribDataSource", "Data: ${data.size}")

                val filename = "gribData_" + System.currentTimeMillis() + ".grb2"

                val gribFile = File(context.filesDir, filename)
                gribFile.writeBytes(data)
                Log.d("IsobaricgribDataSource", "File saved: ${gribFile.absolutePath}")

                val parsedData = parseGRIBData(gribFile.absolutePath)
                if (parsedData) {
                    Log.d("IsobaricgribDataSource", "Data parsed successfully")
                } else {
                    Log.e("IsobaricgribDataSource", "Failed to parse data")
                }
            } catch (e: Exception) {
                Log.e("Isobaricgrib", e.message.toString())
                throw FetchError("Isobaricgrib", 400, "Failed to fetch: ${e.message}")
            }
        }
    }

    fun parseGRIBData(filePath: String): Boolean {
        try {
            val dataset: NetcdfDataset = NetcdfDatasets.openDataset(filePath)

            println(dataset.detailInfo)
            println("\n")
            println(dataset.findVariable("Temperature_isobaric"))
            println("\n")
            println(dataset.findVariable("Geopotential_height_isobaric"))

            return true
        } catch (e: Exception) {
            Log.e("ParseGribData", e.message.toString())
            return false
        }
    }
}
