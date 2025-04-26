package no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.groundForecast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast
import no.uio.ifi.in2000.team_13.ignis.ui.components.WindIcon
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime

// Cards for ground weather forecast screen
@Composable
fun GroundForecastCard(modifier: Modifier, data: QuickViewForecast) {
    val context = LocalContext.current
    val resourceId = context.resources.getIdentifier(
        data.symbolCode,
        "drawable",
        context.packageName
    )
    Row(
        modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    )
    {
        val fontSize = LocalTextStyle.current.fontSize
        Icon(
            modifier = Modifier.size(fontSize.value.dp + 10.dp),
            painter = painterResource(id = resourceId),
            contentDescription = data.symbolCode,
            tint = Color.Unspecified
        )
        Spacer(modifier.width(7.dp))

        Column(
            modifier.weight(1f),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                justLocalTime(data.dateTime),
                fontWeight = MaterialTheme.typography.titleMedium.fontWeight
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${data.temperature}°C",
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "${data.precipitationAmount}mm",
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "${data.windStrength}(${data.windGust})m/s",
                    textAlign = TextAlign.Center,
                )
            }
        }
        Spacer(Modifier.width(7.dp))
        WindIcon(
            modifier = Modifier.size(fontSize.value.dp + 10.dp),
            data.windDirection.toFloat(),
            fontSize
        )
    }
}