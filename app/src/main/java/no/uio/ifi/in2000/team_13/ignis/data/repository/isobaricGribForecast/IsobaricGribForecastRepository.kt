package no.uio.ifi.in2000.team_13.ignis.data.repository.isobaricGribForecast

import IsobaricGribForecast
import IsobaricGribForecastData
import IsobaricGribForecastTwoPairs
import android.util.Log
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.data.datasource.isobaricGribForecast.IsobaricGribForecastDataSource
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.GribDataCacheRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LaunchWindowsInformationRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.isobaricGribForecast.AvailableGribFileResponse
import no.uio.ifi.in2000.team_13.ignis.service.GribFilesStorage
import no.uio.ifi.in2000.team_13.ignis.service.ReadIsobaricGribData
import no.uio.ifi.in2000.team_13.ignis.service.ReadIsobaricGribData.MeteorologyData
import no.uio.ifi.in2000.team_13.ignis.utils.NoNetworkError
import java.io.File
import java.util.Locale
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
    private val gribFilesStorage: GribFilesStorage,
    private val launchWindowsInformationRepository: LaunchWindowsInformationRepository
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
        val cachedGribFile = gribFilesStorageRepository.getGribDataCacheByTimeId(time)

        return if (cachedGribFile != null) {
            Log.d("IsobaricGribForecastRepository", "Using cached grib file")
            File(cachedGribFile.filePath)
        } else {
            Log.d("IsobaricGribForecastRepository", "Downloading grib file")
            val gribFile = isobaricgribDataSource.fetchGribFileData(chosenGribFile)

            // Save the file to the database
            gribFilesStorageRepository.addGribDataCache(
                time, gribFile.absolutePath, chosenGribFile.updated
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

            val maxHeight: Int = launchWindowsInformationRepository.getMaxRocketHeight()
            Log.d("IsobaricGribForecastRepository", "maxHeight: $maxHeight")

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
                        temperature = justTwoDecimals(it.temperature - 273.15),
                        windSpeed = justTwoDecimals(it.windSpeed ?: 0.0),
                        windDirection = justTwoDecimals(it.windDirection ?: 0.0),
                        shearWind = justTwoDecimals(it.shearWind ?: 0.0)
                    )
                }.filter { it.height <= ((maxHeight / 1000) * 1000) + 999 }.sortedBy { it.height })

        } catch (e: NoNetworkError) {
            Log.w("IsobaricGribForecastRepository", "No network error: ${e.message}")
            throw e
        } catch (e: Exception) {
            Log.w("IsobaricGribForecastRepository", "${e.message}")
            throw e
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
        } catch (e: NoNetworkError) {
            Log.w("IsobaricGribForecastRepository", "No network error: ${e.message}")
            throw e
        } catch (e: Exception) {
            Log.w("IsobaricGribForecastRepository getAvailableGribFileList", "${e.message}")
            throw e
        }
    }

    /**
     * Fetches all available Grib files then finds grib files that overlap
     * in the time window of timeStart to timeEnd
     * It then fetches each grib files data by using getIsobaricGribForecast() method.
     *
     * @param lat The latitude coordinate of the location
     * @param lon The longitude coordinate of the location
     * @param timeStart The start time Instant of the time window
     * @param timeEnd The end time Instant of the time window
     * @return IsobaricGribForecastTwoPairs data class
     * @throws Exception If an error occurs during data retrieval or processing
     */
    suspend fun findRelevantGrib(
        lat: Double,
        lon: Double,
        timeStart: Instant,
        timeEnd: Instant
    ): IsobaricGribForecastTwoPairs {
        return try {

            // if check in case the theres not 4 hour time difference in time window
            val newStartTime = if (timeEnd != timeStart + 4.hours)
                timeEnd - 3.hours
            else
                timeStart

            val sorted = getAvailableGribFileList()
                .sortedBy { it.params.time }

            // Finds 3 hour grib time windows that overlap in the 4 hour time window of ground data
            val overlapping = sorted.filterIndexed { index, grib ->
                val start = grib.params.time
                val end = start + 3.hours

                // checks if it lands in time window
                newStartTime < end && timeEnd > start
            }

            // gets grib file data for all overlapping gribs
            val gribForecast = overlapping.map { grib ->
                val forecast = getIsobaricGribForecast(grib.params.time, lat, lon)
                Log.d("IsobaricGribForecast", "added a grib file to list")
                forecast
            }

            IsobaricGribForecastTwoPairs(
                isobaricGribForecastFirst = gribForecast.getOrNull(0),
                isobaricGribForecastSecond = gribForecast.getOrNull(1),
            )

        } catch (e: NoNetworkError) {
            Log.w("IsobaricGribForecastRepository", "No network error: ${e.message}")
            throw e
        } catch (e: Exception) {
            Log.e("IsobaricGribForecastRepository findRelevantGrib", "${e.message}")
            throw e
        }
    }
}

private fun justTwoDecimals(data: Double): Double {
    val locale = Locale.getDefault()
    return String.format(locale, "%.2f", data).toDouble()
}