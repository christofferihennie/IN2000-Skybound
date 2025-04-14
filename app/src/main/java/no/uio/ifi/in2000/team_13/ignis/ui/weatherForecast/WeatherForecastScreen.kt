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
import no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.airForecast.AirForecastList
import no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.groundForecast.GroundForecastList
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
                GroundForecastList(modifier, groupForecast)
            } else {
                // Just displaying mock data for now for Air Forecast screen
                AirForecastList(modifier)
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
