package no.uio.ifi.in2000.team_13.ignis.ui.launch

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
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.SafetyCalculation.SafetyLevel
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.FavoritesRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LocationsRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.launchWindow.LaunchWindowCard
import no.uio.ifi.in2000.team_13.ignis.ui.utils.SortOption
import no.uio.ifi.in2000.team_13.ignis.data.utils.NoNetworkError
import no.uio.ifi.in2000.team_13.ignis.ui.utils.sortOptions
import javax.inject.Inject


@HiltViewModel
class LaunchScreenViewModel @Inject constructor(
    private val locationForecastRepository: LocationForecastRepository,
    private val locationsRepository: LocationsRepository,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    data class LaunchWindowUiState(
        val isLoading: Boolean = false,
        val errorMessage: String = "",
        val fromTime: Instant? = null,
        val toTime: Instant? = null,
        val launchWindows: Map<SafetyLevel, MutableList<LaunchWindowCard>> = mapOf(
            SafetyLevel.SAFE to mutableListOf(),
            SafetyLevel.WARNING to mutableListOf(),
            SafetyLevel.DANGER to mutableListOf()
        )
    )

    private val _selectedSafetyLevel = MutableStateFlow(SafetyLevel.SAFE)
    val selectedSafetyLevel = _selectedSafetyLevel.asStateFlow()

    private val _launchWindowUiState = MutableStateFlow<LaunchWindowUiState>(LaunchWindowUiState())
    val launchWindowUiState = _launchWindowUiState.asStateFlow()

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

    init {
        fetchLaunchWindowsRange()
        fetchLaunchWindows()
    }

    /**
     * Fetches the range of launch windows and updates the UI state.
     */
    fun fetchLaunchWindowsRange() = viewModelScope.launch {
        try {
            _launchWindowUiState.update { it.copy(isLoading = false) }
            val location = locationsRepository.getActiveLocation()
            _location.value = location

            val launchWindowRange = locationForecastRepository.fetchLaunchWindowRange()
            _launchWindowUiState.update {
                it.copy(
                    fromTime = launchWindowRange.first, toTime = launchWindowRange.second
                )
            }
        } catch (_: NoNetworkError) {
            _snackbarMessages.emit("No network connection. Please try again later.")
        } catch (e: Exception) {
            _snackbarMessages.emit("Error fetching launch windows: ${e.message}")
        } finally {
            _launchWindowUiState.update { it.copy(isLoading = false) }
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
            _launchWindowUiState.update {
                it.copy(
                    launchWindows = mapOf(
                        SafetyLevel.SAFE to mutableListOf(),
                        SafetyLevel.WARNING to mutableListOf(),
                        SafetyLevel.DANGER to mutableListOf()
                    ), isLoading = true
                )
            }

            val launchWindows = locationForecastRepository.fetchLaunchWindows()

            launchWindows.collect { launchWindow ->
                val launchWindowCard = LaunchWindowCard(
                    launchWindow = launchWindow,
                    isFavorite = favoritesRepository.isFavorite(location.id, launchWindow.fromTime)
                )

                _launchWindowUiState.update { currentState ->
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

            _selectedSafetyLevel.value =
                _launchWindowUiState.value.launchWindows.entries.firstOrNull { it.value.isNotEmpty() }?.key
                    ?: SafetyLevel.SAFE
        } catch (_: NoNetworkError) {
            _snackbarMessages.emit("No network connection. Please try again later.")
        } catch (e: Exception) {
            _snackbarMessages.emit("Error fetching launch windows: ${e.message}")
        } finally {
            _launchWindowUiState.update { it.copy(isLoading = false) }
        }
    }

    /**
     * Toggles the favorite status of a launch window card.
     *
     * @param launchWindowCard The [LaunchWindowCard] to toggle favorite status for.
     */
    fun toggleFavorite(
        launchWindowCard: LaunchWindowCard,
    ) = viewModelScope.launch {
        if (launchWindowCard.isFavorite) {
            _launchWindowUiState.update { state ->
                val updatedMap = state.launchWindows.mapValues { (_, list) ->
                    list.map { card ->
                        if (card == launchWindowCard) card.copy(isFavorite = false) else card
                    }.toMutableList()
                }
                state.copy(launchWindows = updatedMap)
            }
            favoritesRepository.removeFavoriteByFields(
                _location.value.id, launchWindowCard.launchWindow.fromTime
            )
        } else {
            _launchWindowUiState.update { state ->
                val updatedMap = state.launchWindows.mapValues { (_, list) ->
                    list.map { card ->
                        if (card == launchWindowCard) card.copy(isFavorite = true) else card
                    }.toMutableList()
                }
                state.copy(launchWindows = updatedMap)
            }
            favoritesRepository.addFavoriteIfNotExists(
                Favorites(
                    locationId = _location.value.id,
                    launchWindow = launchWindowCard.launchWindow.fromTime.toEpochMilliseconds(),
                    launchWindowColor = launchWindowCard.launchWindow.safetyStatus.safetyLevel.toString()
                )
            )
        }
    }

    /**
     * Updates the sorting of launch windows based on the selected [SortOption].
     *
     * @param newSortingOption The new sorting option to apply.
     */
    fun updateSortingOfLaunchWindows(newSortingOption: SortOption) {
        _launchWindowUiState.update { currentState ->
            val sortedLaunchWindows =
                sortOptions(currentState.launchWindows.flatMap { it.value }, newSortingOption)
            val groupedLaunchWindows =
                sortedLaunchWindows.groupBy { it.launchWindow.safetyStatus.safetyLevel }
                    .mapValues { it.value.toMutableList() }
            currentState.copy(launchWindows = groupedLaunchWindows)
        }
    }
}
