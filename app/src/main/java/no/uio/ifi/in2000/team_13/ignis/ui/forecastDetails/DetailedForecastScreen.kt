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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MoodBad
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedFourHourForecast
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortOption
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime
import no.uio.ifi.in2000.team_13.ignis.utils.localDateWithMonth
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
    var selectedGribIndex by remember { mutableStateOf(0) }
    val groundState: DetailedForecastViewModel.DetailedForecastUiState =
        viewModel.groundUiState.collectAsState().value
    val airState: DetailedForecastViewModel.GribForecastUiState =
        viewModel.airUiState.collectAsState().value

    val detailedList = groundState.detailedFourHourForecast
    val twoPairs = airState.gribForecast

    val gribOptions: List<String> = listOfNotNull(
        twoPairs?.isobaricGribForecastFirst,
        twoPairs?.isobaricGribForecastSecond
    ).map { forecast ->
        val start = forecast.time
        val end = start + 3.hours
        "${justLocalTime(start)}–${justLocalTime(end)}"
    }
    val selectedForecast =
        if (selectedGribIndex == 0) {
            twoPairs?.isobaricGribForecastFirst?.forecast
        } else {
            twoPairs?.isobaricGribForecastSecond?.forecast
        }

    LaunchedEffect(time) {
        viewModel.getDetailedFourHourForecast(time)
        viewModel.fetchOverlappingIsobaricGribFiles(time)
    }

    val loading = if (isAirMode) airState.isLoadingAir else groundState.isLoadingGround

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                groundState.locationName,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = MaterialTheme.typography.labelLarge.fontWeight
            )
            Text(
                text = "${localDateWithMonth(time)}. From ${justLocalTime(time)} to ${
                    groundState.detailedFourHourForecast.lastOrNull()?.time?.let { justLocalTime(it) } ?: "..."
                }", style = MaterialTheme.typography.headlineSmall)
        }
        Column(
            Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MultiChoiceSegmentedButton(
                selectedIndex = if (isAirMode) 1 else 0,
                onIndexChange = { toggleAirMode() },
                options = options,
                widthScale = 200.dp
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (isAirMode) {
                GribDropDownMenu(
                    options = gribOptions,
                    selectedIndex = selectedGribIndex,
                    onOptionSelected = { selectedGribIndex = it }
                )
            }
        }
        PullToRefreshBox(
            onRefresh = {
                viewModel.fetchOverlappingIsobaricGribFiles(time)
            },
            isRefreshing = loading
        ) {
            if (isAirMode) {
                if (airState.isLoadingAir) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    }
                } else if (twoPairs == null) {
                    NoGribDataWarning()
                } else {
                    if (selectedForecast != null) {
                        GribDataForecastList(selectedForecast)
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

