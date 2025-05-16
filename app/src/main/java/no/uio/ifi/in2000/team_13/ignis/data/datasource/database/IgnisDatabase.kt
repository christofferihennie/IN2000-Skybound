package no.uio.ifi.in2000.team_13.ignis.data.datasource.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.ContactInformation
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.GribDataCache
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.LaunchWindowInformation
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.WeatherConditions
import no.uio.ifi.in2000.team_13.ignis.service.room.DatabaseTypeConverters

@Database(
    entities = [
        Location::class,
        ContactInformation::class,
        WeatherConditions::class,
        Favorites::class,
        GribDataCache::class,
        LaunchWindowInformation::class
    ],
    version = 9,
    exportSchema = false
)
@TypeConverters(DatabaseTypeConverters::class)
abstract class IgnisDatabase : RoomDatabase() {
    abstract fun locationsDao(): LocationsDao
    abstract fun contactInformationDao(): ContactInformationDao
    abstract fun weatherConditionsDao(): WeatherConditionsDao
    abstract fun favoritesDao(): FavoritesDao
    abstract fun gribDataCacheDao(): GribDataCacheDao
    abstract fun launchWindowInformationDao(): LaunchWindowInformationDao
}