package no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team_13.ignis.data.repository.isobaricGribForecast.IsobaricGribForecastRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LocationsRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.isobaricGribForecast.AvailableGribFiles
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast
import javax.inject.Inject

@HiltViewModel
class WeatherForecastScreenViewModel @Inject constructor(
    private val locationForecastRepository: LocationForecastRepository,
    private val locationsRepository: LocationsRepository,
    private val isobaricGribForecastRepository: IsobaricGribForecastRepository
) : ViewModel() {
    data class WeatherForecastUiState(
        val isLoading: Boolean = false,
        val errorMessage: String = "",
        val quickViewForecast: List<QuickViewForecast> = emptyList(),
        val quickViewGribFiles: List<AvailableGribFiles> = emptyList(),
        val location: Location? = null,
    )

    private val _uiState: MutableStateFlow<WeatherForecastUiState> =
        MutableStateFlow(WeatherForecastUiState())

    val uiState: StateFlow<WeatherForecastUiState> = _uiState.asStateFlow()

    init {
        fetchQuickViewForecast()
        fetchAvailableGribFileList()
    }

    fun fetchQuickViewForecast() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val location: Location? = locationsRepository.getActiveLocation()
                val quickViewForecast: List<QuickViewForecast> =
                    locationForecastRepository.getQuickViewForecast(
                        location?.latitude ?: 0.0,
                        location?.longitude ?: 0.0
                    )

                _uiState.update {
                    it.copy(
                        quickViewForecast = quickViewForecast.take(72),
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

    fun fetchAvailableGribFileList(){
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val location: Location? = locationsRepository.getActiveLocation()
                val quickViewGribFiles: List<AvailableGribFiles> =
                    isobaricGribForecastRepository.getQuickViewGribFileList(
                        location?.latitude ?: 0.0,
                        location?.longitude ?: 0.0
                    )

                _uiState.update {
                    it.copy(
                        quickViewGribFiles = quickViewGribFiles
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
