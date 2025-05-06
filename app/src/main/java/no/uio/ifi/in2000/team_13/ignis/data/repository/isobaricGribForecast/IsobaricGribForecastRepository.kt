package no.uio.ifi.in2000.team_13.ignis.data.repository.isobaricGribForecast

import IsobaricGribForecast
import IsobaricGribForecastData
import android.util.Log
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.IsobaricGribForecastDataSource
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.GribDataCacheRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.isobaricGribForecast.AvailableGribFileResponse
import no.uio.ifi.in2000.team_13.ignis.model.isobaricGribForecast.AvailableGribFiles
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastTimeseries
import no.uio.ifi.in2000.team_13.ignis.service.GribFilesStorage
import no.uio.ifi.in2000.team_13.ignis.service.ReadIsobaricGribData
import no.uio.ifi.in2000.team_13.ignis.service.ReadIsobaricGribData.MeteorologyData
import java.io.File
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.hours

/**
 * Repository for managing isobaric GRIB forecast data.
 *
 * Handles retrieval, caching, and deletion of GRIB files, as well as providing
 * forecast data for specific times and locations.
 *
 * @property isobaricgribDataSource Data source for fetching available GRIB files and file data.
 * @property locationForecastRepository Repository for retrieving location-based forecast data.
 * @property gribFilesStorageRepository Repository for caching GRIB file metadata.
 * @property readIsobaricGribData Service for reading and processing GRIB file data.
 * @property gribFilesStorage Service for file storage operations.
 */
class IsobaricGribForecastRepository @Inject constructor(
    private val isobaricgribDataSource: IsobaricGribForecastDataSource,
    private val locationForecastRepository: LocationForecastRepository,
    private val gribFilesStorageRepository: GribDataCacheRepository,
    private val readIsobaricGribData: ReadIsobaricGribData,
    private val gribFilesStorage: GribFilesStorage
) {

    /**
     * Deletes GRIB files that are older than the specified update time.
     *
     * @param updated The timestamp of the most recent update, used to determine which files to keep
     */
    private suspend fun deleteOldGribFiles(updated: Instant) {
        val gribFiles = gribFilesStorageRepository.getAllGribDataCache()
        if (gribFiles == null) return

        gribFiles.forEach { gribFile ->
            if (gribFile.updated != updated.toEpochMilliseconds()) {
                gribFilesStorageRepository.removeGribDataCache(gribFile)
                gribFilesStorage.deleteTempFile(gribFile.filePath)
            }
        }
    }

    /**
     * Retrieves a GRIB file for the specified time, either from cache or by downloading.
     *
     * @param time The timestamp for which to retrieve the GRIB file
     * @return The File object containing the GRIB data
     * @throws Exception If no GRIB files are available or if an error occurs during retrieval
     */
    private suspend fun getGribFile(time: Instant): File {
        val availableGribFiles: List<AvailableGribFileResponse> =
            isobaricgribDataSource.fetchAvailableGribFiles()

        if (availableGribFiles.isEmpty()) {
            throw Exception("No available grib files")
        }

        val chosenGribFile: AvailableGribFileResponse =
            availableGribFiles.first { it.params.time == time }

        // Delete old grib files
        deleteOldGribFiles(chosenGribFile.updated)

        // Check if the file is already downloaded
        val cachedGribFile =
            gribFilesStorageRepository.getGribDataCacheByTimeId(time)

        return if (cachedGribFile != null) {
            Log.d("IsobaricGribForecastRepository", "Using cached grib file")
            File(cachedGribFile.filePath)
        } else {
            Log.d("IsobaricGribForecastRepository", "Downloading grib file")
            val gribFile = isobaricgribDataSource.fetchGribFileData(chosenGribFile)

            // Save the file to the database
            gribFilesStorageRepository.addGribDataCache(
                time,
                gribFile.absolutePath,
                chosenGribFile.updated
            )
            gribFile
        }
    }

    /**
     * Retrieves isobaric GRIB forecast data for a specific time and location.
     *
     * @param time The timestamp for which to retrieve the forecast
     * @param lat The latitude coordinate of the location
     * @param lon The longitude coordinate of the location
     * @return An IsobaricGribForecast object containing the forecast data
     * @throws Exception If an error occurs during data retrieval or processing
     */
    suspend fun getIsobaricGribForecast(
        time: Instant, lat: Double, lon: Double
    ): IsobaricGribForecast {
        return try {
            val gribFile = getGribFile(time)

            val meteorologyDataAtLevelByLocation: List<MeteorologyData> =
                readIsobaricGribData.readIsobaricGribFileForecastAtLocation(
                    gribFile, lat, lon
                )

            val airPressureAtGroundLevel = locationForecastRepository.getPressureAtSeaLevel(
                time, lat, lon
            )

            IsobaricGribForecast(
                coordinates = mapOf("lat" to lat, "lon" to lon),
                time = time,
                units = mapOf(
                    "height" to "m",
                    "temperature" to "C",
                    "windSpeed" to "m/s",
                    "windDirection" to "degrees",
                    "shearWind" to "m/s per km"
                ),
                forecast = meteorologyDataAtLevelByLocation.map {
                    IsobaricGribForecastData(
                        height = readIsobaricGribData.estimateHeight(
                            it.pressureLevel, it.temperature, airPressureAtGroundLevel
                        ).roundToInt().let { ((it + 50) / 100) * 100 },
                        temperature = it.temperature - 273.15,
                        windSpeed = it.windSpeed,
                        windDirection = it.windDirection,
                        shearWind = it.shearWind
                    )
                }.sortedBy { it.height })

        } catch (e: Exception) {
            Log.d("IsobaricGribForecastRepository", "${e.message}")
            throw Exception(e)
        }
    }

    /**
     * Retrieves a list of available GRIB files from the data source.
     *
     * @return A list of AvailableGribFileResponse objects
     * @throws Exception If GRIB files cannot be retrieved or if the list is empty
     */
    private suspend fun getAvailableGribFileList(): List<AvailableGribFileResponse> {
        try {
            val availableGribFiles: List<AvailableGribFileResponse> =
                isobaricgribDataSource.fetchAvailableGribFiles()

            if (availableGribFiles.isEmpty()) {
                throw Exception("Grib files were not able to be retrieved")
            }

            return availableGribFiles

            availableGribFiles
        } catch (e: Exception) {
            Log.d("IsobaricGribForecastRepository getAvailableGribFileList", "${e.message}")
            throw Exception(e)
        }
    }

    /**
     * Retrieves a list of available GRIB files with additional weather summary information
     * for a quick view display.
     *
     * @param lat The latitude coordinate of the location
     * @param lon The longitude coordinate of the location
     * @return A list of AvailableGribFiles objects with weather symbol codes
     * @throws Exception If an error occurs during data retrieval or processing
     */
    suspend fun getQuickViewGribFileList(
        lat: Double, lon: Double
    ): List<AvailableGribFiles> {
        try {
            val locationForecast = locationForecastRepository.getLocationForecast(lat, lon)
            val sortedData: List<_LocationForecastTimeseries> =
                locationForecast.properties.timeseries.sortedBy { it.time }

            // Only get the grib files that have current time not past time.
            val gribList =
                getAvailableGribFileList().filter { it.params.time > (Clock.System.now() - 3.hours) }
                    .sortedBy { it.params.time }

            return gribList.mapIndexed { index, gribResponse ->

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
                    ?: fallbackEntry?.data?.next6Hours?.summary?.symbolCode ?: "missing_symbol"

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
}
