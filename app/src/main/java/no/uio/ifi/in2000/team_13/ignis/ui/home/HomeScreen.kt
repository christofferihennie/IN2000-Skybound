package no.uio.ifi.in2000.team_13.ignis.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.RocketLaunch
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
import no.uio.ifi.in2000.team_13.ignis.model.ForecastCategory
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.ui.components.LoadingSpinner
import no.uio.ifi.in2000.team_13.ignis.ui.components.LocationAndDateHeader
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortMenu
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme

@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel = hiltViewModel(), detailedForecastNavigation: (Instant) -> Unit
) {
    val forecastState = viewModel.forecastState.collectAsState()
    val state = viewModel.uiState.collectAsState()
    val favoriteMetadata = viewModel.favoriteForecastMetadata.collectAsState()

    val snackbarHostState = LocalSnackbarHostState.current

    val categoryUiData = listOf(
        Triple(ForecastCategory.SAFE, "Ready to Launch", IgnisTheme.colors.safe),
        Triple(ForecastCategory.WARNING, "Re-evaluate Launch", IgnisTheme.colors.warning),
        Triple(ForecastCategory.DANGER, "DO NOT LAUNCH", IgnisTheme.colors.danger)
    )

    LaunchedEffect(Unit) {
        viewModel.loadFavoritesAndForecasts()
        viewModel.snackbarMessages.collect { message ->
            val noNetwork = snackbarHostState.showSnackbar(message, "Try Again")
            if (noNetwork == SnackbarResult.ActionPerformed) {
                viewModel.loadFavoritesAndForecasts()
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
            location = state.value.location?.locationName,
            fromDate = state.value.allForecasts.firstOrNull()?.fromTime,
            toDate = state.value.allForecasts.lastOrNull()?.toTime
        )

        LoadingSpinner(isLoading = state.value.isLoading) {
            val hasFavorites = forecastState.value.sortedForecastsByCategory.isNotEmpty()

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

                if (hasFavorites) {
                    SortMenu { selectedSort ->
                        viewModel.updateSortOption(selectedSort)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!hasFavorites) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .background(
                                color = IgnisTheme.colors.lightGreyBox,
                                shape = MaterialTheme.shapes.medium
                            )
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "You don't have any favorites yet.\nGo to the Launch screen to select some, by clicking on the star icon on your wanted weather cards.\uD83D\uDE80\uD83D\uDE80",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                categoryUiData.mapNotNull { (category, title, color) ->
                    val forecasts = forecastState.value.sortedForecastsByCategory[category]
                    if (!forecasts.isNullOrEmpty()) {
                        Triple(title, color, forecasts)
                    } else null
                }.forEach { (title, backgroundColor, forecasts) ->
                    LaunchCategory(
                        title = title,
                        backgroundColor = backgroundColor,
                        forecasts = forecasts,
                        onFavoriteClick = { viewModel.removeFavorite(it) },
                        detailedForecastNavigation = detailedForecastNavigation,
                        favoriteMetadata = favoriteMetadata.value,
                        onDismissWarningClick = { viewModel.updateFavoriteColorToCurrent(it) }
                    )
                }
            }

        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    List(3) {
        LaunchWindowForecast(
            fromTime = Clock.System.now(),
            toTime = Clock.System.now(),
            temperature = 18,
            precipitationAmount = 0.4,
            windStrength = 3,
            windGustStrength = 6,
            windDirection = 180.0,
            humidity = 40,
            symbolCode = "clearsky_day",
            fogFraction = 2.0,
            dewPoint = 3.0,
            cloudFractionLow = 3.0,
            cloudFractionMedium = 4.0,
            cloudFractionHigh = 5.0
        )
    }

}






