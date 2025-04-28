package no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.airForecast.AirForecastList
import no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.groundForecast.GroundForecastList
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateEuFormat
import no.uio.ifi.in2000.team_13.ignis.utils.localDateWithMonth


// Main Screen method
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherForecastScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherForecastScreenViewModel = hiltViewModel(),
    isAirMode: Boolean,
    toggleAirMode: () -> Unit,
    gribForecastNavigation: (Instant) -> Unit
) {
    val state = viewModel.uiState.collectAsState()
    // Groups hours based off date
    val groupForecast = state.value.quickViewForecast.groupBy { localDateWithMonth(it.dateTime) }
    val gribFilesList = state.value.quickViewGribFiles
    val options = listOf("Ground", "Air")

    Column(
        modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            state.value.location?.locationName ?: "Location not found",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp),
            fontWeight = FontWeight.Bold
        )
        Text(
            "${
                state.value.quickViewForecast.firstOrNull()?.dateTime?.let {
                    fullLocalDateEuFormat(
                        it
                    )
                }
            } - ${
                state.value.quickViewForecast.lastOrNull()?.dateTime?.let { fullLocalDateEuFormat(it) }
            }",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp),
        )

        Row(
            modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            MultiChoiceSegmentedButton(
                selectedIndex = if (isAirMode) 1 else 0,
                onIndexChange = { toggleAirMode() },
                options = options
            )
        }
        PullToRefreshBox(
            onRefresh = { viewModel.fetchQuickViewForecast() },
            isRefreshing = state.value.isLoading,
        ) {
            // 2 distinct methods one for forecast ground screen and one for forecast air screen,
            if (isAirMode) {
                // Display air forecast when isAirMode is true
                AirForecastList(
                    modifier,
                    gribFilesList,
                    navigateToGribDetails = gribForecastNavigation
                )
            } else {
                // Display ground forecast when isAirMode is false
                GroundForecastList(modifier, groupForecast)
            }
        }
    }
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

@Preview
@Composable
fun MultiChoiceSegmentedButtonPreview() {
    MultiChoiceSegmentedButton(
        selectedIndex = 0,
        onIndexChange = {},
        options = listOf("Ground", "Air")
    )
}