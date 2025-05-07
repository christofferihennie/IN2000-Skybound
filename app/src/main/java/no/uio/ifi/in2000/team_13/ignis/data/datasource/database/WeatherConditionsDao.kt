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

    @Query("SELECT max_rocket_height from WeatherConditions LIMIT 1")
    suspend fun getMaxRocketHeight(): Int?

    @Query("UPDATE WeatherConditions SET max_rocket_height = :maxRocketHeight")
    suspend fun updateMaxRocketHeight(maxRocketHeight: Int)

    @Update
    suspend fun updateWeatherCondition(weatherConditions: WeatherConditions)
}