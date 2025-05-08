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
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.FavoritesRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LocationsRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.isobaricGribForecast.IsobaricGribForecastRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedFourHourForecast
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.service.SafetyCalculation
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
        val locationName: String = "",
        val location: Location? = null,
        val detailedFourHourForecast: List<DetailedFourHourForecast> = emptyList(),
        val locationCoordinates: Location? = null,
        val launchWindowForecast: LaunchWindowForecast? = null,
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

    init {
        loadFavorites()
    }

    fun getDetailedFourHourForecast(time: Instant) {
        try {
            viewModelScope.launch {
                _groundUiState.update { it.copy(isLoadingGround = true) }

                // Get coordinates
                val location = locationsRepository.getActiveLocation()

                // Fetch the detailed forecast from the repository
                val data = locationForecastRepository.getDetailedLaunchWindowForecast(
                    time, location?.latitude ?: 0.0, location?.longitude ?: 0.0
                )

                // Get LaunchWindow for this time
                val launchWindowForecast: LaunchWindowForecast =
                    locationForecastRepository.getLaunchWindowsGroupedBy4Hours(
                        lat = location?.latitude ?: 0.0,
                        lon = location?.longitude ?: 0.0
                    )
                        .first { window ->
                            window.fromTime == time
                        }
                val timeStam = launchWindowForecast.fromTime.toEpochMilliseconds()
                val favoriteSet = _favoriteTimestamps.value
                val isFavorite = timeStam in favoriteSet


                _groundUiState.update { current ->
                    current.copy(
                        isLoadingGround = false,
                        errorMessage = "",
                        locationName = location?.locationName ?: "Unknown",
                        detailedFourHourForecast = data,
                        location = location,
                        launchWindowForecast = launchWindowForecast,
                        isFavorite = isFavorite
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("DetailedForecastViewModel", "Error fetching detailed) forecast:${e.message}")
            _groundUiState.value = DetailedForecastUiState(
                isLoadingGround = false,
                errorMessage = e.message ?: "Unknown error",
                locationName = "Error",
                detailedFourHourForecast = emptyList(),
                launchWindowForecast = null
            )
        }
    }

    fun fetchOverlappingIsobaricGribFiles() {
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

    fun toggleFavorite(forecast: LaunchWindowForecast) {
        viewModelScope.launch {
            val location = groundUiState.value.location ?: return@launch
            val timestamp = forecast.fromTime.toEpochMilliseconds()

            if (_favoriteTimestamps.value.contains(timestamp)) {
                favoritesRepository.removeFavoriteByFields(location.id, timestamp)
                _favoriteTimestamps.update { it - timestamp }
            } else {
                val result = safetyCalculation.calculateSafetyLevel(
                    temperature = forecast.temperature.toDouble(),
                    humidity = forecast.humidity.toDouble(),
                    windSpeed = forecast.windStrength.toDouble(),
                    windSpeedOfGust = forecast.windGustStrength.toDouble(),
                    precipitationAmount = forecast.precipitationAmount,
                    fogFraction = forecast.fogFraction,
                    dewPoint = forecast.dewPoint,
                    cloudCoverageLow = forecast.cloudFractionLow,
                    cloudCoverageMedium = forecast.cloudFractionMedium,
                    cloudCoverageHigh = forecast.cloudFractionHigh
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
                val timeStamp = forecast.fromTime.toEpochMilliseconds()
                current.copy(isFavorite = timeStamp in _favoriteTimestamps.value)
            }
        }
    }

    fun loadFavorites() {
        viewModelScope.launch {
            val allFavorites = favoritesRepository.getAllFavorites()
            _favoriteTimestamps.value =
                allFavorites.flatMap { it.favorites }.map { it.launchWindow }.toSet()
            _favoriteForecastMetadata.value = allFavorites.flatMap { it.favorites }
                .associate { it.launchWindow to it.launchWindowColor }
        }
    }
}