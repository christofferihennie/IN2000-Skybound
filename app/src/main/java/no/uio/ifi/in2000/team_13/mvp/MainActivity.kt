package no.uio.ifi.in2000.team_13.mvp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import no.uio.ifi.in2000.team_13.ignis.ui.testing.TestingScreen
import no.uio.ifi.in2000.team_13.ignis.ui.theme.ignisTheme
import no.uio.ifi.in2000.team_13.mvp.ui.theme.MvpTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MvpTheme {
                Navigation()
            }
        }
    }
}
