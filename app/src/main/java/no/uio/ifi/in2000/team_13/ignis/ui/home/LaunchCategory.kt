package no.uio.ifi.in2000.team_13.ignis.ui.home

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.Favorites
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast
import no.uio.ifi.in2000.team_13.ignis.ui.components.WeatherSummaryCard

@Composable
fun LaunchCategory(
    title: String,
    backgroundColor: Color,
    forecasts: List<LaunchWindowForecast>,
    favoriteMetadata: Map<Long, String>,
    onFavoriteClick: (LaunchWindowForecast) -> Unit,
    detailedForecastNavigation: (Instant) -> Unit,
    onDismissWarningClick: (LaunchWindowForecast) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isSystemInDarkTheme()) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                forecasts.forEach { forecast ->
                    val forecastTime = forecast.fromTime.toEpochMilliseconds()
                    val previousCategory = favoriteMetadata[forecastTime]
                    val currentCategory = titleToCategory(title)
                    WeatherSummaryCard(
                        data = forecast,
                        onFavoriteClick = { onFavoriteClick(forecast) },
                        isFavorite = true,
                        previousCategory = previousCategory,
                        currentCategory = currentCategory,
                        navigateToDetails = detailedForecastNavigation,
                        showWarning = true,
                        onDismissWarningClick = { onDismissWarningClick(forecast) }
                    )
                }
            }
        }
    }
}

fun titleToCategory(title: String): String = when (title) {
    "Ready to Launch" -> "SAFE"
    "Re-evaluate Launch" -> "WARNING"
    "DO NOT LAUNCH" -> "DANGER"
    else -> "UNKNOWN"
}


@Preview(showBackground = true)
@Composable
fun LaunchCategoryPreview() {
    val dummyForecasts = List(3) { i ->
        LaunchWindowForecast(
            fromTime = Clock.System.now(),
            toTime = Clock.System.now(),
            temperature = 18 + i,
            precipitationAmount = 0.4,
            windStrength = 3 + i,
            windGustStrength = 6 + i,
            windDirection = 90.0 * i,
            humidity = 40,
            symbolCode = "clearsky_day",
            fogFraction = 5.0,
            dewPoint = 4.0,
            cloudFractionLow = 3.0,
            cloudFractionMedium = 4.0,
            cloudFractionHigh = 5.0
        )
    }

    val dummyFavorites = dummyForecasts.map {
        Favorites(
            locationId = 1,
            launchWindow = it.fromTime.toEpochMilliseconds(),
            launchWindowColor = "SAFE"
        )
    }

    val dummyMetadata = dummyFavorites.associate {
        it.launchWindow to it.launchWindowColor
    }

    LaunchCategory(
        title = "Ready to Launch",
        backgroundColor = Color(0xFFDCECD4),
        forecasts = dummyForecasts,
        onFavoriteClick = {},
        detailedForecastNavigation = {},
        favoriteMetadata = dummyMetadata,
        onDismissWarningClick = {},
    )
}

