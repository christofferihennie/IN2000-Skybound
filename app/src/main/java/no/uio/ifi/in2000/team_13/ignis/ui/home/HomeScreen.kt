package no.uio.ifi.in2000.team_13.ignis.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.utils.localDateWithMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeScreenViewModel,
    detailedForecastNavigation: (Instant) -> Unit
) {
    val state = viewModel.uiState.collectAsState()

    Column(
        modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            "Ole-Johan Dahls hus",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )
        Text(
            "${
                state.value.quickViewForecast.firstOrNull()?.dateTime?.let { localDateWithMonth(it) }
            } - ${
                state.value.quickViewForecast.lastOrNull()?.dateTime?.let { localDateWithMonth(it) }
            }", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp)
        )

        PullToRefreshBox(
            onRefresh = { viewModel.fetchQuickViewForecast() },
            isRefreshing = state.value.isLoading,
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(state.value.quickViewForecast) { forecast ->
                    DailyWeatherCard(
                        data = forecast, navigateToDetails = detailedForecastNavigation
                    )
                }
            }
        }
    }
}