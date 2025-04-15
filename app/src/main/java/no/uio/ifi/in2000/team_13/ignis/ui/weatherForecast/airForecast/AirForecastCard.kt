package no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.airForecast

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
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.ignis.R

@Composable
fun AirForecastCard(modifier: Modifier) {
    Card(
        modifier.fillMaxWidth(),
        RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier
                    .size(45.dp, 45.dp)
                    .padding(start = 8.dp),
                painter = painterResource(id = R.drawable.clearsky_day),
                contentDescription = "",
                tint = Color.Unspecified
            )
            Spacer(modifier.width(7.dp))
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "29.03", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight
                )
                Text("0:00 - 03:00")
            }
            Spacer(modifier.weight(0.1f))
            Icon(
                imageVector = Icons.Filled.ArrowUpward,
                contentDescription = "Arrow",
                tint = Color.Unspecified,
                modifier = Modifier.padding(end = 16.dp)
            )
        }
    }
}