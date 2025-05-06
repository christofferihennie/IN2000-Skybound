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
import no.uio.ifi.in2000.team_13.ignis.model.ForecastCategory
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

    data class ForecastState(
        val currentSortOption: SortOption = SortOption.DATE,
        val forecastsByCategory: Map<ForecastCategory, List<LaunchWindowForecast>> = emptyMap(),
        val sortedForecastsByCategory: Map<ForecastCategory, List<LaunchWindowForecast>> = emptyMap()
    )

    var forecastState by mutableStateOf(ForecastState())
        private set

    var defaultCategory by mutableStateOf(0)

    var favoriteForecastMetadata by mutableStateOf<Map<Long, String>>(emptyMap())
        private set

    var favoriteTimestamps by mutableStateOf(setOf<Long>())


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
                categorizeAndSort(launchWindowForecast)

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

    fun updateSortOption(option: SortOption) {
        forecastState = forecastState.copy(
            currentSortOption = option,
            sortedForecastsByCategory = forecastState.forecastsByCategory.mapValues { (_, list) ->
                SortRepository.sort(list, option)
            }
        )
    }


    private fun categorizeAndSort(forecasts: List<LaunchWindowForecast>) {
        viewModelScope.launch {
            val categorized = mutableMapOf<ForecastCategory, MutableList<LaunchWindowForecast>>()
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
                val category = safetyLevelToCategory[result.safetyLevel] ?: ForecastCategory.WARNING
                categorized.getOrPut(category) { mutableListOf() }.add(forecast)
            }

            val sorted = categorized.mapValues { (_, list) ->
                SortRepository.sort(list, forecastState.currentSortOption)
            }

            forecastState = ForecastState(
                currentSortOption = forecastState.currentSortOption,
                forecastsByCategory = categorized,
                sortedForecastsByCategory = sorted
            )
        }
    }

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
            val allFavorites = favoritesRepository.getAllFavorites()
            favoriteTimestamps = allFavorites.flatMap { it.favorites }.map { it.launchWindow }.toSet()
            favoriteForecastMetadata = allFavorites.flatMap { it.favorites }.associate { it.launchWindow to it.launchWindowColor }
        }
    }


}