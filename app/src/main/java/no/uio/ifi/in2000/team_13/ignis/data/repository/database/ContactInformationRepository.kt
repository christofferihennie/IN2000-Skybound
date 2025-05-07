package no.uio.ifi.in2000.team_13.ignis.data.repository.database

import android.util.Log
import no.uio.ifi.in2000.team_13.ignis.data.datasource.database.ContactInformationDao
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.ContactInformation
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing contact information in the local database.
 * Provides methods to add, remove, update, and retrieve contact information.
 *
 * @property contactInformationDao Data access object for contact information.
 */
@Singleton
class ContactInformationRepository @Inject constructor(
    private val contactInformationDao: ContactInformationDao
) {

    /**
     * Retrieves all contact information entries from the database.
     *
     * @return List of [ContactInformation] objects.
     */
    suspend fun getAllContactInformation() = contactInformationDao.getAllContactInformation()

    /**
     * Adds a new contact information entry to the database.
     *
     * @param contactInformation The [ContactInformation] object to add.
     */
    suspend fun addContactInformation(contactInformation: ContactInformation) =
        contactInformationDao.insertContactInformation(contactInformation)

    /**
     * Removes a contact information entry from the database.
     *
     * @param contactInformation The [ContactInformation] object to remove.
     */
    suspend fun removeContactInformation(contactInformation: ContactInformation) =
        contactInformationDao.deleteContactInformation(contactInformation)

    /**
     * Retrieves a contact information entry by its ID.
     *
     * @param id The ID of the contact information.
     * @return The [ContactInformation] object if found, or null otherwise.
     */
    suspend fun getContactInformationById(id: Long): ContactInformation? {
        val queryResponse = contactInformationDao.getContactInformationById(id)
        Log.d("ContactInformationRepository", "Query response: $queryResponse")
        return queryResponse
    }

    /**
     * Updates an existing contact information entry in the database.
     *
     * @param contactInformation The [ContactInformation] object to update.
     */
    suspend fun updateContactInformation(contactInformation: ContactInformation) =
        contactInformationDao.updateContactInformation(contactInformation)
}

