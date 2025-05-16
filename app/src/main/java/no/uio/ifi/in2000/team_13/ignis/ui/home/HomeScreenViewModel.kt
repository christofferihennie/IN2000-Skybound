package no.uio.ifi.in2000.team_13.ignis.ui.home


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
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.launchWindow.LaunchWindowCard
import no.uio.ifi.in2000.team_13.ignis.model.launchWindow.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.service.SafetyCalculation.SafetyLevel
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortOption
import no.uio.ifi.in2000.team_13.ignis.utils.NoNetworkError
import no.uio.ifi.in2000.team_13.ignis.utils.sortOptions
import javax.inject.Inject


@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val locationsRepository: LocationsRepository,
    private val favoritesRepository: FavoritesRepository,
    private val locationForecastRepository: LocationForecastRepository,
) : ViewModel() {

    data class LaunchWindowUiState(
        val isLoading: Boolean = false,
        val errorMessage: String = "",
        val fromTime: Instant? = null,
        val toTime: Instant? = null,
        val favorites: List<Favorites> = emptyList(),
        val launchWindows: Map<SafetyLevel, MutableList<LaunchWindowCard>> = mapOf(
            SafetyLevel.SAFE to mutableListOf(),
            SafetyLevel.WARNING to mutableListOf(),
            SafetyLevel.DANGER to mutableListOf()
        )
    )

    private val _homeUiState = MutableStateFlow<LaunchWindowUiState>(LaunchWindowUiState())
    val homeUiState = _homeUiState.asStateFlow()

    private val _location = MutableStateFlow<Location>(
        Location(
            id = 1,
            locationName = "Loading",
            latitude = 0.0,
            longitude = 0.0,
            isActive = false,
        )
    )
    val location = _location.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>()
    val snackbarMessages = _snackbarMessages.asSharedFlow()

    init {
        fetchLaunchWindowsRange()
        fetchLaunchWindows()
        fetchFavoriteLaunchWindows()
    }

    /**
     * Fetches the range of launch windows and updates the UI state.
     */
    fun fetchLaunchWindowsRange() = viewModelScope.launch {
        try {
            _homeUiState.update { it.copy(isLoading = false) }

            val launchWindowRange = locationForecastRepository.fetchLaunchWindowRange()
            _homeUiState.update {
                it.copy(
                    fromTime = launchWindowRange.first, toTime = launchWindowRange.second
                )
            }
        } catch (_: NoNetworkError) {
            _snackbarMessages.emit("No network connection. Please try again later.")
        } catch (e: Exception) {
            _snackbarMessages.emit("Error fetching launch windows: ${e.message}")
        } finally {
            _homeUiState.update { it.copy(isLoading = false) }
        }
    }

    /**
     * Fetches launch windows and updates the UI state.
     */
    fun fetchLaunchWindows() = viewModelScope.launch {
        try {
            val location = locationsRepository.getActiveLocation()
            _location.value = location
            // Clear previous launch windows before streaming new ones
            _homeUiState.update {
                it.copy(
                    launchWindows = mapOf(
                        SafetyLevel.SAFE to mutableListOf(),
                        SafetyLevel.WARNING to mutableListOf(),
                        SafetyLevel.DANGER to mutableListOf()
                    ), isLoading = true
                )
            }

            val launchWindows = locationForecastRepository.fetchFavoritedLaunchWindows()

            launchWindows.collect { launchWindow ->
                val launchWindowCard = LaunchWindowCard(
                    launchWindow = launchWindow,
                    isFavorite = favoritesRepository.isFavorite(location.id, launchWindow.fromTime)
                )

                _homeUiState.update { currentState ->
                    val updatedMap = currentState.launchWindows.mapValues { (level, list) ->
                        if (level == launchWindow.safetyStatus.safetyLevel) {
                            list.toMutableList().apply { add(launchWindowCard) }
                        } else {
                            list.toMutableList()
                        }
                    }
                    currentState.copy(launchWindows = updatedMap)
                }
            }
        } catch (_: NoNetworkError) {
            _snackbarMessages.emit("No network connection. Please try again later.")
        } catch (e: Exception) {
            _snackbarMessages.emit("Error fetching launch windows: ${e.message}")
        } finally {
            _homeUiState.update { it.copy(isLoading = false) }
        }
    }

    /**
     * Removes a favorite launch window and updates the UI state.
     *
     * @param launchWindow The [LaunchWindowForecast] to remove from favorites.
     */
    fun removeFavorite(
        launchWindow: LaunchWindowForecast,
    ) = viewModelScope.launch {
        _homeUiState.update { state ->
            val updatedMap = state.launchWindows.mapValues { (_, list) ->
                list.filter { card ->
                    card.launchWindow.fromTime != launchWindow.fromTime
                }.toMutableList()
            }
            state.copy(launchWindows = updatedMap)
        }

        favoritesRepository.removeFavoriteByFields(
            _location.value.id, launchWindow.fromTime
        )
    }

    /**
     * Updates the safety level color for a favorite launch window.
     *
     * @param launchWindow The [LaunchWindowForecast] whose safety level to update.
     */
    fun updateFavoriteSafetyLevel(launchWindow: LaunchWindowForecast) = viewModelScope.launch {
        favoritesRepository.updateFavoriteColor(
            _location.value.id,
            launchWindow.fromTime,
            launchWindow.safetyStatus.safetyLevel.toString()
        )
        fetchFavoriteLaunchWindows()
    }

    /**
     * Fetches favorite launch windows and updates the UI state.
     */
    fun fetchFavoriteLaunchWindows() = viewModelScope.launch {
        try {
            val location = locationsRepository.getActiveLocation()
            val favorites = favoritesRepository.getFavoritesByLocationId(
                location.id
            )

            _homeUiState.update {
                it.copy(
                    favorites = favorites.favorites,
                )
            }
        } catch (e: Exception) {
            Log.w("HomeScreenViewModel", "Error fetching favorite launch windows: ${e.message}")
        }
    }

    /**
     * Updates the sorting of launch windows based on the selected [SortOption].
     *
     * @param newSortingOption The new sorting option to apply.
     */
    fun updateSortingOfLaunchWindows(newSortingOption: SortOption) {
        _homeUiState.update { currentState ->
            val sortedLaunchWindows =
                sortOptions(currentState.launchWindows.flatMap { it.value }, newSortingOption)
            val groupedLaunchWindows =
                sortedLaunchWindows.groupBy { it.launchWindow.safetyStatus.safetyLevel }
                    .mapValues { it.value.toMutableList() }
            currentState.copy(launchWindows = groupedLaunchWindows)
        }
    }

}
