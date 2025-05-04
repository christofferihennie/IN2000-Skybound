
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails.GribForecastDataCard


@Composable
fun GribDataForecastList(
    gribFileList: List<IsobaricGribForecastData>,
) {
    Column(
        Modifier
            .fillMaxSize()
    ) {
        GribDataRow(
            labels = listOf("Height", "Temperature", "Wind Speed", "Wind Direction")
        )
        LazyColumn(
            Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(gribFileList) { gribFileForecast ->
                GribForecastDataCard(
                    data = gribFileForecast,
                    modifier = Modifier
                        .fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun GribDataRow(
    labels: List<String>,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 12.sp,
    alignment: TextAlign = TextAlign.Center,
) {
    Row(
        modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        labels.forEach { label ->
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                fontSize = fontSize,
                textAlign = alignment,
                fontWeight = FontWeight.Bold
            )
        }
    }


}


