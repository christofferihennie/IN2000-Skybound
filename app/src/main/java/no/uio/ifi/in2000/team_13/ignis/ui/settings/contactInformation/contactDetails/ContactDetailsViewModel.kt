package no.uio.ifi.in2000.team_13.ignis.ui.settings.contactInformation.contactDetails

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.ContactInformationRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.ContactInformation
import no.uio.ifi.in2000.team_13.ignis.ui.utils.UiState
import javax.inject.Inject

@HiltViewModel
class ContactDetailsViewModel @Inject constructor(private val contactInformationRepository: ContactInformationRepository) :
    ViewModel() {

    private val _uiState: MutableStateFlow<UiState<ContactInformation?>> =
        MutableStateFlow(UiState())
    val uiState = _uiState.asStateFlow()

    /**
     * Fetches contact information by ID and updates the UI state.
     *
     * @param contactId The ID of the contact to fetch.
     */
    fun getContactInformation(contactId: Long) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }

                val contactInformation =
                    contactInformationRepository.getContactInformationById(contactId)

                Log.d("ContactDetailsViewModel", "Contact information: $contactInformation")

                _uiState.update {
                    it.copy(
                        data = contactInformation
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Deletes the specified contact information entry.
     *
     * @param contact The contact information to delete.
     * @param dismiss Callback to invoke after successful deletion.
     */
    fun deleteContactInformation(contact: ContactInformation?, dismiss: () -> Unit) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                if (contact == null) {
                    _uiState.update { it.copy(error = "Contact information not found") }
                    return@launch
                }

                contactInformationRepository.removeContactInformation(contact)
                dismiss()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    /**
     * Updates the contact information entry with new values after validation.
     *
     * @param name The new name for the contact.
     * @param email The new email address for the contact.
     * @param phone The new phone number for the contact.
     * @param dismiss Callback to invoke after successful update.
     */
    fun updateContactInformation(name: String, email: String, phone: String, dismiss: () -> Unit) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                if (uiState.value.data?.id == null) {
                    _uiState.update { it.copy(error = "Contact information not found") }
                    return@launch
                }

                if (!email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
                    || !phone.matches(Regex("^(\\+\\d{2,3})?\\d{8}$"))
                ) {
                    Log.e(
                        "ContactInformationViewModel",
                        "Email ${!email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}"))}"
                    )
                    Log.e(
                        "ContactInformationViewModel",
                        "Phone ${!phone.matches(Regex("^(\\+\\d{2,3})?\\d{8}$"))}"
                    )

                    _uiState.value = UiState(
                        error = "Email or Phone number is not valid",
                    )

                    return@launch
                }

                val newContactInformation = ContactInformation(
                    id = uiState.value.data!!.id,
                    name = name,
                    email = email,
                    phone = phone,
                    role = "Contact"
                )

                contactInformationRepository.updateContactInformation(newContactInformation)
                dismiss()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
