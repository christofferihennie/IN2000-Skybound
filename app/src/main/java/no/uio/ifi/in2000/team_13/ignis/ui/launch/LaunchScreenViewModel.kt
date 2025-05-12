package no.uio.ifi.in2000.team_13.ignis.ui.launch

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
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.FavoritesRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LocationsRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.ForecastCategory
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.service.SafetyCalculation
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortOption
import no.uio.ifi.in2000.team_13.ignis.utils.NoNetworkError
import no.uio.ifi.in2000.team_13.ignis.utils.sortOptions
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

    data class ForecastState(
        val currentSortOption: SortOption = SortOption.DATE,
        val forecastsByCategory: Map<ForecastCategory, List<LaunchWindowForecast>> = emptyMap(),
        val sortedForecastsByCategory: Map<ForecastCategory, List<LaunchWindowForecast>> = emptyMap()
    )

    private val _forecastState = MutableStateFlow(ForecastState())
    val forecastState: StateFlow<ForecastState> = _forecastState

    private val _uiState = MutableStateFlow(LaunchScreenUiState())
    val uiState: StateFlow<LaunchScreenUiState> = _uiState.asStateFlow()

    private val _favoriteForecastMetadata = MutableStateFlow<Map<Long, String>>(emptyMap())
    val favoriteForecastMetadata: StateFlow<Map<Long, String>> = _favoriteForecastMetadata

    private val _favoriteTimestamps = MutableStateFlow<Set<Long>>(emptySet())
    val favoriteTimestamps: StateFlow<Set<Long>> = _favoriteTimestamps

    private val _snackbarMessages = MutableSharedFlow<String>()
    val snackbarMessages = _snackbarMessages.asSharedFlow()

    init {
        fetchQuickViewForecast()
        loadFavorites()
    }

    fun fetchQuickViewForecast() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val location: Location? = locationsRepository.getActiveLocation()
                Log.d("HomeScreenViewModel", "Location: $location")

                val launchWindowForecast: List<LaunchWindowForecast> =
                    locationForecastRepository.getLaunchWindowsGroupedBy4Hours(
                        lat = location?.latitude ?: 0.0, lon = location?.longitude ?: 0.0
                    )
                categorizeAndSort(launchWindowForecast)

                _uiState.update {
                    it.copy(
                        launchWindowForecast = launchWindowForecast, location = location
                    )
                }
            } catch (e: NoNetworkError) {
                _snackbarMessages.emit("Failed to fetch, No network connection.")
                _uiState.update { it.copy(errorMessage = "No network connection") }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Unknown error") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun updateSortOption(option: SortOption) {
        _forecastState.value = _forecastState.value.copy(
            currentSortOption = option,
            sortedForecastsByCategory = _forecastState.value.forecastsByCategory.mapValues { (_, list) ->
                sortOptions(list, option)
            })
    }

    private fun categorizeAndSort(forecasts: List<LaunchWindowForecast>) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }

                val categorized =
                    mutableMapOf<ForecastCategory, MutableList<LaunchWindowForecast>>()
                val safetyLevelToCategory = mapOf(
                    SafetyCalculation.SafetyLevel.SAFE to ForecastCategory.SAFE,
                    SafetyCalculation.SafetyLevel.WARNING to ForecastCategory.WARNING,
                    SafetyCalculation.SafetyLevel.DANGER to ForecastCategory.DANGER
                )

                for (forecast in forecasts) {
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
                    val category =
                        safetyLevelToCategory[result.safetyLevel] ?: ForecastCategory.WARNING
                    categorized.getOrPut(category) { mutableListOf() }.add(forecast)
                }

                val sorted = categorized.mapValues { (_, list) ->
                    sortOptions(list, _forecastState.value.currentSortOption)
                }

                _forecastState.value = ForecastState(
                    currentSortOption = _forecastState.value.currentSortOption,
                    forecastsByCategory = categorized,
                    sortedForecastsByCategory = sorted
                )
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun toggleFavorite(forecast: LaunchWindowForecast) {
        viewModelScope.launch {
            val location = uiState.value.location ?: return@launch
            val timestamp = forecast.fromTime.toEpochMilliseconds()

            if (_favoriteTimestamps.value.contains(timestamp)) {
                favoritesRepository.removeFavoriteByFields(location.id, timestamp)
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
            }

            loadFavorites()
        }
    }

    fun loadFavorites() {
        viewModelScope.launch {
            val location =
                if (_uiState.value.location == null) locationsRepository.getActiveLocation() else _uiState.value.location!!

            val allFavorites = favoritesRepository.getFavoritesByLocationId(location.id)

            _favoriteTimestamps.value =
                allFavorites.flatMap { it.favorites }.map { it.launchWindow }.toSet()
            _favoriteForecastMetadata.value = allFavorites.flatMap { it.favorites }
                .associate { it.launchWindow to it.launchWindowColor }
        }
    }
}