package no.uio.ifi.in2000.team_13.mvp.ui.testing

import IsobaricGribForecast
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import no.uio.ifi.in2000.team_13.mvp.data.repository.isobaricGribForecast.IsobaricGribForecastRepository
import no.uio.ifi.in2000.team_13.mvp.utils.SimpleCoordinateStorage
import javax.inject.Inject

@HiltViewModel
class TestingScreenViewModel @Inject constructor(
    private val isobaricgribRepository: IsobaricGribForecastRepository,
    private val simpleCoordinateStorage: SimpleCoordinateStorage
) : ViewModel() {

    data class TestUiState(
        val isLoading: Boolean = true,
        val error: String = "",
        val data: IsobaricGribForecast?,
        val coordinates: Pair<Double, Double>
    )

    private val _testingData: MutableStateFlow<TestUiState> = MutableStateFlow<TestUiState>(
        TestUiState(
            isLoading = true,
            error = "",
            data = null,
            coordinates = simpleCoordinateStorage.getCoordinates()
        )
    )

    val testingData: StateFlow<TestUiState> = _testingData.asStateFlow()

    init {
        fetchIsobaricgribData()
    }

    fun fetchIsobaricgribData() {
        viewModelScope.launch {
            try {
                _testingData.update { it.copy(isLoading = true) }
                val coordinates: Pair<Double, Double> = simpleCoordinateStorage.getCoordinates()
                val data =
                    isobaricgribRepository.getIsobaricGribForecast(
                        Clock.System.now(),
                        coordinates.first,
                        coordinates.second
                    )
                Log.d("Isobaricgrib", "Data: $data")
                _testingData.update { it.copy(data = data) }
            } catch (e: Exception) {
                Log.e("Isobaricgrib", e.message.toString())
                _testingData.update { it.copy(error = e.message.toString()) }
            } finally {
                _testingData.update { it.copy(isLoading = false) }
            }
        }
    }

    fun updateCoordinates(lat: Double, lon: Double) {
        simpleCoordinateStorage.saveCoordinates(lat, lon)
    }
}