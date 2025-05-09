@file:OptIn(ExperimentalMaterial3Api::class)

package no.uio.ifi.in2000.team_13.ignis.ui.settings.launchWindowTime

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import no.uio.ifi.in2000.team_13.ignis.LocalSnackbarHostState
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickersLaunchWindow(
    initialFromTime: LocalTime,
    initialToTime: LocalTime,
    onFromTimeChange: (LocalTime) -> Unit,
    onToTimeChange: (LocalTime) -> Unit,
) {
    val fromTimeState = rememberTimePickerState(
        initialHour = initialFromTime.hour, initialMinute = initialFromTime.minute, is24Hour = true
    )

    val toTimeState = rememberTimePickerState(
        initialHour = initialToTime.hour, initialMinute = initialToTime.minute, is24Hour = true
    )

    val scope = rememberCoroutineScope()
    val snackbarHostState = LocalSnackbarHostState.current

    var showFromPicker by remember { mutableStateOf(false) }
    var showToPicker by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showFromPicker) {
            TimePickerPopUp(
                title = "Update from time",
                pickerState = fromTimeState,
                onDismiss = { showFromPicker = false },
                onConfirm = {
                    if (toTimeState.hour > fromTimeState.hour ||
                        (toTimeState.hour == fromTimeState.hour && toTimeState.minute > fromTimeState.minute)
                    ) {
                        Log.d(
                            "TimePicker",
                            "To time: ${fromTimeState.hour}:${fromTimeState.minute}"
                        )
                        onFromTimeChange(LocalTime(fromTimeState.hour, fromTimeState.minute))
                    } else {
                        Log.w(
                            "TimePicker",
                            "To time: ${fromTimeState.hour}:${fromTimeState.minute}"
                        )
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "To time must be after from time",
                                actionLabel = "OK"
                            )
                        }
                        toTimeState.hour = fromTimeState.hour
                        toTimeState.minute = fromTimeState.minute
                    }
                    showFromPicker = false
                })
        }
        if (showToPicker) {
            TimePickerPopUp(
                title = "Update to time",
                pickerState = toTimeState,
                onDismiss = { showToPicker = false },
                onConfirm = {
                    if (toTimeState.hour > fromTimeState.hour ||
                        (toTimeState.hour == fromTimeState.hour && toTimeState.minute > fromTimeState.minute)
                    ) {
                        Log.d(
                            "TimePicker",
                            "To time: ${toTimeState.hour}:${toTimeState.minute}"
                        )
                        onToTimeChange(LocalTime(toTimeState.hour, toTimeState.minute))
                    } else {
                        Log.w(
                            "TimePicker",
                            "To time: ${toTimeState.hour}:${toTimeState.minute}"
                        )
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "To time must be after from time",
                                actionLabel = "OK"
                            )
                        }
                        toTimeState.hour = fromTimeState.hour
                        toTimeState.minute = fromTimeState.minute
                    }
                    showToPicker = false
                })
        }
        Text("Launch window time range", style = MaterialTheme.typography.titleLarge)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimeButton(
                fromTimeState, onClick = { showFromPicker = true }, label = "From time (HH:MM): "
            )
            TimeButton(
                toTimeState, onClick = { showToPicker = true }, label = "To time (HH:MM): "
            )
        }

        HorizontalDivider(Modifier.padding(vertical = 4.dp))
    }
}

@Composable
fun TimeButton(
    time: TimePickerState,
    onClick: () -> Unit,
    label: String = "Time (HH:MM): ",
) {
    Column(
        Modifier.padding(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(bottom = 3.dp)
        )
        Row(
            modifier = Modifier.clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(8.dp)
            ) {
                Text(
                    text = time.hour.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.displaySmall
                )
            }
            Spacer(Modifier.padding(2.dp))
            Text(":", style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.padding(2.dp))
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(8.dp)
            ) {
                Text(
                    text = time.minute.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.displaySmall
                )
            }
        }
    }
}

@Composable
fun TimePickerPopUp(
    title: String = "Select Time",
    pickerState: TimePickerState,
    onDismiss: (Boolean) -> Unit,
    onConfirm: () -> Unit,
) {
    var inputToggle by remember { mutableStateOf(true) }

    val toggleIcon = if (inputToggle) Icons.Default.Keyboard else Icons.Default.EditCalendar

    Dialog(
        onDismissRequest = { onDismiss(false) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 4.dp,
            modifier = Modifier
                .width(IntrinsicSize.Min)
                .height(IntrinsicSize.Min)
                .background(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surface
                ),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    text = title,
                    style = MaterialTheme.typography.labelMedium
                )
                if (inputToggle) {
                    TimePicker(
                        state = pickerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp)
                    )
                } else {
                    TimeInput(
                        state = pickerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .fillMaxWidth()
                ) {
                    IconButton(onClick = { inputToggle = !inputToggle }) {
                        Icon(
                            imageVector = toggleIcon,
                            contentDescription = "Toggle Input",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { onDismiss(false) }) {
                        Text("Cancel", color = MaterialTheme.colorScheme.outline)
                    }
                    TextButton(onClick = onConfirm) { Text("SET") }
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun TimePickersLaunchWindowPreview() {
    IgnisTheme {
        TimePickersLaunchWindow(
            initialToTime = LocalTime(12, 0),
            initialFromTime = LocalTime(10, 0),
            onFromTimeChange = {},
            onToTimeChange = {})
    }
}

@Composable
@Preview(showBackground = true)
fun TimeButtonPreview() {
    IgnisTheme {
        TimeButton(
            time = TimePickerState(initialHour = 12, initialMinute = 10, is24Hour = true),
            onClick = {})
    }
}

@Composable
@Preview(showBackground = true)
fun TimePickerPopUpPreview() {
    IgnisTheme {
        TimePickerPopUp(
            onDismiss = {}, onConfirm = {}, pickerState = TimePickerState(
                initialHour = LocalTime(12, 0).hour,
                initialMinute = LocalTime(10, 0).minute,
                is24Hour = true
            )
        )
    }
}