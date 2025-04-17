package no.uio.ifi.in2000.team_13.ignis.data.datasource.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location

@Dao
interface LocationsDao {
    @Insert
    suspend fun insertLocation(location: Location)

    @Delete
    suspend fun deleteLocation(location: Location)

    @Query("SELECT * FROM location")
    suspend fun getAllLocations(): List<Location>?

    @Query("SELECT * FROM location WHERE location_name = :locationName")
    suspend fun getLocationByName(locationName: String): Location?

    @Query("SELECT * FROM location WHERE is_active = 1")
    suspend fun getActiveLocations(): List<Location>

    @Update
    suspend fun updateLocation(location: Location)
}
