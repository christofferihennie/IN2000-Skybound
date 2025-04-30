package no.uio.ifi.in2000.team_13.ignis.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.R
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateRange
import no.uio.ifi.in2000.team_13.ignis.ui.theme.white

@Composable
fun WeatherSummaryCard(
    modifier: Modifier = Modifier, data: LaunchWindowForecast, navigateToDetails: (Instant) -> Unit,
    onFavoriteClick: ((LaunchWindowForecast) -> Unit)? = null,
    isFavorite: Boolean
) {
    val context = LocalContext.current
    val resourceId = context.resources.getIdentifier(
        data.symbolCode, "drawable", context.packageName)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
                .clickable { navigateToDetails(data.fromTime) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                modifier = Modifier
                    .size(32.dp)
                    .clickable(
                        enabled = onFavoriteClick != null,
                        onClick = { onFavoriteClick?.invoke(data) }
                    ),
                imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                tint = if (isFavorite) Color(0xFFEECE00) else Color.Gray,
                contentDescription = if (isFavorite) "Favorited" else "Mark as Favorite"
            )


            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = fullLocalDateRange(data.fromTime, data.toTime),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = MaterialTheme.typography.titleMedium.fontWeight
                    )}

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Icon(
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.CenterVertically),
                        painter = painterResource(id = resourceId),
                        contentDescription = data.symbolCode,
                        tint = Color.Unspecified
                    )


                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        "${data.temperature}°C",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        "${data.precipitationAmount}mm",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        "${data.windStrength}m/s",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        "NW",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.CenterVertically))
                }
            }

            Spacer(modifier = Modifier.width(16.dp))
            IconButton(onClick = {}) {
                Icon(Icons.Filled.ChevronRight, contentDescription = "More info")
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun DailyWeatherCardPreview() {
    WeatherSummaryCard(
        data = LaunchWindowForecast(
            fromTime = Clock.System.now(),
            toTime = Clock.System.now(),
            temperature = 18,
            precipitationAmount = 0.4,
            windStrength = 3,
            windGustStrength = 6,
            humidity = 40,
            symbolCode = "clearsky_day",
            fogFraction = TODO(),
            dewPoint = TODO(),
            cloudFraction = TODO()
        ), navigateToDetails = {},
        onFavoriteClick = {},
        isFavorite = true
    )
}