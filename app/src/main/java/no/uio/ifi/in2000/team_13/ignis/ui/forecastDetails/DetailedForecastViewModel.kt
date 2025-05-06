package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails

import IsobaricGribForecastTwoPairs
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
        val isLoadingGround: Boolean = false,
        val fourHours: Boolean = true,
        val errorMessage: String = "",
        val locationName: String = "",
        val detailedFourHourForecast: List<DetailedFourHourForecast> = emptyList(),
        val locationCoordinates: Location? = null,
    )

    data class GribForecastUiState(
        val isLoadingAir: Boolean = false,
        val gribForecast: IsobaricGribForecastTwoPairs? = null,
        val errorMessage: String = "",
    )

    private val _groundUiState: MutableStateFlow<DetailedForecastUiState> =
        MutableStateFlow(DetailedForecastUiState())
    val groundUiState: StateFlow<DetailedForecastUiState> = _groundUiState.asStateFlow()

    private val _airUiState: MutableStateFlow<GribForecastUiState> =
        MutableStateFlow(GribForecastUiState())
    val airUiState: StateFlow<GribForecastUiState> = _airUiState.asStateFlow()


    fun getDetailedFourHourForecast(time: Instant) {
        try {
            viewModelScope.launch {
                _groundUiState.update { it.copy(isLoadingGround = true) }

                // Get coordinates
                val coordinates = locationsRepository.getActiveLocation()

                // Fetch the detailed forecast from the repository
                val data = locationForecastRepository.getDetailedLaunchWindowForecast(
                    time,
                    coordinates?.latitude ?: 0.0,
                    coordinates?.longitude ?: 0.0
                )

                _groundUiState.update { current ->
                    current.copy(
                        isLoadingGround = false,
                        errorMessage = "",
                        locationName = coordinates?.locationName ?: "Unknown",
                        detailedFourHourForecast = data
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("DetailedForecastViewModel", "Error fetching detailed) forecast:${e.message}")
            _groundUiState.value = DetailedForecastUiState(
                isLoadingGround = false,
                errorMessage = e.message ?: "Unknown error",
                locationName = "Error",
                detailedFourHourForecast = emptyList()
            )
        }
    }

    fun fetchOverlappingIsobaricGribFiles(time: Instant) {
        viewModelScope.launch {
            try {
                _airUiState.update { it.copy(isLoadingAir = true) }

                val coordinates = locationsRepository.getActiveLocation()

                val forecastList = groundUiState.value.detailedFourHourForecast

                val startTime = forecastList.first().time
                val endTime = forecastList.lastOrNull()?.time ?: (startTime + 4.hours)

                val data = isobaricGribForecastRepository.findRelevantGrib(
                    coordinates?.latitude ?: 0.0,
                    coordinates?.longitude ?: 0.0,
                    startTime,
                    endTime
                )
                _airUiState.update { current ->
                    current.copy(
                        errorMessage = "",
                        gribForecast = data,
                        isLoadingAir = false
                    )
                }
            } catch (e: Exception) {
                Log.e("GribForecastViewModel", "Error fetching IsobaricGribData: ${e.message}")

                _airUiState.update { it.copy(errorMessage = e.message ?: "Unknown error") }
            } finally {
                _airUiState.update { it.copy(isLoadingAir = false) }
            }

        }
    }

}