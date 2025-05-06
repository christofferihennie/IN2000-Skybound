package no.uio.ifi.in2000.team_13.ignis.ui.home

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
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.FavoritesWithLocation
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.service.SafetyCalculation
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortOption


import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val locationsRepository: LocationsRepository,
    private val favoritesRepository: FavoritesRepository,
    private val locationForecastRepository: LocationForecastRepository,
    private val safetyCalculation: SafetyCalculation
) : ViewModel() {


    data class HomeScreenUiState(
        val location: Location? = null,
        val isLoading: Boolean = false,
        val errorMessage: String = "",
        val favorites: List<FavoritesWithLocation> = emptyList(),
        val allForecasts: List<LaunchWindowForecast> = emptyList(),
        val allFavoriteForecasts: List<LaunchWindowForecast> = emptyList(),
        val forecastsReady: List<LaunchWindowForecast> = emptyList(),
        val forecastsMaybe: List<LaunchWindowForecast> = emptyList(),
        val forecastsDanger: List<LaunchWindowForecast> = emptyList()
    )
    data class ForecastState(
        val currentSortOption: SortOption = SortOption.DATE,
        val forecastsByCategory: Map<ForecastCategory, List<LaunchWindowForecast>> = emptyMap(),
        val sortedForecastsByCategory: Map<ForecastCategory, List<LaunchWindowForecast>> = emptyMap()
    )

    var favoriteForecastMetadata by mutableStateOf<Map<Long, String>>(emptyMap())
        private set



    var forecastState by mutableStateOf(ForecastState())
        private set

    private val _uiState: MutableStateFlow<HomeScreenUiState> =
        MutableStateFlow(HomeScreenUiState())

    val uiState: StateFlow<HomeScreenUiState> = _uiState.asStateFlow()

    suspend fun fetchLocation() {
        val location: Location? = locationsRepository.getActiveLocation()

        _uiState.update {
            it.copy(
                location = location
            )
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
    fun removeFavorite(forecast: LaunchWindowForecast) {
        viewModelScope.launch {
            val location = uiState.value.location ?: return@launch
            val favorite = Favorites(
                locationId = location.id,
                launchWindow = forecast.fromTime.toEpochMilliseconds(),
                launchWindowColor = "unknown" // placeholder
            )
            favoritesRepository.removeFavoriteByFields(
                location.id,
                forecast.fromTime.toEpochMilliseconds()
            )
            loadFavoritesAndForecasts()
        }
    }

    fun loadFavoritesAndForecasts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val location = locationsRepository.getActiveLocation() ?: return@launch

                val forecasts = locationForecastRepository.getLaunchWindowsGroupedBy4Hours(
                    lat = location.latitude,
                    lon = location.longitude
                )

                val favorites = favoritesRepository.getAllFavorites()

                favoriteForecastMetadata = favorites
                    .flatMap { it.favorites }
                    .associate { it.launchWindow to it.launchWindowColor }

                _uiState.update {
                    it.copy(
                        allForecasts = forecasts,
                        favorites = favorites,
                        location = location
                    )
                }

                categorizeAndSort(forecasts, favorites)

            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Failed to load data") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun categorizeAndSort(
        allForecasts: List<LaunchWindowForecast>,
        favorites: List<FavoritesWithLocation>
    ) {
        viewModelScope.launch {
            val favoriteForecasts = mutableListOf<LaunchWindowForecast>()

            for (group in favorites) {
                for (fav in group.favorites) {
                    val match = allForecasts.find {
                        it.fromTime.toEpochMilliseconds() == fav.launchWindow &&
                                group.location.id == fav.locationId
                    }
                    if (match != null) favoriteForecasts.add(match)
                }
            }

            val categorized = mutableMapOf<ForecastCategory, MutableList<LaunchWindowForecast>>()
            val safetyLevelToCategory = mapOf(
                SafetyCalculation.SafetyLevel.SAFE to ForecastCategory.SAFE,
                SafetyCalculation.SafetyLevel.WARNING to ForecastCategory.WARNING,
                SafetyCalculation.SafetyLevel.DANGER to ForecastCategory.DANGER
            )

            for (forecast in favoriteForecasts) {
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
}


