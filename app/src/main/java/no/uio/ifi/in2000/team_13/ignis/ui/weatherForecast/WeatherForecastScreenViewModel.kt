package no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast
import no.uio.ifi.in2000.team_13.ignis.utils.SimpleCoordinateStorage
import javax.inject.Inject

@HiltViewModel
class WeatherForecastScreenViewModel @Inject constructor(
    private val locationForecastRepository: LocationForecastRepository,
    private val simpleCoordinateStorage: SimpleCoordinateStorage
) : ViewModel() {
    data class WeatherForecastUiState(
        val isLoading: Boolean = false,
        val errorMessage: String = "",
        val quickViewForecast: List<QuickViewForecast> = emptyList(),
        val coordinates: Pair<Double, Double> = Pair(0.0, 0.0)
    )

    private val _uiState: MutableStateFlow<WeatherForecastUiState> =
        MutableStateFlow(WeatherForecastUiState(coordinates = simpleCoordinateStorage.getCoordinates()))

    val uiState: StateFlow<WeatherForecastUiState> = _uiState.asStateFlow()

    init {
        fetchQuickViewForecast()
    }

    fun fetchQuickViewForecast() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val quickViewForecast: List<QuickViewForecast> =
                    locationForecastRepository.getQuickViewForecast(
                        simpleCoordinateStorage.getCoordinates().first,
                        simpleCoordinateStorage.getCoordinates().second
                    )

                _uiState.update { it.copy(quickViewForecast = quickViewForecast) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Unknown error") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }


}