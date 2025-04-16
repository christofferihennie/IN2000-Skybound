package no.uio.ifi.in2000.team_13.ignis.ui.settings.weatherConditions

import android.util.Log
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import androidx.hilt.navigation.compose.hiltViewModel
import no.uio.ifi.in2000.team_13.ignis.model.databaseTables.WeatherConditions
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme
import kotlin.math.roundToInt

@Composable
fun WeatherConditionsScreen(viewModel: WeatherConditionsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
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
        when {
            uiState.isLoading -> {
                CircularProgressIndicator()
            }

            uiState.error != null -> {
                Text("Error: ${uiState.error}")
            }

            uiState.data == null -> {
                Text("No data available.")
            }

            else -> {
                WeatherConditionsInputs(
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun WeatherConditionsInputs(
    modifier: Modifier = Modifier, viewModel: WeatherConditionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val maxTemperature = 35f
    val minTemperature = -20f
    val maxWind = 30f

    val scrollState = rememberScrollState()

    Column(
        modifier
            .verticalScroll(scrollState)
            .padding(bottom = 64.dp)
    ) {
        HorizontalDivider(Modifier.padding(bottom = 24.dp, top = 8.dp))
        TemperatureSlider(
            minTemperature, maxTemperature, viewModel, uiState.data!!
        )
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        WindSlider(
            maxWind, uiState.data!!.maxGroundWindSpeed, "ground wind speed"
        ) {
            viewModel.updateWeatherConditions(
                uiState.data!!.copy(
                    maxGroundWindSpeed = it
                )
            )
        }
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        WindSlider(maxWind, uiState.data!!.maxAirWindSpeed, "air wind speed") {
            viewModel.updateWeatherConditions(
                uiState.data!!.copy(
                    maxAirWindSpeed = it
                )
            )
        }
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        WindSlider(
            maxWind, uiState.data!!.maxShearWindSpeed, "shear wind speed"
        ) {
            viewModel.updateWeatherConditions(
                uiState.data!!.copy(
                    maxShearWindSpeed = it
                )
            )
        }
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        PercentageSlider(uiState.data!!.maxFogCoverage.toFloat(), "fog") {
            viewModel.updateWeatherConditions(
                uiState.data!!.copy(
                    maxFogCoverage = it.toInt()
                )
            )
        }
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        PercentageSlider(uiState.data!!.maxRelativeHumidity.toFloat(), "humidity") {
            viewModel.updateWeatherConditions(
                uiState.data!!.copy(
                    maxRelativeHumidity = it.toInt()
                )
            )
        }
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        PercentageSlider(uiState.data!!.maxSightPercentage.toFloat(), "sight") {
            viewModel.updateWeatherConditions(
                uiState.data!!.copy(
                    maxSightPercentage = it.toInt()
                )
            )
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TemperatureSlider(
    minTemp: Float,
    maxTemp: Float,
    viewModel: WeatherConditionsViewModel = hiltViewModel(),
    values: WeatherConditions
) {
    var temperatureRangeSliderPosition by remember { mutableStateOf(values.minDewPointTemperature.toFloat()..values.maxDewPointTemperature.toFloat()) }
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
                viewModel.updateWeatherConditions(
                    values.copy(
                        minDewPointTemperature = temperatureRangeSliderPosition.start.roundToInt(),
                        maxDewPointTemperature = temperatureRangeSliderPosition.endInclusive.roundToInt()
                    )
                )
                Log.d("WeatherConditionsScreen", "Hei!")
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
fun WindSlider(
    maxWind: Float,
    defaultWindValue: Float,
    windSpeedText: String,
    onWindChangeFinished: (Float) -> Unit
) {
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
            onValueChangeFinished = { onWindChangeFinished(windRangeSliderPosition) },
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
fun PercentageSlider(
    defaultValue: Float, sliderText: String, onSliderChangeFinished: (Float) -> Unit
) {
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
            onValueChangeFinished = {
                onSliderChangeFinished(sliderPosition)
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
        TemperatureSlider(
            -10f, 35f, values = WeatherConditions(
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
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewWindSlider() {
    IgnisTheme {
        WindSlider(15f, 7f, "ground wind speed") {}
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewPercentageSlider() {
    IgnisTheme {
        PercentageSlider(68f, "hotness") {}
    }
}