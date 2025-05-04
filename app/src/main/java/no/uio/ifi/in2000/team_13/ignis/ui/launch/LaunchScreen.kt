package no.uio.ifi.in2000.team_13.ignis.ui.launch

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.ScreenInformation
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortMenu
import no.uio.ifi.in2000.team_13.ignis.ui.components.WeatherSummaryCard
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateEuFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchScreen(
    modifier: Modifier = Modifier,
    viewModel: LaunchScreenViewModel = hiltViewModel(),
    detailedForecastNavigation: (Instant) -> Unit,
    onScreenInfoChange: (ScreenInformation) -> Unit
) {
    val state = viewModel.uiState.collectAsState()
    val defaultCategory = viewModel.defaultCategory
    var selectedIndex by remember(defaultCategory) { mutableIntStateOf(defaultCategory) }


    val boxColor = when (selectedIndex) {
        0 -> IgnisTheme.colors.safe
        1 -> IgnisTheme.colors.warning
        2 -> IgnisTheme.colors.danger
        else -> Color.White
    }
    var forecastType = when (selectedIndex) {
        0 -> viewModel.sortedReady
        1 -> viewModel.sortedMaybe
        2 -> viewModel.sortedDanger
        else -> emptyList()
    }

    LaunchedEffect(selectedIndex) {
        val info = when (selectedIndex) {
            0 -> ScreenInformation.LaunchWindowGreen
            1 -> ScreenInformation.LaunchWindowYellow
            2 -> ScreenInformation.LaunchWindowRed
            else -> null
        }
        info?.let { onScreenInfoChange(it) }
    }
    LaunchedEffect(Unit) {
        viewModel.loadFavorites()
    }


    Column(
        modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            state.value.location?.locationName ?: "Loading",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp),
            fontWeight = FontWeight.Bold
        )
        Text(
            "${
                state.value.launchWindowForecast.firstOrNull()
                    ?.let { fullLocalDateEuFormat(it.fromTime) }
            } - ${
                state.value.launchWindowForecast.lastOrNull()?.toTime?.let {
                    fullLocalDateEuFormat(
                        it
                    )
                }
            }", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            MultiChoiceSegmentedButton(
                selectedIndex = selectedIndex,
                onIndexChange = { selectedIndex = it}
            )
            Spacer(modifier = Modifier.weight(1f))

            SortMenu { selectedSort ->
                viewModel.currentSortOption = selectedSort
                viewModel.applySorting()

            }
        }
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
                    .background(boxColor)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(forecastType) { forecast ->
                    val isFavorited = viewModel.isFavorited(forecast)
                    val timestamp = forecast.fromTime.toEpochMilliseconds()
                    val previousCategory = viewModel.favoriteForecastMetadata[timestamp]
                    val currentCategory = when (selectedIndex) {
                        0 -> "SAFE"
                        1 -> "WARNING"
                        2 -> "DANGER"
                        else -> "UNKNOWN"
                    }
                    WeatherSummaryCard(
                        data = forecast,
                        isFavorite = isFavorited,
                        onFavoriteClick = { viewModel.toggleFavorite(forecast) },
                        navigateToDetails = detailedForecastNavigation,
                        modifier = Modifier,
                        previousCategory = previousCategory,
                        currentCategory = currentCategory,
                        showWarning = false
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
    val boxColor = when (selectedIndex) {
        0 -> IgnisTheme.colors.safe
        1 -> IgnisTheme.colors.warning
        2 -> IgnisTheme.colors.danger
        else -> Color.White
    }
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
                label = {
                    Text(
                        label,
                        fontWeight = MaterialTheme.typography.labelLarge.fontWeight
                    )
                },
                icon = {},
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = boxColor,
                    activeContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}