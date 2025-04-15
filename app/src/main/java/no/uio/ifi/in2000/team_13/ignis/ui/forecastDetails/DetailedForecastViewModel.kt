package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LocationsRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedFourHourForecast
import javax.inject.Inject

@HiltViewModel
class DetailedForecastViewModel @Inject constructor(
    private val locationForecastRepository: LocationForecastRepository,
    private val locationsRepository: LocationsRepository
) : ViewModel() {
    data class DetailedForecastUiState(
        val isLoading: Boolean = false,
        val fourHours: Boolean = true,
        val errorMessage: String = "",
        val locationName: String = "",
        val detailedFourHourForecast: List<DetailedFourHourForecast> = emptyList(),
    )

    private val _uiState: MutableStateFlow<DetailedForecastUiState> =
        MutableStateFlow(DetailedForecastUiState())
    val uiState: StateFlow<DetailedForecastUiState> = _uiState.asStateFlow()

    fun getDetailedFourHourForecast(time: Instant) {
        try {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }

                // Get coordinates
                val coordinates = locationsRepository.getActiveLocation()

                // Fetch the detailed forecast from the repository
                val data = locationForecastRepository.getDetailedLaunchWindowForecast(
                    time,
                    coordinates?.latitude ?: 0.0,
                    coordinates?.longitude ?: 0.0
                )

                _uiState.value = DetailedForecastUiState(
                    isLoading = false,
                    errorMessage = "",
                    locationName = coordinates?.locationName ?: "Unknown",
                    detailedFourHourForecast = data
                )
            }
        } catch (e: Exception) {
            Log.e("DetailedForecastViewModel", "Error fetching detailed) forecast:${e.message}")
            _uiState.value = DetailedForecastUiState(
                isLoading = false,
                errorMessage = e.message ?: "Unknown error",
                locationName = "Error",
                detailedFourHourForecast = emptyList()
            )
        }
    }

    fun toggleForecastType() {
        _uiState.update { currentState ->
            currentState.copy(fourHours = !currentState.fourHours)
        }
    }
}