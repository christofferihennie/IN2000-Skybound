package no.uio.ifi.in2000.team_13.ignis.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast



@HiltViewModel
class HomeScreenViewModel @Inject constructor() : ViewModel() {
    var forecastsReady by mutableStateOf(emptyList<LaunchWindowForecast>())
    var forecastsMaybe by mutableStateOf(emptyList<LaunchWindowForecast>())
    var forecastsDanger by mutableStateOf(emptyList<LaunchWindowForecast>())
}

