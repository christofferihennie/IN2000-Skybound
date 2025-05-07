package no.uio.ifi.in2000.team_13.ignis.data.repository.database

import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.WeatherConditionsDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.WeatherConditions
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.defaultWeatherConditions
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing weather conditions in the local database.
 * Provides methods to retrieve, update, and reset weather conditions.
 *
 * @property weatherConditionsDao Data access object for weather conditions.
 */
@Singleton
class WeatherConditionsRepository @Inject constructor(
    private val weatherConditionsDao: WeatherConditionsDao
) {
    /**
     * Retrieves the current weather conditions from the database.
     * If none exist, inserts default values.
     *
     * @return The [WeatherConditions] object.
     * @throws Exception if fetching weather conditions fails.
     */
    suspend fun getWeatherConditions(): WeatherConditions {
        val weatherConditions = weatherConditionsDao.getWeatherConditions()

        // If there are none in the database, insert default values
        if (weatherConditions == null) insertDefaultValues()

        return weatherConditionsDao.getWeatherConditions()
            ?: throw Exception("There occurred an error while fetching the weather conditions.\n Try again later or contact support.")
    }

    /**
     * Updates the weather conditions in the database.
     *
     * @param weatherConditions The [WeatherConditions] object to update.
     */
    suspend fun updateWeatherCondition(weatherConditions: WeatherConditions) =
        weatherConditionsDao.updateWeatherCondition(weatherConditions)

    /**
     * Resets the weather conditions to default values for the given ID.
     *
     * @param id The ID for which to reset the weather conditions.
     * @return The reset [WeatherConditions] object.
     * @throws Exception if fetching weather conditions fails after reset.
     */
    suspend fun resetWeatherConditions(id: Long): WeatherConditions {
        weatherConditionsDao.updateWeatherCondition(defaultWeatherConditions.copy(id = id))

        return weatherConditionsDao.getWeatherConditions()
            ?: throw Exception("There occurred an error while fetching the weather conditions.\n Try again later or contact support.")
    }

    /**
     * Inserts default weather condition values into the database.
     */
    private suspend fun insertDefaultValues() =
        weatherConditionsDao.insertWeatherCondition(defaultWeatherConditions)

    /**
     * Retrieves the maximum rocket height from the database, or 10_000 meters if not set.
     *
     * @return The maximum rocket height in meters.
     */
    suspend fun getMaxRocketHeight(): Int {
        val maxHeight = weatherConditionsDao.getMaxRocketHeight()
        return maxHeight ?: 10_000
    }

    /**
     * Updates the maximum rocket height in the database.
     *
     * @param maxRocketHeight The new maximum rocket height in meters.
     */
    suspend fun updateMaxRocketHeight(maxRocketHeight: Int) =
        weatherConditionsDao.updateMaxRocketHeight(maxRocketHeight)
}
