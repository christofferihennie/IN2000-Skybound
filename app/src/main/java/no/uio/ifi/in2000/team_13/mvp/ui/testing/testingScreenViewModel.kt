package no.uio.ifi.in2000.team_13.mvp.ui.testing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team_13.mvp.data.repository.airForecast.IsobaricgribRepository
import javax.inject.Inject

@HiltViewModel
class TestingScreenViewModel @Inject constructor(
    private val isobaricgribRepository: IsobaricgribRepository
) : ViewModel() {

    init {
        fetchIsobaricgribData()
    }

    private fun fetchIsobaricgribData() {
        viewModelScope.launch {
            isobaricgribRepository.testIsobraicgribResponse()
        }
    }
}