package no.uio.ifi.in2000.team_13.ignis.data.repository.isobaricGribForecast

import IsobaricGribForecasTwoPairs
import IsobaricGribForecast
import IsobaricGribForecastData
import android.util.Log
import io.ktor.util.date.getTimeMillis
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.AvailableGribFilesDataSource
import no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.IsobaricGribForecastDataSource
import no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.responseModel.AvailableGribFileResponse
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.isobaricGribForecast.AvailableGribFiles
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastTimeseries
import no.uio.ifi.in2000.team_13.ignis.service.ReadIsobaricGribData
import no.uio.ifi.in2000.team_13.ignis.service.ReadIsobaricGribData.MeteorologyDataAtLevelByLocation
import java.io.File
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours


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
                    val rawHeight = readIsobaricGribData.estimateHeight(
                        it.pressureLevel,
                        it.temperature,
                        airPressureAtGroundLevel
                    )
                    IsobaricGribForecastData(
                        height = (kotlin.math.ceil(rawHeight / 100.0) * 100.0).toInt(),
                        temperature = justTwoDecimals(it.temperature - 273.15),
                        windSpeed = justTwoDecimals(it.windSpeed ?: 0.0),
                        windDirection = justTwoDecimals(it.windDirection ?: 0.0),
                    )
                }
                    .sortedBy { it.height }
            )

        } catch (e: Exception) {
            Log.d("IsobaricGribForecastRepository", "${e.message}")
            throw Exception(e)
        }
    }

    private fun justTwoDecimals(data: Double): Double {

        val locale = Locale.getDefault()
        return String.format(locale, "%.2f", data).toDouble()
    }

    suspend fun getAvailableGribFileList(): List<AvailableGribFileResponse> {
        try {
            val availableGribFiles: List<AvailableGribFileResponse> =
                availableGribFilesDatasource.fetchAvailableGribFiles()

            if (availableGribFiles.isEmpty()) {
                throw Exception("Grib files were not able to be retrieved")
            }
            return availableGribFiles

        } catch (e: Exception) {
            Log.d("IsobaricGribForecastRepository getAvailableGribFileList", "${e.message}")
            throw Exception(e)
        }
    }

    suspend fun getQuickViewGribFileList(
        lat: Double,
        lon: Double
    ): List<AvailableGribFiles> {
        try {
            val locationForecast = locationForecastRepository.getLocationForecast(lat, lon)
            val sortedData: List<_LocationForecastTimeseries> =
                locationForecast.properties.timeseries.sortedBy { it.time }

            // Only get the grib files that have current time not past time.
            val gribList = getAvailableGribFileList()
                .filter { it.params.time > (Clock.System.now() - 3.hours) }
                .sortedBy { it.params.time }

            return gribList.mapIndexed() { index, gribResponse ->

                val start = gribResponse.params.time
                // Gets end time by getting start time of next grib file
                // If no end time, sets default end time
                val end = gribList.getOrNull(index + 1)?.params?.time ?: (start + 3.hours)

                val window = sortedData.filter { timeSeries ->
                    timeSeries.time >= start && (timeSeries.time <= end)
                }
                // Necessary because locationForecast does not show past hour data
                val fallbackEntry = if (window.isEmpty()) {
                    sortedData.firstOrNull { timeSeries -> timeSeries.time > end }
                } else {
                    window[window.size / 2]
                }
                val weatherCode = fallbackEntry?.data?.next1Hours?.summary?.symbolCode
                    ?: fallbackEntry?.data?.next6Hours?.summary?.symbolCode
                    ?: "missing_symbol"

                AvailableGribFiles(
                    updated = gribResponse.updated,
                    timeStart = gribResponse.params.time,
                    uri = gribResponse.uri,
                    timeEnd = end,
                    symbolCode = weatherCode
                )
            }

        } catch (e: Exception) {
            Log.d("IsobaricGribForecastRepository getAvailableGribFileList", "${e.message}")
            throw Exception(e)
        }

    }

    // Creates 3 hour time windows for all available grib files and
    // returns all grib files that lands in time window of timeStart to timeEnd.
    // Which is the 4 hour time window of the ground weather data.
    suspend fun findRelevantGrib(
        lat: Double,
        lon: Double,
        timeStart: Instant,
        timeEnd: Instant
    ): IsobaricGribForecasTwoPairs {
        return try {

            // if check incase the theres not 4 hour time difference in time window
            var newStartTime = timeEnd
            newStartTime = if (newStartTime != timeStart + 4.hours) {
                timeEnd - 3.hours
            } else {
                timeStart
            }

            val sorted = getAvailableGribFileList()
                .sortedBy { it.params.time }

            // Finds 3 hour grib time windows that overlap in the 4 hour time window of ground data
            val overlapping = sorted.filterIndexed { index, grib ->
                val start = grib.params.time
                val end = start + 3.hours

                // checks if it lands in timewindow
                newStartTime < end && timeEnd > start
            }
            // gets grib file data for all overlapping gribs
            val gribForcast = overlapping.map { grib ->
                val forecast = getIsobaricGribForecast(grib.params.time, lat, lon)
                Log.d("added a grib file to list", "")
                forecast
            }
            IsobaricGribForecasTwoPairs(
                isobaricGribForecastList = gribForcast
            )

        } catch (e: Exception) {
            Log.d("IsobaricGribForecastRepository findRelevantGrib", "${e.message}")
            throw Exception(e)
        }
    }
}
