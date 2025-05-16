package no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast

import android.util.Log
import androidx.compose.ui.util.fastRoundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.LocationForecastDataSource
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.SafetyCalculation
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.FavoritesRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LaunchWindowsInformationRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LocationsRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.launchWindow.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.model.launchWindow.LaunchWindowForecastDetails
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedForecast
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.HourlyForecastDetails
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LocationForecastResponse
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastTimeseries
import no.uio.ifi.in2000.team_13.ignis.data.utils.NoNetworkError
import javax.inject.Inject
import kotlin.time.Duration.Companion.hours

/**
 * Repository for fetching and processing weather forecast data for a specific location.
 * Provides methods to retrieve detailed and summarized forecasts, grouped forecasts,
 * and specific weather parameters such as pressure.
 *
 * @property locationForecastDataSource Data source for fetching raw forecast data.
 */
class LocationForecastRepository @Inject constructor(
    private val locationForecastDataSource: LocationForecastDataSource,
    private val favoritesRepository: FavoritesRepository,
    private val locationsRepository: LocationsRepository,
    private val launchWindowsInformationRepository: LaunchWindowsInformationRepository,
    private val safetyCalculation: SafetyCalculation
) {

    /**
     * Retrieves the location forecast and active location from the repository.
     *
     * @return Pair of [LocationForecastResponse] and [Location]
     * @throws NoNetworkError if network is unavailable
     * @throws Exception if fetching fails
     */
    private suspend fun getLocationForecastAtActiveLocation(): Pair<LocationForecastResponse, Location> =
        try {
            val activeLocation = locationsRepository.getActiveLocation()
            val locationForecast = locationForecastDataSource.fetchNowForecast(
                activeLocation.latitude, activeLocation.longitude
            )

            Pair(locationForecast, activeLocation)
        } catch (e: NoNetworkError) {
            Log.w("LocationForecastRepository", "No network error")
            throw e
        } catch (e: Exception) {
            Log.w("LocationForecastRepository", "Error fetching forecast: ${e.message}")
            throw e
        }

    /**
     * Check if launch window are between the given time range.
     *
     * @param windowStartTime The start time of the launch window.
     * @param windowEndTime The end time of the launch window.
     * @param timeRange The time range to check against.
     * @return True if the launch window is between the given time range, false otherwise.
     */
    fun isLaunchWindowBetween(
        windowStartTime: Instant?, windowEndTime: Instant?, timeRange: Pair<LocalTime, LocalTime>
    ): Boolean {
        if (windowStartTime == null || windowEndTime == null) return false
        if (timeRange.first == timeRange.second) return true

        val startTime: Int =
            windowStartTime.toLocalDateTime(TimeZone.currentSystemDefault()).time.toSecondOfDay()
        val endTime: Int =
            windowEndTime.toLocalDateTime(TimeZone.currentSystemDefault()).time.toSecondOfDay()

        val timeRangeStart: Int = timeRange.first.toSecondOfDay()
        val timeRangeEnd: Int = timeRange.second.toSecondOfDay()
        val range = timeRangeStart..timeRangeEnd

        return startTime in range && endTime in range
    }

    /**
     * Groups a list of [_LocationForecastTimeseries] into contiguous windows based on the following rules:
     * - A group cannot cross midnight (local time).
     * - The total duration of a group cannot exceed 4 hours.
     * - There cannot be a gap of more than 1 hour between consecutive forecasts in a group.
     *
     * @param forecasts The list of forecast timeseries to group. Must not be empty.
     * @return A list of groups, where each group is a list of contiguous forecasts.
     */
    fun groupForecastIntoGroups(
        forecasts: LocationForecastResponse
    ): List<List<_LocationForecastTimeseries>> {
        require(forecasts.properties.timeseries.isNotEmpty()) { "Forecasts list must not be empty." }

        val sortedForecasts: List<_LocationForecastTimeseries> =
            forecasts.properties.timeseries.sortedBy { it.time }

        val result = mutableListOf<MutableList<_LocationForecastTimeseries>>()
        var currentGroup = mutableListOf(sortedForecasts.first())

        for (forecast in sortedForecasts.drop(1)) {
            val first = currentGroup.first()
            val last = currentGroup.last()

            val totalSpan = forecast.time - first.time
            val gap = forecast.time - last.time

            val crossesMidnight =
                first.time.toLocalDateTime(TimeZone.currentSystemDefault()).date != forecast.time.toLocalDateTime(
                    TimeZone.currentSystemDefault()
                ).date

            val exceedsMaxDuration = totalSpan > 3.hours
            val hasSignificantGap = gap > 1.hours

            if (!crossesMidnight && !exceedsMaxDuration && !hasSignificantGap) {
                currentGroup.add(forecast)
            } else {
                result.add(currentGroup)
                currentGroup = mutableListOf(forecast)
            }
        }

        if (currentGroup.isNotEmpty()) result.add(currentGroup)

        return result
    }

    /**
     * Calculates average values for various weather parameters from a list of forecasts.
     *
     * @param forecasts List of [_LocationForecastTimeseries] to average
     * @return [LaunchWindowForecastDetails] containing averaged values
     */
    fun calculateAverages(
        forecasts: List<_LocationForecastTimeseries>
    ): LaunchWindowForecastDetails {
        // Temperatures
        val averageTemperature =
            forecasts.mapNotNull { it.data.instant.details.airTemperature }.average()
        val averageDewPoint =
            forecasts.mapNotNull { it.data.instant.details.dewPointTemperature }.average()

        // Wind
        val averageWindStrength =
            forecasts.mapNotNull { it.data.instant.details.windSpeed }.average()
        val averageWindGustStrength =
            forecasts.mapNotNull { it.data.instant.details.windSpeedOfGust }.average()
        val averageWindDirection =
            forecasts.mapNotNull { it.data.instant.details.windFromDirection }.average()

        // Precipitation
        val averagePrecipitation = forecasts.mapNotNull {
            it.data.next1Hours?.details?.precipitationAmount
                ?: it.data.next6Hours?.details?.precipitationAmount
        }.average().let { if (it.isNaN()) 0.0 else it }

        // Humidity
        val averageHumidity =
            forecasts.mapNotNull { it.data.instant.details.relativeHumidity }.average()

        // Fog and Cloud Coverage
        val averageFogFraction =
            forecasts.mapNotNull { it.data.instant.details.fogAreaFraction }.average()
        val averageCloudFractionLow =
            forecasts.mapNotNull { it.data.instant.details.cloudAreaFractionLow }.average()
        val averageCloudFractionMedium =
            forecasts.mapNotNull { it.data.instant.details.cloudAreaFractionMedium }.average()
        val averageCloudFractionHigh =
            forecasts.mapNotNull { it.data.instant.details.cloudAreaFractionHigh }.average()

        return LaunchWindowForecastDetails(
            temperature = averageTemperature.fastRoundToInt(),
            precipitationAmount = averagePrecipitation,
            windStrength = averageWindStrength.fastRoundToInt(),
            windGustStrength = averageWindGustStrength.fastRoundToInt(),
            windDirection = averageWindDirection,
            humidity = averageHumidity.fastRoundToInt(),
            fogFraction = averageFogFraction,
            dewPoint = averageDewPoint,
            cloudFractionLow = averageCloudFractionLow,
            cloudFractionMedium = averageCloudFractionMedium,
            cloudFractionHigh = averageCloudFractionHigh
        )
    }

    /**
     * Fetches launch windows as a flow of [LaunchWindowForecast] for the active location.
     *
     * @return [Flow] emitting [LaunchWindowForecast] objects
     * @throws NoNetworkError if network is unavailable
     * @throws Exception if fetching fails
     */
    fun fetchLaunchWindows(): Flow<LaunchWindowForecast> = channelFlow {
        try {
            val locationForecast = getLocationForecastAtActiveLocation().first

            val launchWindowRange = launchWindowsInformationRepository.getLaunchWindowTimeRange()

            val launchWindowGroups = groupForecastIntoGroups(locationForecast).filter {
                isLaunchWindowBetween(it.first().time, it.last().time, launchWindowRange)
            }.sortedBy { it.first().time }

            launchWindowGroups.forEach { launchWindow ->
                launch {
                    val launchWindowDetails = calculateAverages(launchWindow)
                    val safetyStatus: SafetyCalculation.SafetyResult =
                        safetyCalculation.calculateSafetyLevel(
                            temperature = launchWindowDetails.temperature.toDouble(),
                            humidity = launchWindowDetails.humidity.toDouble(),
                            windSpeed = launchWindowDetails.windStrength.toDouble(),
                            windSpeedOfGust = launchWindowDetails.windGustStrength.toDouble(),
                            precipitationAmount = launchWindowDetails.precipitationAmount,
                            fogFraction = launchWindowDetails.fogFraction,
                            dewPoint = launchWindowDetails.dewPoint,
                            cloudCoverageLow = launchWindowDetails.cloudFractionLow,
                            cloudCoverageMedium = launchWindowDetails.cloudFractionMedium,
                            cloudCoverageHigh = launchWindowDetails.cloudFractionHigh
                        )

                    send(
                        LaunchWindowForecast(
                            fromTime = launchWindow.first().time,
                            toTime = if (launchWindow.first().time == launchWindow.last().time) {
                                launchWindow.first().time + 6.hours
                            } else {
                                launchWindow.last().time
                            },
                            symbolCode = launchWindow.first().data.next1Hours?.summary?.symbolCode
                                ?: launchWindow.first().data.next6Hours?.summary?.symbolCode
                                ?: "missing_symbol",
                            safetyStatus = safetyStatus,
                            data = launchWindowDetails
                        )
                    )
                }
            }
        } catch (e: NoNetworkError) {
            Log.w("LocationForecastRepository", "No network error: ${e.message}")
            throw e
        } catch (e: Exception) {
            Log.w(
                "LocationForecastRepository", "Error fetching launch windows: ${e.message}"
            )
            throw e
        }
    }

    /**
     * Fetches favorited launch windows as a flow of [LaunchWindowForecast] for the active location.
     *
     * @return [Flow] emitting [LaunchWindowForecast] objects for favorited windows
     * @throws NoNetworkError if network is unavailable
     * @throws Exception if fetching fails
     */
    fun fetchFavoritedLaunchWindows(): Flow<LaunchWindowForecast> = flow {
        try {
            val locationForecastAndActiveLocation = getLocationForecastAtActiveLocation()

            val favoriteWindows =
                favoritesRepository.getFavoritesByLocationId(locationForecastAndActiveLocation.second.id).favorites.map {
                    Instant.fromEpochMilliseconds(
                        it.launchWindow
                    )
                }

            val launchWindowRange = launchWindowsInformationRepository.getLaunchWindowTimeRange()

            val launchWindowGroups =
                groupForecastIntoGroups(locationForecastAndActiveLocation.first).filter { it.first().time in favoriteWindows }
                    .filter {
                        isLaunchWindowBetween(it.first().time, it.last().time, launchWindowRange)
                    }

            launchWindowGroups.forEach { launchWindow ->
                val launchWindowDetails = calculateAverages(launchWindow)
                val safetyStatus: SafetyCalculation.SafetyResult =
                    safetyCalculation.calculateSafetyLevel(
                        temperature = launchWindowDetails.temperature.toDouble(),
                        humidity = launchWindowDetails.humidity.toDouble(),
                        windSpeed = launchWindowDetails.windStrength.toDouble(),
                        windSpeedOfGust = launchWindowDetails.windGustStrength.toDouble(),
                        precipitationAmount = launchWindowDetails.precipitationAmount,
                        fogFraction = launchWindowDetails.fogFraction,
                        dewPoint = launchWindowDetails.dewPoint,
                        cloudCoverageLow = launchWindowDetails.cloudFractionLow,
                        cloudCoverageMedium = launchWindowDetails.cloudFractionMedium,
                        cloudCoverageHigh = launchWindowDetails.cloudFractionHigh
                    )

                emit(
                    LaunchWindowForecast(
                        fromTime = launchWindow.first().time,
                        toTime = if (launchWindow.first().time == launchWindow.last().time) {
                            launchWindow.first().time + 6.hours
                        } else {
                            launchWindow.last().time
                        },
                        symbolCode = launchWindow.first().data.next1Hours?.summary?.symbolCode
                            ?: launchWindow.first().data.next6Hours?.summary?.symbolCode
                            ?: "missing_symbol",
                        safetyStatus = safetyStatus,
                        data = launchWindowDetails
                    )
                )
            }
        } catch (e: NoNetworkError) {
            Log.w("LocationForecastRepository", "No network error: ${e.message}")
            throw e
        } catch (e: Exception) {
            Log.w(
                "LocationForecastRepository",
                "Error fetching favorited launch windows: ${e.message}"
            )
            throw e
        }
    }

    /**
     * Fetches the range (first and last) of available launch window times.
     *
     * @return Pair of [Instant]s representing the first and last forecast times
     */
    suspend fun fetchLaunchWindowRange(): Pair<Instant, Instant> {
        val locationForecast = getLocationForecastAtActiveLocation().first
        val sortedForecasts = locationForecast.properties.timeseries.sortedBy { it.time }
        Log.d(
            "LocationForecastRepository",
            "First forecast time: ${sortedForecasts.first().time}, Last forecast time: ${sortedForecasts.last().time}"
        )

        return Pair(
            sortedForecasts.first().time, sortedForecasts.last().time
        )
    }


    /**
     * Retrieves the air pressure at sea level for a specific time and location.
     *
     * @param time The [Instant] for which to retrieve the pressure.
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return The air pressure at sea level in hPa, or 1013.25 if not available.
     * @throws Exception if fetching fails.
     */
    suspend fun getPressureAtSeaLevel(time: Instant, lat: Double, lon: Double): Double = try {
        val locationForecast = locationForecastDataSource.fetchNowForecast(lat, lon)
        val dataAtSelectedTime =
            locationForecast.properties.timeseries.firstOrNull { it.time == time }?.data?.instant?.details

        dataAtSelectedTime?.airPressureAtSeaLevel ?: 1013.25
    } catch (e: NoNetworkError) {
        Log.w("IsobaricGribForecastRepository", "No network error: ${e.message}")
        throw e
    } catch (e: Exception) {
        Log.w(
            "LocationForecastRepository", "Error fetching pressure at sea level: ${e.message}"
        )
        throw e
    }

    /**
     * Retrieves a detailed forecast for the next 4 hours starting from the specified time.
     *
     * @param time The [Instant] marking the start of the 4-hour window.
     * @return List of [HourlyForecastDetails] objects for each hour in the window.
     * @throws Exception if fetching or processing fails.
     */
    suspend fun getDetailedLaunchWindowForecast(
        time: Instant
    ): DetailedForecast = try {
        val locationForecastAtActiveLocation = getLocationForecastAtActiveLocation()
        val launchWindow: List<_LocationForecastTimeseries> =
            groupForecastIntoGroups(locationForecastAtActiveLocation.first).first { it.first().time == time }

        val launchWindowDetails = calculateAverages(launchWindow)
        val safetyStatus: SafetyCalculation.SafetyResult =
            safetyCalculation.calculateSafetyLevel(
                temperature = launchWindowDetails.temperature.toDouble(),
                humidity = launchWindowDetails.humidity.toDouble(),
                windSpeed = launchWindowDetails.windStrength.toDouble(),
                windSpeedOfGust = launchWindowDetails.windGustStrength.toDouble(),
                precipitationAmount = launchWindowDetails.precipitationAmount,
                fogFraction = launchWindowDetails.fogFraction,
                dewPoint = launchWindowDetails.dewPoint,
                cloudCoverageLow = launchWindowDetails.cloudFractionLow,
                cloudCoverageMedium = launchWindowDetails.cloudFractionMedium,
                cloudCoverageHigh = launchWindowDetails.cloudFractionHigh
            )


        launchWindow.map {
            HourlyForecastDetails(
                time = it.time,
                temperature = it.data.instant.details.airTemperature,
                humidity = it.data.instant.details.relativeHumidity,
                windSpeed = it.data.instant.details.windSpeed,
                windSpeedOfGust = it.data.instant.details.windSpeedOfGust,
                windDirection = it.data.instant.details.windFromDirection,
                precipitationAmount = it.data.next1Hours?.details?.precipitationAmount
                    ?: it.data.next6Hours?.details?.precipitationAmount,
                statusSymbol = it.data.next1Hours?.summary?.symbolCode
                    ?: it.data.next6Hours?.summary?.symbolCode ?: "missing_symbol",
                fogFraction = it.data.instant.details.fogAreaFraction,
                dewPoint = it.data.instant.details.dewPointTemperature,
                cloudFraction = it.data.instant.details.cloudAreaFraction
            )
        }.let { details ->
            DetailedForecast(
                fromTime = launchWindow.first().time,
                toTime = if (launchWindow.last().time == launchWindow.first().time) {
                    launchWindow.first().time + 6.hours
                } else {
                    launchWindow.last().time
                },
                isFavorite = favoritesRepository.isFavorite(
                    locationForecastAtActiveLocation.second.id, launchWindow.first().time
                ),
                safetyResult = safetyStatus,
                details = details
            )
        }
    } catch (e: NoNetworkError) {
        Log.w("IsobaricGribForecastRepository", "No network error: ${e.message}")
        throw e
    } catch (e: Exception) {
        Log.w(
            "LocationForecastRepository", "Error fetching next 4 hours forecast: ${e.message}"
        )
        throw e
    }
}
