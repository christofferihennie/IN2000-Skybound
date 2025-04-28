package no.uio.ifi.in2000.team_13.ignis.data.datasource.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.FavoritesWithLocation

@Dao
interface FavoritesDao {
    @Transaction
    @Query("SELECT * FROM location")
    suspend fun getAllFavorites(): List<FavoritesWithLocation>

    @Transaction
    @Query("SELECT * FROM location WHERE id = :locationId")
    suspend fun getFavoritesByLocationId(locationId: Long): List<FavoritesWithLocation>

    @Insert
    suspend fun insertFavorite(favorite: Favorites)

    @Update
    suspend fun updateFavorite(favorite: Favorites)

    @Delete
    suspend fun deleteFavorite(favorite: Favorites)
}