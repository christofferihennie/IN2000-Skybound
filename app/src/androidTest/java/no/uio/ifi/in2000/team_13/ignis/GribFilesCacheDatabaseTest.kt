package no.uio.ifi.in2000.team_13.ignis

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import kotlinx.io.IOException
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.GribDataCacheDao
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.IgnisDatabase
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.GribDataCache
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GribFilesCacheDatabaseTest {
    private lateinit var gribDataCacheDao: GribDataCacheDao
    private lateinit var db: IgnisDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, IgnisDatabase::class.java
        ).build()
        gribDataCacheDao = db.gribDataCacheDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun testInsertAndReadFromGribDataCacheDb() = runBlocking {
        val gribDataCache = GribDataCache(
            timeId = 1234567890L,
            filePath = "/path/to/grib/file.grib",
            updated = System.currentTimeMillis()
        )

        // Insert a cache entry into the database
        gribDataCacheDao.insertGribDataCache(gribDataCache)

        // Retrieve the cache entry
        val cachedData = gribDataCacheDao.fetchGribDataCacheByTimeId(1234567890L)

        assert(cachedData != null) { "Cache entry should not be null" }
        assert(cachedData?.timeId == 1234567890L) { "TimeId should be 1234567890" }
        assert(cachedData?.filePath == "/path/to/grib/file.grib") { "FilePath should match" }
    }

    @Test
    @Throws(Exception::class)
    fun testDeleteFromGribDataCacheDb() = runBlocking {
        val gribDataCache = GribDataCache(
            timeId = 1234567890L,
            filePath = "/path/to/grib/file.grib",
            updated = System.currentTimeMillis()
        )

        // Insert a cache entry into the database
        gribDataCacheDao.insertGribDataCache(gribDataCache)

        // Verify it was inserted
        val beforeDelete = gribDataCacheDao.fetchGribDataCacheByTimeId(1234567890L)
        assert(beforeDelete != null) { "Cache entry should exist before deletion" }

        // Delete the cache entry
        gribDataCacheDao.deleteGribDataCache(gribDataCache)

        // Verify it was deleted
        val afterDelete = gribDataCacheDao.fetchGribDataCacheByTimeId(1234567890L)
        assert(afterDelete == null) { "Cache entry should be null after deletion" }
    }

    @Test
    @Throws(Exception::class)
    fun testReplaceGribDataCacheEntry() = runBlocking {
        val originalCache = GribDataCache(
            timeId = 1234567890L,
            filePath = "/path/to/original/file.grib",
            updated = System.currentTimeMillis()
        )

        // Insert the original cache entry
        gribDataCacheDao.insertGribDataCache(originalCache)

        // Create an updated version with the same timeId
        val updatedCache = GribDataCache(
            timeId = 1234567890L,
            filePath = "/path/to/updated/file.grib",
            updated = System.currentTimeMillis() + 1000 // ensure newer timestamp
        )

        // Insert the updated version (should replace the original)
        gribDataCacheDao.insertGribDataCache(updatedCache)

        // Retrieve the cache entry
        val cachedData = gribDataCacheDao.fetchGribDataCacheByTimeId(1234567890L)

        assert(cachedData?.filePath == "/path/to/updated/file.grib") {
            "FilePath should be updated to the new value"
        }
    }

    @Test
    @Throws(Exception::class)
    fun testFetchAllGribDataCache() = runBlocking {
        val cacheEntry1 = GribDataCache(
            timeId = 1111111111L,
            filePath = "/path/to/file1.grib",
            updated = System.currentTimeMillis()
        )

        val cacheEntry2 = GribDataCache(
            timeId = 2222222222L,
            filePath = "/path/to/file2.grib",
            updated = System.currentTimeMillis()
        )

        // Insert multiple cache entries
        gribDataCacheDao.insertGribDataCache(cacheEntry1)
        gribDataCacheDao.insertGribDataCache(cacheEntry2)

        // Fetch all cache entries
        val allEntries = gribDataCacheDao.fetchAllGribDataCache()

        assert(allEntries != null) { "Cache entries list should not be null" }
        assert(allEntries?.size == 2) { "There should be 2 cache entries" }

        // Verify both entries exist in the result
        val timeIds = allEntries?.map { it.timeId } ?: emptyList()
        assert(timeIds.contains(1111111111L)) { "List should contain first entry" }
        assert(timeIds.contains(2222222222L)) { "List should contain second entry" }
    }
}
