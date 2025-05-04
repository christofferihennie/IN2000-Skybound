package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails

import GribDataForecastList
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoodBad
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedFourHourForecast
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime
import no.uio.ifi.in2000.team_13.ignis.utils.localDateWithMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestingDetailedForecastScreen(
    time: Instant,
    viewModel: DetailedForecastViewModel = hiltViewModel(),
    isAirMode: Boolean,
    toggleAirMode: () -> Unit,
) {
    val options = listOf("Ground", "Air")
    val state: DetailedForecastViewModel.DetailedForecastUiState =
        viewModel.uiState.collectAsState().value
    val detailedList = state.detailedFourHourForecast
    val gribList = state.gribForecast

    LaunchedEffect(time, isAirMode) {
        if (isAirMode) {
            viewModel.getThreeHourIsobaricForecast(time)
        } else {
            viewModel.getDetailedFourHourForecast(time)
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                state.locationName,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = MaterialTheme.typography.labelLarge.fontWeight
            )
            Text(
                text = "${localDateWithMonth(time)}. From ${justLocalTime(time)} to ${
                    state.detailedFourHourForecast.lastOrNull()?.time?.let { justLocalTime(it) } ?: "..."
                }", style = MaterialTheme.typography.headlineSmall)
        }
        Row(
            Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            MultiChoiceSegmentedButton(
                selectedIndex = if (isAirMode) 1 else 0,
                onIndexChange = { toggleAirMode() },
                options = options
            )
        }
        PullToRefreshBox(
            onRefresh = {
                viewModel.getThreeHourIsobaricForecast(time)
            },
            isRefreshing = state.isLoading
        ) {
            if (isAirMode) {
                when {
                    state.isLoading -> {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {}
                    }

                    !state.isLoading && state.gribForecast != null && state.gribForecast.isNullOrEmpty() -> {
                        NoGribDataWarning()
                    }

                    else -> {
                        if (gribList != null) {
                            GribDataForecastList(gribList)
                        }
                    }
                }
            } else {
                forecastGroundList(detailedList)
            }
        }
    }
}

@Composable
fun NoGribDataWarning() {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.MoodBad,
            contentDescription = "Cloud",
            modifier = Modifier.size(50.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "No Available Air Weather Data",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
        )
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

// Multi choice button for Ground and Air
@Composable
fun MultiChoiceSegmentedButton(
    selectedIndex: Int,
    onIndexChange: (Int) -> Unit,
    options: List<String>
) {
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier.width(200.dp)
    ) {
        options.forEachIndexed { index, label ->
            SegmentedButton(
                shape = when (index) {
                    0 -> RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)
                    options.size - 1 -> RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp)
                    else -> RoundedCornerShape(0.dp)
                },
                onClick = { onIndexChange(index) },
                selected = index == selectedIndex,
                label = {
                    Text(
                        label,
                        fontWeight = MaterialTheme.typography.labelLarge.fontWeight
                    )
                },
                icon = {},
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContentColor = MaterialTheme.colorScheme.primary,
                )
            )
        }
    }
}