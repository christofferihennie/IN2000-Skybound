package no.uio.ifi.in2000.team_13.ignis.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Instant
import no.uio.ifi.in2000.team_13.ignis.utils.fullLocalDateEuFormat

@Composable
fun LocationAndDateHeader(
    location: String?,
    fromDate: Instant?,
    toDate: Instant?,
    modifier: Modifier = Modifier
) {
    Column {
        Text(
            location ?: "Loading",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier.height(16.dp))
        Text(
            "${fromDate?.let { fullLocalDateEuFormat(it) }} - ${
                toDate?.let { fullLocalDateEuFormat(it) }
            }",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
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