package no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.datetime.toLocalDateTime
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateAndTime
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalDate
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime
import no.uio.ifi.in2000.team_13.ignis.utils.localDateWithMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherForecastScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherForecastScreenViewModel,
) {
    val state = viewModel.uiState.collectAsState()
    val forecasts = state.value.quickViewForecast.take(72)
    // Groups hours based off date
    val groupForecast = forecasts.groupBy { localDateWithMonth(it.dateTime) }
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
                state.value.quickViewForecast.firstOrNull()?.dateTime?.let { justLocalDate(it) }
            } - ${
                state.value.quickViewForecast.lastOrNull()?.dateTime?.let { justLocalDate(it) }
            }", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            MultiChoiceSegmentedButton()
        }
        PullToRefreshBox(
            onRefresh = { viewModel.fetchQuickViewForecast() },
            isRefreshing = state.value.isLoading,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Sets divider for each group
                // Need to add collapsable menu for each group
                groupForecast.forEach { (date, forcastsForDate) ->
                    item {
                        Spacer(modifier = Modifier.height(15.dp))
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            val fullDate = forcastsForDate.firstOrNull()
                            if (fullDate != null) {
                                Text(text = justLocalDate(fullDate.dateTime))
                                Spacer(modifier = Modifier.height(30.dp))
                            }
                        }
                    }
                    items(forcastsForDate) { forecast ->
                        WeatherInfo(data = forecast)
                    }
                }
            }
        }
    }
}

// Displays weather data for each hour
@Composable
fun WeatherInfo(data: QuickViewForecast) {
    val context = LocalContext.current
    val resourceId = context.resources.getIdentifier(
        data.symbolCode,
        "drawable",
        context.packageName
    )
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    )
    {
        val fontSize = LocalTextStyle.current.fontSize
        Icon(
            modifier = Modifier.size(fontSize.value.dp + 10.dp),
            painter = painterResource(id = resourceId),
            contentDescription = data.symbolCode,
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(7.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    justLocalTime(data.dateTime),
                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxSize(),
            ) {
                Text("${data.temperature}°C")
                Spacer(modifier = Modifier.width(20.dp))
                Text("${data.precipitationAmount}mm")
                Spacer(modifier = Modifier.width(20.dp))
                Text("${data.windStrength}m/s")
                Spacer(modifier = Modifier.weight(1f))
                // Just using a placeholder for now, will add method that dynamically changes icon
                Icon(
                    modifier = Modifier.size(fontSize.value.dp + 10.dp),
                    imageVector = Icons.Outlined.ArrowUpward,
                    contentDescription = data.symbolCode,
                    tint = Color.Unspecified
                )
            }
        }
    }
}

@Composable
fun MultiChoiceSegmentedButton() {
    var selectedIndex by remember { mutableIntStateOf(0) }
    val options = listOf("Ground", "Air")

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
                onClick = { selectedIndex = index },
                selected = index == selectedIndex,
                label = { Text(label) }
            )
        }
    }

}
