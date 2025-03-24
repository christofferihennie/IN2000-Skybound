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
import javax.inject.Inject

@HiltViewModel
class TestingScreenViewModel @Inject constructor(
    private val isobaricgribRepository: IsobaricGribForecastRepository
) : ViewModel() {

    data class TestUiState(
        val isLoading: Boolean = true,
        val error: String = "",
        val data: IsobaricGribForecast?
    )

    private val _testingData: MutableStateFlow<TestUiState> = MutableStateFlow<TestUiState>(
        TestUiState(
            isLoading = true,
            error = "",
            data = null
        )
    )

    val testingData: StateFlow<TestUiState> = _testingData.asStateFlow()

    init {
        fetchIsobaricgribData()
    }

    private fun fetchIsobaricgribData() {
        viewModelScope.launch {
            try {
                _testingData.update { it.copy(isLoading = true) }
                val data =
                    isobaricgribRepository.getIsobaricGribForecast(
                        Clock.System.now(),
                        59.9434,
                        10.7180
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
}