package no.uio.ifi.in2000.team_13.ignis.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.ui.utils.localDateWithMonth

@Composable
fun LocationAndDateHeader(
    modifier: Modifier = Modifier,
    location: String?,
    fromDate: Instant?,
    toDate: Instant?,
) {
    val orientation = LocalConfiguration.current.orientation

    if (orientation == Configuration.ORIENTATION_PORTRAIT) {
        Column(
            modifier = modifier,
        ) {
            LocationAndDateHeaderContent(location, fromDate, toDate)
        }
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LocationAndDateHeaderContent(location, fromDate, toDate)
        }
    }
}

@Composable
fun LocationAndDateHeaderContent(
    location: String?,
    fromDate: Instant?,
    toDate: Instant?,
) {
    Text(
        location ?: "Loading",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(12.dp))
    Text(
        "${fromDate?.let { localDateWithMonth(it) }} - ${
            toDate?.let { localDateWithMonth(it) }
        }",
        style = MaterialTheme.typography.headlineSmall
    )
    Spacer(Modifier.height(16.dp))
}

@Composable
@Preview(showBackground = true)
fun LocationAndDateHeaderPreview() {
    LocationAndDateHeader(
        location = "Oslo",
        fromDate = Instant.parse("2023-10-01T00:00:00Z"),
        toDate = Instant.parse("2023-10-02T00:00:00Z")
    )
}