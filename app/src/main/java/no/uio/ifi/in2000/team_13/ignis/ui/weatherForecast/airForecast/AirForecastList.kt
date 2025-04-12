package no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.airForecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// LazyColumn for Air weather information screen
@Composable
fun AirForecastList(modifier: Modifier) {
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
                AirForecastCard(modifier)
            }
        }
    }
}