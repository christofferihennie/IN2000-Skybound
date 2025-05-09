package no.uio.ifi.in2000.team_13.ignis.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun LoadingSpinner(
    modifier: Modifier = Modifier,
    isLoading: Boolean,
    content: @Composable () -> Unit
) {
    if (isLoading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(color = Color.Transparent)
        ) {
            CircularProgressIndicator(
                modifier = modifier
                    .align(androidx.compose.ui.Alignment.Center)
                    .padding(16.dp),
                color = if (isSystemInDarkTheme()) Color.White else Color.Black
            )
        }
    } else {
        content()
    }
}