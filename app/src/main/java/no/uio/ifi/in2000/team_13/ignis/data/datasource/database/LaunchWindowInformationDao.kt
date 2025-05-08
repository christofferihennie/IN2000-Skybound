package no.uio.ifi.in2000.team_13.ignis.data.datasource.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.LaunchWindowInformation
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.LaunchWindowInformationTime

@Dao
interface LaunchWindowInformationDao {
    @Query("SELECT max_rocket_height from LaunchWindowInformation LIMIT 1")
    suspend fun getMaxRocketHeight(): Int?

    @Query("UPDATE LaunchWindowInformation SET max_rocket_height = :maxRocketHeight")
    suspend fun updateMaxRocketHeight(maxRocketHeight: Int)

    @Query("SELECT launch_window_from_time, launch_window_to_time from LaunchWindowInformation LIMIT 1")
    suspend fun getLaunchWindow(): LaunchWindowInformationTime?

    @Query("UPDATE LaunchWindowInformation SET launch_window_from_time = :fromTime")
    suspend fun setFromTime(fromTime: Int)

    @Query("UPDATE LaunchWindowInformation SET launch_window_to_time = :toTime")
    suspend fun setToTime(toTime: Int)

    @Insert(onConflict = REPLACE)
    suspend fun insertLaunchWindowInformation(launchWindowInformation: LaunchWindowInformation)
}