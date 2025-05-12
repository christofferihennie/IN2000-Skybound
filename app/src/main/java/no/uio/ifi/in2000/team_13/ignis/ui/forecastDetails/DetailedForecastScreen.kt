package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import no.uio.ifi.in2000.team_13.ignis.LocalSnackbarHostState
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.HourlyForecastDetails
import no.uio.ifi.in2000.team_13.ignis.ui.components.LoadingSpinner
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime
import no.uio.ifi.in2000.team_13.ignis.utils.timeSpanWithMonth
import kotlin.time.Duration.Companion.hours


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestingDetailedForecastScreen(
    time: Instant,
    viewModel: DetailedForecastViewModel = hiltViewModel(),
    isAirMode: Boolean,
    toggleAirMode: () -> Unit,
) {
    val options = listOf("Ground", "Air")
    var selectedGribIndex by remember { mutableIntStateOf(0) }

    val groundState: DetailedForecastViewModel.DetailedForecastUiState =
        viewModel.groundUiState.collectAsState().value
    val airState: DetailedForecastViewModel.GribForecastUiState =
        viewModel.airUiState.collectAsState().value

    val twoPairs = airState.gribForecast

    val gribOptions: List<String> = listOfNotNull(
        twoPairs?.isobaricGribForecastFirst, twoPairs?.isobaricGribForecastSecond
    ).map { forecast ->
        val start = forecast.time
        val end = start + 3.hours
        "${justLocalTime(start)}–${justLocalTime(end)}"
    }
    val noAirData = twoPairs
        ?.let { pair ->
            pair.isobaricGribForecastFirst == null &&
                    pair.isobaricGribForecastSecond == null
        } != false
    val selectedForecast = if (selectedGribIndex == 0) {
        twoPairs?.isobaricGribForecastFirst?.forecast
    } else {
        twoPairs?.isobaricGribForecastSecond?.forecast
    }

    LaunchedEffect(time) {
        viewModel.getDetailedFourHourForecast(time)
        viewModel.fetchOverlappingIsobaricGribFiles(time)
        viewModel.loadFavorites()
    }

    LaunchedEffect(groundState.location) {
        viewModel.loadFavorites()
    }

    val snackbarHostState = LocalSnackbarHostState.current
    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { message ->
            val noNetwork = snackbarHostState.showSnackbar(message, "Try Again")
            if (noNetwork == SnackbarResult.ActionPerformed) {
                viewModel.getDetailedFourHourForecast(time)
            }
        }
    }

    val loading = if (isAirMode) airState.isLoadingAir else groundState.isLoadingGround

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column {
            Text(
                groundState.locationName ?: "Loading",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            LoadingSpinner(isLoading = groundState.isLoadingGround || airState.isLoadingAir) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    groundState.launchWindowForecast?.let { forecast ->
                        Text(
                            timeSpanWithMonth(
                                forecast.fromTime,
                                if (forecast.fromTime != forecast.toTime) forecast.toTime else forecast.fromTime.plus(
                                    duration = 6.hours
                                )
                            ), style = MaterialTheme.typography.headlineSmall
                        )
                    }
                    IconButton(
                        onClick = {
                            groundState.launchWindowForecast?.let {
                                viewModel.toggleFavorite(
                                    it.fromTime
                                )
                            }
                        }) {
                        Icon(
                            modifier = Modifier.size(32.dp),
                            imageVector = if (groundState.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            tint = if (groundState.isFavorite) IgnisTheme.colors.favoriteYellow else Color.Gray,
                            contentDescription = if (groundState.isFavorite) "Favorited" else "Mark as Favorite"
                        )
                    }

                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Column(
                Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MultiChoiceSegmentedButton(
                    selectedIndex = if (isAirMode) 1 else 0,
                    onIndexChange = { toggleAirMode() },
                    options = options,
                    widthScale = 200.dp
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (isAirMode) {
                    GribDropDownMenu(
                        options = gribOptions,
                        selectedIndex = selectedGribIndex,
                        onOptionSelected = { selectedGribIndex = it })
                }
            }
            PullToRefreshBox(
                onRefresh = {
                    viewModel.fetchOverlappingIsobaricGribFiles(time)
                }, isRefreshing = loading
            ) {
                if (isAirMode) {
                    if (noAirData) {
                        NoGribDataWarning()
                    } else if (selectedForecast != null) {
                        GribDataForecastList(selectedForecast)
                    }
                } else {
                    groundState.launchWindowForecast?.let { ForecastGroundList(it.details) }
                }
            }
        }
    }
}

@Composable
fun NoGribDataWarning() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp),
        verticalArrangement = Arrangement.Top,
    ) {
        Text(
            text = "Sorry, we can’t show air weather data for that time range. Air forecasts are only available up to 24 hours in advance",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Normal,
            modifier = Modifier
        )
    }

}

@Composable
fun ForecastRow(data: HourlyForecastDetails) {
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
            Text("${data.windSpeed} (${data.windSpeedOfGust})m/s")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewForecastCard() {
    ForecastRow(
        HourlyForecastDetails(
            time = Instant.parse("2023-10-01T12:00:00Z"),
            temperature = 20.0,
            humidity = 50.0,
            windSpeed = 5.0,
            windSpeedOfGust = 10.0,
            windDirection = 180.0,
            precipitationAmount = 0.0,
            statusSymbol = "lightrainshowersandthunder_polartwilight",
            fogFraction = 0.0,
            dewPoint = 0.0,
            cloudFraction = 0.0
        )
    )
}

