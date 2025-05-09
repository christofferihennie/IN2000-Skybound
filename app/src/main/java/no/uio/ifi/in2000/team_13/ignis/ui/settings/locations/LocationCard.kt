package no.uio.ifi.in2000.team_13.ignis.ui.settings.locations

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Location
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme

@Composable
fun LocationCard(
    data: Location, setActive: () -> Unit, delete: () -> Unit
) {
    data class CardColors(val background: Color, val text: Color, val close: Color)

    val isActive = if (data.isActive) {
        CardColors(
            background = MaterialTheme.colorScheme.primaryContainer,
            text = MaterialTheme.colorScheme.onPrimaryContainer,
            close = MaterialTheme.colorScheme.onPrimaryContainer
        )
    } else {
        CardColors(
            background = MaterialTheme.colorScheme.surfaceVariant,
            text = MaterialTheme.colorScheme.onSurfaceVariant,
            close = MaterialTheme.colorScheme.error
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
                    text = "Latitude:    ${
                        String.format(
                            java.util.Locale.US,
                            "%.3f",
                            data.latitude
                        )
                    }",
                    style = MaterialTheme.typography.bodyMedium,
                    color = isActive.text
                )
                Text(
                    text = "Longitude: ${
                        String.format(
                            java.util.Locale.US,
                            "%.3f",
                            data.longitude
                        )
                    }",
                    style = MaterialTheme.typography.bodyMedium,
                    color = isActive.text
                )
            }
            IconButton(delete) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Delete location",
                    tint = isActive.close,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LocationCardPreview() {
    IgnisTheme {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            LocationCard(
                Location(
                    id = 0,
                    locationName = "Test",
                    latitude = 0.0,
                    longitude = 0.0,
                    isActive = false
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
