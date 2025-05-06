package no.uio.ifi.in2000.team_13.ignis.service

import android.util.Log
import kotlinx.serialization.Serializable
import ucar.nc2.dt.grid.GeoGrid
import ucar.nc2.dt.grid.GridDataset
import ucar.unidata.geoloc.LatLonPoint
import java.io.File
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Service for reading and processing isobaric GRIB meteorological data.
 * Provides methods to extract temperature, wind, and wind shear at various pressure levels
 * for a specific geographic location.
 */
class ReadIsobaricGribData @Inject constructor() {

    /**
     * Data class representing meteorological data at a specific pressure level.
     *
     * @property pressureLevel The pressure level in hPa.
     * @property temperature The temperature at the pressure level in Kelvin.
     * @property windU The U component of wind (zonal, m/s).
     * @property windV The V component of wind (meridional, m/s).
     * @property shearWind The wind shear rate (m/s per km) between this and the previous level.
     * @property windDirection The wind direction in degrees (meteorological "from").
     * @property windSpeed The wind speed in m/s.
     */
    @Serializable
    data class MeteorologyData(
        val pressureLevel: Double,
        val temperature: Double,
        val windU: Double?,
        val windV: Double?,
        val shearWind: Double?,
        val windDirection: Double? = calculateWindDirection(windU, windV),
        val windSpeed: Double? = calculateWindSpeed(windU, windV),
    )

    /**
     * Companion object containing constants and utility functions for wind calculations.
     */
    companion object {
        private const val GAS_CONSTANT = 8.31446
        private const val MOLAR_MASS_OF_AIR = 0.0289644
        private const val GRAVITATIONAL_ACCELERATION = 9.80665

        /**
         * Calculates the wind direction in degrees from U and V wind components.
         *
         * @param windU The U component of wind.
         * @param windV The V component of wind.
         * @return The wind direction in degrees, or null if inputs are null.
         */
        fun calculateWindDirection(windU: Double?, windV: Double?): Double? {
            if (windU == null || windV == null) return null
            return Math.toDegrees(atan2(windU, windV))
        }

        /**
         * Calculates the wind speed from U and V wind components.
         *
         * @param windU The U component of wind.
         * @param windV The V component of wind.
         * @return The wind speed in m/s, or null if inputs are null.
         */
        fun calculateWindSpeed(windU: Double?, windV: Double?): Double? {
            if (windU == null || windV == null) return null
            return hypot(windU, windV)
        }
    }

    /**
     * Estimates the altitude based on pressure level, temperature, and ground level pressure.
     * Uses the barometric formula to calculate the approximate height in meters.
     *
     * @param pressureLevel The pressure level in hPa.
     * @param temperature The temperature at the pressure level in Kelvin.
     * @param groundPressure The pressure at ground level in hPa.
     * @return The estimated height in meters.
     */
    fun estimateHeight(
        pressureLevel: Double, temperature: Double, groundPressure: Double
    ): Double {
        return -(GAS_CONSTANT * temperature) / (MOLAR_MASS_OF_AIR * GRAVITATIONAL_ACCELERATION) * ln(
            pressureLevel / groundPressure
        )
    }

