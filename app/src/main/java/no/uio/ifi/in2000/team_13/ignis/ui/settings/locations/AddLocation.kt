package no.uio.ifi.in2000.team_13.ignis.ui.settings.locations

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team_13.ignis.LocalSnackbarHostState
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import no.uio.ifi.in2000.team_13.ignis.utils.parseCoordinates

@Composable
fun AddLocation(addLocation: (locationName: String, latitude: Double, longitude: Double) -> Unit) {
    var name: String by remember { mutableStateOf("") }
    var coordinates: String by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val snackbarHostState = LocalSnackbarHostState.current

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            label = { Text("Name of launch site") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = coordinates,
            onValueChange = {
                coordinates = it
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number, imeAction = ImeAction.Done
            ),
            singleLine = true,
            label = { Text("Coordinates (lat, lon)") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = {
            if (name.length > 21) {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "Name is too long, max 20 characters",
                        actionLabel = "OK"
                    )
                }
                return@Button
            }

            if (coordinates.split(",").size != 2) {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "Please enter coordinates in the format: latitude, longitude",
                        actionLabel = "OK"
                    )
                }
                return@Button
            }

            try {
                val parsedCoordinates = parseCoordinates(coordinates)
                addLocation(
                    name, parsedCoordinates.first, parsedCoordinates.second
                )
            } catch (e: Exception) {
                Log.e("SettingsScreen", "Error parsing coordinates: ${e.message}")
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "Coordinates out of range see information box.",
                        actionLabel = "OK"
                    )
                }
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
fun AddLocationPreview() {
    IgnisTheme {
        AddLocation { locationName, latitude, longitude ->
            Log.d("AddLocationPreview", "Location: $locationName, $latitude, $longitude")
        }
    }
}