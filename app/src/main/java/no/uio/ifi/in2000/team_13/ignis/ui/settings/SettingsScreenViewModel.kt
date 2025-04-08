package no.uio.ifi.in2000.team_13.ignis.ui.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LocationsRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import javax.inject.Inject

@HiltViewModel
class SettingsScreenViewModel @Inject constructor(
    private val locationsRepository: LocationsRepository
) : ViewModel() {

    data class SettingsUiState(
        val locations: List<Location> = emptyList(),
        val error: String? = null,
        val isLoading: Boolean = false
    )

    private val _uiState: MutableStateFlow<SettingsUiState> = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        getLocations()
    }

    fun getLocations() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                _uiState.value = SettingsUiState(
                    locations = locationsRepository.getAllLocations(),
                    isLoading = false
                )

            } catch (e: Exception) {
                Log.e("SettingsScreenViewModel", "Error fetching locations: ${e.message}")
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun addLocation(locationName: String, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val newLocation = Location(
                    locationName = locationName,
                    latitude = latitude,
                    longitude = longitude,
                    isActive = false
                )
                locationsRepository.addLocation(newLocation)

                getLocations()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun setActive(newActiveLocation: Location) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                locationsRepository.setActiveLocation(newActiveLocation)

                getLocations()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun removeLocation(location: Location) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                locationsRepository.removeLocation(location)

                getLocations()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}






