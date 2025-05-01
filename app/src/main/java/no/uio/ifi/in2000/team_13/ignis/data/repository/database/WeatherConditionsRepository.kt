package no.uio.ifi.in2000.team_13.ignis.data.repository.database

import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.WeatherConditionsDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.WeatherConditions
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.defaultWeatherConditions
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherConditionsRepository @Inject constructor(
    private val weatherConditionsDao: WeatherConditionsDao
) {
    suspend fun getWeatherConditions(): WeatherConditions {
        val weatherConditions = weatherConditionsDao.getWeatherConditions()

        // If there are none in the database, insert default values
        if (weatherConditions == null) insertDefaultValues()

        return weatherConditionsDao.getWeatherConditions()
            ?: throw Exception("There occurred an error while fetching the weather conditions.\n Try again later or contact support.")
    }

    suspend fun updateWeatherCondition(weatherConditions: WeatherConditions) =
        weatherConditionsDao.updateWeatherCondition(weatherConditions)

    suspend fun resetWeatherConditions(id: Long): WeatherConditions {
        weatherConditionsDao.updateWeatherCondition(defaultWeatherConditions.copy(id = id))

        return weatherConditionsDao.getWeatherConditions()
            ?: throw Exception("There occurred an error while fetching the weather conditions.\n Try again later or contact support.")
    }

    private suspend fun insertDefaultValues() =
        weatherConditionsDao.insertWeatherCondition(defaultWeatherConditions)
}