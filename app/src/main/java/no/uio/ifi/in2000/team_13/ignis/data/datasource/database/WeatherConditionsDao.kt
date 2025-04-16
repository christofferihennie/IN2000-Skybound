package no.uio.ifi.in2000.team_13.ignis.data.datasource.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.WeatherConditions

@Dao
interface WeatherConditionsDao {
    @Insert
    suspend fun insertWeatherCondition(weatherConditions: WeatherConditions)

    @Query("SELECT * FROM WeatherConditions LIMIT 1")
    suspend fun getWeatherConditions(): WeatherConditions?

    @Update
    suspend fun updateWeatherCondition(weatherConditions: WeatherConditions)
}