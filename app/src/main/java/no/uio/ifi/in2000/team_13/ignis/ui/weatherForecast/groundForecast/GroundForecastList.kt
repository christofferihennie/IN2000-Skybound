package no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.groundForecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateEuFormat

// LazyColumn for Ground weather information screen
@Composable
fun GroundForecastList(modifier: Modifier, map: Map<String, List<QuickViewForecast>>){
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
                        Text(text = fullLocalDateEuFormat(fullDate.dateTime))
                        Spacer(modifier.height(30.dp))
                    }
                }
            }
            items(forcastsForDate) { forecast ->
                GroundForecastCard(modifier, data = forecast)
            }
        }
    }
}