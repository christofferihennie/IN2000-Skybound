package no.uio.ifi.in2000.team_13.ignis.data.datasource.database

import androidx.room.Database
import androidx.room.RoomDatabase
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.ContactInformation
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.WeatherConditions

@Database(
    entities = [
        Location::class,
        ContactInformation::class,
        WeatherConditions::class
    ],
    version = 3,
    exportSchema = false
)
abstract class IgnisDatabase : RoomDatabase() {
    abstract fun locationsDao(): LocationsDao
    abstract fun contactInformationDao(): ContactInformationDao
    abstract fun weatherConditionsDao(): WeatherConditionsDao
}