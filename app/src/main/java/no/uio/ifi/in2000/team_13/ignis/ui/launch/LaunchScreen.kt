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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.LocalSnackbarHostState
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.SafetyCalculation.SafetyLevel
import no.uio.ifi.in2000.team_13.ignis.ui.components.LoadingSpinner
import no.uio.ifi.in2000.team_13.ignis.ui.components.LocationAndDateHeader
import no.uio.ifi.in2000.team_13.ignis.ui.components.ScreenInformation
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortMenu
import no.uio.ifi.in2000.team_13.ignis.ui.components.WeatherSummaryCard
import no.uio.ifi.in2000.team_13.ignis.ui.utils.getSafetyLevelColor
import no.uio.ifi.in2000.team_13.ignis.ui.utils.getSafetyLevelTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchScreen(
    modifier: Modifier = Modifier,
    viewModel: LaunchScreenViewModel = hiltViewModel(),
    detailedForecastNavigation: (Instant) -> Unit,
    onScreenInfoChange: (ScreenInformation) -> Unit
) {
    val state = viewModel.launchWindowUiState.collectAsState().value
    val location = viewModel.location.collectAsState().value
    val defaultSafetyLevel = viewModel.selectedSafetyLevel.collectAsState().value

    val categoryOption = SafetyLevel.entries
    var selectedCategory by remember(defaultSafetyLevel) { mutableStateOf(defaultSafetyLevel) }

    val snackbarHostState = LocalSnackbarHostState.current

    val title = getSafetyLevelTitle(selectedCategory)

    val color = getSafetyLevelColor(selectedCategory)

    val selectedLaunchWindows = when (selectedCategory) {
        SafetyLevel.SAFE -> state.launchWindows[SafetyLevel.SAFE]
        SafetyLevel.WARNING -> state.launchWindows[SafetyLevel.WARNING]
        SafetyLevel.DANGER -> state.launchWindows[SafetyLevel.DANGER]
    }

    LaunchedEffect(selectedCategory) {
        onScreenInfoChange(
            when (selectedCategory) {
                SafetyLevel.SAFE -> ScreenInformation.LaunchWindowGreen
                SafetyLevel.WARNING -> ScreenInformation.LaunchWindowYellow
                SafetyLevel.DANGER -> ScreenInformation.LaunchWindowRed
            }
        )
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collect { message ->
            val noNetwork = snackbarHostState.showSnackbar(message, "Try Again")
            if (noNetwork == SnackbarResult.ActionPerformed) {
                viewModel.fetchLaunchWindows()
            }
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        LocationAndDateHeader(
            location = location.locationName,
            fromDate = state.fromTime,
            toDate = state.toTime,
        )

        LoadingSpinner(isLoading = state.isLoading) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                MultiChoiceSegmentedButton(selectedCategory, color) {
                    selectedCategory = categoryOption[it]
                }
                Spacer(modifier = Modifier.weight(1f))
                SortMenu { selectedSort ->
                    viewModel.updateSortingOfLaunchWindows(selectedSort)
                }
            }
            PullToRefreshBox(
                onRefresh = {
                    viewModel.fetchLaunchWindows()
                },
                isRefreshing = state.isLoading,
            ) {
                LazyColumn(
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(color)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                        )
                        if (selectedLaunchWindows == null || selectedLaunchWindows.isEmpty()) {
                            Text(
                                "No launch windows match the selected category. Select another color to see available launch windows, or increase the available time.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                    items(selectedLaunchWindows ?: emptyList()) { launchWindow ->
                        WeatherSummaryCard(
                            data = launchWindow.launchWindow,
                            navigateToDetails = detailedForecastNavigation,
                            onFavoriteClick = { viewModel.toggleFavorite(launchWindow) },
                            isFavorite = launchWindow.isFavorite,
                            currentCategory = launchWindow.launchWindow.safetyStatus.safetyLevel.toString(),
                            showWarning = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MultiChoiceSegmentedButton(
    selectedCategory: SafetyLevel, selectedColor: Color, onIndexChange: (Int) -> Unit
) {
    val options = listOf("Green", "Yellow", "Red")
    val selectedIndex = when (selectedCategory) {
        SafetyLevel.SAFE -> 0
        SafetyLevel.WARNING -> 1
        SafetyLevel.DANGER -> 2
    }

    SingleChoiceSegmentedButtonRow {
        options.forEachIndexed { index, label ->
            SegmentedButton(
                shape = when (index) {
                    0 -> RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)
                    options.size - 1 -> RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp)
                    else -> RoundedCornerShape(0.dp)
                }, onClick = { onIndexChange(index) }, selected = selectedIndex == index, label = {
                    Text(
                        label, fontWeight = MaterialTheme.typography.labelLarge.fontWeight
                    )
                }, icon = {}, colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = selectedColor,
                    activeContentColor = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                )
            )
        }
    }
}