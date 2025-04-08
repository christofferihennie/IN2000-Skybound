package no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime
import no.uio.ifi.in2000.team_13.ignis.utils.localDateWithMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherForecastScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherForecastScreenViewModel,
) {
    val state = viewModel.uiState.collectAsState()

    Column(
        modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            state.value.location?.locationName ?: "Location not found",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )
        Text(
            "${
                state.value.quickViewForecast.firstOrNull()?.dateTime?.let { localDateWithMonth(it) }
            } ", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp)
        )
        PullToRefreshBox(
            onRefresh = { viewModel.fetchQuickViewForecast() },
            isRefreshing = state.value.isLoading,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(state.value.quickViewForecast.take(72)) { forecast ->
                    WeatherInfo(
                        data = forecast
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}


@Composable
fun WeatherInfo(data: QuickViewForecast) {
    val context = LocalContext.current
    val resourceId = context.resources.getIdentifier(
        data.symbolCode,
        "drawable",
        context.packageName
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    )
    {
        val fontSize = LocalTextStyle.current.fontSize
        Icon(
            modifier = Modifier.size(fontSize.value.dp + 25.dp),
            painter = painterResource(id = resourceId),
            contentDescription = data.symbolCode,
            tint = Color.Unspecified
        )
        Text(
            justLocalTime(data.dateTime),
            fontWeight = MaterialTheme.typography.titleMedium.fontWeight
        )
        Spacer(modifier = Modifier.weight(1f))

        Text("${data.temperature}°C")
        Text("${data.precipitationAmount}mm")
        Text("${data.windStrength}m/s")
        Text("${data.humidity}%")
    }
}
