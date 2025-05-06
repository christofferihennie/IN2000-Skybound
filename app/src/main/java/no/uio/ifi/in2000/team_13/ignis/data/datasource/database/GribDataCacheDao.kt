package no.uio.ifi.in2000.team_13.ignis.data.datasource.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.GribDataCache

@Dao
interface GribDataCacheDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGribDataCache(gribDataCache: GribDataCache)

    @Delete
    suspend fun deleteGribDataCache(gribDataCache: GribDataCache)

    @Query("SELECT * FROM gribdatacache WHERE timeId = :timeId")
    suspend fun fetchGribDataCacheByTimeId(timeId: Long): GribDataCache?

    @Query("SELECT * FROM gribdatacache")
    suspend fun fetchAllGribDataCache(): List<GribDataCache>?
}