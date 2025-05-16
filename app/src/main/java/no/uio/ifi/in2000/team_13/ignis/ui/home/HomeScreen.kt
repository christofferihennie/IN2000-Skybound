package no.uio.ifi.in2000.team_13.ignis.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.LocalSnackbarHostState
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.SafetyCalculation
import no.uio.ifi.in2000.team_13.ignis.model.launchWindow.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.model.launchWindow.LaunchWindowForecastDetails
import no.uio.ifi.in2000.team_13.ignis.ui.components.LoadingSpinner
import no.uio.ifi.in2000.team_13.ignis.ui.components.LocationAndDateHeader
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortMenu
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import no.uio.ifi.in2000.team_13.ignis.ui.utils.getSafetyLevelColor
import no.uio.ifi.in2000.team_13.ignis.ui.utils.getSafetyLevelTitle

@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel = hiltViewModel(), detailedForecastNavigation: (Instant) -> Unit
) {
    val state = viewModel.homeUiState.collectAsState().value
    val location = viewModel.location.collectAsState().value

    val snackbarHostState = LocalSnackbarHostState.current

    val hasFavorites = state.launchWindows.any {
        it.value.isNotEmpty()
    }

    LaunchedEffect(Unit) {
        viewModel.fetchLaunchWindows()
        viewModel.snackbarMessages.collect { message ->
            val noNetwork = snackbarHostState.showSnackbar(message, "Try Again")
            if (noNetwork == SnackbarResult.ActionPerformed) {
                viewModel.fetchLaunchWindows()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        LocationAndDateHeader(
            location = location.locationName,
            fromDate = state.fromTime,
            toDate = state.toTime,
        )

        LoadingSpinner(isLoading = state.isLoading) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Your Favorites", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.width(16.dp))
                Icon(
                    modifier = Modifier.size(24.dp),
                    imageVector = Icons.Default.Star,
                    contentDescription = "Favorited",
                    tint = IgnisTheme.colors.favoriteYellow
                )
                Spacer(modifier = Modifier.weight(1f))
                if (hasFavorites) SortMenu { selectedSort ->
                    viewModel.updateSortingOfLaunchWindows(
                        selectedSort
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!hasFavorites)
                    Text(
                        text = "You don't have any favorites yet.\nAdd some favorites by going to the launch screen and clicking the star icon of the launch windows you want to favorite.",
                        style = MaterialTheme.typography.bodyLarge
                    )


                state.launchWindows.forEach { (safetyLevel, launchWindow) ->
                    if (launchWindow.isEmpty()) return@forEach
                    LaunchCategory(
                        title = getSafetyLevelTitle(safetyLevel),
                        backgroundColor = getSafetyLevelColor(safetyLevel),
                        forecastCards = launchWindow.toList(),
                        onFavoriteClick = { viewModel.removeFavorite(it) },
                        detailedForecastNavigation = detailedForecastNavigation,
                        favoriteMetadata = state.favorites,
                        onDismissWarningClick = {
                            viewModel.updateFavoriteSafetyLevel(it)
                        },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    List(3) { i ->
        LaunchWindowForecast(
            fromTime = Clock.System.now(),
            toTime = Clock.System.now(),
            symbolCode = "clearsky_day",
            safetyStatus = SafetyCalculation.SafetyResult(
                value = 100.0 + i,
                safetyLevel = when (i) {
                    0 -> SafetyCalculation.SafetyLevel.SAFE
                    1 -> SafetyCalculation.SafetyLevel.WARNING
                    else -> SafetyCalculation.SafetyLevel.DANGER
                },
            ),
            data = LaunchWindowForecastDetails(
                temperature = 18 + i,
                precipitationAmount = 0.4,
                windStrength = 3 + i,
                windGustStrength = 6 + i,
                windDirection = 90.0 * i,
                humidity = 40,
                fogFraction = 5.0,
                dewPoint = 4.0,
                cloudFractionLow = 3.0,
                cloudFractionMedium = 4.0,
                cloudFractionHigh = 5.0
            )
        )
    }
}






