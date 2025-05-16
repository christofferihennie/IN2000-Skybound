package no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails.airForecastDetails

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun GribDropDownMenu(
    onOptionSelected: (Int) -> Unit,
    options: List<String>,
    selectedIndex: Int,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .width(240.dp)
                .height(50.dp)
        ) {
            Text(
                ("Time Range: " + options.getOrNull(selectedIndex)),
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(
                imageVector = if (expanded)
                    Icons.Filled.ArrowDropUp
                else
                    Icons.Filled.ArrowDropDown,
                contentDescription = "Collapsable menu for different grib time windows",
                tint = MaterialTheme.colorScheme.primary
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(240.dp)
        ) {
            options.forEachIndexed { idx, label ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Time Range: $label"
                        )
                    },
                    onClick = {
                        expanded = false
                        onOptionSelected(idx)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}