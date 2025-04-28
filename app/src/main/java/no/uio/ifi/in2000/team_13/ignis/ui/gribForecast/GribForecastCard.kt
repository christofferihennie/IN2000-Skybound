package no.uio.ifi.in2000.team_13.ignis.ui.gribForecast

import IsobaricGribForecastData
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team_13.ignis.ui.components.WindIcon
import no.uio.ifi.in2000.team_13.ignis.utils.justTwoDecimals

@Composable
fun GribForecastCard(data: IsobaricGribForecastData, modifier: Modifier) {
    Row(
        modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(15.dp)
    )
    {
        WeatherRow(
            labels = listOf(
                "${data.height}m",
                "${data.temperature?.let { justTwoDecimals(it) }}°C",
                "${data.windSpeed?.let { justTwoDecimals(it) }}m/s",
                "${data.windDirection?.let { justTwoDecimals(it) }}"
            )
        )
    }
}

@Composable
fun WeatherRow(
    labels: List<String>,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp,
    alignment: TextAlign = TextAlign.Center
) {
    Row(
        modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.forEachIndexed { index, label ->
            if (index == 3) {
                Box(
                    modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    WindIcon(modifier, label.toFloat(), fontSize)
                }
            } else {
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    fontSize = fontSize,
                    textAlign = alignment,
                )
            }
        }
    }
}