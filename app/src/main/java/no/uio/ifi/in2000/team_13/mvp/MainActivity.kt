package no.uio.ifi.in2000.team_13.ignis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint
import no.uio.ifi.in2000.team_13.ignis.ui.testing.TestingScreen
import no.uio.ifi.in2000.team_13.ignis.ui.theme.ignisTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ignisTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // HomeScreen(modifier = Modifier.padding(innerPadding))
                    TestingScreen(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = hiltViewModel()
                    )
                }
            }
        }
    }
}