    /**
     * Reads meteorological data from a GRIB file for a specific location across all available
     * pressure levels.
     *
     * @param gribFile The GRIB file to read data from.
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return List of meteorological data at each pressure level for the specified location.
     * @throws Exception If there is an error reading the GRIB file or processing the data.
     */
    fun readIsobaricGribFileForecastAtLocation(
        gribFile: File, lat: Double, lon: Double
    ): List<MeteorologyData> {
        val forecastData: MutableList<MeteorologyData> = mutableListOf()

        try {
            GridDataset.open(gribFile.absolutePath).use { dataset ->
                val point: LatLonPoint = LatLonPoint.create(lat, lon)

                val tempGrid = dataset.findGridByName("Temperature_isobaric")
                val windUGrid = dataset.findGridByName("u-component_of_wind_isobaric")
                val windVGrid = dataset.findGridByName("v-component_of_wind_isobaric")


                if (tempGrid == null && windUGrid == null && windVGrid == null) {
                    throw IllegalArgumentException("No temperature or wind variables found")
                }

                val pressureLevels = getPressureLevels(tempGrid ?: windUGrid ?: windVGrid!!)

                if (pressureLevels.isEmpty()) {
                    throw IllegalArgumentException("No pressure levels found")
                }

                pressureLevels.forEachIndexed { index, level ->

                    val temperatureKelvin = getValueAtLocation(tempGrid!!, point, index)
                    val windU = getValueAtLocation(windUGrid!!, point, index)
                    val windV = getValueAtLocation(windVGrid!!, point, index)

                    if (temperatureKelvin != null) {
                        forecastData.add(
                            MeteorologyData(
                                pressureLevel = level,
                                temperature = temperatureKelvin,
                                windU = windU,
                                windV = windV,
                                shearWind = null
                            )
                        )
                    } else {
                        Log.w(
                            "ReadIsobaricGribData",
                            "Skipping level $level - temperature value is null"
                        )
                    }
                }

                // Calculate shear wind for each level
                forecastData.forEachIndexed { index, data ->
                    if (index == 0) return@forEachIndexed

                    val lowerLevel = forecastData[index - 1]
                    val upperLevel = data

                    // Assume pressure level at ground is 1013.25 hPa
                    val pressureAtGroundLevel = 1013.25

                    val shearWind = calculateShearWind(
                        lowerLevelWindSpeed = lowerLevel.windSpeed ?: 0.0,
                        lowerLevelWindDirection = lowerLevel.windDirection ?: 0.0,
                        lowerLevelHeight = estimateHeight(
                            pressureLevel = lowerLevel.pressureLevel,
                            temperature = lowerLevel.temperature,
                            groundPressure = pressureAtGroundLevel
                        ).toInt(),
                        upperLevelWindSpeed = upperLevel.windSpeed ?: 0.0,
                        upperLevelWindDirection = upperLevel.windDirection ?: 0.0,
                        upperLevelHeight = estimateHeight(
                            pressureLevel = upperLevel.pressureLevel,
                            temperature = upperLevel.temperature,
                            groundPressure = pressureAtGroundLevel
                        ).toInt()
                    )

                    forecastData[index] = upperLevel.copy(shearWind = shearWind)
                }
            }
        } catch (e: Exception) {
            throw Exception(e)
        }

        return forecastData
    }

    /**
     * Calculates the wind shear rate (m/s per km) between two levels.
     *
     * @param lowerLevelWindSpeed Wind speed at lower level (m/s).
     * @param lowerLevelWindDirection Wind direction at lower level (degrees, meteorological "from").
     * @param lowerLevelHeight Height at lower level (meters).
     * @param upperLevelWindSpeed Wind speed at upper level (m/s).
     * @param upperLevelWindDirection Wind direction at upper level (degrees, meteorological "from").
     * @param upperLevelHeight Height at upper level (meters).
     * @return Shear rate in m/s per km.
     */
    fun calculateShearWind(
        lowerLevelWindSpeed: Double,
        lowerLevelWindDirection: Double,
        lowerLevelHeight: Int,
        upperLevelWindSpeed: Double,
        upperLevelWindDirection: Double,
        upperLevelHeight: Int
    ): Double {
        // Convert wind directions from degrees to radians
        val d1 = Math.toRadians(lowerLevelWindDirection)
        val d2 = Math.toRadians(upperLevelWindDirection)

        // Calculate U and V components (meteorological convention)
        val u1 = -lowerLevelWindSpeed * sin(d1)
        val v1 = -lowerLevelWindSpeed * cos(d1)
        val u2 = -upperLevelWindSpeed * sin(d2)
        val v2 = -upperLevelWindSpeed * cos(d2)

        // Shear vector components
        val deltaU = u2 - u1
        val deltaV = v2 - v1

        // Shear magnitude (m/s)
        val shearMagnitude = sqrt(deltaU * deltaU + deltaV * deltaV)

        // Height difference (meters)
        val deltaZ = abs(upperLevelHeight - lowerLevelHeight)

        // Convert height difference to kilometers
        val heightDifferenceKm = deltaZ / 1000.0

        // Shear rate (m/s per km)
        return if (heightDifferenceKm != 0.0) shearMagnitude / heightDifferenceKm else 0.0
    }

