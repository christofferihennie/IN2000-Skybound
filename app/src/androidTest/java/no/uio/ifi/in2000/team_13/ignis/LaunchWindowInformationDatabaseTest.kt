package no.uio.ifi.in2000.team_13.ignis

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import kotlinx.io.IOException
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.IgnisDatabase
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.LaunchWindowInformationDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.defaultLaunchWindowInformation
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LaunchWindowInformationDatabaseTest {
    private lateinit var launchWindowInformationDao: LaunchWindowInformationDao
    private lateinit var db: IgnisDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, IgnisDatabase::class.java
        ).build()
        launchWindowInformationDao = db.launchWindowInformationDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun testInsertAndReadFromLaunchWindowInformationDb() = runBlocking {
        val launchWindowInformation = defaultLaunchWindowInformation
        launchWindowInformationDao.insertLaunchWindowInformation(launchWindowInformation)

        val retrievedLaunchWindowInformation =
            launchWindowInformationDao.getLaunchWindow()

        assert(retrievedLaunchWindowInformation != null)
        assert(retrievedLaunchWindowInformation?.launchWindowFromTime == 0)
        assert(retrievedLaunchWindowInformation?.launchWindowToTime == 2359)
    }

    @Test
    @Throws(Exception::class)
    fun testUpdateMaxRocketHeight() = runBlocking {
        val launchWindowInformation = defaultLaunchWindowInformation
        launchWindowInformationDao.insertLaunchWindowInformation(launchWindowInformation)

        launchWindowInformationDao.updateMaxRocketHeight(5000)
        val maxHeight = launchWindowInformationDao.getMaxRocketHeight()

        assert(maxHeight == 5000)
    }

    @Test
    @Throws(Exception::class)
    fun testUpdateLaunchWindow() = runBlocking {
        val launchWindowInformation = defaultLaunchWindowInformation
        launchWindowInformationDao.insertLaunchWindowInformation(launchWindowInformation)

        launchWindowInformationDao.setFromTime(1200)
        launchWindowInformationDao.setToTime(1800)
        val launchWindow = launchWindowInformationDao.getLaunchWindow()

        assert(launchWindow?.launchWindowFromTime == 1200)
        assert(launchWindow?.launchWindowToTime == 1800)
    }

    @Test
    @Throws(Exception::class)
    fun testDefaultLaunchWindowInformation() = runBlocking {
        val launchWindowInformation = defaultLaunchWindowInformation
        launchWindowInformationDao.insertLaunchWindowInformation(launchWindowInformation)

        val retrievedLaunchWindowInformation =
            launchWindowInformationDao.getLaunchWindow()

        assert(retrievedLaunchWindowInformation != null)
        assert(retrievedLaunchWindowInformation?.launchWindowFromTime == 0)
        assert(retrievedLaunchWindowInformation?.launchWindowToTime == 2359)
    }

    @Test
    @Throws(Exception::class)
    fun testGetMaxRocketHeight() = runBlocking {
        val launchWindowInformation = defaultLaunchWindowInformation
        launchWindowInformationDao.insertLaunchWindowInformation(launchWindowInformation)

        val maxHeight = launchWindowInformationDao.getMaxRocketHeight()

        assert(maxHeight == 10_000)
    }
}