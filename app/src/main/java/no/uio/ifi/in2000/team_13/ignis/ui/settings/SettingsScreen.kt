package no.uio.ifi.in2000.team_13.ignis.ui.settings

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.isDigitsOnly
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import no.uio.ifi.in2000.team_13.ignis.ContactInformation
import no.uio.ifi.in2000.team_13.ignis.WeatherConditions
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import no.uio.ifi.in2000.team_13.ignis.utils.parseCoordinates

@Composable
fun SettingsScreen(
    viewModel: SettingsScreenViewModel = hiltViewModel(), navController: NavHostController
) {
    val uiState = viewModel.uiState.collectAsState().value

    Column(
        Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            SubScreenLink(
                Icons.Outlined.LocationOn, "Contact Information"
            ) { navController.navigate(ContactInformation) }
            SubScreenLink(
                Icons.Outlined.Cloud, "Weather Conditions"
            ) { navController.navigate(WeatherConditions) }
            HorizontalDivider()
        }

        HeightSetting(viewModel)

        when {
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            uiState.error != null -> {
                Text("Error: ${uiState.error}", style = MaterialTheme.typography.titleMedium)
            }

            else -> {
                LocationSettings(viewModel)
            }
        }
    }
}

@Composable
fun SubScreenLink(icon: ImageVector, linkName: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(icon, contentDescription = linkName)
            Text(linkName)
        }
        Icon(
            Icons.Filled.ChevronRight, contentDescription = "Navigate to $linkName"
        )
    }
}

@Composable
fun HeightSetting(viewModel: SettingsScreenViewModel) {
    var height: String by remember { mutableStateOf("") }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Height of rocket", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = height, onValueChange = {
                if (it.isDigitsOnly() && it > Int.MAX_VALUE.toString()) height = it
            }, keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number, imeAction = ImeAction.Done
            ), label = { Text("Max height of rocket") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.padding(2.dp))
        HorizontalDivider()
    }
}

@Composable
fun LocationSettings(
    viewModel: SettingsScreenViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()

    Column {
        Text("Location", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.padding(8.dp))
        AddLocation(viewModel)

        Spacer(Modifier.padding(16.dp))

        if (uiState.locations.isNotEmpty()) {
            Text(
                "Saved locations",
                style = MaterialTheme.typography.titleMedium,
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

    data class CardColors(val background: Color, val text: Color)

    val isActive = if (data.isActive) {
        CardColors(
            background = MaterialTheme.colorScheme.primaryContainer,
            text = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        CardColors(
            background = MaterialTheme.colorScheme.surfaceVariant,
            text = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Card(modifier = Modifier.clickable(onClick = setActive)) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(color = isActive.background)
                .padding(16.dp),
            horizontalArrangement = Arrangement.Absolute.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = data.locationName,
                    style = MaterialTheme.typography.labelLarge,
                    color = isActive.text
                )
                Spacer(Modifier.padding(8.dp))
                Text(
                    text = "Latitude:    ${data.latitude}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = isActive.text
                )
                Text(
                    text = "Longitude: ${data.longitude}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = isActive.text
                )
            }

            IconButton(delete) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Delete location",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun AddLocation(viewModel: SettingsScreenViewModel) {
    var name: String by remember { mutableStateOf("") }
    var coordinates: String by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            label = { Text("Name of launch site") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = coordinates, onValueChange = {
                coordinates = it
            }, keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number, imeAction = ImeAction.Done
            ), label = { Text("Coordinates") }, modifier = Modifier.fillMaxWidth()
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

@Preview(showBackground = true)
@Composable
fun SubScreenLinkPreview() {
    SubScreenLink(Icons.Outlined.LocationOn, "Contact Information", onClick = {})
}

@Preview(showBackground = true)
@Composable
fun LocationCardPreview() {
    IgnisTheme {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            LocationCard(
                Location(
                    id = 0, locationName = "Test", latitude = 0.0, longitude = 0.0, isActive = false
                ), setActive = {}) { }
            LocationCard(
                Location(
                    id = 1,
                    locationName = "Ole-Johan Dahls hus",
                    latitude = 10.71733789906871,
                    longitude = 59.94310254416159,
                    isActive = true
                ), setActive = {}) { }
        }
    }
}