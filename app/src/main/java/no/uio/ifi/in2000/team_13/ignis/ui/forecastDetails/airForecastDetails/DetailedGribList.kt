package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails.airForecastDetails

import IsobaricGribForecastData
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun GribDataForecastList(
    gribFileList: List<IsobaricGribForecastData>,
) {
    LazyColumn(
        Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            GribDataRow(
                labels = listOf("Height", "Temp.", "Wind Spd.", "Shear Wind", "Wind Dir.")
            )
        }
        itemsIndexed(gribFileList) { index, gribFileForecast ->
            GribForecastDataCard(
                data = gribFileForecast,
                modifier = Modifier
                    .fillMaxWidth()
            )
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
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        labels.forEach { label ->
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = fontSize,
                    textAlign = alignment,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

