package no.uio.ifi.in2000.team_13.ignis.data.repository.database

import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.GribDataCacheDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.GribDataCache
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing GRIB data cache in the local database.
 * Provides methods to add, retrieve, and remove GRIB file cache entries.
 *
 * @property dataCacheDao Data access object for GRIB data cache operations
 */
@Singleton
class GribDataCacheRepository @Inject constructor(private val dataCacheDao: GribDataCacheDao) {

    /**
     * Retrieves all GRIB data cache entries from the database.
     *
     * @return A list of all GribDataCache entries or null if none are found
     */
    suspend fun getAllGribDataCache(): List<GribDataCache>? = dataCacheDao.fetchAllGribDataCache()

    /**
     * Retrieves a specific GRIB data cache entry by its time ID.
     *
     * @param timeId The time instant to look up in the cache
     * @return The matching GribDataCache entry or null if not found
     */
    suspend fun getGribDataCacheByTimeId(timeId: Instant): GribDataCache? =
        dataCacheDao.fetchGribDataCacheByTimeId(timeId.toEpochMilliseconds())

    /**
     * Adds a new GRIB data cache entry to the database.
     *
     * @param time The time instant associated with the GRIB data
     * @param filePath The path to the cached GRIB file
     * @param updated The timestamp when the GRIB data was last updated
     */
    suspend fun addGribDataCache(time: Instant, filePath: String, updated: Instant): Unit =
        dataCacheDao.insertGribDataCache(
            GribDataCache(
                timeId = time.toEpochMilliseconds(),
                filePath = filePath,
                updated = updated.toEpochMilliseconds()
            )
        )

    /**
     * Removes a GRIB data cache entry from the database.
     *
     * @param gribDataCache The GribDataCache entry to be removed
     */
    suspend fun removeGribDataCache(gribDataCache: GribDataCache): Unit =
        dataCacheDao.deleteGribDataCache(gribDataCache)
}
