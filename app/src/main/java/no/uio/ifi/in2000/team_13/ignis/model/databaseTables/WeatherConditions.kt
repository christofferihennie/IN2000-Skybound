package no.uio.ifi.in2000.team_13.ignis.model.databaseTables

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class WeatherConditions(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "max_ground_wind_speed") val maxGroundWindSpeed: Float,
    @ColumnInfo(name = "max_air_wind_speed") val maxAirWindSpeed: Float,
    @ColumnInfo(name = "max_shear_wind_speed") val maxShearWindSpeed: Float,
    @ColumnInfo(name = "max_precipitation") val maxPrecipitation: Float,
    @ColumnInfo(name = "max_dew_point_temperature") val maxDewPointTemperature: Int,
    @ColumnInfo(name = "min_dew_point_temperature") val minDewPointTemperature: Int,
    @ColumnInfo(name = "max_ground_temperature") val maxGroundTemperature: Int,
    @ColumnInfo(name = "min_ground_temperature") val minGroundTemperature: Int,
    @ColumnInfo(name = "ideal_temperature") val idealGroundTemperature: Int,
    @ColumnInfo(name = "max_relative_humidity") val maxRelativeHumidity: Int,
    @ColumnInfo(name = "max_fog_coverage") val maxFogCoverage: Int,
    @ColumnInfo(name = "max_cloud_coverage_low_percentage") val maxCloudCoverageLowPercentage: Int,
    @ColumnInfo(name = "max_cloud_coverage_medium_percentage") val maxCloudCoverageMediumPercentage: Int,
    @ColumnInfo(name = "max_cloud_coverage_high_percentage") val maxCloudCoverageHighPercentage: Int,
    @ColumnInfo(name = "max_rocket_height") val maxRocketHeight: Int,
)

val defaultWeatherConditions = WeatherConditions(
    maxGroundWindSpeed = 8.6f,
    maxAirWindSpeed = 17.2f,
    maxShearWindSpeed = 24.5f,
    maxPrecipitation = 0.0f,
    maxDewPointTemperature = 15,
    minDewPointTemperature = -10,
    maxGroundTemperature = 30,
    minGroundTemperature = -20,
    idealGroundTemperature = 15,
    maxRelativeHumidity = 75,
    maxFogCoverage = 0,
    maxCloudCoverageLowPercentage = 5,
    maxCloudCoverageMediumPercentage = 15,
    maxCloudCoverageHighPercentage = 15,
    maxRocketHeight = 10000, // 10 km
)
