package no.uio.ifi.in2000.team_13.ignis.ui.launch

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
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import javax.inject.Inject

@HiltViewModel
class LaunchScreenViewModel @Inject constructor(
    private val locationForecastRepository: LocationForecastRepository,
    private val locationsRepository: LocationsRepository
) : ViewModel() {
    data class LaunchScreenUiState(
        val isLoading: Boolean = false,
        val errorMessage: String = "",
        val launchWindowForecast: List<LaunchWindowForecast> = emptyList(),
        val location: Location? = null
    )

    private val _uiState: MutableStateFlow<LaunchScreenUiState> =
        MutableStateFlow(LaunchScreenUiState())

    val uiState: StateFlow<LaunchScreenUiState> = _uiState.asStateFlow()

    init {
        fetchQuickViewForecast()
    }

    fun fetchQuickViewForecast() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val location: Location? = locationsRepository.getActiveLocation()
                Log.d("HomeScreenViewModel", "Location: $location")

                val launchWindowForecast: List<LaunchWindowForecast> =
                    locationForecastRepository.getLaunchWindowsGroupedBy4Hours(
                        lat = location?.latitude ?: 0.0,
                        lon = location?.longitude ?: 0.0
                    )

                _uiState.update {
                    it.copy(
                        launchWindowForecast = launchWindowForecast,
                        location = location
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Unknown error") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}