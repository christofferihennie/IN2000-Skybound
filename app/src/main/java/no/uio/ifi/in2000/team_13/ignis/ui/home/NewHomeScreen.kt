package no.uio.ifi.in2000.team_13.ignis.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(showBackground = true)
@Composable
fun NewHomeScreen() {
    //TODO: Later, dynamically render based on filtered favoriteForecasts:
    // val greenDays = favoriteForecasts.filter {it.suitability == "green"}
    // val yellowDays = favoriteForecasts.filter {it.suitability == "yellow"}
    // val redDays = favoriteForecasts.filter {it.suitability == "red"}

    Box(modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    )
    {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(text = "Ole Johan Dahls Hus", style = MaterialTheme.typography.headlineMedium,)
            Spacer(Modifier.height(10.dp))
            Text(text = "15.06.2025 - 19.06.2025", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
            ) {
                Text(text = "Your Favorited Days", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.width(15.dp))
                Icon(
                    modifier = Modifier.size(24.dp, 24.dp),
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Favorited"
                )
                Spacer(modifier = Modifier.weight(1f))

                SortMenu { selectedSort ->
                    // TODO: Need to implement sorting logic later
                    println("User selected $selectedSort")
                }


            }
            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                CategoryMaker("Ready to Launch", CategoryColors.ReadyToLaunch)
                CategoryMaker("Re-evaluate Launch", CategoryColors.ReevaluateLaunch)
                CategoryMaker("DO NOT LAUNCH", CategoryColors.DoNotLaunch)


            }
        }
    }
}






