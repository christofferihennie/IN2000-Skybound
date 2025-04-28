package no.uio.ifi.in2000.team_13.ignis.model.databaseTables

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Favorites(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val locationId: Long,
    val launchWindow: Long,
    val launchWindowColor: String,
)
