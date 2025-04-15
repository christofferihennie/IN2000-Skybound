package no.uio.ifi.in2000.team_13.ignis

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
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

@Composable
fun Navigation() {
    val navController: NavHostController = rememberNavController()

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

    Scaffold(
        bottomBar = {
            NavigationBar {
                screens.forEachIndexed { index: Int, screen: Any ->
                    NavigationBarItem(
                        icon = {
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
                        }, colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }) { innerPadding ->
        NavHost(
            navController,
            startDestination = Forecast,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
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
                        })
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

