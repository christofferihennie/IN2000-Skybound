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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.ui.components.SortMenu
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateEuFormat

@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel = hiltViewModel(),
    detailedForecastNavigation: (Instant) -> Unit
) {
    LaunchedEffect(Unit) {
        viewModel.loadFavoritesAndForecasts()
    }
    val state = viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        Text(
            state.value.location?.locationName ?: "Loading",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "${
                state.value.allForecasts.firstOrNull()
                    ?.let { fullLocalDateEuFormat(it.fromTime) }
            } - ${
                state.value.allForecasts.lastOrNull()?.toTime?.let {
                    fullLocalDateEuFormat(
                        it
                    )
                }
            }", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
        ) {
            Text(text = "Your Favorites", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.width(16.dp))
            Icon(
                modifier = Modifier.size(24.dp, 24.dp),
                imageVector = Icons.Default.Star,
                contentDescription = "Favorited"
            )
            Spacer(modifier = Modifier.weight(1f))

            SortMenu { selectedSort ->
                viewModel.currentSortOption = selectedSort
                viewModel.applySorting()
            }

        }

        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (viewModel.sortedReady.isEmpty() &&
                viewModel.sortedMaybe.isEmpty() &&
                viewModel.sortedDanger.isEmpty()
            ) {
                Text(
                    text = "Whoops, looks like you don't have any favorites yet. Go to the Launch screen to select some, by clicking on the star icon.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            if (viewModel.sortedReady.isNotEmpty()) {
                LaunchCategory(
                    title = "Ready to Launch",
                    backgroundColor = IgnisTheme.colors.safe,
                    forecasts = viewModel.sortedReady,
                    onFavoriteClick = {
                        viewModel.removeFavorite(it)
                    },
                    detailedForecastNavigation = detailedForecastNavigation,
                    favorites = state.value.favorites.flatMap { it.favorites },
                    favoriteMetadata = viewModel.favoriteForecastMetadata
                )
            }
            if (viewModel.sortedMaybe.isNotEmpty()) {
                LaunchCategory(
                    title = "Re-evaluate Launch",
                    backgroundColor = IgnisTheme.colors.warning,
                    forecasts = viewModel.sortedMaybe,
                    onFavoriteClick = { viewModel.removeFavorite(it)},
                    detailedForecastNavigation = detailedForecastNavigation,
                    favorites = state.value.favorites.flatMap { it.favorites },
                    favoriteMetadata = viewModel.favoriteForecastMetadata


                )
            }
            if (viewModel.sortedDanger.isNotEmpty()) {
                LaunchCategory(
                    title = "DO NOT LAUNCH",
                    backgroundColor = IgnisTheme.colors.danger,
                    forecasts = viewModel.sortedDanger,
                    onFavoriteClick = { viewModel.removeFavorite(it) },
                    detailedForecastNavigation = detailedForecastNavigation,
                    favorites = state.value.favorites.flatMap { it.favorites },
                    favoriteMetadata = viewModel.favoriteForecastMetadata

                )
            }

        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val dummyForecasts = List(3) {
        LaunchWindowForecast(
            fromTime = Clock.System.now(),
            toTime = Clock.System.now(),
            temperature = 18,
            precipitationAmount = 0.4,
            windStrength = 3,
            windGustStrength = 6,
            humidity = 40,
            symbolCode = "clearsky_day",
            fogFraction = TODO(),
            dewPoint = TODO(),
            cloudFraction = TODO()
        )
    }

}






