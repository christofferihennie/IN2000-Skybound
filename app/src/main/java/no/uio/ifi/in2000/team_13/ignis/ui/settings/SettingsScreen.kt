package no.uio.ifi.in2000.team_13.ignis.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun SettingsScreen(viewModel: SettingsScreenViewModel) {
    val coordinates = viewModel.coordinates.collectAsState().value

    var lat: String by remember { mutableStateOf(coordinates.first.toString()) }
    var lon: String by remember { mutableStateOf(coordinates.second.toString()) }

    Column {
        TextField(
            value = lat,
            onValueChange = {
                lat = it
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number, imeAction = ImeAction.Done
            ),
            label = { Text("Latitude") },
        )
        TextField(
            value = lon,
            onValueChange = {
                lon = it
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number, imeAction = ImeAction.Done
            ),
            label = { Text("Longitude") },
        )
        Button(onClick = { viewModel.updateCoordinates(lat.toDouble(), lon.toDouble()) }) {
            Text("Save coordinates")
        }
    }
}