package no.uio.ifi.in2000.team_13.ignis.ui.gribForecast

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime
import no.uio.ifi.in2000.team_13.ignis.utils.localDateWithMonth
import kotlin.time.Duration.Companion.hours


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GribForecastScreen(
    time: Instant,
    viewModel: GribForecastScreenViewModel = hiltViewModel()
) {
    val state: GribForecastScreenViewModel.GribForecastUiState =
        viewModel.uiState.collectAsState().value
    val gribLevelData = state.gribForecast

    LaunchedEffect(time) {
        viewModel.getThreeHourIsobaricForecast(time)
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            // The name shouldnt have to wait for grib data to be loaded, have to fix
            state.locationCoordinates?.locationName ?: "Loading...",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp),
            fontWeight = FontWeight.Bold
        )
        Text(
            text = time?.let {
                "${localDateWithMonth(it)}. From ${justLocalTime(it)} to ${justLocalTime(it + 3.hours)}"
            } ?: "Loading date",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )
        Spacer(Modifier.height(40.dp))
        PullToRefreshBox(
            onRefresh = { viewModel.getThreeHourIsobaricForecast(time) },
            isRefreshing = state.isLoading,
        ) {
            GribForecastList(gribLevelData)
        }
    }
}

