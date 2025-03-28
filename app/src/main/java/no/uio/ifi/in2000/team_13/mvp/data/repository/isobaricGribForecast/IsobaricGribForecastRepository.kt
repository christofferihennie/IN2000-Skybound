package no.uio.ifi.in2000.team_13.ignis.data.repository.isobaricGribForecast

import IsobaricGribForecast
import IsobaricGribForecastData
import android.util.Log
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.AvailableGribFilesDataSource
import no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.IsobaricGribForecastDataSource
import no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.responseModel.AvailableGribFileResponse
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.service.ReadIsobaricGribData
import no.uio.ifi.in2000.team_13.ignis.service.ReadIsobaricGribData.MeteorologyDataAtLevelByLocation
import java.io.File
import javax.inject.Inject
import kotlin.math.roundToInt

class IsobaricGribForecastRepository @Inject constructor(
    private val isobaricgribDataSource: IsobaricGribForecastDataSource,
    private val availableGribFilesDatasource: AvailableGribFilesDataSource,
    private val readIsobaricGribData: ReadIsobaricGribData,
    private val locationForecastRepository: LocationForecastRepository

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

            val airPressureAtGroundLevel = locationForecastRepository.getPressureAtSeaLevel(
                chosenGribFile.params.time,
                lat,
                lon
            )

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