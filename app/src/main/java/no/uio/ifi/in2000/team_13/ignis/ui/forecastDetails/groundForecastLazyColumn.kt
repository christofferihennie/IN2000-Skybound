package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedFourHourForecast
import no.uio.ifi.in2000.team_13.ignis.ui.components.DetailedWeatherCard


@Composable
fun forecastGroundList(detailedList: List<DetailedFourHourForecast>){
    LazyColumn(
        Modifier
            .fillMaxHeight(),
        verticalArrangement = Arrangement.Center
    ) {
        items(detailedList) { data ->
            DetailedWeatherCard(data)
        }
    }
}