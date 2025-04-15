package no.uio.ifi.in2000.team_13.ignis.ui.settings.contactInformation.contactDetails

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
class ContactDetailsViewModel @Inject constructor(private val contactInformationRepository: ContactInformationRepository) :
    ViewModel() {

    data class ContactDetailsUiState(
        val contactInformation: ContactInformation? = null,
        val error: String? = null,
        val isLoading: Boolean = false
    )

    private val _uiState: MutableStateFlow<ContactDetailsUiState> =
        MutableStateFlow(ContactDetailsUiState())
    val uiState: StateFlow<ContactDetailsUiState> = _uiState.asStateFlow()

    fun getContactInformation(contactId: Long) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }

                val contactInformation =
                    contactInformationRepository.getContactInformationById(contactId)

                Log.d("ContactDetailsViewModel", "Contact information: $contactInformation")

                _uiState.update {
                    it.copy(
                        contactInformation = contactInformation
                    )
                }
            } catch (e: Exception) {
                _uiState.value = ContactDetailsUiState(
                    error = e.message,
                )
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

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

    fun updateContactInformation(name: String, email: String, phone: String, dismiss: () -> Unit) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                if (uiState.value.contactInformation?.id == null) {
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

                    _uiState.value = ContactDetailsUiState(
                        error = "Email or Phone number is not valid",
                    )

                    return@launch
                }

                val newContactInformation = ContactInformation(
                    id = uiState.value.contactInformation!!.id,
                    name = name,
                    email = email,
                    phone = phone,
                    role = "Contact"
                )

                contactInformationRepository.updateContactInformation(newContactInformation)
                dismiss()
            } catch (e: Exception) {
                _uiState.value = ContactDetailsUiState(
                    error = e.message,
                )
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

}