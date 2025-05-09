package no.uio.ifi.in2000.team_13.ignis

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

enum class ScreenInformation(val label: String) {
    Home("Your favourited launch windows are displayed here, sorted based on the weather criteria you’ve defined under Settings → Weather Conditions."),
    ForecastDetails("This is a detailed four-hour ground level weather forecast, to help you assess short-term launch viability."),
    WeatherForecastGround("This is a view of forecasted ground level conditions such as wind, temperature, and humidity throughout the next 72 hours."),
    WeatherForecastAir("This is a view of the forecasted air level conditions for the next 24 hours. Click on the timeslot for more detailed information."), // Edit
    WeatherForecastAirDetails("This is a detailed view of the forecasted air level conditions, for your selected timeslot. One timeslot is three hours. The conditions shown are height, temperature, wind speed and wind direction. They are sorted based on the max height you’ve defined under Settings → Max height of rocket."), // Will add when the screen has been created
    LaunchWindowGreen("These time slots meet all your launch criteria. Conditions are optimal for a launch."),
    LaunchWindowYellow("These time slots partially meet your criteria. A launch may be possible, but reevaluation is advised."),
    LaunchWindowRed("These time slots do not meet your criteria. A launch is not recommended."),
    Location("Manage and select your launch locations. Each location influences the forecast and recommendations you receive. When adding a new location, create a name of the launch site and insert its coordinates as shown in Google Maps."),
    Settings("Configure app behaviour, appearance, and launch conditions to suit your preferences."),
    WeatherConditions("Set your thresholds for weather variables. These settings are used to classify green, yellow, and red launch windows."),
    ContactInformation("Contact your team") // Edit later
}

@Composable
fun InfoDialog(infoText: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    "OK",
                    color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                )
            }
        },
        title = { Text("Info") },
        text = { Text(infoText) }
    )
}

fun getInfoTextForScreenInformation(screenInfo: ScreenInformation?): String {
    return screenInfo?.label ?: "No information available for this screen."
}