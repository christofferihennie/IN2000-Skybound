package no.uio.ifi.in2000.team_13.ignis.data.repository.database

import android.util.Log
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.LocationsDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.defaultLocation
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing location entries in the local database.
 * Provides methods to add, remove, update, and retrieve locations, including handling the active location.
 *
 * @property locationsDao Data access object for locations.
 */
@Singleton
class LocationsRepository @Inject constructor(
    private val locationsDao: LocationsDao
) {
    /**
     * Retrieves all location entries from the database.
     * If the database is empty, inserts a default location.
     *
     * @return List of [Location] objects.
     * @throws Exception if fetching locations fails.
     */
    suspend fun getAllLocations(): List<Location> {
        val allLocations = locationsDao.getAllLocations()

        // If there are none in the database, insert default values
        if (allLocations.isNullOrEmpty()) addLocation(defaultLocation)

        return locationsDao.getAllLocations()
            ?: throw Exception("There occurred an error while fetching the weather conditions.\n Try again later or contact support.")

    }

    /**
     * Adds a new location entry to the database.
     *
     * @param location The [Location] object to add.
     */
    suspend fun addLocation(location: Location) = locationsDao.insertLocation(location)

    /**
     * Retrieves the currently active location from the database.
     *
     * @return The active [Location] object, or null if none is active.
     */
    suspend fun getActiveLocation(): Location {
        return try {
            locationsDao.getActiveLocations().first()
        } catch (e: NullPointerException) {
            Log.w("LocationsRepository", "No active location found: ${e.message}")
            addLocation(defaultLocation)
            locationsDao.getActiveLocations().first()
        } catch (e: Exception) {
            Log.e("LocationsRepository", "Error fetching active location: ${e.message}")
            Location(
                locationName = "Error Location",
                latitude = 0.0,
                longitude = 0.0,
                isActive = false,
                id = 0
            )
        }
    }

    /**
     * Sets the specified location as the active location.
     * Deactivates any previously active location.
     *
     * @param newActiveLocation The [Location] object to set as active.
     * @throws Exception if updating the active location fails.
     */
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

    /**
     * Removes a location entry from the database.
     *
     * @param location The [Location] object to remove.
     */
    suspend fun removeLocation(location: Location) {
        locationsDao.deleteLocation(location)
    }

}
