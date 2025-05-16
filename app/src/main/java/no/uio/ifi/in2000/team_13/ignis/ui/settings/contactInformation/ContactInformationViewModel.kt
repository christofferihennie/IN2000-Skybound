package no.uio.ifi.in2000.team_13.ignis.ui.settings.contactInformation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.ContactInformationRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.ContactInformation
import javax.inject.Inject

@HiltViewModel
class ContactInformationViewModel @Inject constructor(private val contactInformationRepository: ContactInformationRepository) :
    ViewModel() {

    data class ContactInformationUiState(
        val contactInformation: List<ContactInformation> = emptyList(),
        val error: String? = null,
        val isSuccessful: Boolean = false,
        val isLoading: Boolean = false
    )

    private val _uiState: MutableStateFlow<ContactInformationUiState> =
        MutableStateFlow(ContactInformationUiState())
    val uiState: StateFlow<ContactInformationUiState> = _uiState.asStateFlow()

    init {
        getContactInformation()
    }

    /**
     * Fetches all contact information from the repository and updates the UI state.
     */
    fun getContactInformation() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                _uiState.value = ContactInformationUiState(
                    contactInformation = contactInformationRepository.getAllContactInformation(),
                )
            } catch (e: Exception) {
                _uiState.value = ContactInformationUiState(
                    error = e.message,
                )
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Adds a new contact information entry after validating email and phone.
     *
     * @param name Name of the contact.
     * @param email Email address of the contact.
     * @param phone Phone number of the contact.
     */
    fun addContactInformation(name: String, email: String, phone: String) {
        viewModelScope.launch {
            try {
                val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                val phoneRegex = Regex("^(\\+\\d{2,3})?(\\d{3}|\\d{8})$")
                if (!email.matches(emailRegex) || !phone.matches(phoneRegex)) {
                    Log.e(
                        "ContactInformationViewModel", "Email ${email.matches(emailRegex)}"
                    )
                    Log.e(
                        "ContactInformationViewModel", "Phone ${phone.matches(phoneRegex)}"
                    )

                    throw Exception("Email or Phone number is not valid")
                }

                val newContactInformation = ContactInformation(
                    name = name, email = email, phone = phone, role = "Contact"
                )
                contactInformationRepository.addContactInformation(newContactInformation)
                val updatedContactInformation =
                    contactInformationRepository.getAllContactInformation()

                _uiState.update {
                    it.copy(
                        contactInformation = updatedContactInformation,
                        isSuccessful = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isSuccessful = false) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Resets the isSuccessful flag in the UI state.
     */
    fun resetSuccessful() {
        _uiState.update { it.copy(isSuccessful = false) }
    }
}
