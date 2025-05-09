package no.uio.ifi.in2000.team_13.ignis.model.databaseTables

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class LaunchWindowInformation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "launch_window_from_time") val launchWindowFromTime: Int,
    @ColumnInfo(name = "launch_window_to_time") val launchWindowToTime: Int,
    @ColumnInfo(name = "max_rocket_height") val maxRocketHeight: Int,
)

data class LaunchWindowInformationTime(
    @ColumnInfo(name = "launch_window_from_time") val launchWindowFromTime: Int,
    @ColumnInfo(name = "launch_window_to_time") val launchWindowToTime: Int,
)

val defaultLaunchWindowInformation = LaunchWindowInformation(
    launchWindowFromTime = 0,
    launchWindowToTime = 2359,
    maxRocketHeight = 10_000, // 10 km
)