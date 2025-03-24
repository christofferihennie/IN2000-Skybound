package no.uio.ifi.in2000.team_13.mvp.data.repository.isobaricGribForecast

import IsobaricGribForecast
import IsobaricGribForecastData
import android.util.Log
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.mvp.data.datasource.isobaricGribForecast.AvailableGribFilesDatasource
import no.uio.ifi.in2000.team_13.mvp.data.datasource.isobaricGribForecast.IsobaricGribForecastDataSource
import no.uio.ifi.in2000.team_13.mvp.data.datasource.isobaricGribForecast.responseModel.AvailableGribFileResponse
import no.uio.ifi.in2000.team_13.mvp.service.ReadIsobaricGribData
import no.uio.ifi.in2000.team_13.mvp.service.ReadIsobaricGribData.MeteorologyDataAtLevelByLocation
import java.io.File
import javax.inject.Inject
import kotlin.math.roundToInt

class IsobaricGribForecastRepository @Inject constructor(
    private val isobaricgribDataSource: IsobaricGribForecastDataSource,
    private val availableGribFilesDatasource: AvailableGribFilesDatasource,
    private val readIsobaricGribData: ReadIsobaricGribData

) {
    suspend fun getIsobaricGribForecast(
        time: Instant,
        lat: Double,
        lon: Double
    ): IsobaricGribForecast {
        return try {
            val availableGribFiles: List<AvailableGribFileResponse> =
                availableGribFilesDatasource.fetchAvailableGribFiles()

            if (availableGribFiles.isEmpty()) {
                throw Exception("No available grib files")
            }

            val chosenGribFile: AvailableGribFileResponse =
                availableGribFiles.firstOrNull { it.params.time == time } ?: availableGribFiles[0]

            val gribFile: File = isobaricgribDataSource.fetchGribFileData(chosenGribFile)

            val meteorologyDataAtLevelByLocation: List<MeteorologyDataAtLevelByLocation> =
                readIsobaricGribData.readIsobaricGribFileForecastAtLocation(
                    gribFile,
                    lat,
                    lon
                )

            val airPressureAtGroundLevel = 1013.25 // hpa at sea level, TODO: get from API

            IsobaricGribForecast(
                coordinates = mapOf("lat" to lat, "lon" to lon),
                time = chosenGribFile.params.time,
                units = mapOf(
                    "height" to "m",
                    "temperature" to "C",
                    "windSpeed" to "m/s",
                    "windDirection" to "degrees"
                ),
                forecast = meteorologyDataAtLevelByLocation.map {
                    IsobaricGribForecastData(
                        height = readIsobaricGribData.estimateHeight(
                            it.pressureLevel,
                            it.temperature,
                            airPressureAtGroundLevel
                        ).roundToInt(),
                        temperature = it.temperature - 273.15,
                        windSpeed = it.windSpeed,
                        windDirection = it.windDirection
                    )
                },
            )

        } catch (e: Exception) {
            Log.d("IsobaricGribForecastRepository", "${e.message}")
            throw Exception(e)
        }
    }


}