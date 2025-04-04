package no.uio.ifi.in2000.team_13.ignis.model.databaseTables

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class LaunchParameters(
    @PrimaryKey val uid: Int,
    @ColumnInfo(name = "rocket") val rocket: Int,
    @ColumnInfo(name = "max_wind_at_ground") val maxWindAtGround: Double,
    @ColumnInfo(name = "max_precipitation") val precipitation: Double,
)