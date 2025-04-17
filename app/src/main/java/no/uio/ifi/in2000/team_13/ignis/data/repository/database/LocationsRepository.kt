package no.uio.ifi.in2000.team_13.ignis.data.repository.database

import android.util.Log
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.LocationsDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.defaultLocation
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationsRepository @Inject constructor(
    private val locationsDao: LocationsDao
) {
    suspend fun getAllLocations(): List<Location> {
        val allLocations = locationsDao.getAllLocations()

        // If there are none in the database, insert default values
        if (allLocations.isNullOrEmpty()) addLocation(defaultLocation)

        return locationsDao.getAllLocations()
            ?: throw Exception("There occurred an error while fetching the weather conditions.\n Try again later or contact support.")

    }

    suspend fun addLocation(location: Location) = locationsDao.insertLocation(location)

    suspend fun getActiveLocation(): Location? = locationsDao.getActiveLocations().firstOrNull()

    suspend fun setActiveLocation(newActiveLocation: Location) {
        locationsDao.getActiveLocations().forEach { activeLocation ->
            if (activeLocation.isActive) {
                activeLocation.isActive = false
                locationsDao.updateLocation(activeLocation)
            }
        }
        newActiveLocation.isActive = true

        try {
            locationsDao.updateLocation(newActiveLocation)
        } catch (e: Exception) {
            Log.e("LocationsRepository", "Error setting active location: ${e.message}")
            throw e
        }
    }

    suspend fun removeLocation(location: Location) {
        locationsDao.deleteLocation(location)
    }

}
