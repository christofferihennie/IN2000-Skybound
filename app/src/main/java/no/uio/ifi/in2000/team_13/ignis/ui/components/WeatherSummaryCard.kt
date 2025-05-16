package no.uio.ifi.in2000.team_13.ignis.ui.components

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.data.datasource.locationForecast.SafetyCalculation
import no.uio.ifi.in2000.team_13.ignis.model.launchWindow.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.model.launchWindow.LaunchWindowForecastDetails
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import no.uio.ifi.in2000.team_13.ignis.ui.utils.fullLocalDateRange
import no.uio.ifi.in2000.team_13.ignis.ui.utils.getCompassBearing

@Composable
fun WeatherSummaryCard(
    data: LaunchWindowForecast,
    navigateToDetails: (Instant) -> Unit,
    onFavoriteClick: ((LaunchWindowForecast) -> Unit)? = null,
    isFavorite: Boolean,
    previousCategory: String? = null,
    currentCategory: String,
    showWarning: Boolean = true,
    onDismissWarningClick: ((LaunchWindowForecast) -> Unit)? = null
) {
    val showDialog = remember { mutableStateOf(false) }
    val hasWarning = previousCategory != null && showWarning && previousCategory != currentCategory
    Log.d("WeatherSummaryCard", "hasWarning: $hasWarning")

    if (showDialog.value) {
        AlertDialog(
            onDismissRequest = { showDialog.value = false },
            title = { Text("Safety Level Changed") },
            text = { Text("Previous: $previousCategory\nCurrent: $currentCategory") },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = {
                        onDismissWarningClick?.invoke(data)
                        showDialog.value = false
                    }) {
                        Text(
                            "Don't show again",
                            color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                        )
                    }

                    TextButton(onClick = { showDialog.value = false }) {
                        Text(
                            "OK",
                            color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

        )
    }

    val context = LocalContext.current
    val resourceId = context.resources.getIdentifier(
        data.symbolCode, "drawable", context.packageName
    )

    val forecastDetails = listOf(
        "${data.data.temperature}°C",
        "${data.data.precipitationAmount}mm",
        "${data.data.windStrength}m/s",
        getCompassBearing(data.data.windDirection)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (hasWarning) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Category Changed",
                    tint = IgnisTheme.colors.warningIconYellow,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(20.dp)
                        .clickable { showDialog.value = true })
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .clickable { navigateToDetails(data.fromTime) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    modifier = Modifier
                        .size(32.dp)
                        .clickable(
                            enabled = onFavoriteClick != null,
                            onClick = { onFavoriteClick?.invoke(data) }),
                    imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                    tint = if (isFavorite) IgnisTheme.colors.favoriteYellow else Color.Gray,
                    contentDescription = if (isFavorite) "Favorited" else "Mark as Favorite"
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = fullLocalDateRange(data.fromTime, data.toTime),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = MaterialTheme.typography.titleMedium.fontWeight
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.CenterVertically),
                            painter = painterResource(id = resourceId),
                            contentDescription = data.symbolCode,
                            tint = Color.Unspecified
                        )

                        forecastDetails.forEach { text ->
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))
                Icon(Icons.Filled.ChevronRight, contentDescription = "More info")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DailyWeatherCardPreview() {
    IgnisTheme {
        WeatherSummaryCard(
            data = LaunchWindowForecast(
                fromTime = Clock.System.now(),
                toTime = Clock.System.now(),
                symbolCode = "clearsky_day",
                safetyStatus = SafetyCalculation.SafetyResult(
                    value = 100.0,
                    safetyLevel = SafetyCalculation.SafetyLevel.SAFE,
                    causeOfDanger = null
                ),
                data = LaunchWindowForecastDetails(
                    temperature = 18,
                    precipitationAmount = 0.4,
                    windStrength = 3,
                    windGustStrength = 6,
                    windDirection = 270.0,
                    humidity = 40,
                    fogFraction = 15.0,
                    dewPoint = 6.0,
                    cloudFractionLow = 3.0,
                    cloudFractionMedium = 4.0,
                    cloudFractionHigh = 5.0
                )
            ),
            navigateToDetails = {},
            onFavoriteClick = {},
            isFavorite = true,
            previousCategory = "green",
            currentCategory = "danger"
        )
    }
}