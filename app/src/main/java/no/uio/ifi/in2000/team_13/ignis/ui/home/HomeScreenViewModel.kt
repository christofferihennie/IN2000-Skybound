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

    var currentSortOption by mutableStateOf(SortOption.DATE)

    var favoriteForecastMetadata by mutableStateOf<Map<Long, String>>(emptyMap())
        private set



    var sortedReady by mutableStateOf(emptyList<LaunchWindowForecast>())
    var sortedMaybe by mutableStateOf(emptyList<LaunchWindowForecast>())
    var sortedDanger by mutableStateOf(emptyList<LaunchWindowForecast>())

    var forecastsReady by mutableStateOf(emptyList<LaunchWindowForecast>())
    var forecastsMaybe by mutableStateOf(emptyList<LaunchWindowForecast>())
    var forecastsDanger by mutableStateOf(emptyList<LaunchWindowForecast>())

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


    fun applySorting() {
        sortedReady = SortRepository.sort(forecastsReady, currentSortOption)
        sortedMaybe = SortRepository.sort(forecastsMaybe, currentSortOption)
        sortedDanger = SortRepository.sort(forecastsDanger, currentSortOption)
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

                _uiState.update {
                    it.copy(
                        allForecasts = forecasts,
                        location = location
                    )
                }

                val favorites = favoritesRepository.getAllFavorites()

                favoriteForecastMetadata = favorites
                    .flatMap { it.favorites }
                    .associate { it.launchWindow to it.launchWindowColor }


                sortFavoritesIntoCategories(forecasts, favorites)

            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Failed to load data") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }


    fun sortFavoritesIntoCategories(
        allForecasts: List<LaunchWindowForecast>,
        favorites: List<FavoritesWithLocation>
    ) {
        viewModelScope.launch {
            val allFavoriteForecasts = mutableListOf<LaunchWindowForecast>()

            for (favoriteGroup in favorites) {
                for (fav in favoriteGroup.favorites) {
                    val matchingForecast = allForecasts.find {
                        it.fromTime.toEpochMilliseconds() == fav.launchWindow
                                && favoriteGroup.location.id == fav.locationId
                    }

                    if (matchingForecast != null) {
                        allFavoriteForecasts.add(matchingForecast)
                    }
                }
            }

            val ready = mutableListOf<LaunchWindowForecast>()
            val maybe = mutableListOf<LaunchWindowForecast>()
            val danger = mutableListOf<LaunchWindowForecast>()

            for (forecast in allFavoriteForecasts) {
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
}

