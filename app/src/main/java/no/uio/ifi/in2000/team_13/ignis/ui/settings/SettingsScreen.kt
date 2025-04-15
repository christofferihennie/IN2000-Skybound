package no.uio.ifi.in2000.team_13.ignis.ui.settings

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.utils.parseCoordinates

@Composable
fun SettingsScreen(viewModel: SettingsScreenViewModel = hiltViewModel()) {
    val uiState = viewModel.uiState.collectAsState().value

    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp)
    ) {
        if (uiState.isLoading) {
            Text("Loading...")
        } else if (uiState.error != null) {
            Text("Error: ${uiState.error}")
        } else {
            AddLocation(viewModel)

            Spacer(Modifier.padding(24.dp))

            Text(
                "Saved locations",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(uiState.locations) {
                    LocationCard(it, { viewModel.setActive(it) }, { viewModel.removeLocation(it) })
                }
            }
        }
    }
}

@Composable
fun LocationCard(
    data: Location, setActive: () -> Unit, delete: () -> Unit
) {

    val isActive =
        if (data.isActive) Color(0xFFDCECD4) else MaterialTheme.colorScheme.surfaceVariant

    Card(modifier = Modifier.clickable(onClick = setActive)) {
        Row(
            Modifier
                .fillMaxSize()
                .background(color = isActive)
                .padding(16.dp),
            horizontalArrangement = Arrangement.Absolute.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = data.locationName, style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.padding(8.dp))
                Text(text = "Latitude: ${data.latitude}")
                Text(text = "Longitude: ${data.longitude}")
            }

            IconButton(delete) {
                Icon(
                    Icons.Filled.Close, contentDescription = "Delete location", tint = Color.Red
                )
            }

        }

    }
}

@Composable
fun AddLocation(viewModel: SettingsScreenViewModel) {
    var name: String by remember { mutableStateOf("") }
    var coordinates: String by remember { mutableStateOf("") }

    Column {
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            label = { Text("Name of launch site") },
        )
        OutlinedTextField(
            value = coordinates,
            onValueChange = {
                coordinates = it
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number, imeAction = ImeAction.Done
            ),
            label = { Text("Coordinates") },
        )
        Button(onClick = {
            if (coordinates.split(",").size != 2) {
                return@Button
            }

            try {
                val parsedCoordinates = parseCoordinates(coordinates)
                viewModel.addLocation(
                    name, parsedCoordinates.first, parsedCoordinates.second
                )
            } catch (e: Exception) {
                Log.e("SettingsScreen", "Error parsing coordinates: ${e.message}")
            } finally {
                name = ""
                coordinates = ""
            }
        }) {
            Text("Add location")
        }
    }
}