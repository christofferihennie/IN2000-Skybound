package no.uio.ifi.in2000.team_13.ignis.ui.components

import androidx.compose.foundation.background
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.DetailedFourHourForecast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.ui.theme.light_gray


@Composable
fun DetailedWeatherCard(forecast: DetailedFourHourForecast) {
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
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.background(light_gray).padding(16.dp)) {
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

            InfoRow("Temperature (Celsius)", "${forecast.temperature}°C")
            InfoRow("Wind (m/s)", "${forecast.windSpeed}(${forecast.windSpeedOfGust}) m/s NW")
            InfoRow("Dewpoint (Celsius)", "${forecast.dewPoint}°C")
            InfoRow("Precipitation (mm)", "${forecast.precipitationAmount} mm")
            InfoRow("Cloud coverage (%)", "${forecast.cloudFraction}%")
            InfoRow("Humidity (%)", "${forecast.humidity.toInt()}%")
            InfoRow("Fog (%)", "${forecast.fogFraction}%")
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.End)
    }
    HorizontalDivider(color = Color.Black)
}


@Preview(showBackground = true)
@Composable
fun PreviewDetailedWeatherCard() {
    DetailedWeatherCard(
        DetailedFourHourForecast(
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