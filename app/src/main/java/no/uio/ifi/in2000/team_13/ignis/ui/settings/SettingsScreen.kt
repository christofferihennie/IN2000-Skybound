package no.uio.ifi.in2000.team_13.ignis.ui.settings

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team_13.ignis.ContactInformation
import no.uio.ifi.in2000.team_13.ignis.LocalSnackbarHostState
import no.uio.ifi.in2000.team_13.ignis.WeatherConditions
import no.uio.ifi.in2000.team_13.ignis.ui.settings.launchWindowTime.TimePickersLaunchWindow
import no.uio.ifi.in2000.team_13.ignis.ui.settings.locations.LocationSettings

@Composable
fun SettingsScreen(
    viewModel: SettingsScreenViewModel = hiltViewModel(), navController: NavHostController
) {
    val uiState = viewModel.uiState.collectAsState().value
    val data = uiState.data

    val snackbarHostState = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(uiState.error) {
        if (uiState.error != null) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = uiState.error,
                    actionLabel = "OK",
                )
            }
            viewModel.clearError()
        }
    }

    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            SubScreenLink(
                Icons.Outlined.LocationOn, "Contact Information"
            ) { navController.navigate(ContactInformation) }
            SubScreenLink(
                Icons.Outlined.Cloud, "Weather Conditions"
            ) { navController.navigate(WeatherConditions) }
            HorizontalDivider()
        }

        when {
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            else -> {
                Log.d("SettingsScreen", "Data: $data")
                HeightSetting(data?.height ?: 1) {
                    viewModel.setHeight(it)
                }
                TimePickersLaunchWindow(
                    initialFromTime = uiState.data!!.fromTime,
                    initialToTime = uiState.data.toTime,
                    onFromTimeChange = { viewModel.setFromTime(it) },
                    onToTimeChange = { viewModel.setToTime(it) }
                )
                LocationSettings(viewModel)
            }
        }
    }
}

@Composable
fun SubScreenLink(icon: ImageVector, linkName: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(icon, contentDescription = linkName)
            Text(linkName)
        }
        Icon(
            Icons.Filled.ChevronRight, contentDescription = "Navigate to $linkName"
        )
    }
}


@Preview(showBackground = true)
@Composable
fun SubScreenLinkPreview() {
    SubScreenLink(Icons.Outlined.LocationOn, "Contact Information", onClick = {})
}
