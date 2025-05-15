package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails

import IsobaricGribForecastTwoPairs
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecastDetails
import no.uio.ifi.in2000.team_13.ignis.service.SafetyCalculation
import no.uio.ifi.in2000.team_13.ignis.utils.NoNetworkError
import javax.inject.Inject
import kotlin.time.Duration.Companion.hours

@HiltViewModel
class DetailedForecastViewModel @Inject constructor(
    private val locationForecastRepository: LocationForecastRepository,
    private val locationsRepository: LocationsRepository,
    private val favoritesRepository: FavoritesRepository,
    private val isobaricGribForecastRepository: IsobaricGribForecastRepository,
    private val safetyCalculation: SafetyCalculation
) : ViewModel() {
    data class DetailedForecastUiState(
        val isLoadingGround: Boolean = false,
        val fourHours: Boolean = true,
        val errorMessage: String = "",
        val locationName: String? = null,
        val location: Location? = null,
        val locationCoordinates: Location? = null,
        val launchWindowForecast: LaunchWindowForecastDetails? = null,
        val isFavorite: Boolean = false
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

    private val _favoriteForecastMetadata = MutableStateFlow<Map<Long, String>>(emptyMap())
    private val _favoriteTimestamps = MutableStateFlow<Set<Long>>(emptySet())

    private val _snackbarMessages = MutableSharedFlow<String>()
    val snackbarMessages = _snackbarMessages.asSharedFlow()

    init {
        loadFavorites()
    }

    fun getDetailedFourHourForecast(time: Instant) {
        viewModelScope.launch {

            try {
                _groundUiState.update { it.copy(isLoadingGround = true) }

                // Get coordinates
                val location = locationsRepository.getActiveLocation()
                _groundUiState.update { it.copy(location = location) }

                // Get forecast
                val launchWindowForecasts =
                    locationForecastRepository.getDetailedLaunchWindowForecast(
                        time,
                        location.latitude,
                        location.longitude,
                    )
                val isFavorite = favoritesRepository.isFavorite(
                    location.id, launchWindowForecasts.fromTime.toEpochMilliseconds()
                )

                _groundUiState.update { current ->
                    current.copy(
                        isLoadingGround = false,
                        errorMessage = "",
                        locationName = location.locationName,
                        launchWindowForecast = launchWindowForecasts,
                        isFavorite = isFavorite
                    )
                }
            } catch (e: NoNetworkError) {
                _snackbarMessages.emit("Failed to fetch, No network connection.")
                _groundUiState.update { it.copy(errorMessage = "No Network connection") }
            } catch (e: Exception) {
                Log.e("DetailedForecastViewModel", "Error fetching detailed) forecast:${e.message}")
                _groundUiState.value = DetailedForecastUiState(
                    isLoadingGround = false,
                    errorMessage = e.message ?: "Unknown error",
                    locationName = "Error",
                    launchWindowForecast = null
                )
            }
        }
    }

    fun fetchOverlappingIsobaricGribFiles(time: Instant) {
        viewModelScope.launch {
            try {
                _airUiState.update { it.copy(isLoadingAir = true) }

                val coordinates = locationsRepository.getActiveLocation()

                val startTime = groundUiState.value.launchWindowForecast?.fromTime ?: time
                val endTime =
                    groundUiState.value.launchWindowForecast?.toTime ?: (startTime + 4.hours)

                val data = isobaricGribForecastRepository.findRelevantGrib(
                    coordinates.latitude, coordinates.longitude, startTime, endTime
                )
                _airUiState.update { current ->
                    current.copy(
                        errorMessage = "", gribForecast = data, isLoadingAir = false
                    )
                }
            } catch (e: NoNetworkError) {
                _snackbarMessages.emit("Failed to fetch, No network connection.")
                _airUiState.update { it.copy(errorMessage = "No network connection") }
            } catch (e: Exception) {
                Log.e("GribForecastViewModel", "Error fetching IsobaricGribData: ${e.message}")

                _airUiState.update { it.copy(errorMessage = e.message ?: "Unknown error") }
            } finally {
                _airUiState.update { it.copy(isLoadingAir = false) }
            }
        }
    }

    fun toggleFavorite(forecastWindow: Instant) {
        viewModelScope.launch {
            val location = groundUiState.value.location ?: return@launch
            val launchWindowForecast = locationForecastRepository.getLaunchWindowsGroupedBy4Hours(
                location.latitude, location.longitude
            ).first { it.fromTime == forecastWindow }
            val timestamp = launchWindowForecast.fromTime.toEpochMilliseconds()

            if (_favoriteTimestamps.value.contains(timestamp)) {
                favoritesRepository.removeFavoriteByFields(location.id, timestamp)
                _favoriteTimestamps.update { it - timestamp }
            } else {
                val result = safetyCalculation.calculateSafetyLevel(
                    temperature = launchWindowForecast.temperature.toDouble(),
                    humidity = launchWindowForecast.humidity.toDouble(),
                    windSpeed = launchWindowForecast.windStrength.toDouble(),
                    windSpeedOfGust = launchWindowForecast.windGustStrength.toDouble(),
                    precipitationAmount = launchWindowForecast.precipitationAmount,
                    fogFraction = launchWindowForecast.fogFraction,
                    dewPoint = launchWindowForecast.dewPoint,
                    cloudCoverageLow = launchWindowForecast.cloudFractionLow,
                    cloudCoverageMedium = launchWindowForecast.cloudFractionMedium,
                    cloudCoverageHigh = launchWindowForecast.cloudFractionHigh
                )

                val favorite = Favorites(
                    locationId = location.id,
                    launchWindow = timestamp,
                    launchWindowColor = result.safetyLevel.name
                )

                favoritesRepository.addFavoriteIfNotExists(favorite)
                _favoriteTimestamps.update { it + timestamp }
            }

            _groundUiState.update { current ->
                val timeStamp = launchWindowForecast.fromTime.toEpochMilliseconds()
                current.copy(isFavorite = timeStamp in _favoriteTimestamps.value)
            }
        }
    }

    fun loadFavorites() {
        viewModelScope.launch {
            val location =
                if (_groundUiState.value.location == null) locationsRepository.getActiveLocation() else _groundUiState.value.location!!

            val allFavorite = favoritesRepository.getFavoritesByLocationId(location.id)

            _favoriteTimestamps.value =
                allFavorite.flatMap { it.favorites }.map { it.launchWindow }.toSet()

            _favoriteForecastMetadata.value = allFavorite.flatMap { it.favorites }
                .associate { it.launchWindow to it.launchWindowColor }
        }
    }
}