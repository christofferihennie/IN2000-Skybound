package no.uio.ifi.in2000.team_13.mvp.data.repository.airForecast

import android.util.Log
import no.uio.ifi.in2000.team_13.mvp.data.datasource.isobraicgrib.AvailableGribsDatasource
import no.uio.ifi.in2000.team_13.mvp.data.datasource.isobraicgrib.IsobaricgribDataSource
import no.uio.ifi.in2000.team_13.mvp.data.datasource.isobraicgrib.responseModel.AvailableGribsResponse
import no.uio.ifi.in2000.team_13.mvp.helper.FetchError
import javax.inject.Inject

class IsobaricgribRepository @Inject constructor(
    private val availableGribsDatasource: AvailableGribsDatasource,
    private val isobaricgribDataSource: IsobaricgribDataSource
) {
    suspend fun fetchIsobaricgribData(gribData: AvailableGribsResponse) {
        try {
            isobaricgribDataSource.fetchGRIBData(gribData)
        } catch (e: Exception) {
            Log.d("IsobaricGrib", "${e.message}")
        }
    }

    suspend fun testIsobraicgribResponse() {
        try {
            val availableGribs = availableGribsDatasource.fetchAvailableGribs()

            availableGribs.take(1).forEach {
                fetchIsobaricgribData(it)
            }
        } catch (e: Exception) {
            throw FetchError("Isobaricgrib", 400, "Failed to fetch: ${e.message}")
        }
    }
}