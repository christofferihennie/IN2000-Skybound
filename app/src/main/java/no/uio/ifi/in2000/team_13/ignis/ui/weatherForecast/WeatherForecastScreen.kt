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
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material3.Card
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.ignis.R
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalDate
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime
import no.uio.ifi.in2000.team_13.ignis.utils.localDateWithMonth


// Main Screen method
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherForecastScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherForecastScreenViewModel,
) {
    val state = viewModel.uiState.collectAsState()
    // Groups hours based off date
    val groupForecast = state.value.quickViewForecast.groupBy { localDateWithMonth(it.dateTime) }
    var currentIndex by remember { mutableIntStateOf(0) }
    val options = listOf("Ground", "Air")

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
            }",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )

        Row(
            modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            MultiChoiceSegmentedButton(
                selectedIndex = currentIndex,
                onIndexChange = { newIndex -> currentIndex = newIndex },
                options = options
            )
        }
        PullToRefreshBox(
            onRefresh = { viewModel.fetchQuickViewForecast() },
            isRefreshing = state.value.isLoading,
        ) {
            // 2 distinct methods one for forecast ground screen and one for forecast air screen,
            // both use lazyColumn to display info
            if (currentIndex == 0) {
                LazyColumGroundInformation(modifier, groupForecast)
            } else {
                // Just displaying mock data for now for Air Forecast screen
                LazyColumAirInformation(modifier)
            }
        }
    }
}

// LazyColumn for Air weather information screen
@Composable
fun LazyColumAirInformation(modifier: Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Spacer(modifier.height(10.dp))
        HorizontalDivider(modifier.fillMaxWidth())
        Text(modifier = Modifier.padding(bottom = 16.dp, top = 8.dp), text = "Updated at 24.10.25")
        LazyColumn(
            modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(10) {
                AirWeatherInfoCards(modifier)
            }
        }
    }
}

// LazyColumn for Ground weather information screen
@Composable
fun LazyColumGroundInformation(modifier: Modifier, map: Map<String, List<QuickViewForecast>>){
    LazyColumn(
        modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sets divider for each group
        // Need to add collapsable menu for each group
        map.forEach { (date, forcastsForDate) ->
            item {
                Spacer(modifier.height(10.dp))
                HorizontalDivider()
                Row(
                    modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    val fullDate = forcastsForDate.firstOrNull()
                    if (fullDate != null) {
                        Text(text = justLocalDate(fullDate.dateTime))
                        Spacer(modifier.height(30.dp))
                    }
                }
            }
            items(forcastsForDate) { forecast ->
                GroundWeatherInfoCard(modifier, data = forecast)
            }
        }
    }
}



// Cards for Air weather forecast screen
@Composable
fun AirWeatherInfoCards(modifier: Modifier) {
    Card(
        modifier.fillMaxWidth(),
        RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier.fillMaxWidth()
                .padding(top = 18.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.size(45.dp, 45.dp)
                    .padding(start = 8.dp),
                painter = painterResource(id = R.drawable.clearsky_day),
                contentDescription = "",
                tint = Color.Unspecified
            )
            Spacer(modifier.width(7.dp))
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "29.03", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight
                )
                Text("0:00 - 03:00")
            }
            Spacer(modifier.weight(0.1f))
            Icon(
                imageVector = Icons.Filled.ArrowForwardIos,
                contentDescription = "Arrow",
                tint = Color.Unspecified,
                modifier = Modifier.padding(end = 16.dp)
            )
        }
    }
}


// Cards for ground weather forecast screen
@Composable
fun GroundWeatherInfoCard(modifier: Modifier, data: QuickViewForecast) {
    val context = LocalContext.current
    val resourceId = context.resources.getIdentifier(
        data.symbolCode,
        "drawable",
        context.packageName
    )
    Row(
        modifier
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
        Spacer(modifier.width(7.dp))
        Column(
            modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier.fillMaxWidth()
            ) {
                Text(
                    justLocalTime(data.dateTime),
                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight
                )
            }
            Row(
                modifier
                    .fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                Text(
                    text = "${data.temperature}°C",
                    modifier = Modifier.width(50.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${data.precipitationAmount}mm",
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${data.windStrength}(${data.windGust})m/s",
                    textAlign = TextAlign.Center
                )
                Spacer(modifier.weight(0.3f))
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


// Multi choice button for Ground and Air
@Composable
fun MultiChoiceSegmentedButton(
    selectedIndex: Int,
    onIndexChange: (Int) -> Unit,
    options: List<String>
) {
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
                onClick = { onIndexChange(index) },
                selected = index == selectedIndex,
                label = { Text(label) }
            )
        }
    }

}
