package no.uio.ifi.in2000.team_13.ignis

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Clock
import kotlinx.io.IOException
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.FavoritesDao
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.IgnisDatabase
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavoritesDatabaseTest {
    private lateinit var favoritesDao: FavoritesDao
    private lateinit var db: IgnisDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, IgnisDatabase::class.java
        ).build()
        favoritesDao = db.favoritesDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun testInsertAndReadFromFavoritesDb() = runBlocking {
        val location = Location(
            locationName = "Test Location",
            latitude = 1.0,
            longitude = 2.0,
            isActive = true
        )

        // Insert a location into the database
        db.locationsDao().insertLocation(location)
        val locationId = db.locationsDao().getLocationByName("Test Location")?.id
            ?: throw Exception("Location ID should not be null")

        val favorite = Favorites(
            locationId = locationId,
            launchWindowColor = "green",
            launchWindow = Clock.System.now().toEpochMilliseconds()
        )
        favoritesDao.insertFavorite(favorite)

        val getAllFavorites = favoritesDao.getAllFavorites()
        assert(getAllFavorites.isNotEmpty()) { "Favorites list should not be empty" }
        assert(getAllFavorites[0].location.id == locationId) {
            "Location ID should be $locationId"
        }
    }

    @Test
    @Throws(Exception::class)
    fun testDeleteFromFavoritesDb() = runBlocking {
        val location = Location(
            locationName = "Test Location",
            latitude = 1.0,
            longitude = 2.0,
            isActive = true
        )

        // Insert a location into the database
        db.locationsDao().insertLocation(location)
        val locationId = db.locationsDao().getLocationByName("Test Location")?.id
            ?: throw Exception("Location ID should not be null")

        val favorite = Favorites(
            locationId = locationId,
            launchWindowColor = "green",
            launchWindow = Clock.System.now().toEpochMilliseconds()
        )
        favoritesDao.insertFavorite(favorite)
        val getFavorite = favoritesDao.getAllFavorites()[0].favorites[0]

        // Delete the favorite from the database
        favoritesDao.deleteFavorite(getFavorite)

        val getAllFavorites = favoritesDao.getAllFavorites().first().favorites
        assert(getAllFavorites.isEmpty()) { "Favorites list should be empty" }
    }

    @Test
    @Throws(Exception::class)
    fun testUpdateFavoritesDb() = runBlocking {
        val location = Location(
            locationName = "Test Location",
            latitude = 1.0,
            longitude = 2.0,
            isActive = true
        )

        // Insert a location into the database
        db.locationsDao().insertLocation(location)
        val locationId = db.locationsDao().getLocationByName("Test Location")?.id
            ?: throw Exception("Location ID should not be null")

        val favorite = Favorites(
            locationId = locationId,
            launchWindowColor = "green",
            launchWindow = Clock.System.now().toEpochMilliseconds()
        )
        favoritesDao.insertFavorite(favorite)

        val getFavorite = favoritesDao.getAllFavorites()[0].favorites[0]
        val updatedFavorite = getFavorite.copy(launchWindowColor = "red")
        favoritesDao.updateFavorite(updatedFavorite)

        val updatedGetFavorite =
            favoritesDao.getFavoritesByLocationId(locationId)[0].favorites[0]
        assert(updatedGetFavorite.launchWindowColor == "red") {
            "Launch window color should be red"
        }
    }

    @Test
    @Throws(Exception::class)
    fun testGetFavoritesByLocationId() = runBlocking {
        val location = Location(
            locationName = "Test Location",
            latitude = 1.0,
            longitude = 2.0,
            isActive = true
        )

        // Insert a location into the database
        db.locationsDao().insertLocation(location)
        val locationId = db.locationsDao().getLocationByName("Test Location")?.id
            ?: throw Exception("Location ID should not be null")

        val favorite = Favorites(
            locationId = locationId,
            launchWindowColor = "green",
            launchWindow = Clock.System.now().toEpochMilliseconds()
        )
        favoritesDao.insertFavorite(favorite)

        val getFavoritesByLocationId =
            favoritesDao.getFavoritesByLocationId(locationId)[0].favorites
        assert(getFavoritesByLocationId.isNotEmpty()) { "Favorites list should not be empty" }
    }
}