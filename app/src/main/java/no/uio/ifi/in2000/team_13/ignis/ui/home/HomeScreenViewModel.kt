package no.uio.ifi.in2000.team_13.ignis.ui.home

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
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.LocationsRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast

import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor (
    private val locationsRepository: LocationsRepository
) : ViewModel() {


    data class HomeScreenUiState(
        val location: Location? = null,
        val isLoading: Boolean = false,
        val errorMessage: String = "",
    )

    var forecastsReady by mutableStateOf(emptyList<LaunchWindowForecast>())
    var forecastsMaybe by mutableStateOf(emptyList<LaunchWindowForecast>())
    var forecastsDanger by mutableStateOf(emptyList<LaunchWindowForecast>())

    private val _uiState: MutableStateFlow<HomeScreenUiState> =
        MutableStateFlow(HomeScreenUiState())

    val uiState: StateFlow<HomeScreenUiState> = _uiState.asStateFlow()

    suspend fun fetchLocation(){
        val location: Location? = locationsRepository.getActiveLocation()

        _uiState.update {
            it.copy(
                location = location
            )
        }

    }
}

