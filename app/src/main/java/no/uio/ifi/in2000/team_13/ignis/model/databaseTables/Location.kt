package no.uio.ifi.in2000.team_13.ignis.model.databaseTables

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Location(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "location_name") val locationName: String,
    @ColumnInfo(name = "latitude") val latitude: Double,
    @ColumnInfo(name = "longitude") val longitude: Double,
    @ColumnInfo(name = "is_active") var isActive: Boolean,
)

val defaultLocation = Location(
    locationName = "Ole-Johan Dahls hus",
    latitude = 59.9430546948819,
    longitude = 10.717316665124375,
    isActive = true
)
