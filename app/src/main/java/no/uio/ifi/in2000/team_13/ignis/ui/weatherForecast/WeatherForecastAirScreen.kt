package no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Clock
import no.uio.ifi.in2000.team_13.ignis.Forecast
import no.uio.ifi.in2000.team_13.ignis.R
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.QuickViewForecast
import no.uio.ifi.in2000.team_13.ignis.ui.home.DailyWeatherCard
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalDate
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime


@Composable
@Preview(showBackground = true)
fun ForecastAirScreen(
    modifier: Modifier = Modifier
){

    Column(
        modifier
            .fillMaxSize()
            .padding(40.dp),
    ) {
        Text(text = "Ole Johan Dahls Hus", style = MaterialTheme.typography.headlineLarge, )
        Spacer(Modifier.height(10.dp))
        Text(text = "15.06.2025 - 19.06.2025", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            MultiChoiceSegmentedButtonTest()

        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(modifier = Modifier.fillMaxWidth())
        Text(modifier = Modifier.padding(bottom = 16.dp, top = 8.dp), text = "Updated at 24.10.25")

        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(10) {
                AirCards()
            }
        }
    }



}

@Preview(showBackground = true)
@Composable
fun AirCards() {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
            RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val fontSize = LocalTextStyle.current.fontSize

            Icon(
                modifier = Modifier.size(45.dp, 45.dp)
                    .padding(start = 8.dp),
                painter = painterResource(id = R.drawable.clearsky_day),
                contentDescription = "",
                tint = Color.Unspecified
            )
            Spacer(modifier = Modifier.width(7.dp))
            Column(
                //modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "29.03", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight
                )
                Text("0:00 - 03:00")
            }
            Spacer(modifier = Modifier.width(120.dp))
            Text("Gå videre")
        }
    }
}

@Composable
fun MultiChoiceSegmentedButtonTest() {
    var selectedIndex by remember { mutableIntStateOf(1) }
    val options = listOf("Ground", "Air")

    SingleChoiceSegmentedButtonRow(
        modifier = Modifier
            .width(200.dp)

    ) {
        options.forEachIndexed { index, label ->
            SegmentedButton(
                shape = when (index) {
                    0 -> RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)
                    options.size - 1 -> RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp)
                    else -> RoundedCornerShape(0.dp)
                },
                onClick = { selectedIndex = index },
                selected = index == selectedIndex,
                label = { Text(label) }
            )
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
            symbolCode = "clearsky_day",
            windDirection = 0.0,
            windGust = 0.0,
        ),
        navigateToDetails = {}
    )

}