package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails

import IsobaricGribForecast
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.FavoritesRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LocationsRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.isobaricGribForecast.IsobaricGribForecastRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedForecast
import no.uio.ifi.in2000.team_13.ignis.data.utils.NoNetworkError
import no.uio.ifi.in2000.team_13.ignis.ui.utils.UiState
import javax.inject.Inject

@HiltViewModel
class DetailedForecastViewModel @Inject constructor(
    private val locationForecastRepository: LocationForecastRepository,
    private val locationsRepository: LocationsRepository,
    private val favoritesRepository: FavoritesRepository,
    private val isobaricGribForecastRepository: IsobaricGribForecastRepository,
) : ViewModel() {

    private val _groundLocationForecastUiState =
        MutableStateFlow<UiState<DetailedForecast>>(UiState())
    val groundLocationForeCastUiState = _groundLocationForecastUiState.asStateFlow()


    data class IsobaricGribForecastUiState(
        val isLoading: Boolean = false,
        val errorMessage: String = "",
        val availableGribFiles: List<Instant> = emptyList(),
        val gribFiles: List<IsobaricGribForecast> = emptyList()
    )

    private val _isobaricGribForecastUiState =
        MutableStateFlow<IsobaricGribForecastUiState>(IsobaricGribForecastUiState())
    val isobaricGribForecastUiState = _isobaricGribForecastUiState.asStateFlow()

    private val _location = MutableStateFlow<Location>(
        Location(
            id = 0,
            locationName = "Loading",
            latitude = 0.0,
            longitude = 0.0,
            isActive = false,
        )
    )
    val location = _location.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>()
    val snackbarMessages = _snackbarMessages.asSharedFlow()

    /**
     * Fetches the detailed ground location forecast for the specified time and updates the UI state.
     *
     * @param time The [Instant] for which to fetch the forecast.
     */
    fun getDetailedLocationForecast(time: Instant) = viewModelScope.launch {
        try {
            _groundLocationForecastUiState.update { it.copy(isLoading = true) }
            val location = locationsRepository.getActiveLocation()
            _location.value = location

            val forecast = locationForecastRepository.getDetailedLaunchWindowForecast(time)
            _groundLocationForecastUiState.update {
                it.copy(
                    data = forecast,
                )
            }
        } catch (_: NoNetworkError) {
            _snackbarMessages.emit("No network connection. Please try again later.")
        } catch (e: Exception) {
            _snackbarMessages.emit("Error fetching ground forecast: ${e.message}")
        } finally {
            _groundLocationForecastUiState.update { it.copy(isLoading = false) }
        }
    }

    /**
     * Fetches available relevant GRIB files for the given time range and updates the UI state.
     *
     * @param fromTime The start [Instant] of the time range.
     * @param toTime The end [Instant] of the time range.
     */
    fun getAvailableRelevantGribFiles(fromTime: Instant, toTime: Instant) = viewModelScope.launch {
        try {
            _isobaricGribForecastUiState.update { it.copy(isLoading = true) }

            val relevantAvailableGribFiles =
                isobaricGribForecastRepository.findRelevantGrib(fromTime, toTime)
            _isobaricGribForecastUiState.update {
                it.copy(
                    availableGribFiles = relevantAvailableGribFiles,
                )
            }

            if (relevantAvailableGribFiles.isNotEmpty()) launch {
                val firstGribFile = isobaricGribForecastRepository.getIsobaricGribForecast(
                    relevantAvailableGribFiles[0],
                    location.value.latitude,
                    location.value.longitude
                )
                _isobaricGribForecastUiState.update {
                    it.copy(
                        gribFiles = it.gribFiles + listOf(firstGribFile)
                    )
                }
                _isobaricGribForecastUiState.update { it.copy(isLoading = false) }
            }

            if (relevantAvailableGribFiles.size > 1) launch {
                val secondGribFile = isobaricGribForecastRepository.getIsobaricGribForecast(
                    relevantAvailableGribFiles[1],
                    location.value.latitude,
                    location.value.longitude
                )
                _isobaricGribForecastUiState.update {
                    it.copy(
                        gribFiles = it.gribFiles + listOf(secondGribFile)
                    )
                }
            }
        } catch (_: NoNetworkError) {
            _snackbarMessages.emit("No network connection. Please try again later.")
        } catch (e: Exception) {
            Log.w("DetailedForecastViewModel", "Error fetching GRIB files: ${e.message}")
            _snackbarMessages.emit("Error fetching air forecast")
        } finally {
            _groundLocationForecastUiState.update { it.copy(isLoading = false) }
        }
    }

    /**
     * Toggles the favorite status of the launch window.
     */
    fun toggleFavorite() = viewModelScope.launch {
        val launchWindow = _groundLocationForecastUiState.value.data
        if (launchWindow == null) {
            _snackbarMessages.emit("No launch window available")
            return@launch
        }
        if (launchWindow.isFavorite == true) {
            _groundLocationForecastUiState.update { state ->
                state.copy(data = state.data?.copy(isFavorite = false))
            }
            favoritesRepository.removeFavoriteByFields(
                _location.value.id, launchWindow.fromTime
            )
        } else {
            _groundLocationForecastUiState.update { state ->
                state.copy(data = state.data?.copy(isFavorite = true))
            }
            favoritesRepository.addFavoriteIfNotExists(
                Favorites(
                    locationId = _location.value.id,
                    launchWindow = launchWindow.fromTime.toEpochMilliseconds(),
                    launchWindowColor = launchWindow.safetyResult.safetyLevel.toString()
                )
            )
        }
    }
}
