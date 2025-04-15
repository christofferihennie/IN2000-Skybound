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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.ignis.R

@Preview(showBackground = true)
@Composable
fun DailyWeatherCardNew() {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        colors = CardDefaults.cardColors(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                modifier = Modifier.size(35.dp, 35.dp),
                imageVector = Icons.Default.FavoriteBorder,
                contentDescription = "Favorite"
            )
            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier

                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start) {
                    Text(text = "26.03", style = MaterialTheme.typography.bodyLarge,
                        fontWeight = MaterialTheme.typography.titleMedium.fontWeight)
                    Spacer(modifier = Modifier.width(20.dp))
                    Text(text = "10:00 - 14:00", style = MaterialTheme.typography.bodyLarge,
                        fontWeight = MaterialTheme.typography.titleMedium.fontWeight)


                }

                Row(
                    modifier = Modifier

                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp, 20.dp),
                        painter = painterResource(id = R.drawable.clearsky_day),
                        contentDescription = "",
                        tint = Color.Unspecified
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text("10°C", color = Color.Red.copy(0.8f))
                    Spacer(modifier = Modifier.weight(1f))
                    Text("0,0mm", color = Color.Blue.copy(0.8f))
                    Spacer(modifier = Modifier.weight(1f))
                    Text("4m/s")
                    Spacer(modifier = Modifier.weight(1f))
                    Text(text = "NW")
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Icon(imageVector = Icons.Default.ArrowOutward, contentDescription = "Next")
        }

    }

}