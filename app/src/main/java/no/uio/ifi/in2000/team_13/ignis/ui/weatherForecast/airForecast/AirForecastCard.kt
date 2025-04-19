package no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.airForecast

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
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.model.isobaricGribForecast.AvailableGribFiles
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalDayMonth
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime

@Composable
fun AirForecastCard(
    modifier: Modifier,
    data: AvailableGribFiles,
    navigateToGribDetails: () -> Unit
) {
    val context = LocalContext.current
    val resourceId = context.resources.getIdentifier(
        data.symbolCode,
        "drawable",
        context.packageName
    )
    Card(
        modifier
            .fillMaxWidth()
            .clickable(onClick = navigateToGribDetails)
    ) {
        Row(
            modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val fontSize = LocalTextStyle.current.fontSize
            Icon(
                modifier = Modifier
                    .size(fontSize.value.dp + 30.dp)
                    .padding(start = 8.dp),
                painter = painterResource(id = resourceId),
                contentDescription = data.symbolCode,
                tint = Color.Unspecified
            )
            Spacer(modifier.width(7.dp))
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = justLocalDayMonth(data.timeStart),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight
                )

                Text(
                    text = justLocalTime(data.timeStart) + " - " + justLocalTime(data.timeEnd)
                )

            }
            Spacer(modifier.weight(0.1f))
            IconButton(onClick = {}) {
                Icon(
                    modifier = Modifier
                        .padding(end = 16.dp)
                        .size(30.dp, 30.dp),
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Arrow",
                    tint = Color.Unspecified,
                )
            }
        }
    }
}