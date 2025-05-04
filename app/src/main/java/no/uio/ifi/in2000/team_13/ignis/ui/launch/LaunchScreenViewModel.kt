package no.uio.ifi.in2000.team_13.ignis.ui.launch

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.FavoritesRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LocationsRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.sortRepository.SortRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.service.SafetyCalculation
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortOption
import javax.inject.Inject

@HiltViewModel
class LaunchScreenViewModel @Inject constructor(
    private val locationForecastRepository: LocationForecastRepository,
    private val locationsRepository: LocationsRepository,
    private val favoritesRepository: FavoritesRepository,
    private val safetyCalculation: SafetyCalculation
) : ViewModel() {
    data class LaunchScreenUiState(
        val isLoading: Boolean = false,
        val errorMessage: String = "",
        val launchWindowForecast: List<LaunchWindowForecast> = emptyList(),
        val location: Location? = null,
        val forecastsReady: List<LaunchWindowForecast> = emptyList(),
        val forecastsMaybe: List<LaunchWindowForecast> = emptyList(),
        val forecastsDanger: List<LaunchWindowForecast> = emptyList()
    )

    var currentSortOption by mutableStateOf(SortOption.DATE)

    var defaultCategory by mutableStateOf(0)

    var favoriteForecastMetadata by mutableStateOf<Map<Long, String>>(emptyMap())
        private set


    var sortedReady by mutableStateOf(emptyList<LaunchWindowForecast>())
    var sortedMaybe by mutableStateOf(emptyList<LaunchWindowForecast>())
    var sortedDanger by mutableStateOf(emptyList<LaunchWindowForecast>())

    var forecastsReady by mutableStateOf(emptyList<LaunchWindowForecast>())
    var forecastsMaybe by mutableStateOf(emptyList<LaunchWindowForecast>())
    var forecastsDanger by mutableStateOf(emptyList<LaunchWindowForecast>())

    private val _uiState: MutableStateFlow<LaunchScreenUiState> =
        MutableStateFlow(LaunchScreenUiState())

    val uiState: StateFlow<LaunchScreenUiState> = _uiState.asStateFlow()

    init {
        fetchQuickViewForecast()
    }

    fun fetchQuickViewForecast() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val location: Location? = locationsRepository.getActiveLocation()
                Log.d("HomeScreenViewModel", "Location: $location")

                val launchWindowForecast: List<LaunchWindowForecast> =
                    locationForecastRepository.getLaunchWindowsGroupedBy4Hours(
                        lat = location?.latitude ?: 0.0,
                        lon = location?.longitude ?: 0.0
                    )
                sortFavoritesIntoCategories(launchWindowForecast)

                _uiState.update {
                    it.copy(
                        launchWindowForecast = launchWindowForecast,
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

    fun applySorting() {
        sortedReady = SortRepository.sort(forecastsReady, currentSortOption)
        sortedMaybe = SortRepository.sort(forecastsMaybe, currentSortOption)
        sortedDanger = SortRepository.sort(forecastsDanger, currentSortOption)
    }

    fun sortFavoritesIntoCategories(
        allForecasts: List<LaunchWindowForecast>

    ) {
        viewModelScope.launch {


            val ready = mutableListOf<LaunchWindowForecast>()
            val maybe = mutableListOf<LaunchWindowForecast>()
            val danger = mutableListOf<LaunchWindowForecast>()

            for (forecast in allForecasts) {
                val safetyResult = safetyCalculation.calculateSafetyLevel(
                    temperature = forecast.temperature.toDouble(),
                    humidity = forecast.humidity.toDouble(),
                    windSpeed = forecast.windStrength.toDouble(),
                    windSpeedOfGust = forecast.windGustStrength.toDouble(),
                    precipitationAmount = forecast.precipitationAmount,
                    fogFraction = forecast.fogFraction,
                    dewPoint = forecast.dewPoint,
                    cloudCoverageLow = forecast.cloudFraction,
                    cloudCoverageMedium = forecast.cloudFraction,
                    cloudCoverageHigh = forecast.cloudFraction,
                )
                Log.d(
                    "SafetyCheck",
                    "Forecast ${forecast.fromTime}: ${safetyResult.safetyLevel}, score: ${safetyResult.value}, cause: ${safetyResult.causeOfDanger}"
                )

                when (safetyResult.safetyLevel) {
                    SafetyCalculation.SafetyLevel.SAFE -> ready.add(forecast)
                    SafetyCalculation.SafetyLevel.WARNING -> maybe.add(forecast)
                    SafetyCalculation.SafetyLevel.DANGER -> danger.add(forecast)
                }
            }

            forecastsReady = ready
            forecastsMaybe = maybe
            forecastsDanger = danger

            defaultCategory = when {
                ready.isNotEmpty() -> 0
                maybe.isNotEmpty() -> 1
                danger.isNotEmpty() -> 2
                else -> 0
            }

            _uiState.update {
                it.copy(
                    forecastsReady = forecastsReady,
                    forecastsMaybe = forecastsMaybe,
                    forecastsDanger = forecastsDanger
                )
            }
            applySorting()
        }
    }

    var favoriteTimestamps by mutableStateOf(setOf<Long>())

    fun isFavorited(forecast: LaunchWindowForecast): Boolean {
        return favoriteTimestamps.contains(forecast.fromTime.toEpochMilliseconds())
    }

    fun toggleFavorite(forecast: LaunchWindowForecast) {
        viewModelScope.launch {
            val location = uiState.value.location ?: return@launch
            val timestamp = forecast.fromTime.toEpochMilliseconds()

            if (favoriteTimestamps.contains(timestamp)) {
                favoritesRepository.removeFavoriteByFields(location.id, timestamp)
            } else {
                val safetyResult = safetyCalculation.calculateSafetyLevel(
                    temperature = forecast.temperature.toDouble(),
                    humidity = forecast.humidity.toDouble(),
                    windSpeed = forecast.windStrength.toDouble(),
                    windSpeedOfGust = forecast.windGustStrength.toDouble(),
                    precipitationAmount = forecast.precipitationAmount,
                    fogFraction = forecast.fogFraction,
                    dewPoint = forecast.dewPoint,
                    cloudCoverageLow = forecast.cloudFraction,
                    cloudCoverageMedium = forecast.cloudFraction,
                    cloudCoverageHigh = forecast.cloudFraction,
                )

                val category = safetyResult.safetyLevel.name // SAFE, WARNING, DANGER

                val favorite = Favorites(
                    locationId = location.id,
                    launchWindow = timestamp,
                    launchWindowColor = category
                )

                favoritesRepository.addFavoriteIfNotExists(favorite)
            }

            loadFavorites()
        }
    }


    fun loadFavorites() {
        viewModelScope.launch {
            val allFavorites = favoritesRepository.getAllFavorites()

            favoriteTimestamps = allFavorites
                .flatMap { it.favorites }
                .map { it.launchWindow }
                .toSet()

            favoriteForecastMetadata = allFavorites
                .flatMap { it.favorites }
                .associate { it.launchWindow to it.launchWindowColor }

        }
    }


}