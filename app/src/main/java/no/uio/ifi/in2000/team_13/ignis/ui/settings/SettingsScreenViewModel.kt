package no.uio.ifi.in2000.team_13.ignis.ui.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import no.uio.ifi.in2000.team_13.ignis.utils.SimpleCoordinateStorage
import javax.inject.Inject

@HiltViewModel
class SettingsScreenViewModel @Inject constructor(
    private val simpleCoordinateStorage: SimpleCoordinateStorage
) : ViewModel() {
    private val _coordinates: MutableStateFlow<Pair<Double, Double>> =
        MutableStateFlow(simpleCoordinateStorage.getCoordinates())

    val coordinates: StateFlow<Pair<Double, Double>> = _coordinates.asStateFlow()

    fun updateCoordinates(lat: Double, lon: Double) {
        simpleCoordinateStorage.saveCoordinates(lat, lon)
        _coordinates.value = Pair(lat, lon)
    }

}