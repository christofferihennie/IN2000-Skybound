package no.uio.ifi.in2000.team_13.ignis.ui.launch

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.ScreenInformation
import no.uio.ifi.in2000.team_13.ignis.ui.components.WeatherSummaryCard
import no.uio.ifi.in2000.team_13.ignis.utils.localDateWithMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchScreen(
    modifier: Modifier = Modifier,
    viewModel: LaunchScreenViewModel = hiltViewModel(),
    detailedForecastNavigation: (Instant) -> Unit,
    onScreenInfoChange: (ScreenInformation) -> Unit
) {
    val state = viewModel.uiState.collectAsState()
    var selectedIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(selectedIndex) {
        val info = when (selectedIndex) {
            0 -> ScreenInformation.LaunchWindowGreen
            1 -> ScreenInformation.LaunchWindowYellow
            2 -> ScreenInformation.LaunchWindowRed
            else -> null
        }
        info?.let { onScreenInfoChange(it) }
    }

    Column(
        modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            state.value.location?.locationName ?: "Loading",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )
        Text(
            "${
                state.value.launchWindowForecast.firstOrNull()
                    ?.let { localDateWithMonth(it.fromTime) }
            } - ${
                state.value.launchWindowForecast.lastOrNull()?.toTime?.let { localDateWithMonth(it) }
            }", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
        MultiChoiceSegmentedButton(
            selectedIndex = selectedIndex,
            onIndexChange = { selectedIndex = it }
        )
        PullToRefreshBox(
            onRefresh = {
                viewModel.fetchQuickViewForecast()
            },
            isRefreshing = state.value.isLoading,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFDCECD4))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(state.value.launchWindowForecast) { forecast ->
                    WeatherSummaryCard(
                        data = forecast, navigateToDetails = detailedForecastNavigation
                    )
                }
            }
        }
    }
}

@Composable
fun MultiChoiceSegmentedButton(
    selectedIndex: Int,
    onIndexChange: (Int) -> Unit
) {
    val options = listOf("Green", "Yellow", "Red")

    SingleChoiceSegmentedButtonRow {
        options.forEachIndexed { index, label ->
            SegmentedButton(
                shape = when (index) {
                    0 -> RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)
                    options.size - 1 -> RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp)
                    else -> RoundedCornerShape(0.dp)
                },
                onClick = { onIndexChange(index) },
                selected = index == selectedIndex,
                label = { Text(label) })
        }
    }

}