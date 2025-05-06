package no.uio.ifi.in2000.team_13.ignis

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import no.uio.ifi.in2000.team_13.ignis.ui.forecastDetails.TestingDetailedForecastScreen
import no.uio.ifi.in2000.team_13.ignis.ui.gribForecast.GribForecastScreen
import no.uio.ifi.in2000.team_13.ignis.ui.home.HomeScreen
import no.uio.ifi.in2000.team_13.ignis.ui.home.HomeScreenViewModel
import no.uio.ifi.in2000.team_13.ignis.ui.launch.LaunchScreen
import no.uio.ifi.in2000.team_13.ignis.ui.settings.SettingsScreen
import no.uio.ifi.in2000.team_13.ignis.ui.settings.contactInformation.ContactInformationScreen
import no.uio.ifi.in2000.team_13.ignis.ui.settings.contactInformation.contactDetails.ContactDetailsScreen
import no.uio.ifi.in2000.team_13.ignis.ui.settings.weatherConditions.WeatherConditionsScreen
import no.uio.ifi.in2000.team_13.ignis.ui.weatherForecast.WeatherForecastScreen
import no.uio.ifi.in2000.team_13.ignis.model.locationForecast.LaunchWindowForecast


// Home screen, and sub-screens
@Serializable
object Home

// 72 hour forecast, and sub-screens
@Serializable
object WeatherForecast

// Launch screen, and sub-screens
@Serializable
object LaunchWindowScreens

@Serializable
object LaunchWindow

@Serializable
data class WeatherForecastAirDetails(val time: String)

@Serializable
data class ForecastDetails(val time: String)

// Settings screen, and sub-screens
@Serializable
object Settings

@Serializable
object SettingScreens

@Serializable
object WeatherConditions

@Serializable
object ContactInformation

@Serializable
object ContactInformationScreens

@Serializable
data class ContactInformationDetails(val id: Long)

val LocalSnackbarHostState = compositionLocalOf<SnackbarHostState> {
    error("No SnackbarHostState provided")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Navigation() {
    val navController: NavHostController = rememberNavController()

    val screens: List<Any> = listOf(Home, WeatherForecast, LaunchWindowScreens, Settings)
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

    // Change to home, when the home screen is ready
    val startDestination = Home

    var selectedScreen: Int by remember { mutableIntStateOf(screens.indexOf(startDestination)) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var screenInfo by remember { mutableStateOf<ScreenInformation?>(null) }

    val topLevelDestinations = listOf(
        Home::class.qualifiedName,
        WeatherForecast::class.qualifiedName,
        LaunchWindow::class.qualifiedName,
        Settings::class.qualifiedName
    )
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestinationRoute = currentBackStackEntry?.destination?.route
    val canNavigateBack = currentDestinationRoute !in topLevelDestinations

    val snackbarHostState = remember { SnackbarHostState() }

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text("") },
                    navigationIcon = {
                        if (canNavigateBack) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { showInfoDialog = true }) {
                            Icon(Icons.Outlined.Info, contentDescription = "")
                        }
                    },
                    colors = TopAppBarDefaults.mediumTopAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                )
            },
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
            if (showInfoDialog) {
                val infoText = getInfoTextForScreenInformation(screenInfo)
                InfoDialog(
                    infoText = infoText,
                    onDismiss = { showInfoDialog = false }
                )
            }

            NavHost(
                navController,
                startDestination = startDestination,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
                    .padding(innerPadding)
            ) {
                composable<Home> {
                    screenInfo = ScreenInformation.Home
                    val viewModel: HomeScreenViewModel = hiltViewModel()

                    HomeScreen(
                        detailedForecastNavigation = { time: Instant ->
                            navController.navigate(ForecastDetails(time.toString()))
                        }
                    )
                }


                composable<WeatherForecast> {
                    var isAirMode by remember { mutableStateOf(false) }
                    screenInfo =
                        if (isAirMode) ScreenInformation.WeatherForecastAir else ScreenInformation.WeatherForecastGround
                    WeatherForecastScreen(
                        isAirMode = isAirMode,
                        toggleAirMode = { isAirMode = !isAirMode },
                        gribForecastNavigation = { time: Instant ->
                            navController.navigate(
                                WeatherForecastAirDetails(
                                    time.toString()
                                )
                            )
                        },
                    )
                }

                // Need to route back to Air screen not Ground Screen
                composable<WeatherForecastAirDetails> { navBackStackEntry ->
                    val gribDataInformation: WeatherForecastAirDetails = navBackStackEntry.toRoute()
                    screenInfo = ScreenInformation.WeatherForecastAirDetails
                    GribForecastScreen(Instant.parse(gribDataInformation.time))
                }

                navigation<LaunchWindowScreens>(startDestination = LaunchWindow) {
                    composable<LaunchWindow> {
                        LaunchScreen(
                            detailedForecastNavigation = { time: Instant ->
                                navController.navigate(
                                    ForecastDetails(
                                        time.toString()
                                    )
                                )
                            },
                            onScreenInfoChange = { screenInfo = it }
                        )
                    }
                    composable<ForecastDetails> { navBackStackEntry ->
                        val forecastDetails: ForecastDetails = navBackStackEntry.toRoute()
                        var isAirMode by remember { mutableStateOf(false) }
                        screenInfo =
                            if (!isAirMode) ScreenInformation.ForecastDetails else ScreenInformation.WeatherForecastAir
                        TestingDetailedForecastScreen(
                            Instant.parse(forecastDetails.time),
                            isAirMode = isAirMode,
                            toggleAirMode = { isAirMode = !isAirMode },
                        )
                    }
                }

                navigation<SettingScreens>(startDestination = Settings) {
                    composable<Settings> {
                        screenInfo = ScreenInformation.Settings
                        SettingsScreen(navController = navController)
                    }
                    composable<WeatherConditions> {
                        screenInfo = ScreenInformation.WeatherConditions
                        WeatherConditionsScreen()
                    }

                    navigation<ContactInformationScreens>(startDestination = ContactInformation) {
                        composable<ContactInformation> {
                            screenInfo = ScreenInformation.ContactInformation
                            ContactInformationScreen(
                                contactInformationDetailsNavigation = { id: Long ->
                                    navController.navigate(ContactInformationDetails(id))
                                })
                        }
                        composable<ContactInformationDetails> { navBackStackEntry ->
                            val contactInformationDetails: ContactInformationDetails =
                                navBackStackEntry.toRoute()
                            screenInfo = ScreenInformation.ContactInformation
                            ContactDetailsScreen(
                                id = contactInformationDetails.id,
                                dismiss = {
                                    navController.popBackStack(ContactInformation, false)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
