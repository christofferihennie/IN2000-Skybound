package no.uio.ifi.in2000.team_13.mvp.ui.testing

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun TestingScreen(modifier: Modifier = Modifier, viewModel: TestingScreenViewModel) {

    Column(modifier = modifier) {
        Text("Hei!")

    }
}