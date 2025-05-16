package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails.groundForecastDetails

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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.HourlyForecastDetails
import no.uio.ifi.in2000.team_13.ignis.ui.utils.getCompassBearing
import no.uio.ifi.in2000.team_13.ignis.ui.utils.justLocalTime


@Composable
fun DetailedWeatherCard(forecast: HourlyForecastDetails) {
    val cardColor = MaterialTheme.colorScheme.surfaceVariant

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
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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

            InfoRow("Temperature", "celsius", "${forecast.temperature}°C")
            InfoRow(
                "Wind",
                "m/s",
                "${forecast.windSpeed}${if (forecast.windSpeedOfGust != null) "(" + forecast.windSpeedOfGust + ")" else ""}m/s ${
                    getCompassBearing(forecast.windDirection ?: 0.0)
                }"
            )
            InfoRow("Dew point", "celsius", "${forecast.dewPoint ?: "N/A"}°C")
            InfoRow("Precipitation", "mm", "${forecast.precipitationAmount ?: "N/A"} mm")
            InfoRow("Cloud coverage", "%", "${forecast.cloudFraction ?: "N/A"}%")
            InfoRow("Humidity", "%", "${forecast.humidity?.toInt() ?: "N/A"}%")
            InfoRow("Fog", "%", "${forecast.fogFraction ?: "N/A"}%")
        }
    }
}

@Composable
fun InfoRow(label: String, unit: String, value: String) {

    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(buildAnnotatedString {
            withStyle(
                style = SpanStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontStyle = MaterialTheme.typography.bodyMedium.fontStyle
                ),
            ) {
                append(label)
            }
            append(" ")
            withStyle(
                style = SpanStyle(
                    color = MaterialTheme.colorScheme.outline,
                    fontStyle = MaterialTheme.typography.bodyMedium.fontStyle
                )
            ) {
                append("($unit)")
            }
        })
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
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
            windDirection = 180.0,
            precipitationAmount = 0.0,
            statusSymbol = "lightrainshowersandthunder_polartwilight",
            fogFraction = 5.0,
            dewPoint = 60.0,
            cloudFraction = 29.0
        )
    )
}
