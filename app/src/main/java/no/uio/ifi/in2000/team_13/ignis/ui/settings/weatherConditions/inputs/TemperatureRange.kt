package no.uio.ifi.in2000.team_13.ignis.ui.settings.weatherConditions.inputs

import android.util.Log
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Label
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.WeatherConditions
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import kotlin.math.roundToInt

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TemperatureRange(
    minTemp: Float,
    maxTemp: Float,
    initialValues: WeatherConditions,
    onRangeChanged: (min: Int, max: Int) -> Unit,
) {
    var temperatureRangeSliderPosition by remember { mutableStateOf(initialValues.minDewPointTemperature.toFloat()..initialValues.maxDewPointTemperature.toFloat()) }
    val startInteractionSource = remember { MutableInteractionSource() }
    val endInteractionSource = remember { MutableInteractionSource() }
    val startThumbAndTrackColors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.secondary,
        activeTrackColor = IgnisTheme.colors.safe,
        inactiveTrackColor = IgnisTheme.colors.danger
    )
    val endThumbColors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.secondary)

    Column(Modifier.fillMaxWidth()) {
        Text(
            "Select minimum and maximum dew point temperature:",
            style = MaterialTheme.typography.labelLarge
        )
        RangeSlider(
            value = temperatureRangeSliderPosition,
            onValueChange = { range ->
                val start = range.start.roundToInt().toFloat().coerceIn(minTemp, maxTemp)
                val end = range.endInclusive.roundToInt().toFloat().coerceIn(minTemp, maxTemp)
                temperatureRangeSliderPosition = start..end
            },
            onValueChangeFinished = {
                val minDewPointTemperature = temperatureRangeSliderPosition.start.roundToInt()
                val maxDewPointTemperature =
                    temperatureRangeSliderPosition.endInclusive.roundToInt()

                onRangeChanged(
                    minDewPointTemperature, maxDewPointTemperature
                )
            },
            valueRange = minTemp..maxTemp,
            startThumb = {
                Label(
                    label = {
                        PlainTooltip(
                            modifier = Modifier
                                .sizeIn(45.dp, 25.dp)
                                .wrapContentWidth()
                        ) {
                            Text("${temperatureRangeSliderPosition.start.roundToInt()}°C")
                        }
                    }, interactionSource = startInteractionSource
                ) {
                    SliderDefaults.Thumb(
                        interactionSource = startInteractionSource,
                        colors = startThumbAndTrackColors
                    )
                }
            },
            endThumb = {
                Label(
                    label = {
                        PlainTooltip(
                            modifier = Modifier
                                .requiredSize(45.dp, 25.dp)
                                .wrapContentWidth()
                        ) {
                            Text("${temperatureRangeSliderPosition.endInclusive.roundToInt()}°C")
                        }
                    }, interactionSource = endInteractionSource
                ) {
                    SliderDefaults.Thumb(
                        interactionSource = endInteractionSource, colors = endThumbColors
                    )
                }
            },
            track = { rangeSliderState ->
                SliderDefaults.Track(
                    colors = startThumbAndTrackColors, rangeSliderState = rangeSliderState
                )
            },
            startInteractionSource = startInteractionSource,
            endInteractionSource = endInteractionSource,
        )
        Text("Selected temperature range:")
        Text(
            "${temperatureRangeSliderPosition.start.roundToInt()}°C - ${temperatureRangeSliderPosition.endInclusive.roundToInt()}°C",
            fontWeight = MaterialTheme.typography.labelLarge.fontWeight
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewTemperatureSlider() {
    IgnisTheme {
        TemperatureRange(
            minTemp = -10f, maxTemp = 35f, initialValues = WeatherConditions(
                id = 0,
                maxGroundWindSpeed = 10f,
                maxAirWindSpeed = 15f,
                maxShearWindSpeed = 20f,
                maxPrecipitation = 5f,
                maxDewPointTemperature = 25,
                minDewPointTemperature = 5,
                maxRelativeHumidity = 80,
                maxFogCoverage = 50,
                maxSightPercentage = 90
            )
        ) { min, max ->
            Log.d("TemperatureRange", "Min: $min, Max: $max")
        }
    }
}
