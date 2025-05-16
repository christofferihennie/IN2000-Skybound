package no.uio.ifi.in2000.team_13.ignis.data.datasource.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.FavoritesWithLocation

@Dao
interface FavoritesDao {
    @Transaction
    @Query("SELECT * FROM location")
    suspend fun getAllFavorites(): List<FavoritesWithLocation>

    @Query("DELETE FROM favorites WHERE locationId = :locationId AND launchWindow = :launchWindow")
    suspend fun deleteByLocationAndTime(locationId: Long, launchWindow: Instant)

    @Query("SELECT COUNT(*) FROM favorites WHERE locationId = :locationId AND launchWindow = :launchWindow")
    suspend fun favoriteExists(locationId: Long, launchWindow: Instant): Int

    @Query("UPDATE favorites SET launchWindowColor = :newLaunchWindowColor WHERE locationId = :locationId AND launchWindow = :launchWindow")
    suspend fun updateLaunchWindowColor(
        locationId: Long, launchWindow: Instant, newLaunchWindowColor: String
    )

    @Transaction
    @Query("SELECT * FROM location WHERE id = :locationId LIMIT 1")
    suspend fun getFavoritesByLocationId(locationId: Long): FavoritesWithLocation

    @Insert
    suspend fun insertFavorite(favorite: Favorites)

    @Update
    suspend fun updateFavorite(favorite: Favorites)

    @Delete
    suspend fun deleteFavorite(favorite: Favorites)
}