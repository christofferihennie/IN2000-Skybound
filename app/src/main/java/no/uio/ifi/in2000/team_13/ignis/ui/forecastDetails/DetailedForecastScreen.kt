package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedFourHourForecast
import no.uio.ifi.in2000.team_13.ignis.ui.components.DetailedWeatherCard
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime
import no.uio.ifi.in2000.team_13.ignis.utils.localDateWithMonth

@Composable
fun TestingDetailedForecastScreen(
    time: Instant,
    viewModel: DetailedForecastViewModel = hiltViewModel()
) {
    val state: DetailedForecastViewModel.DetailedForecastUiState =
        viewModel.uiState.collectAsState().value

    LaunchedEffect(time) {
        viewModel.getDetailedFourHourForecast(time)
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column {
            Text(
                state.locationName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "${localDateWithMonth(time)}. From ${justLocalTime(time)} to ${
                    state.detailedFourHourForecast.lastOrNull()?.time?.let { justLocalTime(it) } ?: "..."
                }", style = MaterialTheme.typography.headlineSmall)
        }
        LazyColumn(
            Modifier
                .fillMaxHeight()
                .weight(1f), verticalArrangement = Arrangement.Center
        ) {
            items(state.detailedFourHourForecast) { data ->
                DetailedWeatherCard(data)
            }
        }
    }
}

@Composable
fun ForecastRow(data: DetailedFourHourForecast) {
    val context = LocalContext.current
    val resourceId = context.resources.getIdentifier(
        data.statusSymbol, "drawable", context.packageName
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val fontSize = LocalTextStyle.current.fontSize
            Icon(
                modifier = Modifier.size(fontSize.value.dp + 12.dp),
                painter = painterResource(id = resourceId),
                contentDescription = data.statusSymbol,
                tint = Color.Unspecified
            )
            Text(justLocalTime(data.time))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("${data.temperature}°C")
            Text("${data.windSpeed}(${data.windSpeedOfGust})m/s")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewForecastCard() {
    ForecastRow(
        DetailedFourHourForecast(
            time = Instant.parse("2023-10-01T12:00:00Z"),
            temperature = 20.0,
            humidity = 50.0,
            windSpeed = 5.0,
            windSpeedOfGust = 10.0,
            precipitationAmount = 0.0,
            statusSymbol = "lightrainshowersandthunder_polartwilight",
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudFraction = 0.0
        )
    )
}