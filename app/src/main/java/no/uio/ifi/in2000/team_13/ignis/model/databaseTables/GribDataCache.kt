package no.uio.ifi.in2000.team_13.ignis.model.databaseTables

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class GribDataCache(
    @PrimaryKey() val timeId: Long,
    val filePath: String,
    val updated: Long
)