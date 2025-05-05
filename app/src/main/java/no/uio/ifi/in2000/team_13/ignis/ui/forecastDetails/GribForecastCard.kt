package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails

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

@Composable
fun GribForecastDataCard(data: IsobaricGribForecastData, modifier: Modifier) {

    val weatherMap = mapOf(
        "Height" to "${data.height}m",
        "Temperature" to "${data.temperature}°C",
        "Wind Speed" to "${data.windSpeed}m/s",
        "Wind Direction" to data.windDirection.toString()
    )

    Row(
        modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(15.dp)
    )
    {
        GribWeatherRow(dataMap = weatherMap)
    }
}

@Composable
fun GribWeatherRow(
    dataMap: Map<String, String>,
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
        dataMap.forEach { (label, value) ->
            if (label == "Wind Direction") {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    WindIcon(
                        modifier = Modifier,
                        value.toFloatOrNull() ?: 0f,
                        fontSize
                    )
                }
            } else {
                Text(
                    text = value,
                    modifier = Modifier.weight(1f),
                    fontSize = fontSize,
                    textAlign = alignment,
                )
            }
        }
    }
}
