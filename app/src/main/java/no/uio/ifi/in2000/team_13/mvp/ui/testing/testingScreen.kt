package no.uio.ifi.in2000.team_13.mvp.ui.testing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.mvp.ui.testing.TestingScreenViewModel.TestUiState

@Composable
fun TestingScreen(modifier: Modifier = Modifier, viewModel: TestingScreenViewModel) {
    val state: TestUiState by viewModel.testingData.collectAsState()

    var lat: String by remember { mutableStateOf(state.coordinates.first.toString()) }
    var lon: String by remember { mutableStateOf(state.coordinates.second.toString()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Coordinates ${state.isobaricGribForecast?.coordinates}",
            modifier = Modifier
                .align(alignment = Alignment.CenterHorizontally)
        )
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = lat,
                    onValueChange = {
                        lat = it
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.weight(1f),
                    label = { Text("Latitude") },
                )
                TextField(
                    value = lon,
                    onValueChange = {
                        lon = it
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.weight(1f),
                    label = { Text("Longitude") },
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = { viewModel.updateCoordinates(lat.toDouble(), lon.toDouble()) }) {
                    Text("Save coordinates")
                }
                Button(onClick = { viewModel.fetchAllData() }) {
                    Text("Fetch data")
                }
            }
        }
        Text(
            text = "Dataset: ${state.isobaricGribForecast?.time.toString()}",
            modifier = Modifier
                .align(alignment = Alignment.CenterHorizontally)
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