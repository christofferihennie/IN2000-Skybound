package no.uio.ifi.in2000.team_13.ignis.data.repository.database

import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.FavoritesDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoritesRepository @Inject constructor(private val favoritesDao: FavoritesDao) {

    suspend fun getAllFavorites() = favoritesDao.getAllFavorites()

    suspend fun removeFavoriteByFields(locationId: Long, launchWindow: Long) {
        favoritesDao.deleteByLocationAndTime(locationId, launchWindow)
    }
    suspend fun addFavoriteIfNotExists(favorite: Favorites) {
        val exists = favoritesDao.favoriteExists(favorite.locationId, favorite.launchWindow) > 0
        if (!exists) {
            favoritesDao.insertFavorite(favorite)
        }
    }



    suspend fun getAllFavoritesByLocationId(locationId: Long) =
        favoritesDao.getFavoritesByLocationId(locationId)

    suspend fun addFavorite(favorite: Favorites) = favoritesDao.insertFavorite(favorite)

    suspend fun removeFavorite(favorite: Favorites) =
        favoritesDao.deleteFavorite(favorite)
}