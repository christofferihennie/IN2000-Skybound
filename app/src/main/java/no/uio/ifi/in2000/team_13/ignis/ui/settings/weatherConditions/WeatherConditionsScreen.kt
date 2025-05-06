package no.uio.ifi.in2000.team_13.ignis.ui.settings.weatherConditions

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import androidx.hilt.navigation.compose.hiltViewModel
import no.uio.ifi.in2000.team_13.ignis.LocalSnackbarHostState
import no.uio.ifi.in2000.team_13.ignis.ui.settings.weatherConditions.inputs.PercentageSlider
import no.uio.ifi.in2000.team_13.ignis.ui.settings.weatherConditions.inputs.TemperatureRange
import no.uio.ifi.in2000.team_13.ignis.ui.settings.weatherConditions.inputs.TemperatureSlider
import no.uio.ifi.in2000.team_13.ignis.ui.settings.weatherConditions.inputs.WindSlider

@Composable
fun WeatherConditionsScreen(viewModel: WeatherConditionsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = LocalSnackbarHostState.current

    LaunchedEffect(uiState.error) {
        if (uiState.error != null) {
            snackbarHostState.showSnackbar(
                message = uiState.error!!,
                actionLabel = "OK"
            )
        }
    }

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

            uiState.data == null -> {
                Text("No data available.")
            }

            else -> {
                WeatherConditionsInputs()
            }
        }
    }
}

@Composable
fun WeatherConditionsInputs(
    modifier: Modifier = Modifier,
    viewModel: WeatherConditionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val maxTemperature = 40f
    val minTemperature = -25f
    val maxWind = 30f

    val scrollState = viewModel.scrollState.collectAsState().value

    Column(
        modifier
            .verticalScroll(scrollState)
            .padding(bottom = 64.dp)
    ) {
        HorizontalDivider(Modifier.padding(bottom = 24.dp, top = 8.dp))
        TemperatureSlider(
            uiState.data!!.idealGroundTemperature,
            "Select ideal ground level temperature"
        ) {
            viewModel.updateWeatherConditions(
                uiState.data!!.copy(
                    idealGroundTemperature = it.fastRoundToInt()
                )
            )
        }
        Spacer(Modifier.padding(8.dp))
        TemperatureRange(
            minTemperature,
            maxTemperature,
            "Select minimum and maximum ground level temperature:",
            Pair(
                uiState.data!!.minGroundTemperature, uiState.data!!.maxGroundTemperature
            )
        ) { min, max ->
            viewModel.updateWeatherConditions(
                uiState.data!!.copy(
                    minGroundTemperature = min, maxGroundTemperature = max
                )
            )
        }
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        TemperatureRange(
            minTemperature, maxTemperature, "Select minimum and maximum dew point temperature:",
            Pair(
                uiState.data!!.minDewPointTemperature, uiState.data!!.maxDewPointTemperature
            )
        ) { min, max ->
            viewModel.updateWeatherConditions(
                uiState.data!!.copy(
                    minDewPointTemperature = min, maxDewPointTemperature = max
                )
            )
        }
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
        PercentageSlider(
            uiState.data!!.maxCloudCoverageLowPercentage.toFloat(),
            "cloud coverage low"
        ) {
            viewModel.updateWeatherConditions(
                uiState.data!!.copy(
                    maxCloudCoverageLowPercentage = it.toInt()
                )
            )
        }
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        PercentageSlider(
            uiState.data!!.maxCloudCoverageMediumPercentage.toFloat(),
            "cloud coverage medium"
        ) {
            viewModel.updateWeatherConditions(
                uiState.data!!.copy(
                    maxCloudCoverageMediumPercentage = it.toInt()
                )
            )
        }
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        PercentageSlider(
            uiState.data!!.maxCloudCoverageHighPercentage.toFloat(),
            "cloud coverage high"
        ) {
            viewModel.updateWeatherConditions(
                uiState.data!!.copy(
                    maxCloudCoverageHighPercentage = it.toInt()
                )
            )
        }
        HorizontalDivider(Modifier.padding(vertical = 16.dp))
        OutlinedButton(onClick = { viewModel.resetWeatherConditions() }) {
            Text("Reset to default values")
        }
    }
}
