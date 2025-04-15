package no.uio.ifi.in2000.team_13.ignis.ui.home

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
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import no.uio.ifi.in2000.team_13.ignis.R
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateRange

@Composable
fun DailyWeatherCardNew(data: LaunchWindowForecast) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.size(35.dp),
                imageVector = Icons.Default.FavoriteBorder,
                contentDescription = "Favorite"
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
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = MaterialTheme.typography.titleMedium.fontWeight
                    )}

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    val context = LocalContext.current
                    val resourceId = context.resources.getIdentifier(
                        data.symbolCode, "drawable", context.packageName
                    )
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(id = resourceId),
                        contentDescription = data.symbolCode,
                        tint = Color.Unspecified
                    )

                    Spacer(modifier = Modifier.weight(1f))
                    Text("${data.temperature}°C", color = Color.Red.copy(0.8f))
                    Spacer(modifier = Modifier.weight(1f))
                    Text("${data.precipitationAmount}mm", color = Color.Blue.copy(0.8f))
                    Spacer(modifier = Modifier.weight(1f))
                    Text("${data.windStrength}m/s")
                    Spacer(modifier = Modifier.weight(1f))
                    Text("NW")
                }
            }

            Spacer(modifier = Modifier.width(16.dp))
            Icon(imageVector = Icons.Default.ArrowOutward, contentDescription = "Next")
        }
    }
}


@Preview(showBackground = true)
@Composable
fun DailyWeatherCardNewPreview() {
    DailyWeatherCardNew(
        data = LaunchWindowForecast(
            fromTime = Clock.System.now(),
            toTime = Clock.System.now(),
            temperature = 18,
            precipitationAmount = 0.4,
            windStrength = 3,
            windGustStrength = 6,
            humidity = 40,
            symbolCode = "clearsky_day"
        )
    )
}
