package no.uio.ifi.in2000.team_13.mvp.ui.testing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.mvp.ui.testing.TestingScreenViewModel.TestUiState

@Composable
fun TestingScreen(modifier: Modifier = Modifier, viewModel: TestingScreenViewModel) {
    val state: TestUiState by viewModel.testingData.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Coordinates ${state.data?.coordinates}",
            modifier = Modifier
                .align(alignment = Alignment.CenterHorizontally)
        )
        Text(
            text = "Dataset: ${state.data?.time.toString()}",
            modifier = Modifier
                .align(alignment = Alignment.CenterHorizontally)
        )
        LazyColumn {
            items(state.data?.forecast.orEmpty().reversed()) { data ->
                Text(
                    text = "${data.height} ${state.data?.units?.get("height")}: ${data.temperature} °C, ${data.windSpeed} m/s, ${data.windDirection}°",
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

    }
}