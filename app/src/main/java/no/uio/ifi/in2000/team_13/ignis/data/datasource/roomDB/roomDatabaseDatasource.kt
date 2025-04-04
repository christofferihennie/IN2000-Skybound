package no.uio.ifi.in2000.team_13.ignis.data.datasource.roomDB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Locations
import javax.inject.Inject

@Dao
interface LocationsDao {
    @Insert
    fun insertLocation(location: Locations)

    @Delete
    fun deleteLocation(location: Locations)

    @Query("SELECT * FROM locations")
    fun getAllLocations(): List<Locations>

    @Query("SELECT * FROM locations WHERE location_name = :locationName")
    fun getLocationByName(locationName: String): Locations?

    @Update
    fun updateLocation(location: Locations)
}

class roomDatabaseDatasource @Inject constructor() {


}