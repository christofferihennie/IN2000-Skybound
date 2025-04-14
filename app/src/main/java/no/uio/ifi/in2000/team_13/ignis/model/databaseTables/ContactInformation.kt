package no.uio.ifi.in2000.team_13.ignis.model.databaseTables

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class ContactInformation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String,
    val role: String
)