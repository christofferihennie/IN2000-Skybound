package no.uio.ifi.in2000.team_13.ignis.ui.settings.weatherConditions.inputs

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Label
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import no.uio.ifi.in2000.team_13.ignis.ui.theme.IgnisTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemperatureSlider(
    defaultValue: Int, label: String, onSliderChangeFinished: (Float) -> Unit
) {
    var sliderPosition by remember { mutableFloatStateOf(defaultValue.toFloat()) }
    val interactionSource = remember { MutableInteractionSource() }
    val thumbColors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.secondary,
        activeTrackColor = MaterialTheme.colorScheme.secondaryContainer,
        inactiveTrackColor = MaterialTheme.colorScheme.secondaryContainer
    )

    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Slider(
            value = sliderPosition,
            onValueChange = {
                sliderPosition = it.fastRoundToInt().toFloat().coerceIn(0f, 40f)
            },
            onValueChangeFinished = {
                onSliderChangeFinished(sliderPosition)
            },
            valueRange = 0f..40f,
            thumb = {
                Label(
                    label = {
                        PlainTooltip(
                            modifier = Modifier
                                .sizeIn(45.dp, 25.dp)
                                .wrapContentWidth()
                        ) {
                            Text("${sliderPosition.fastRoundToInt()}°C")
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
        Text("Selected ideal temperature:")
        Text(
            "${sliderPosition.fastRoundToInt()}°C",
            fontWeight = MaterialTheme.typography.labelLarge.fontWeight
        )
    }
}


@Preview(showBackground = true)
@Composable
fun PreviewTemperatureSlider() {
    IgnisTheme {
        TemperatureSlider(15, "Select ideal ground level temperature") {}
    }
}
