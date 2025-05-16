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
import kotlinx.datetime.LocalTime
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LaunchWindowsInformationRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LocationsRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.ui.utils.UiState
import javax.inject.Inject

@HiltViewModel
class SettingsScreenViewModel @Inject constructor(
    private val locationsRepository: LocationsRepository,
    private val launchWindowsInformationRepository: LaunchWindowsInformationRepository
) : ViewModel() {

    data class SettingsData(
        val locations: List<Location> = emptyList(),
        val fromTime: LocalTime = LocalTime(0, 0),
        val toTime: LocalTime = LocalTime(0, 0),
        val height: Int = 0,
    )

    private val _uiState: MutableStateFlow<UiState<SettingsData>> =
        MutableStateFlow(UiState(data = SettingsData()))
    val uiState: StateFlow<UiState<SettingsData>> = _uiState.asStateFlow()

    init {
        getLocations()
        getHeight()
        getTimeRange()
    }

    /**
     * Fetches all locations from the repository and updates the UI state.
     */
    private fun getLocations() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }

                // Fetch locations from the repository
                val locations = locationsRepository.getAllLocations()
                Log.d("SettingsScreenViewModel", "Fetched locations: $locations")

                _uiState.update { it.copy(data = it.data?.copy(locations = locations)) }

            } catch (e: Exception) {
                Log.e("SettingsScreenViewModel", "Error fetching locations: ${e.message}")
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Adds a new location to the repository and refreshes the locations list.
     *
     * @param locationName The name of the new location.
     * @param latitude The latitude of the new location.
     * @param longitude The longitude of the new location.
     */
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

    /**
     * Sets the specified location as the active location.
     *
     * @param newActiveLocation The location to set as active.
     */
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

    /**
     * Removes a location from the repository if it is not the only or active location.
     *
     * @param location The location to remove.
     */
    fun removeLocation(location: Location) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }

                if ((uiState.value.data?.locations?.size ?: 0) <= 1) {
                    _uiState.update { it.copy(error = "You need at least one location") }
                    return@launch
                }
                if (location.isActive) {
                    _uiState.update { it.copy(error = "You cannot remove the active location") }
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

    /**
     * Fetches the maximum rocket height from the repository and updates the UI state.
     */
    private fun getHeight() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val height = launchWindowsInformationRepository.getMaxRocketHeight()
                Log.d("SettingsScreenViewModel", "Fetched height: $height")

                _uiState.update { it.copy(data = it.data?.copy(height = height)) }
            } catch (e: Exception) {
                Log.e("SettingsScreenViewModel", "Error fetching height: ${e.message}")
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Updates the maximum rocket height in the repository.
     *
     * @param newHeight The new maximum rocket height.
     */
    fun setHeight(newHeight: Int) {
        viewModelScope.launch {
            try {
                launchWindowsInformationRepository.updateMaxRocketHeight(newHeight)
            } catch (e: Exception) {
                Log.e("SettingsScreenViewModel", "Error saving height: ${e.message}")
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Clears the current error message from the UI state.
     */
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * Fetches the launch window time range from the repository and updates the UI state.
     */
    fun getTimeRange() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val timeRange = launchWindowsInformationRepository.getLaunchWindowTimeRange()
                Log.d("SettingsScreenViewModel", "Fetched time range: $timeRange")

                _uiState.update {
                    it.copy(
                        data = it.data?.copy(
                            fromTime = timeRange.first,
                            toTime = timeRange.second
                        )
                    )
                }
            } catch (e: Exception) {
                Log.e("SettingsScreenViewModel", "Error fetching time range: ${e.message}")
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Sets the start time of the launch window and updates the repository.
     *
     * @param newFromTime The new start time for the launch window.
     */
    fun setFromTime(newFromTime: LocalTime) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(data = it.data?.copy(fromTime = newFromTime)) }
                launchWindowsInformationRepository.setFromTime(newFromTime)
            } catch (e: Exception) {
                Log.e("SettingsScreenViewModel", "Error saving from time: ${e.message}")
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    /**
     * Sets the end time of the launch window and updates the repository.
     *
     * @param newToTime The new end time for the launch window.
     */
    fun setToTime(newToTime: LocalTime) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(data = it.data?.copy(toTime = newToTime)) }
                launchWindowsInformationRepository.setToTime(newToTime)
            } catch (e: Exception) {
                Log.e("SettingsScreenViewModel", "Error saving to time: ${e.message}")
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}
