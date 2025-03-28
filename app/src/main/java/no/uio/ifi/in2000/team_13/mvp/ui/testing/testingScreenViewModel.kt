package no.uio.ifi.in2000.team_13.ignis.ui.testing

import IsobaricGribForecast
import NowForecastResponse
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
import no.uio.ifi.in2000.team_13.ignis.data.repository.isobaricGribForecast.IsobaricGribForecastRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.locationForecast.LocationForecastRepository
import no.uio.ifi.in2000.team_13.ignis.data.repository.nowForecast.NowForecastRepository
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LocationForecastResponse
import no.uio.ifi.in2000.team_13.ignis.utils.SimpleCoordinateStorage
import javax.inject.Inject

@HiltViewModel
class TestingScreenViewModel @Inject constructor(
    private val nowForecastRepository: NowForecastRepository,
    private val isobaricgribRepository: IsobaricGribForecastRepository,
    private val simpleCoordinateStorage: SimpleCoordinateStorage,
    private val locationForecastRepository: LocationForecastRepository
) : ViewModel() {

    data class TestUiState(
        val isLoading: Boolean = true,
        val error: String = "",
        val isobaricGribForecast: IsobaricGribForecast? = null,
        val nowForecast: NowForecastResponse? = null,
        val locationForecast: LocationForecastResponse? = null,
        val coordinates: Pair<Double, Double>
    )


    private val _testingData: MutableStateFlow<TestUiState> = MutableStateFlow(
        TestUiState(
            coordinates = simpleCoordinateStorage.getCoordinates()
        )
    )

    val testingData: StateFlow<TestUiState> = _testingData.asStateFlow()

    init {
        fetchAllData()
    }

    fun fetchAllData() {
        fetchIsobaricgribData()
        fetchNowForecast()
        fetchLocationForecast()
    }

    fun fetchIsobaricgribData() {
        viewModelScope.launch {
            try {
                _testingData.update { it.copy(isLoading = true) }
                val coordinates: Pair<Double, Double> = simpleCoordinateStorage.getCoordinates()
                val data: IsobaricGribForecast =
                    isobaricgribRepository.getIsobaricGribForecast(
                        Clock.System.now(),
                        coordinates.first,
                        coordinates.second
                    )
                Log.d("Isobaricgrib", "Data: $data")
                _testingData.update { it.copy(isobaricGribForecast = data) }
            } catch (e: Exception) {
                Log.e("Isobaricgrib", e.message.toString())
                _testingData.update { it.copy(error = e.message.toString()) }
            } finally {
                _testingData.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun fetchNowForecast() {
        viewModelScope.launch {
            try {
                _testingData.update { it.copy(isLoading = true) }
                val coordinates: Pair<Double, Double> = simpleCoordinateStorage.getCoordinates()
                val data: NowForecastResponse = nowForecastRepository.getNowForecastAtLocation(
                    coordinates.first,
                    coordinates.second
                )
                Log.d("NowForecast", "Data: $data")
                _testingData.update { it.copy(nowForecast = data) }
            } catch (e: Exception) {
                Log.e("NowForecastDataSource", e.message.toString())
            } finally {
                _testingData.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun fetchLocationForecast() {
        viewModelScope.launch {
            try {
                _testingData.update { it.copy(isLoading = true) }
                val coordinates: Pair<Double, Double> = simpleCoordinateStorage.getCoordinates()
                val data: LocationForecastResponse = locationForecastRepository.getLocationForecast(
                    coordinates.first,
                    coordinates.second
                )
                Log.d("LocationForecast", "Data: $data")
                _testingData.update { it.copy(locationForecast = data) }
            } catch (e: Exception) {
                Log.e("LocationForecastDataSource", e.message.toString())
            } finally {
                _testingData.update { it.copy(isLoading = false) }
            }
        }
    }

    fun updateCoordinates(lat: Double, lon: Double) {
        simpleCoordinateStorage.saveCoordinates(lat, lon)
    }
}