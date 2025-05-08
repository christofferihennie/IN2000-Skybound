package no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast

import android.util.Log
import androidx.compose.ui.util.fastRoundToInt
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.LocationForecastDataSource
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LaunchWindowsInformationRepository
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedFourHourForecast
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LocationForecastResponse
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastInstantData
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastNextHoursDetails
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastNextHoursSummary
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast._LocationForecastTimeseries
import javax.inject.Inject
import kotlin.math.roundToInt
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
    private val launchWindowsInformationRepository: LaunchWindowsInformationRepository
) {

    /**
     * Fetches the full location forecast for the given latitude and longitude.
     *
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return [LocationForecastResponse] containing the forecast data.
     * @throws Exception if fetching fails.
     */
    suspend fun getLocationForecast(lat: Double, lon: Double): LocationForecastResponse {
        return try {
            locationForecastDataSource.fetchNowForecast(lat, lon)
        } catch (e: Exception) {
            Log.e("LocationForecastRepository", "Error fetching location forecast: ${e.message}")
            throw e
        }
    }

    /**
     * Check if launch window are between the given time range.
     *
     * @param windowStartTime The start time of the launch window.
     * @param timeRange The time range to check against.
     * @return True if the launch window is between the given time range, false otherwise.
     */
    fun isLaunchWindowBetween(
        windowStartTime: Instant?, windowEndTime: Instant?, timeRange: Pair<LocalTime, LocalTime>
    ): Boolean {
        if (windowStartTime == null || windowEndTime == null) return false
        if (timeRange.first == timeRange.second) return true
        println("windowStartTime: $windowStartTime, windowEndTime: $windowEndTime")

        val startTime: Int =
            windowStartTime.toLocalDateTime(TimeZone.currentSystemDefault()).time.toSecondOfDay()
        val endTime: Int =
            windowEndTime.toLocalDateTime(TimeZone.currentSystemDefault()).time.toSecondOfDay()

        val timeRangeStart: Int = timeRange.first.toSecondOfDay()
        val timeRangeEnd: Int = timeRange.second.toSecondOfDay()
        val range = timeRangeStart..timeRangeEnd

        println("Start time: $startTime, end time: $endTime, Range: $range")
        val isStartTimeInRange = startTime in range
        val isEndTimeInRange = endTime in range
        println("Is start time in range: $isStartTimeInRange, is end time in range: $isEndTimeInRange")

        return isStartTimeInRange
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

        if (currentGroup.isNotEmpty()) {
            result.add(currentGroup)
        }

        return result
    }

    /**
     * Groups forecast data into 4-hour launch windows and calculates averages for each window.
     *
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return List of [LaunchWindowForecast] objects, each representing a 4-hour window.
     * @throws Exception if fetching or processing fails.
     */
    suspend fun getLaunchWindowsGroupedBy4Hours(
        lat: Double, lon: Double
    ): List<LaunchWindowForecast> {
        return try {
            val launchWindowRange: Pair<LocalTime, LocalTime> =
                launchWindowsInformationRepository.getLaunchWindowTimeRange()
            Log.d("LocationForecastRepository", "Launch window range: $launchWindowRange")
            val locationForecast: LocationForecastResponse = getLocationForecast(lat, lon)

            val launchWindows: List<List<_LocationForecastTimeseries>> =
                groupForecastIntoGroups(locationForecast)

            launchWindows.filter {
                isLaunchWindowBetween(
                    it.first().time, it.last().time, launchWindowRange
                )
            }.map { launchWindow ->
                val firstForecast = launchWindow.first()

                val lastForecastTime =
                    if (launchWindow.last() == launchWindow.first())
                        firstForecast.time.plus(6.hours)
                    else launchWindow.last().time

                val avgTemp = launchWindow.mapNotNull {
                    it.data.instant.details.airTemperature
                }.average().fastRoundToInt()

                val avgHumidity = launchWindow.mapNotNull {
                    it.data.instant.details.relativeHumidity
                }.average().fastRoundToInt()

                val avgWindSpeed = launchWindow.mapNotNull {
                    it.data.instant.details.windSpeed
                }.average().fastRoundToInt()

                val avgWindSpeedOfGust = launchWindow.mapNotNull {
                    it.data.instant.details.windSpeedOfGust
                }.average().fastRoundToInt()

                var avgPrecipitationAmount = launchWindow.mapNotNull {
                    it.data.next1Hours?.details?.precipitationAmount
                        ?: it.data.next6Hours?.details?.precipitationAmount
                }.average()

                avgPrecipitationAmount =
                    if (avgPrecipitationAmount.isNaN()) 0.0 else avgPrecipitationAmount

                val avgDewPointTemperature = launchWindow.mapNotNull {
                    it.data.instant.details.dewPointTemperature
                }.average()

                val avgFogAreaFraction = launchWindow.mapNotNull {
                    it.data.instant.details.fogAreaFraction
                }.average()

                val avgCloudAreaFractionLow = launchWindow.mapNotNull {
                    it.data.instant.details.cloudAreaFractionLow
                }.average()

                val avgCloudAreaFractionMedium = launchWindow.mapNotNull {
                    it.data.instant.details.cloudAreaFractionMedium
                }.average()

                val avgCloudAreaFractionHigh = launchWindow.mapNotNull {
                    it.data.instant.details.cloudAreaFractionHigh
                }.average()

                val groupSymbolCode = firstForecast.data.next1Hours?.summary?.symbolCode
                    ?: firstForecast.data.next6Hours?.summary?.symbolCode ?: "missing_symbol"

                LaunchWindowForecast(
                    fromTime = firstForecast.time,
                    toTime = lastForecastTime,
                    temperature = avgTemp,
                    precipitationAmount = avgPrecipitationAmount,
                    windStrength = avgWindSpeed,
                    windGustStrength = avgWindSpeedOfGust,
                    humidity = avgHumidity,
                    symbolCode = groupSymbolCode,
                    fogFraction = avgFogAreaFraction,
                    dewPoint = avgDewPointTemperature,
                    cloudFractionLow = avgCloudAreaFractionLow,
                    cloudFractionMedium = avgCloudAreaFractionMedium,
                    cloudFractionHigh = avgCloudAreaFractionHigh
                )
            }
        } catch (e: Exception) {
            Log.e(
                "LocationForecastRepository", "Error fetching quick view forecast: ${e.message}"
            )
            throw e
        }
    }

    /**
     * Retrieves a quick view forecast for the given location, providing a summary for each time step.
     *
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return List of [QuickViewForecast] objects.
     * @throws Exception if fetching or processing fails.
     */
    suspend fun getQuickViewForecast(lat: Double, lon: Double): List<QuickViewForecast> {
        return try {
            Log.d("LocationForecastRepository", "Lat: $lat, Lon: $lon")
            val locationForecast: LocationForecastResponse = getLocationForecast(lat, lon)

            locationForecast.properties.timeseries.sortedBy { it.time }.map {
                Log.d("LocationForecastRepository", "Data: $it")
                val instantData: _LocationForecastInstantData = it.data.instant.details
                val nextHourData: _LocationForecastNextHoursDetails? =
                    it.data.next1Hours?.details ?: it.data.next6Hours?.details
                val nextHourSymbolCode: _LocationForecastNextHoursSummary? =
                    it.data.next1Hours?.summary ?: it.data.next6Hours?.summary

                QuickViewForecast(
                    dateTime = it.time,
                    temperature = instantData.airTemperature?.roundToInt() ?: 0,
                    precipitationAmount = nextHourData?.precipitationAmount ?: 0.0,
                    windStrength = instantData.windSpeed?.roundToInt() ?: 0,
                    humidity = instantData.relativeHumidity?.roundToInt() ?: 0,
                    symbolCode = nextHourSymbolCode?.symbolCode ?: "missing_symbol",
                    windDirection = instantData.windFromDirection ?: 0.0,
                    windGust = instantData.windSpeedOfGust ?: 0.0
                )
            }
        } catch (e: Exception) {
            Log.e(
                "LocationForecastRepository", "Error fetching quick view forecast: ${e.message}"
            )
            throw e
        }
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
    suspend fun getPressureAtSeaLevel(time: Instant, lat: Double, lon: Double): Double {
        return try {
            val locationForecast = getLocationForecast(lat, lon)
            val dataAtSelectedTime =
                locationForecast.properties.timeseries.firstOrNull { it.time == time }?.data?.instant?.details

            dataAtSelectedTime?.airPressureAtSeaLevel ?: 1013.25
        } catch (e: Exception) {
            Log.e(
                "LocationForecastRepository", "Error fetching pressure at sea level: ${e.message}"
            )
            throw e
        }
    }

    /**
     * Retrieves a detailed forecast for the next 4 hours starting from the specified time.
     *
     * @param time The [Instant] marking the start of the 4-hour window.
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return List of [DetailedFourHourForecast] objects for each hour in the window.
     * @throws Exception if fetching or processing fails.
     */
    suspend fun getDetailedLaunchWindowForecast(
        time: Instant, lat: Double, lon: Double
    ): List<DetailedFourHourForecast> {
        return try {
            val locationForecast = getLocationForecast(lat, lon)
            val nextHours = locationForecast.properties.timeseries.filter {
                it.time >= time && it.time < time.plus(
                    4, DateTimeUnit.HOUR
                )
            }.sortedBy { it.time }

            nextHours.map {
                val instantData: _LocationForecastInstantData = it.data.instant.details
                val nextHourData: _LocationForecastNextHoursDetails? =
                    it.data.next1Hours?.details ?: it.data.next6Hours?.details

                DetailedFourHourForecast(
                    time = it.time,
                    temperature = instantData.airTemperature ?: 0.0,
                    humidity = instantData.relativeHumidity ?: 0.0,
                    windSpeed = instantData.windSpeed ?: 0.0,
                    windSpeedOfGust = instantData.windSpeedOfGust ?: 0.0,
                    precipitationAmount = nextHourData?.precipitationAmount ?: 0.0,
                    statusSymbol = it.data.next1Hours?.summary?.symbolCode ?: "missing_symbol",
                    fogFraction = instantData.fogAreaFraction ?: 0.0,
                    dewPoint = instantData.dewPointTemperature ?: 0.0,
                    cloudFraction = instantData.cloudAreaFraction ?: 0.0
                )
            }

        } catch (e: Exception) {
            Log.e(
                "LocationForecastRepository", "Error fetching next 4 hours forecast: ${e.message}"
            )
            throw e
        }
    }
}
