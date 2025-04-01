package no.uio.ifi.in2000.team_13.ignis.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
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
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern
import kotlinx.datetime.toLocalDateTime
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast

@OptIn(FormatStringsInDatetimeFormats::class)
@Composable
fun DailyWeatherCard(
    modifier: Modifier = Modifier,
    data: QuickViewForecast,
    navigateToDetails: (Instant) -> Unit
) {

    val dateTimeFormat = LocalDateTime.Format { byUnicodePattern("yyyy.MM.dd - HH:mm") }
    val datetime: String =
        dateTimeFormat.format(data.dateTime.toLocalDateTime(TimeZone.currentSystemDefault()))


    val context = LocalContext.current
    val resourceId = context.resources.getIdentifier(
        data.symbolCode,
        "drawable",
        context.packageName
    )

    Card(
        modifier = modifier,
        onClick = { navigateToDetails(data.dateTime) }) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Column {
                Text(
                    datetime,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight
                )
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Text("${data.temperature}°C")
                    val fontSize = LocalTextStyle.current.fontSize
                    Icon(
                        modifier = Modifier.size(fontSize.value.dp + 12.dp),
                        painter = painterResource(id = resourceId),
                        contentDescription = data.symbolCode,
                        tint = Color.Unspecified
                    )
                    Text("${data.precipitationAmount}mm")
                    Text("${data.windStrength}m/s")
                    Text("${data.humidity}%")
                }
            }
            IconButton(onClick = {}) {
                Icon(Icons.Filled.ChevronRight, contentDescription = "More info")
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun DailyWeatherCardPreview() {
    DailyWeatherCard(
        data = QuickViewForecast(
            dateTime = Clock.System.now(),
            temperature = 15,
            precipitationAmount = 0.0,
            windStrength = 4,
            humidity = 50,
            symbolCode = "clearsky_day"
        ),
        navigateToDetails = {}
    )

}