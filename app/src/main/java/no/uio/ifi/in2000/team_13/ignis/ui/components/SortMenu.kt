package no.uio.ifi.in2000.team_13.ignis.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun SortMenu(
    onSortSelected: (SortOption) -> Unit
){
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier,
            shape = RoundedCornerShape(12.dp),
        ) {
            Icon(
                Icons.AutoMirrored.Filled.Sort,
                contentDescription = "Sort",
                tint = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.width(8.dp))
            Text("Sort", color = MaterialTheme.colorScheme.onSurface)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false},
        ) {
            DropdownMenuItem(
                text = { Text("Date") },
                leadingIcon = {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                },
                onClick = {
                    expanded = false
                    onSortSelected(SortOption.DATE)
                }
            )
            DropdownMenuItem(
                text = {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Temperature")
                        Icon(
                            Icons.Default.ArrowUpward,
                            contentDescription = "Sort Ascending",
                            modifier = Modifier.size(16.dp),
                        )
                    }
                },
                leadingIcon = {
                    Icon(Icons.Default.Thermostat, contentDescription = "Temperature Icon")
                },
                onClick = {
                    expanded = false
                    onSortSelected(SortOption.TEMPERATURE_ASC)
                }
            )


            DropdownMenuItem(
                text = {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Temperature")
                        Icon(
                            Icons.Default.ArrowDownward,
                            contentDescription = "Sort Descending",
                            modifier = Modifier.size(16.dp),
                        )
                    }
                },
                leadingIcon = {
                    Icon(Icons.Default.Thermostat, contentDescription = "Temperature Icon")
                },
                onClick = {
                    expanded = false
                    onSortSelected(SortOption.TEMPERATURE_DESC)
                }
            )

            DropdownMenuItem(
                text = { Text("Wind") },
                leadingIcon = {
                    Icon(Icons.Default.Air, contentDescription = null)
                },
                onClick = {
                    expanded = false
                    onSortSelected(SortOption.WIND_STRENGTH)
                }
            )
            DropdownMenuItem(
                text = { Text("Humidity") },
                leadingIcon = {
                    Icon(Icons.Default.WaterDrop, contentDescription = null)
                },
                onClick = {
                    expanded = false
                    onSortSelected(SortOption.HUMIDITY)
                }
            )

        }

    }
}