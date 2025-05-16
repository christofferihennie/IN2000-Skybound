package no.uio.ifi.in2000.team_13.ignis.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

enum class ScreenInformation(val label: String) {
    Home("Your favorited launch windows are displayed here, sorted based on the weather criteria you’ve set under Settings → Weather Conditions."),
    ForecastDetails("This is a detailed four-hour ground-level weather forecast to help you assess short-term launch viability."),
    WeatherForecastAirDetails("This is a detailed view of the forecasted upper-level conditions for your selected time slot. Each time slot is three hours. The conditions shown are altitude, temperature, wind speed, wind shear, and wind direction (indicating the direction toward which the wind is blowing). They are filtered based on the maximum altitude you’ve set under Settings → Maximum Rocket Altitude."),
    LaunchWindowGreen("These time slots meet all your launch criteria. Conditions are optimal for a launch."),
    LaunchWindowYellow("These time slots partially meet your criteria. A launch may be possible, but reevaluation is advised."),
    LaunchWindowRed("These time slots do not meet your criteria. A launch is not recommended."),
    Settings("Configure app launch conditions to suit your preferences, and add locations.\n\nCoordinates must be within these ranges:\nLatitude: -55.35 to 64.25\nLongitude: -1.45 to 14.51"),
    WeatherConditions("Set your thresholds for weather variables. These settings are used to classify green, yellow, and red launch windows."),
    ContactInformation("Add contact information for your team members, including name, phone number, and email address. These contacts will be available here for quick reference when you need to reach out.")
}

@Composable
fun InfoDialog(infoText: String, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, confirmButton = {
        TextButton(onClick = onDismiss) {
            Text(
                "OK",
                color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
            )
        }
    }, title = { Text("Info") }, text = { Text(infoText) })
}

fun getInfoTextForScreenInformation(screenInfo: ScreenInformation?): String {
    return screenInfo?.label ?: "No information available for this screen."
}