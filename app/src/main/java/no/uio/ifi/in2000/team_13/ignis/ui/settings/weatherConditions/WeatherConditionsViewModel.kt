package no.uio.ifi.in2000.team_13.ignis.ui.settings.weatherConditions

import android.util.Log
import androidx.compose.foundation.ScrollState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team_13.ignis.data.repository.database.WeatherConditionsRepository
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.WeatherConditions
import no.uio.ifi.in2000.team_13.ignis.ui.utils.UiState
import javax.inject.Inject

@HiltViewModel
class WeatherConditionsViewModel @Inject constructor(
    private val weatherConditionsRepository: WeatherConditionsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<WeatherConditions>>(UiState())
    val uiState = _uiState.asStateFlow()

    private val _scrollState = MutableStateFlow<ScrollState>(ScrollState(0))
    val scrollState = _scrollState.asStateFlow()

    init {
        getWeatherConditions()
    }

    /**
     * Fetches the current weather conditions from the repository and updates the UI state.
     */
    private fun getWeatherConditions() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }

                val weatherConditions = weatherConditionsRepository.getWeatherConditions()
                Log.d("WeatherConditionsViewModel", "Weather conditions: $weatherConditions")

                _uiState.update { it.copy(data = weatherConditions) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Updates the weather conditions in the repository and updates the UI state.
     *
     * @param weatherConditions The new weather conditions to be saved.
     */
    fun updateWeatherConditions(weatherConditions: WeatherConditions) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }

                weatherConditionsRepository.updateWeatherCondition(weatherConditions)
                _uiState.update { it.copy(data = weatherConditions) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /**
     * Resets the weather conditions to default values in the repository and updates the UI state.
     */
    fun resetWeatherConditions() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }

                val weatherConditions = weatherConditionsRepository.resetWeatherConditions(
                    _uiState.value.data?.id
                        ?: 0
                )

                _uiState.update { it.copy(data = weatherConditions) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
