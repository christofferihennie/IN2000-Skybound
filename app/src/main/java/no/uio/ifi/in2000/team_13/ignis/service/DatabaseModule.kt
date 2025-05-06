package no.uio.ifi.in2000.team_13.ignis.service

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
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.LocationsDao
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.WeatherConditionsDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.defaultLocation
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.defaultWeatherConditions
import javax.inject.Singleton

@EntryPoint
@InstallIn(SingletonComponent::class)
interface IgnisDatabaseDaoEntryPoint {
    fun locationsDao(): LocationsDao
    fun contactInformationDao(): ContactInformationDao
    fun weatherConditionsDao(): WeatherConditionsDao
    fun favoritesDao(): FavoritesDao
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): IgnisDatabase =
        Room.databaseBuilder(
            appContext, IgnisDatabase::class.java, "ignis_database"
        ).fallbackToDestructiveMigration().addCallback(object : RoomDatabase.Callback() {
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
                }
            }
        }).build()


    @Provides
    fun provideLocationsDao(database: IgnisDatabase) = database.locationsDao()

    @Provides
    fun provideContactInformationDao(database: IgnisDatabase) = database.contactInformationDao()

    @Provides
    fun provideWeatherConditionsDao(database: IgnisDatabase) = database.weatherConditionsDao()

    @Provides
    fun provideFavoritesDao(database: IgnisDatabase) = database.favoritesDao()

    @Provides
    fun provideGribDataCacheDao(database: IgnisDatabase) = database.gribDataCacheDao()
}