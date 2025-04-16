package no.uio.ifi.in2000.team_13.ignis.ui.settings.weatherConditions

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Label
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import kotlin.math.roundToInt

@Composable
fun WeatherConditionsScreen() {

    val maxTemperature = 35f
    val minTemperature = -20f
    val maxWind = 30f

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .padding(horizontal = 32.dp)
            .verticalScroll(scrollState)
            .padding(bottom = 64.dp)
    ) {
        Text(
            "Weather conditions",
            style = MaterialTheme.typography.headlineLarge,
        )
        Spacer(Modifier.padding(4.dp))
        Text(
            "Select the weather conditions for the launch window:",
            style = MaterialTheme.typography.bodyLarge
        )

        HorizontalDivider(Modifier.padding(bottom = 24.dp, top = 8.dp))
        TemperatureSlider(minTemperature, maxTemperature)
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        WindSlider(maxWind, 5f, "ground wind speed")
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        WindSlider(maxWind, 5f, "air wind speed")
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        WindSlider(maxWind, 5f, "shear wind speed")
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        PercentageSlider(0f, "fog")
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        PercentageSlider(0f, "humidity")
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        PercentageSlider(15f, "sight")
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TemperatureSlider(minTemp: Float, maxTemp: Float) {
    var temperatureRangeSliderPosition by remember { mutableStateOf(0f..20f) }
    val startInteractionSource = remember { MutableInteractionSource() }
    val endInteractionSource = remember { MutableInteractionSource() }
    val startThumbAndTrackColors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.secondary,
        activeTrackColor = IgnisTheme.colors.safe,
        inactiveTrackColor = IgnisTheme.colors.danger
    )
    val endThumbColors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.secondary)

    Column {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WindSlider(maxWind: Float, defaultWindValue: Float, windSpeedText: String) {
    var windRangeSliderPosition by remember { mutableFloatStateOf(defaultWindValue) }
    val interactionSource = remember { MutableInteractionSource() }
    val thumbColors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.secondary,
        activeTrackColor = IgnisTheme.colors.safe,
        inactiveTrackColor = IgnisTheme.colors.danger
    )

    Column {
        Text("Select maximum $windSpeedText:", style = MaterialTheme.typography.labelLarge)
        Slider(
            value = windRangeSliderPosition,
            onValueChange = {
                val rounded = (it * 10).roundToInt() / 10f
                windRangeSliderPosition = rounded.coerceIn(0f, maxWind)
            },
            valueRange = 0f..maxWind,
            thumb = {
                Label(
                    label = {
                        PlainTooltip(
                            modifier = Modifier
                                .sizeIn(45.dp, 25.dp)
                                .wrapContentWidth()
                        ) {
                            Text("$windRangeSliderPosition m/s")
                        }
                    }, interactionSource = interactionSource
                ) {
                    SliderDefaults.Thumb(
                        interactionSource = interactionSource, colors = thumbColors
                    )
                }
            },
            track = { sliderState ->
                SliderDefaults.Track(
                    colors = thumbColors, sliderState = sliderState
                )
            },
            interactionSource = interactionSource,
        )
        Text("Selected maximum $windSpeedText:")
        Text(
            "$windRangeSliderPosition m/s",
            fontWeight = MaterialTheme.typography.labelLarge.fontWeight
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PercentageSlider(defaultValue: Float, sliderText: String) {
    var sliderPosition by remember { mutableFloatStateOf(defaultValue) }
    val interactionSource = remember { MutableInteractionSource() }
    val thumbColors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.secondary,
        activeTrackColor = IgnisTheme.colors.safe,
        inactiveTrackColor = IgnisTheme.colors.danger
    )

    Column {
        Text("Select maximum $sliderText:", style = MaterialTheme.typography.labelLarge)
        Slider(
            value = sliderPosition,
            onValueChange = {
                sliderPosition = it.fastRoundToInt().toFloat().coerceIn(0f, 100f)
            },
            valueRange = 0f..100f,
            thumb = {
                Label(
                    label = {
                        PlainTooltip(
                            modifier = Modifier
                                .sizeIn(45.dp, 25.dp)
                                .wrapContentWidth()
                        ) {
                            Text("${sliderPosition.fastRoundToInt()}%")
                        }
                    }, interactionSource = interactionSource
                ) {
                    SliderDefaults.Thumb(
                        interactionSource = interactionSource, colors = thumbColors
                    )
                }
            },
            track = { sliderState ->
                SliderDefaults.Track(
                    colors = thumbColors, sliderState = sliderState
                )
            },
            interactionSource = interactionSource,
        )
        Text("Selected maximum $sliderText:")
        Text(
            "${sliderPosition.fastRoundToInt()}%",
            fontWeight = MaterialTheme.typography.labelLarge.fontWeight
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewTemperatureSlider() {
    IgnisTheme {
        TemperatureSlider(-10f, 35f)
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewWindSlider() {
    IgnisTheme {
        WindSlider(15f, 7f, "ground wind speed")
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewPercentageSlider() {
    IgnisTheme {
        PercentageSlider(68f, "hotness")
    }
}