package no.uio.ifi.in2000.team_13.ignis.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.HourlyForecastDetails
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime


@Composable
fun DetailedWeatherCard(forecast: HourlyForecastDetails) {
    val cardColor = MaterialTheme.colorScheme.surfaceVariant
    val dividerColor = MaterialTheme.colorScheme.outline

    val context = LocalContext.current
    val resourceId = context.resources.getIdentifier(
        forecast.statusSymbol, "drawable", context.packageName
    )
    val iconSize = MaterialTheme.typography.headlineMedium.fontSize.value.dp + 12.dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kl: ${justLocalTime(forecast.time)}",
                    style = MaterialTheme.typography.headlineMedium
                )
                Icon(
                    modifier = Modifier.size(iconSize),
                    painter = painterResource(id = resourceId),
                    contentDescription = forecast.statusSymbol,
                    tint = Color.Unspecified
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            InfoRow("Temperature (Celsius)", "${forecast.temperature ?: "N/A"}°C", dividerColor)
            InfoRow(
                "Wind (m/s)",
                "${forecast.windSpeed}${if (forecast.windSpeedOfGust != null) "(" + forecast.windSpeedOfGust + ")" else ""} m/s NW",
                dividerColor
            )
            InfoRow("Dewpoint (Celsius)", "${forecast.dewPoint}°C", dividerColor)
            InfoRow("Precipitation (mm)", "${forecast.precipitationAmount} mm", dividerColor)
            InfoRow("Cloud coverage (%)", "${forecast.cloudFraction}%", dividerColor)
            InfoRow("Humidity (%)", "${forecast.humidity?.toInt() ?: "N/A"}%", dividerColor)
            InfoRow("Fog (%)", "${forecast.fogFraction ?: "N/A"}%", dividerColor)
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, dividerColor: Color) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.End)
    }
    HorizontalDivider(color = dividerColor)
}

@Preview(showBackground = true)
@Composable
fun PreviewDetailedWeatherCard() {
    DetailedWeatherCard(
        HourlyForecastDetails(
            time = Instant.parse("2023-10-01T12:00:00Z"),
            temperature = 20.0,
            humidity = 50.0,
            windSpeed = 5.0,
            windSpeedOfGust = 10.0,
            precipitationAmount = 0.0,
            statusSymbol = "lightrainshowersandthunder_polartwilight",
            fogFraction = 5.0,
            dewPoint = 60.0,
            cloudFraction = 29.0
        )
    )
}
