package no.uio.ifi.in2000.team_13.ignis

import androidx.compose.foundation.background
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNull.content
import no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails.DetailedForecastViewModel
import no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails.TestingDetailedForecastScreen
import no.uio.ifi.in2000.team_13.ignis.ui.home.HomeScreen
import no.uio.ifi.in2000.team_13.ignis.ui.home.HomeScreenViewModel
import no.uio.ifi.in2000.team_13.ignis.ui.settings.SettingsScreen
import no.uio.ifi.in2000.team_13.ignis.ui.settings.SettingsScreenViewModel
import no.uio.ifi.in2000.team_13.ignis.ui.testing.TestingScreen
import no.uio.ifi.in2000.team_13.ignis.ui.testing.TestingScreenViewModel
import no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.WeatherForecastScreen
import no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.WeatherForecastScreenViewModel
import ucar.nc2.constants.ACDD.title

@Serializable
object Forecast

@Serializable
object Home

@Serializable
data class ForecastDetails(val time: String)

@Serializable
object Testing

@Serializable
object Settings

@Serializable
object WeatherForecast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Navigation() {
    val navController: NavHostController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentScreenRoute = navBackStackEntry?.destination?.route


    val screens: List<Any> = listOf(Home, WeatherForecast, Testing, Settings)
    val screenLabels: List<String> = listOf("Home", "Forecast", "Launch", "Settings")
    val selectedScreenIcons: List<ImageVector> = listOf(
        Icons.Filled.Home, Icons.Filled.WbSunny, Icons.Filled.RocketLaunch, Icons.Filled.Settings
    )
    val unselectedScreenIcons: List<ImageVector> = listOf(
        Icons.Outlined.Home,
        Icons.Outlined.WbSunny,
        Icons.Outlined.RocketLaunch,
        Icons.Outlined.Settings
    )

    val testingScreenViewModel: TestingScreenViewModel = hiltViewModel<TestingScreenViewModel>()
    val settingsScreenViewModel: SettingsScreenViewModel = hiltViewModel<SettingsScreenViewModel>()
    val homeScreenViewModel: HomeScreenViewModel = hiltViewModel<HomeScreenViewModel>()
    val detailedForecastViewModel: DetailedForecastViewModel =
        hiltViewModel<DetailedForecastViewModel>()
    val weatherForecastScreenViewModel: WeatherForecastScreenViewModel =
        hiltViewModel<WeatherForecastScreenViewModel>()

    var selectedScreen: Int by remember { mutableIntStateOf(0) }
    var showInfoDialog by remember { mutableStateOf(false) }
    // Remember to edit the text
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)),
        topBar = {
            TopAppBar(
                title = { Text("" )},
                actions = {
                    IconButton(onClick = { showInfoDialog = true }) {
                        Icon(Icons.Outlined.Info, contentDescription = "")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                screens.forEachIndexed { index: Int, screen: Any ->
                    NavigationBarItem(icon = {
                        Icon(
                            if (selectedScreen == index) selectedScreenIcons[index] else unselectedScreenIcons[index],
                            contentDescription = screen.toString()
                        )
                    }, label = {
                        Text(
                            screenLabels[index],
                            maxLines = 2,
                            softWrap = true,
                            textAlign = TextAlign.Center
                        )
                    }, selected = selectedScreen == index, onClick = {
                        selectedScreen = index
                        navController.navigate(screen)
                    })
                }
            }
        }) { innerPadding ->
        if (showInfoDialog) {
            val infoText = getInfoTextForRoute(currentScreenRoute)
            InfoDialog(
                infoText = infoText,
                onDismiss = { showInfoDialog = false }
            )
        }



        NavHost(
            navController, startDestination = Forecast, modifier = Modifier.padding(innerPadding)
        ) {
            composable<Testing> {
                TestingScreen(viewModel = testingScreenViewModel)

            }
            composable<Settings> {
                SettingsScreen(viewModel = settingsScreenViewModel)
            }
            composable<WeatherForecast> {
                WeatherForecastScreen(viewModel = weatherForecastScreenViewModel)
            }

            navigation<Forecast>(startDestination = Home) {
                composable<Home> {
                    HomeScreen(
                        viewModel = homeScreenViewModel,
                        detailedForecastNavigation = { time: Instant ->
                            navController.navigate(
                                ForecastDetails(
                                    time.toString()
                                )
                            )
                        }
                    )
                }
                composable<ForecastDetails> { navBackStackEntry ->
                    val forecastDetails: ForecastDetails = navBackStackEntry.toRoute()
                    TestingDetailedForecastScreen(
                        Instant.parse(forecastDetails.time), viewModel = detailedForecastViewModel
                    )
                }
            }
        }
    }
}

fun getInfoTextForRoute(route: String?): String {
    route ?: return "No information available for this screen."
    val match = ScreenInformation.entries.find { enumEntry ->
        route.contains(enumEntry.name, ignoreCase = true)
    }
    return match?.label ?: "No information available for this screen."
}



