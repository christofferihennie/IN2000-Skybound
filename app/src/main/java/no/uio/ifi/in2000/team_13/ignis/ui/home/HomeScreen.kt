package no.uio.ifi.in2000.team_13.ignis.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Clock
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortMenu
import no.uio.ifi.in2000.team_13.ignis.ui.theme.green_sorting
import no.uio.ifi.in2000.team_13.ignis.ui.theme.yellow_sorting
import no.uio.ifi.in2000.team_13.ignis.ui.theme.red_sorting

@Composable
fun HomeScreen(
    forecastsReady: List<LaunchWindowForecast>,
    forecastsMaybe: List<LaunchWindowForecast>,
    forecastsDanger: List<LaunchWindowForecast>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Text(text = "Ole Johan Dahls Hus", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text(text = "15.06.2025 - 19.06.2025", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
        ) {
            Text(text = "Your Favorites", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.width(16.dp))
            Icon(
                modifier = Modifier.size(24.dp, 24.dp),
                imageVector = Icons.Default.Star,
                contentDescription = "Favorited"
            )
            Spacer(modifier = Modifier.weight(1f))

            SortMenu { selectedSort ->
                println("User selected $selectedSort")
            }
        }

        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LaunchCategory("Ready to Launch", green_sorting, forecastsReady)
            LaunchCategory("Re-evaluate Launch", yellow_sorting, forecastsMaybe)
            LaunchCategory("DO NOT LAUNCH", red_sorting, forecastsDanger)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val dummyForecasts = List(3) {
        LaunchWindowForecast(
            fromTime = Clock.System.now(),
            toTime = Clock.System.now(),
            temperature = 18,
            precipitationAmount = 0.4,
            windStrength = 3,
            windGustStrength = 6,
            humidity = 40,
            symbolCode = "clearsky_day"
        )
    }

    HomeScreen(
        forecastsReady = dummyForecasts,
        forecastsMaybe = dummyForecasts,
        forecastsDanger = dummyForecasts
    )
}






