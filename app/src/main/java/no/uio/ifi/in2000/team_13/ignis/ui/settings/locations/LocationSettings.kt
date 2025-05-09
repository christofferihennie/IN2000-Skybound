package no.uio.ifi.in2000.team_13.ignis.ui.settings.locations

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.ignis.ui.settings.SettingsScreenViewModel

@Composable
fun LocationSettings(
    viewModel: SettingsScreenViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()

    Column {
        Text("Location", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.padding(4.dp))
        AddLocation { locationName, latitude, longitude ->
            viewModel.addLocation(locationName, latitude, longitude)
        }

        Spacer(Modifier.padding(16.dp))

        if (!uiState.data?.locations.isNullOrEmpty()) {
            Text(
                "Saved locations",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            uiState.data!!.locations.forEach {
                LocationCard(it, { viewModel.setActive(it) }, { viewModel.removeLocation(it) })
                Spacer(Modifier.padding(8.dp))
            }
        }
    }
}
