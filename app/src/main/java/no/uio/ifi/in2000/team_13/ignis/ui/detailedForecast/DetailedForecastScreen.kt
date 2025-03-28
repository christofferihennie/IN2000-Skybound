package no.uio.ifi.in2000.team_13.ignis.ui.detailedForecast

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlinx.datetime.Instant

@Composable
fun DetailedForecastScreen(time: Instant) {
    Text("Hei!, $time")
}