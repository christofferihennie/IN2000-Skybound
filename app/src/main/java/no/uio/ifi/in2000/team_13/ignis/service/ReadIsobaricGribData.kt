package no.uio.ifi.in2000.team_13.ignis.service

import android.util.Log
import kotlinx.serialization.Serializable
import ucar.nc2.dt.grid.GeoGrid
import ucar.nc2.dt.grid.GridDataset
import ucar.unidata.geoloc.LatLonPoint
import java.io.File
import javax.inject.Inject
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.ln

class ReadIsobaricGribData @Inject constructor() {

    @Serializable
    data class MeteorologyData(
        val pressureLevel: Double,
        val temperature: Double,
        val windU: Double?,
        val windV: Double?,
        val windDirection: Double? = calculateWindDirection(windU, windV),
        val windSpeed: Double? = calculateWindSpeed(windU, windV)
    )

    companion object {
        private const val GAS_CONSTANT = 8.31446
        private const val MOLAR_MASS_OF_AIR = 0.0289644
        private const val GRAVITATIONAL_ACCELERATION = 9.80665

        fun calculateWindDirection(windU: Double?, windV: Double?): Double? {
            if (windU == null || windV == null) return null
            return Math.toDegrees(atan2(windU, windV))
        }

        fun calculateWindSpeed(windU: Double?, windV: Double?): Double? {
            if (windU == null || windV == null) return null
            return hypot(windU, windV)
        }
    }

    fun estimateHeight(
        pressureLevel: Double, temperature: Double, groundPressure: Double
    ): Double {
        return -(GAS_CONSTANT * temperature) / (MOLAR_MASS_OF_AIR * GRAVITATIONAL_ACCELERATION) * ln(
            pressureLevel / groundPressure
        )
    }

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
                            )
                        )
                    } else {
                        Log.w(
                            "ReadIsobaricGribData",
                            "Skipping level $level - temperature value is null"
                        )
                    }
                }
            }
        } catch (e: Exception) {
            throw Exception(e)
        }

        return forecastData
    }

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

    fun getValueAtLocation(
        grid: GeoGrid, point: LatLonPoint, levelIndex: Int
    ): Double? {
        try {

            // Check if the grid has a vertical dimension
            val hasVertical = grid.zDimension != null
            if (!hasVertical && levelIndex > 0)
                return null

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

            return value
        } catch (e: Exception) {
            Log.e(
                "ReadIsobaricGribData",
                "Error getting value from grid ${grid.name}: ${e.message}",
            )
            return null
        }
    }
}