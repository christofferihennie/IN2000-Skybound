package no.uio.ifi.in2000.team_13.ignis.service.room

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.ContactInformationDao
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.FavoritesDao
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.IgnisDatabase
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.LaunchWindowInformationDao
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.LocationsDao
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.WeatherConditionsDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.defaultLaunchWindowInformation
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.defaultLocation
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.defaultWeatherConditions
import javax.inject.Singleton

/**
 * Hilt entry point interface for accessing DAOs from the Ignis database.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface IgnisDatabaseDaoEntryPoint {
    fun locationsDao(): LocationsDao
    fun contactInformationDao(): ContactInformationDao
    fun weatherConditionsDao(): WeatherConditionsDao
    fun favoritesDao(): FavoritesDao
    fun launchWindowInformationDao(): LaunchWindowInformationDao
}

/**
 * Dagger Hilt module for providing database and DAO dependencies.
 * Sets up the Room database and exposes DAOs for dependency injection.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Provides a singleton instance of the Ignis Room database.
     * Also inserts default location and weather conditions on database creation.
     *
     * @param appContext The application context.
     * @return The [IgnisDatabase] instance.
     */
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): IgnisDatabase =
        Room.databaseBuilder(
            appContext, IgnisDatabase::class.java, "ignis_database"
        ).fallbackToDestructiveMigration(false).addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val appContextSafe = appContext.applicationContext
                val entryPoint = EntryPointAccessors.fromApplication(
                    appContextSafe, IgnisDatabaseDaoEntryPoint::class.java
                )
                CoroutineScope(Dispatchers.IO).launch {
                    entryPoint.locationsDao().insertLocation(defaultLocation)
                    entryPoint.weatherConditionsDao()
                        .insertWeatherCondition(defaultWeatherConditions)
                    entryPoint.launchWindowInformationDao()
                        .insertLaunchWindowInformation(defaultLaunchWindowInformation)
                }
            }
        }).build()

    /**
     * Provides the LocationsDao from the database.
     *
     * @param database The [IgnisDatabase] instance.
     * @return The [LocationsDao].
     */
    @Provides
    fun provideLocationsDao(database: IgnisDatabase) = database.locationsDao()

    /**
     * Provides the ContactInformationDao from the database.
     *
     * @param database The [IgnisDatabase] instance.
     * @return The [ContactInformationDao].
     */
    @Provides
    fun provideContactInformationDao(database: IgnisDatabase) = database.contactInformationDao()

    /**
     * Provides the WeatherConditionsDao from the database.
     *
     * @param database The [IgnisDatabase] instance.
     * @return The [WeatherConditionsDao].
     */
    @Provides
    fun provideWeatherConditionsDao(database: IgnisDatabase) = database.weatherConditionsDao()

    /**
     * Provides the FavoritesDao from the database.
     *
     * @param database The [IgnisDatabase] instance.
     * @return The [FavoritesDao].
     */
    @Provides
    fun provideFavoritesDao(database: IgnisDatabase) = database.favoritesDao()

    /**
     * Provides the GribDataCacheDao from the database.
     *
     * @param database The [IgnisDatabase] instance.
     * @return The GribDataCacheDao.
     */
    @Provides
    fun provideGribDataCacheDao(database: IgnisDatabase) = database.gribDataCacheDao()

    /**
     * Provides the LaunchWindowInformationDao from the database.
     *
     * @param database The [IgnisDatabase] instance.
     * @return The [LaunchWindowInformationDao].
     */
    @Provides
    fun provideLaunchWindowInformationDao(database: IgnisDatabase) =
        database.launchWindowInformationDao()
}
