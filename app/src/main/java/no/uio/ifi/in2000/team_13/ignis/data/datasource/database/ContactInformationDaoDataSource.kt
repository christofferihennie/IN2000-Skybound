package no.uio.ifi.in2000.team_13.ignis.data.datasource.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.ContactInformation

@Dao
interface ContactInformationDaoDataSource {
    @Insert
    suspend fun insertContactInformation(contactInformation: ContactInformation)

    @Delete
    suspend fun deleteContactInformation(contactInformation: ContactInformation)

    @Query("SELECT * FROM ContactInformation")
    suspend fun getAllContactInformation(): List<ContactInformation>

    @Query("SELECT * FROM ContactInformation WHERE id = :id LIMIT 1")
    suspend fun getContactInformationById(id: Long): ContactInformation?

    @Update
    suspend fun updateContactInformation(contactInformation: ContactInformation)
}