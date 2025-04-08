package no.uio.ifi.in2000.team_13.ignis.data.datasource.database

import androidx.room.Database
import androidx.room.RoomDatabase
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location

@Database(
    entities = [
        Location::class,
    ],
    version = 1,
    exportSchema = false
)
abstract class IgnisDatabase : RoomDatabase() {
    abstract fun locationsDao(): LocationsDao
}