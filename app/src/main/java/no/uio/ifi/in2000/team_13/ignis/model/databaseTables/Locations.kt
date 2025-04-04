package no.uio.ifi.in2000.team_13.ignis.model.databaseTables

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Locations(
    @PrimaryKey val uid: Int,
    @ColumnInfo(name = "location_name") val locationName: String,
    @ColumnInfo(name = "Latitude") val latitude: Double,
    @ColumnInfo(name = "Longitude") val longitude: Double,
)