    /**
     * Extracts pressure levels from a GeoGrid.
     *
     * @param grid The GeoGrid containing pressure level data.
     * @return List of pressure levels in hPa, or empty list if no pressure levels are found.
     */
    private fun getPressureLevels(grid: GeoGrid): List<Double> {
        return grid.coordinateSystem.verticalAxis?.let { verticalAxis ->
            val axisName = verticalAxis.name?.lowercase()

            if (axisName != null && !axisName.contains("pressure") && !axisName.contains("isobaric")) {
                Log.w(
                    "ReadIsobaricGribData",
                    "Warning: Vertical axis may not be pressure. Axis name: $axisName"
                )
            }

            (0 until verticalAxis.size).map { verticalAxis.getCoordValue(it.toInt()) / 100.0 }
        } ?: emptyList()
    }

    /**
     * Retrieves a specific meteorological value at a given location and pressure level index.
     *
     * @param grid The GeoGrid containing the meteorological data.
     * @param point The latitude/longitude point for which to retrieve data.
     * @param levelIndex The index of the pressure level.
     * @return The value at the specified location and level, or null if not available.
     */
    fun getValueAtLocation(
        grid: GeoGrid, point: LatLonPoint, levelIndex: Int
    ): Double? {
        return try {

            // Check if the grid has a vertical dimension
            val hasVertical = grid.zDimension != null
            if (!hasVertical && levelIndex > 0)
                null

            val geoCS = grid.coordinateSystem

            // Get grid information for debugging
            val gridBounds =
                "Lat: [${geoCS.yHorizAxis.minValue}-${geoCS.yHorizAxis.maxValue}], " +
                        "Lon: [${geoCS.xHorizAxis.minValue}-${geoCS.xHorizAxis.maxValue}]"
            Log.d(
                "ReadIsobaricGribData",
                "Grid bounds: $gridBounds, Point: ${point.latitude}, ${point.longitude}",
            )

            // Try with original coordinates
            var dataIndex = geoCS.findXYindexFromLatLon(point.latitude, point.longitude, null)
            Log.d("ReadIsobaricGribData", "XYIndex: ${dataIndex[0]}, ${dataIndex[1]}")


            // If not found, try with normalized longitude
            if (dataIndex[0] < 0 || dataIndex[1] < 0) {
                // Normalize longitude to 0-360 range
                val normLon = (point.longitude % 360 + 360) % 360
                dataIndex = geoCS.findXYindexFromLatLon(normLon, point.latitude, null)
                Log.d("ReadIsobaricGribData", "Normalized longitude: $normLon")
            }

            // If still not found, find nearest point
            if (dataIndex[0] < 0 || dataIndex[1] < 0) {
                Log.w(
                    "ReadIsobaricGribData",
                    "Point (x=${dataIndex[0]}, y=${dataIndex[1]}) not found in grid"
                )

                // Find nearest valid point (simplified approach)
                val latIdx = (geoCS.yHorizAxis.size / 2).coerceAtLeast(0).toInt()
                val lonIdx = (geoCS.xHorizAxis.size / 2).coerceAtLeast(0).toInt()
                dataIndex = intArrayOf(lonIdx, latIdx)
                Log.d(
                    "ReadIsobaricGribData",
                    "Using nearest point: x=${dataIndex[0]}, y=${dataIndex[1]}"
                )
            } else {
                Log.w(
                    "ReadIsobaricGribData",
                    "Found grid indices: x=${dataIndex[0]}, y=${dataIndex[1]}"
                )
            }

            // Get vertical level
            val vertLevel = if (hasVertical) {
                levelIndex.coerceIn(0, grid.zDimension.length - 1)
            } else {
                0
            }

            val timeIndex = 0 // First time step
            val value =
                grid.readDataSlice(timeIndex, vertLevel, dataIndex[1], dataIndex[0]).getDouble(0)

            value
        } catch (e: Exception) {
            Log.e(
                "ReadIsobaricGribData",
                "Error getting value from grid ${grid.name}: ${e.message}",
            )
            null
        }
    }
}
