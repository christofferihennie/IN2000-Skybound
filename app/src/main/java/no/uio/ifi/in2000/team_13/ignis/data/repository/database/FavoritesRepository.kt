package no.uio.ifi.in2000.team_13.ignis.data.repository.database

import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.FavoritesDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.FavoritesWithLocation
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing favorite entries in the local database.
 * Provides methods to add, remove, and retrieve favorite locations.
 *
 * @property favoritesDao Data access object for favorites.
 */
@Singleton
class FavoritesRepository @Inject constructor(
    private val favoritesDao: FavoritesDao
) {

    /**
     * Retrieves favorite entries by location ID from the database.
     *
     * @param locationId The ID of the location.
     * @return List of [Favorites] objects associated with the specified location ID.
     */
    suspend fun getFavoritesByLocationId(locationId: Long): FavoritesWithLocation =
        favoritesDao.getFavoritesByLocationId(locationId)

    /**
     * Checks if the specified window is in the favorites list.
     *
     * @param locationId The ID of the location.
     * @param launchWindow The launch window timestamp.
     * @return True if the launch window is in the favorites list, false otherwise.
     */
    suspend fun isFavorite(locationId: Long, launchWindow: Instant): Boolean =
        favoritesDao.favoriteExists(locationId, launchWindow) > 0

    /**
     * Removes a favorite entry from the database by location ID and launch window.
     *
     * @param locationId The ID of the location.
     * @param launchWindow The launch window timestamp.
     */
    suspend fun removeFavoriteByFields(locationId: Long, launchWindow: Instant) =
        favoritesDao.deleteByLocationAndTime(locationId, launchWindow)

    /**
     * Adds a favorite entry to the database if it does not already exist.
     *
     * @param favorite The [Favorites] object to add.
     */
    suspend fun addFavoriteIfNotExists(favorite: Favorites) {
        val exists = favoritesDao.favoriteExists(
            favorite.locationId, Instant.fromEpochMilliseconds(favorite.launchWindow)
        ) > 0
        if (!exists) {
            favoritesDao.insertFavorite(favorite)
        }
    }

    /**
     * Updates the `launchWindowColor` of a favorite entry based on location ID and launch window timestamp.
     *
     * If the favorite exists, it creates a copy with the new color and updates it in the database.
     *
     * @param locationId The ID of the location associated with the favorite.
     * @param launchWindow The timestamp of the launch window.
     * @param newColor The new color value (typically reflects updated safety category).
     */
    suspend fun updateFavoriteColor(locationId: Long, launchWindow: Instant, newColor: String) =
        favoritesDao.updateLaunchWindowColor(locationId, launchWindow, newColor)

}
