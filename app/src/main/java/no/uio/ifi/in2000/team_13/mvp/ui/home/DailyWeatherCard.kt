package no.uio.ifi.in2000.team_13.ignis.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun DailyWeatherCard() {
    Card(
        modifier = Modifier, shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                //.border(BorderStroke(2.dp, Color.Red))
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Row {
                Text("Monday 27.09.2021", style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = {}) {
                    //Icon(MaterialTheme.shapes.)
                    //add icons to temp, wind,etc..
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Temperature: 20°C")
                Text("Wind: 5 m/s")
                Text("Rain: 0 mm")

            }
        }
    }
}


@Composable
@Preview(showBackground = true)
fun DailyWeatherCardPreview() {
    DailyWeatherCard()
}