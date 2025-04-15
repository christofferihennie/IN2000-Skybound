package no.uio.ifi.in2000.team_13.ignis.data.datasource.database

import androidx.room.Database
import androidx.room.RoomDatabase
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.ContactInformation
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location

@Database(
    entities = [
        Location::class,
        ContactInformation::class
    ],
    version = 2,
    exportSchema = false
)
abstract class IgnisDatabase : RoomDatabase() {
    abstract fun locationsDao(): LocationsDao
    abstract fun contactInformationDao(): ContactInformationDaoDataSource
}