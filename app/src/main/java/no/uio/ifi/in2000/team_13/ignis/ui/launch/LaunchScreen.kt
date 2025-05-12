package no.uio.ifi.in2000.team_13.ignis.ui.launch

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.LocalSnackbarHostState
import no.uio.ifi.in2000.team_13.ignis.ScreenInformation
import no.uio.ifi.in2000.team_13.ignis.model.ForecastCategory
import no.uio.ifi.in2000.team_13.ignis.ui.components.LoadingSpinner
import no.uio.ifi.in2000.team_13.ignis.ui.components.LocationAndDateHeader
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortMenu
import no.uio.ifi.in2000.team_13.ignis.ui.components.WeatherSummaryCard
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchScreen(
    modifier: Modifier = Modifier,
    viewModel: LaunchScreenViewModel = hiltViewModel(),
    detailedForecastNavigation: (Instant) -> Unit,
    onScreenInfoChange: (ScreenInformation) -> Unit
) {
    val state = viewModel.uiState.collectAsState()
    val forecastState by viewModel.forecastState.collectAsState()
    val favoriteForecastMetadata by viewModel.favoriteForecastMetadata.collectAsState()
    val favoriteTimestamps by viewModel.favoriteTimestamps.collectAsState()

    val categoryOptions =
        listOf(ForecastCategory.SAFE, ForecastCategory.WARNING, ForecastCategory.DANGER)

    val defaultIndex = remember(forecastState.sortedForecastsByCategory) {
        listOf(
            ForecastCategory.SAFE, ForecastCategory.WARNING, ForecastCategory.DANGER
        ).indexOfFirst { forecastState.sortedForecastsByCategory[it]?.isNotEmpty() == true }
            .coerceAtLeast(0)
    }
    var selectedIndex by remember(defaultIndex) { mutableIntStateOf(defaultIndex) }

    val selectedCategory = categoryOptions.getOrNull(selectedIndex) ?: ForecastCategory.SAFE
    val forecasts = forecastState.sortedForecastsByCategory[selectedCategory] ?: emptyList()

    val snackbarHostState = LocalSnackbarHostState.current

    val boxColor = when (selectedIndex) {
        0 -> IgnisTheme.colors.safe
        1 -> IgnisTheme.colors.warning
        2 -> IgnisTheme.colors.danger
        else -> Color.White
    }
    val title = when (selectedCategory) {
        ForecastCategory.SAFE -> "Ready to Launch"
        ForecastCategory.WARNING -> "Re-evaluate Launch"
        ForecastCategory.DANGER -> "DO NOT LAUNCH"
    }

    LaunchedEffect(selectedIndex) {
        val info = when (selectedCategory) {
            ForecastCategory.SAFE -> ScreenInformation.LaunchWindowGreen
            ForecastCategory.WARNING -> ScreenInformation.LaunchWindowYellow
            ForecastCategory.DANGER -> ScreenInformation.LaunchWindowRed
        }
        onScreenInfoChange(info)
    }

    LaunchedEffect(Unit) {
        viewModel.loadFavorites()
        viewModel.snackbarMessages.collect { message ->
            val noNetwork = snackbarHostState.showSnackbar(message, "Try Again")
            if (noNetwork == SnackbarResult.ActionPerformed) {
                viewModel.loadFavorites()
            }
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        LocationAndDateHeader(
            location = state.value.location?.locationName,
            fromDate = state.value.launchWindowForecast.firstOrNull()?.fromTime,
            toDate = state.value.launchWindowForecast.lastOrNull()?.toTime
        )

        LoadingSpinner(isLoading = state.value.isLoading) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                MultiChoiceSegmentedButton(
                    selectedIndex = selectedIndex, onIndexChange = { selectedIndex = it })
                Spacer(modifier = Modifier.weight(1f))
                SortMenu { selectedSort ->
                    viewModel.updateSortOption(selectedSort)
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
                        .padding(vertical = 8.dp)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(boxColor)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (forecasts.isEmpty()) item {
                        Text(
                            "No launch windows match the selected category. Select another color to see available launch windows, or increase the available time.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    items(forecasts) { forecast ->
                        val timestamp = forecast.fromTime.toEpochMilliseconds()
                        val isFavorited = favoriteTimestamps.contains(timestamp)
                        val previousCategory = favoriteForecastMetadata[timestamp]


                        WeatherSummaryCard(
                            data = forecast,
                            isFavorite = isFavorited,
                            onFavoriteClick = { viewModel.toggleFavorite(forecast) },
                            navigateToDetails = detailedForecastNavigation,
                            previousCategory = previousCategory,
                            currentCategory = selectedCategory.name,
                            showWarning = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MultiChoiceSegmentedButton(
    selectedIndex: Int, onIndexChange: (Int) -> Unit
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
                }, onClick = { onIndexChange(index) }, selected = index == selectedIndex, label = {
                    Text(
                        label, fontWeight = MaterialTheme.typography.labelLarge.fontWeight
                    )
                }, icon = {}, colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = boxColor,
                    activeContentColor = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                )
            )
        }
    }
}