package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails

import IsobaricGribForecastData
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
import no.uio.ifi.in2000.team_13.ignis.data.repository.isobaricGribForecast.IsobaricGribForecastRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedFourHourForecast
import javax.inject.Inject
import kotlin.time.Duration.Companion.hours

@HiltViewModel
class DetailedForecastViewModel @Inject constructor(
    private val locationForecastRepository: LocationForecastRepository,
    private val locationsRepository: LocationsRepository,
    private val isobaricGribForecastRepository: IsobaricGribForecastRepository
) : ViewModel() {
    data class DetailedForecastUiState(
        val isLoading: Boolean = false,
        val fourHours: Boolean = true,
        val errorMessage: String = "",
        val locationName: String = "",
        val gribForecast: List<IsobaricGribForecastData>? = null,
        val detailedFourHourForecast: List<DetailedFourHourForecast> = emptyList(),
        val locationCoordinates: Location? = null,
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

                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        errorMessage = "",
                        locationName = coordinates?.locationName ?: "Unknown",
                        detailedFourHourForecast = data
                    )
                }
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

    fun getThreeHourIsobaricForecast(time: Instant) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }

                val coordinates = locationsRepository.getActiveLocation()

                val forecastList = uiState.value.detailedFourHourForecast

                val startTime = forecastList.first().time
                val endTime = forecastList.lastOrNull()?.time ?: (startTime + 4.hours)

                val data = isobaricGribForecastRepository.findRelevantGrib(
                    coordinates?.latitude ?: 0.0,
                    coordinates?.longitude ?: 0.0,
                    startTime,
                    endTime
                )
                if (data != null) {
                    _uiState.update { current ->
                        current.copy(
                            errorMessage = "",
                            locationName = coordinates?.locationName ?: "Unknown",
                            gribForecast = data.forecast,
                            locationCoordinates = coordinates,
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.update { current ->
                        current.copy(
                            errorMessage = "",
                            locationName = coordinates?.locationName ?: "Unknown",
                            gribForecast = emptyList(),
                            locationCoordinates = coordinates,
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e("GribForecastViewModel", "Error fetching IsobaricGribData: ${e.message}")

                _uiState.update { it.copy(errorMessage = e.message ?: "Unknown error") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }

        }
    }

    fun toggleForecastType() {
        _uiState.update { currentState ->
            currentState.copy(fourHours = !currentState.fourHours)
        }
    }
}