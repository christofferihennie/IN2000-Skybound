package no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.airForecast

import IsobaricGribForecast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.model.isobaricGribForecast.AvailableGribFiles
import no.uio.ifi.in2000.team_13.ignis.utils.justLocalTime

// LazyColumn for Air weather information screen
@Composable
fun AirForecastList(
    modifier: Modifier,
    gribFileList: List<AvailableGribFiles>,
    navigateToGribDetails: (Instant) -> Unit,
) {
    Column(
        modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Spacer(modifier.height(10.dp))
        HorizontalDivider(modifier.fillMaxWidth())
        val dateGribFile = gribFileList.firstOrNull()

        if (dateGribFile != null) {
            Text(
                modifier = Modifier.padding(bottom = 16.dp, top = 8.dp),
                text = "Updated at " + justLocalTime(dateGribFile.updated).substringBeforeLast(":")
            )
        }
        LazyColumn(
            modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(gribFileList) { gribForecast ->
                AirForecastCard(
                    modifier,
                    data = gribForecast,
                    navigateToGribDetails = { navigateToGribDetails(gribForecast.timeStart) }
                )
            }
        }
    }
}