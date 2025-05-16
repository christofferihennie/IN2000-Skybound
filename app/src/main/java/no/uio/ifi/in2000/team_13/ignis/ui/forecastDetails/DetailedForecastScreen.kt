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
import no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails.airForecastDetails.GribDataForecastList
import no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails.airForecastDetails.GribDropDownMenu
import no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails.groundForecastDetails.ForecastGroundList
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import no.uio.ifi.in2000.team_13.ignis.ui.utils.justLocalTime
import no.uio.ifi.in2000.team_13.ignis.ui.utils.timeSpanWithMonth
import kotlin.time.Duration.Companion.hours


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestingDetailedForecastScreen(
    time: Instant,
    viewModel: DetailedForecastViewModel = hiltViewModel(),
    isAirMode: Boolean,
    toggleAirMode: () -> Unit,
) {
    val groundLocationForeCastUiState =
        viewModel.groundLocationForeCastUiState.collectAsState().value
    val isobaricGribForecastUiState = viewModel.isobaricGribForecastUiState.collectAsState().value
    val location = viewModel.location.collectAsState().value

    LaunchedEffect(time) {
        viewModel.getDetailedLocationForecast(time)
        viewModel.getAvailableRelevantGribFiles(
            groundLocationForeCastUiState.data?.fromTime ?: time,
            groundLocationForeCastUiState.data?.toTime ?: (time + 4.hours)
        )
    }

    val snackbarHostState = LocalSnackbarHostState.current

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { message ->
            val noNetwork = snackbarHostState.showSnackbar(message, "Try Again")
            if (noNetwork == SnackbarResult.ActionPerformed) {
                viewModel.getDetailedLocationForecast(time)
                viewModel.getAvailableRelevantGribFiles(
                    groundLocationForeCastUiState.data?.fromTime ?: time,
                    groundLocationForeCastUiState.data?.toTime ?: (time + 4.hours)
                )
            }
        }
    }

    var selectedGribFile by remember { mutableIntStateOf(0) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column {
            Text(
                location.locationName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                groundLocationForeCastUiState.data?.let {
                    Text(
                        timeSpanWithMonth(it.fromTime, it.toTime),
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                IconButton(
                    onClick = { viewModel.toggleFavorite() }) {
                    Icon(
                        modifier = Modifier.size(32.dp),
                        imageVector = if (groundLocationForeCastUiState.data?.isFavorite == true) Icons.Default.Star else Icons.Default.StarBorder,
                        tint = if (groundLocationForeCastUiState.data?.isFavorite == true) IgnisTheme.colors.favoriteYellow else Color.Gray,
                        contentDescription = if (groundLocationForeCastUiState.data?.isFavorite == true) "Favorited" else "Mark as Favorite"
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SingleChoiceSegmentedButton(
                selectedIndex = if (isAirMode) 1 else 0,
                onIndexChange = { toggleAirMode() },
                options = listOf("Ground", "Air"),
                widthScale = 200.dp,
                optionsEnables = listOf(
                    true, isobaricGribForecastUiState.gribFiles.isNotEmpty()
                )
            )
        }
        when (isAirMode) {
            true -> {
                LoadingSpinner(isLoading = isobaricGribForecastUiState.isLoading) {
                    PullToRefreshBox(onRefresh = {
                        viewModel.getAvailableRelevantGribFiles(
                            groundLocationForeCastUiState.data?.fromTime ?: time,
                            groundLocationForeCastUiState.data?.toTime ?: (time + 4.hours)
                        )
                    }, isRefreshing = isobaricGribForecastUiState.isLoading) {
                        Column(
                            modifier = Modifier.padding(bottom = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            GribDropDownMenu(
                                options = isobaricGribForecastUiState.availableGribFiles.map {
                                    "${
                                        justLocalTime(
                                            it
                                        )
                                    }–${justLocalTime(it + 3.hours)}"
                                },
                                onOptionSelected = { selectedGribFile = it },
                                selectedIndex = selectedGribFile,
                            )
                            GribDataForecastList(
                                isobaricGribForecastUiState.gribFiles[selectedGribFile].forecast
                            )
                        }
                    }
                }
            }

            false -> {
                LoadingSpinner(isLoading = groundLocationForeCastUiState.isLoading) {
                    PullToRefreshBox(onRefresh = {
                        viewModel.getDetailedLocationForecast(time)
                    }, isRefreshing = groundLocationForeCastUiState.isLoading) {
                        groundLocationForeCastUiState.data?.let { ForecastGroundList(it.details) }
                    }
                }
            }
        }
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

