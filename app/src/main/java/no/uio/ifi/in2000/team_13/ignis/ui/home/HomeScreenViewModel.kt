package no.uio.ifi.in2000.team_13.ignis.ui.home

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
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast
import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val locationForecastRepository: LocationForecastRepository,
    private val locationsRepository: LocationsRepository
) : ViewModel() {
    data class HomeScreenUiState(
        val isLoading: Boolean = false,
        val errorMessage: String = "",
        val quickViewForecast: List<QuickViewForecast> = emptyList(),
        val location: Location? = null
    )

    private val _uiState: MutableStateFlow<HomeScreenUiState> =
        MutableStateFlow(HomeScreenUiState())

    val uiState: StateFlow<HomeScreenUiState> = _uiState.asStateFlow()

    init {
        fetchQuickViewForecast()
        fetchLocation()
    }

    fun fetchQuickViewForecast() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val quickViewForecast: List<QuickViewForecast> =
                    locationForecastRepository.getQuickViewForecast(
                        lat = _uiState.value.location?.latitude ?: 0.0,
                        lon = _uiState.value.location?.longitude ?: 0.0
                    )

                _uiState.update { it.copy(quickViewForecast = quickViewForecast) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Unknown error") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun fetchLocation() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val location: Location? = locationsRepository.getActiveLocation()
                if (location != null) {
                    _uiState.update { it.copy(location = location) }
                } else {
                    _uiState.update { it.copy(errorMessage = "No active location found") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Unknown error") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}