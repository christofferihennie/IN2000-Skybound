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
import no.uio.ifi.in2000.team_13.ignis.utils.UiState
import javax.inject.Inject

@HiltViewModel
class SettingsScreenViewModel @Inject constructor(
    private val locationsRepository: LocationsRepository
) : ViewModel() {


    private val _uiState: MutableStateFlow<UiState<List<Location>>> =
        MutableStateFlow(UiState(data = emptyList()))
    val uiState: StateFlow<UiState<List<Location>>> = _uiState.asStateFlow()

    init {
        getLocations()
    }

    private fun getLocations() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }

                // Fetch locations from the repository
                val locations = locationsRepository.getAllLocations()
                Log.d("SettingsScreenViewModel", "Fetched locations: $locations")

                _uiState.update { it.copy(data = locations) }

            } catch (e: Exception) {
                Log.e("SettingsScreenViewModel", "Error fetching locations: ${e.message}")
                _uiState.update { it.copy(error = e.message) }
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
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun removeLocation(location: Location) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }

                if ((uiState.value.data?.size ?: 0) <= 1) {
                    return@launch
                }

                locationsRepository.removeLocation(location)

                getLocations()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}






