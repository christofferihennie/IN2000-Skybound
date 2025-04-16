package no.uio.ifi.in2000.team_13.ignis.data.repository.database

import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.WeatherConditionsDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.WeatherConditions
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherConditionsRepository @Inject constructor(
    private val weatherConditionsDao: WeatherConditionsDao
) {
    suspend fun getWeatherConditions(): WeatherConditions =
        weatherConditionsDao.getWeatherConditions()
            ?: throw Exception("No weather conditions found in the database.")

    suspend fun updateWeatherCondition(weatherConditions: WeatherConditions) =
        weatherConditionsDao.updateWeatherCondition(weatherConditions)
}