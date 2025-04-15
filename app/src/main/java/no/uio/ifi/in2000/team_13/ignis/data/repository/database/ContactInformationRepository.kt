package no.uio.ifi.in2000.team_13.ignis.data.repository.database;

import android.util.Log
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.ContactInformationDaoDataSource
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.ContactInformation
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactInformationRepository @Inject constructor(private val contactInformationDao: ContactInformationDaoDataSource) {

    suspend fun getAllContactInformation() = contactInformationDao.getAllContactInformation()

    suspend fun addContactInformation(contactInformation: ContactInformation) =
        contactInformationDao.insertContactInformation(contactInformation)

    suspend fun removeContactInformation(contactInformation: ContactInformation) =
        contactInformationDao.deleteContactInformation(contactInformation)

    suspend fun getContactInformationById(id: Long): ContactInformation? {
        val queryResponse = contactInformationDao.getContactInformationById(id)
        Log.d("ContactInformationRepository", "Query response: $queryResponse")
        return queryResponse
    }

    suspend fun updateContactInformation(contactInformation: ContactInformation) =
        contactInformationDao.updateContactInformation(contactInformation)
}
