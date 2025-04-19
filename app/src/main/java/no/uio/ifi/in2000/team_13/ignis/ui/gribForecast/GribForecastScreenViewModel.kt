package no.uio.ifi.in2000.team_13.ignis.ui.gribForecast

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
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import javax.inject.Inject

@HiltViewModel
class GribForecastScreenViewModel @Inject constructor(
    private val locationRepository: LocationsRepository,
    private val isobaricGribForecastRepository: IsobaricGribForecastRepository
) : ViewModel() {
    data class GribForecastUiState(
        val isLoading: Boolean = false,
        val errorMessage: String = "",
        val locationName: String = "",
        val gribForecast: List<IsobaricGribForecastData> = emptyList(),
        val locationCordinates: Location? = null,
        val time: Instant? = null
    )

    private val _uiState: MutableStateFlow<GribForecastUiState> =
        MutableStateFlow(GribForecastUiState())
    val uiState: StateFlow<GribForecastUiState> = _uiState.asStateFlow()


    fun getThreeHourIsobaricForecast(time: Instant) {
        try {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }

                val coordinates = locationRepository.getActiveLocation()

                val data = isobaricGribForecastRepository.getIsobaricGribForecast(
                    time,
                    coordinates?.latitude ?: 0.0,
                    coordinates?.longitude ?: 0.0
                )
                // Can move logic to isobaricrepository if neccessary
                val sortedData = data.forecast.sortedBy { it.height }

                _uiState.value = GribForecastUiState(
                    isLoading = false,
                    errorMessage = "",
                    locationName = coordinates?.locationName ?: "Unknown",
                    gribForecast = sortedData,
                    locationCordinates = coordinates,
                    time = data.time
                )
            }
        } catch (e: Exception) {
            Log.e("GribForecastViewModel", "Error fetching IsobaricGribData: ${e.message}")
        }
    }
}





