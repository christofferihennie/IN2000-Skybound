package no.uio.ifi.in2000.team_13.ignis.ui.testing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.ignis.ui.testing.TestingScreenViewModel.TestUiState

@Composable
fun TestingScreen(modifier: Modifier = Modifier, viewModel: TestingScreenViewModel) {
    val state: TestUiState by viewModel.testingData.collectAsState()


    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Button(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            onClick = { viewModel.fetchAllData() }) {
            Text("Re-fetch data")
        }
        Text(
            text = "Coordinates ${state.isobaricGribForecast?.coordinates}",
            modifier = Modifier.align(alignment = Alignment.CenterHorizontally)
        )
        Text(
            text = "Dataset: ${state.isobaricGribForecast?.time.toString()}",
            modifier = Modifier.align(alignment = Alignment.CenterHorizontally)
        )
        Column(Modifier.fillMaxSize()) {
            Text(
                text = "Isobarc Grib Forecast",
                modifier = Modifier.padding(16.dp),
                fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                fontStyle = MaterialTheme.typography.headlineMedium.fontStyle
            )
            LazyColumn(Modifier.weight(1f)) {
                items(state.isobaricGribForecast?.forecast.orEmpty().reversed()) { data ->
                    Text(
                        text = "${data.height} ${state.isobaricGribForecast?.units?.get("height")}: ${data.temperature} °C, ${data.windSpeed} m/s, ${data.windDirection}°",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            Text(
                text = "Now Forecast",
                modifier = Modifier.padding(16.dp),
                fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                fontStyle = MaterialTheme.typography.headlineMedium.fontStyle
            )
            LazyColumn(Modifier.weight(1f)) {
                items(state.nowForecast?.properties?.timeseries.orEmpty()) { data ->
                    Text("Now forecast: $data")
                }
            }
            Text(
                text = "Location Forecast",
                modifier = Modifier.padding(16.dp),
                fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                fontStyle = MaterialTheme.typography.headlineMedium.fontStyle
            )
            LazyColumn(Modifier.weight(1f)) {
                items(state.locationForecast?.properties?.timeseries.orEmpty()) { data ->
                    Text("Now forecast: $data")
                }
            }
        }
    }
}